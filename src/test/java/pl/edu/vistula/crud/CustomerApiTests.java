package pl.edu.vistula.crud;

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

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:customer-api-tests",
                "spring.devtools.restart.enabled=false"
        }
)
class CustomerApiTests {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void clearCustomers() {
        jdbc.update("DELETE FROM customers");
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
    void completeCrudFlowWorksAndPersistsToDatabase() throws Exception {
        var created = request("POST", "/api/customers",
                "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john.doe@example.com\"}");
        assertThat(created.statusCode()).isEqualTo(201);
        long id = body(created).get("id").asLong();
        assertThat(id).isPositive();
        String itemPath = "/api/customers/" + id;
        assertThat(created.headers().firstValue("Location").orElseThrow()).isEqualTo(itemPath);
        assertThat(body(created).get("firstName").asString()).isEqualTo("John");
        assertThat(body(created).get("lastName").asString()).isEqualTo("Doe");
        assertThat(body(created).get("email").asString()).isEqualTo("john.doe@example.com");

        var found = request("GET", itemPath, null);
        assertThat(found.statusCode()).isEqualTo(200);
        assertThat(body(found)).isEqualTo(body(created));

        var all = request("GET", "/api/customers", null);
        assertThat(all.statusCode()).isEqualTo(200);
        assertThat(body(all).size()).isEqualTo(1);

        var updated = request("PUT", itemPath,
                "{\"id\":" + id + ",\"firstName\":\"Johnny\",\"lastName\":\"Smith\",\"email\":\"johnny.smith@example.com\"}");
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(body(updated).get("firstName").asString()).isEqualTo("Johnny");
        assertThat(body(updated).get("lastName").asString()).isEqualTo("Smith");
        assertThat(body(updated).get("email").asString()).isEqualTo("johnny.smith@example.com");

        var deleted = request("DELETE", itemPath, null);
        assertThat(deleted.statusCode()).isEqualTo(204);
        assertThat(deleted.body()).isEmpty();
        assertThat(request("GET", itemPath, null).statusCode()).isEqualTo(404);
        assertThat(request("GET", "/api/customers", null).body()).isEqualTo("[]");
    }

    @Test
    void filterByNameMatchesFirstOrLastNameCaseInsensitively() throws Exception {
        request("POST", "/api/customers",
                "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john.doe@example.com\"}");
        request("POST", "/api/customers",
                "{\"firstName\":\"Anna\",\"lastName\":\"Johnson\",\"email\":\"anna.j@example.com\"}");
        request("POST", "/api/customers",
                "{\"firstName\":\"Maria\",\"lastName\":\"Nowak\",\"email\":\"maria.n@example.com\"}");

        var filtered = request("GET", "/api/customers?name=john", null);
        assertThat(filtered.statusCode()).isEqualTo(200);
        JsonNode results = body(filtered);
        assertThat(results.size()).isEqualTo(2);
        assertThat(results.get(0).get("firstName").asString()).isEqualTo("John");
        assertThat(results.get(1).get("lastName").asString()).isEqualTo("Johnson");
    }

    @Test
    void missingCustomersReturn404() throws Exception {
        for (String method : List.of("GET", "PUT", "DELETE")) {
            var response = request(method, "/api/customers/999999",
                    method.equals("PUT")
                            ? "{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"a@b.com\"}"
                            : null);
            assertThat(response.statusCode()).as(method).isEqualTo(404);
            assertThat(body(response).get("message").asString()).isEqualTo("Customer with id 999999 not found");
        }
    }

    @Test
    void invalidPayloadsAndIdsReturn400() throws Exception {
        assertThat(request("POST", "/api/customers", "{}").statusCode()).isEqualTo(400);
        assertThat(request("POST", "/api/customers",
                "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"not-an-email\"}").statusCode())
                .isEqualTo(400);
        assertThat(request("POST", "/api/customers", "{broken").statusCode()).isEqualTo(400);
        assertThat(request("GET", "/api/customers/abc", null).statusCode()).isEqualTo(400);

        var created = request("POST", "/api/customers",
                "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\"}");
        long id = body(created).get("id").asLong();
        var mismatched = request("PUT", "/api/customers/" + id,
                "{\"id\":" + (id + 1) + ",\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\"}");
        assertThat(mismatched.statusCode()).isEqualTo(400);
    }

    @Test
    void infoEndpointReturnsExpectedMetadataWithoutAuthentication() throws Exception {
        var response = request("GET", "/api/info", null);
        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode info = body(response);
        assertThat(info.get("studentId").asString()).isEqualTo("78453");
        assertThat(info.get("applicationName").asString()).isEqualTo("First-Java-CRUD-REST");
        assertThat(info.get("version").asString()).isEqualTo("1.0.0");
    }

    @Test
    void openApiSwaggerAndH2ConsoleAreAvailable() throws Exception {
        var docs = request("GET", "/v3/api-docs", null);
        assertThat(docs.statusCode()).isEqualTo(200);
        JsonNode paths = body(docs).get("paths");
        assertThat(paths.has("/api/customers")).isTrue();
        assertThat(paths.has("/api/customers/{id}")).isTrue();
        assertThat(paths.has("/api/info")).isTrue();

        var swagger = request("GET", "/swagger-ui/index.html", null);
        assertThat(swagger.statusCode()).isEqualTo(200);
        assertThat(swagger.body()).contains("swagger-ui-bundle.js");

        var console = request("GET", "/console/", null);
        assertThat(console.statusCode()).isEqualTo(200);
        assertThat(console.body()).contains("H2 Console");
    }
}
