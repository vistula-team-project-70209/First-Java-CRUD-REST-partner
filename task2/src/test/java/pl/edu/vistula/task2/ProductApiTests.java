package pl.edu.vistula.task2;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:product-api-tests", "spring.devtools.restart.enabled=false"})
class ProductApiTests {
    @LocalServerPort
    private int port;
    @Autowired
    private JdbcTemplate jdbc;

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void clearProducts() {
        jdbc.update("DELETE FROM products");
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode body(HttpResponse<String> response) {
        return json.readTree(response.body());
    }

    @Test
    void completeCrudFlowChangesTheDatabase() throws Exception {
        var created = request("POST", "/api/v1/products", "{\"name\":\"Laptop\"}");
        assertThat(created.statusCode()).isEqualTo(201);
        long id = body(created).get("id").asLong();
        assertThat(id).isPositive();
        String path = "/api/v1/products/" + id;
        assertThat(created.headers().firstValue("Location").orElseThrow()).isEqualTo(path);
        assertThat(body(created).get("name").asString()).isEqualTo("Laptop");
        assertThat(jdbc.queryForObject("SELECT name FROM products WHERE id = ?", String.class, id))
                .isEqualTo("Laptop");

        var found = request("GET", path, null);
        assertThat(found.statusCode()).isEqualTo(200);
        assertThat(body(found)).isEqualTo(body(created));
        var all = request("GET", "/api/v1/products", null);
        assertThat(all.statusCode()).isEqualTo(200);
        assertThat(body(all).size()).isEqualTo(1);

        var updated = request("PUT", path, "{\"name\":\"Gaming laptop\",\"id\":" + id + "}");
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(body(updated).get("id").asLong()).isEqualTo(id);
        assertThat(body(updated).get("name").asString()).isEqualTo("Gaming laptop");
        assertThat(body(request("GET", path, null))).isEqualTo(body(updated));
        assertThat(jdbc.queryForObject("SELECT name FROM products WHERE id = ?", String.class, id))
                .isEqualTo("Gaming laptop");

        var deleted = request("DELETE", path, null);
        assertThat(deleted.statusCode()).isEqualTo(204);
        assertThat(deleted.body()).isEmpty();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE id = ?", Long.class, id)).isZero();
        assertThat(request("GET", path, null).statusCode()).isEqualTo(404);
        assertThat(request("GET", "/api/v1/products", null).body()).isEqualTo("[]");
    }

    @Test
    void missingProductsReturnDescriptive404ForGetPutAndDelete() throws Exception {
        for (String method : List.of("GET", "PUT", "DELETE")) {
            var response = request(method, "/api/v1/products/999999",
                    method.equals("PUT") ? "{\"name\":\"Missing\"}" : null);
            assertThat(response.statusCode()).as(method).isEqualTo(404);
            assertThat(body(response).get("message").asString()).isEqualTo("Product with 999999 not found");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class)).isZero();
    }

    @Test
    void invalidNamesReturn400AndDoNotCreateRows() throws Exception {
        for (String payload : List.of("{}", "{\"name\":null}", "{\"name\":\"   \"}",
                "{\"name\":\"" + "a".repeat(256) + "\"}")) {
            var response = request("POST", "/api/v1/products", payload);
            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(body(response).get("message").asString()).contains("name must");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class)).isZero();
    }

    @Test
    void malformedJsonAndNonNumericIdsReturn400() throws Exception {
        assertThat(request("POST", "/api/v1/products", "{broken").statusCode()).isEqualTo(400);
        assertThat(request("POST", "/api/v1/products", "").statusCode()).isEqualTo(400);
        var response = request("GET", "/api/v1/products/abc", null);
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(body(response).get("message").asString()).contains("whole number");
    }

    @Test
    void invalidUpdateLeavesOriginalProductIntact() throws Exception {
        var created = request("POST", "/api/v1/products", "{\"name\":\"Original\"}");
        long id = body(created).get("id").asLong();
        String path = "/api/v1/products/" + id;
        assertThat(request("PUT", path, "{\"name\":\"\"}").statusCode()).isEqualTo(400);
        assertThat(request("PUT", path, "{\"name\":\"Changed\",\"id\":" + (id + 1) + "}")
                .statusCode()).isEqualTo(400);
        assertThat(jdbc.queryForObject("SELECT name FROM products WHERE id = ?", String.class, id))
                .isEqualTo("Original");
        var updated = request("PUT", path, "{\"name\":\"Renamed\"}");
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(body(updated).get("id").asLong()).isEqualTo(id);
        assertThat(body(updated).get("name").asString()).isEqualTo("Renamed");
    }

    @Test
    void emptyListAndMultipleProductsWork() throws Exception {
        var empty = request("GET", "/api/v1/products", null);
        assertThat(empty.statusCode()).isEqualTo(200);
        assertThat(empty.body()).isEqualTo("[]");
        var first = request("POST", "/api/v1/products", "{\"name\":\"Café\"}");
        var second = request("POST", "/api/v1/products", "{\"name\":\"Keyboard\"}");
        assertThat(body(first).get("id").asLong()).isNotEqualTo(body(second).get("id").asLong());
        var all = body(request("GET", "/api/v1/products", null));
        assertThat(all.size()).isEqualTo(2);
        assertThat(all.get(0).get("name").asString()).isEqualTo("Café");
        assertThat(all.get(1).get("name").asString()).isEqualTo("Keyboard");
    }

    @Test
    void openApiSwaggerAndH2ConsoleAreAvailable() throws Exception {
        var response = request("GET", "/v3/api-docs", null);
        assertThat(response.statusCode()).isEqualTo(200);
        var paths = body(response).get("paths");
        assertThat(paths.get("/api/v1/products").has("post")).isTrue();
        assertThat(paths.get("/api/v1/products").has("get")).isTrue();
        for (String method : List.of("get", "put", "delete")) {
            assertThat(paths.get("/api/v1/products/{id}").has(method)).as(method).isTrue();
        }
        var swagger = request("GET", "/swagger-ui/index.html", null);
        assertThat(swagger.statusCode()).isEqualTo(200);
        assertThat(swagger.body()).contains("swagger-ui-bundle.js");
        var console = request("GET", "/console/", null);
        assertThat(console.statusCode()).isEqualTo(200);
        assertThat(console.body()).contains("H2 Console");
    }
}
