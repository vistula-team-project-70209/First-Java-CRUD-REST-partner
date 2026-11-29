package pl.edu.vistula.crud;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:customer-web-tests",
                "spring.devtools.restart.enabled=false"
        }
)
class CustomerWebTests {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @BeforeEach
    void clearCustomers() {
        jdbc.update("DELETE FROM customers");
    }

    @Test
    void webGuiCreatesCustomerVisibleThroughRestApi() throws Exception {
        String form = "firstName=" + URLEncoder.encode("Ewa", StandardCharsets.UTF_8)
                + "&lastName=" + URLEncoder.encode("Kowalczyk", StandardCharsets.UTF_8)
                + "&email=" + URLEncoder.encode("ewa@vistula.edu.pl", StandardCharsets.UTF_8);

        HttpRequest post = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/customers"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> guiResponse = client.send(post, HttpResponse.BodyHandlers.ofString());
        assertThat(guiResponse.statusCode()).isEqualTo(200);
        assertThat(guiResponse.body()).contains("Ewa", "Kowalczyk", "ewa@vistula.edu.pl");

        HttpResponse<String> apiResponse = client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/customers")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(apiResponse.statusCode()).isEqualTo(200);
        assertThat(apiResponse.body()).contains("Ewa", "Kowalczyk", "ewa@vistula.edu.pl");
    }
}
