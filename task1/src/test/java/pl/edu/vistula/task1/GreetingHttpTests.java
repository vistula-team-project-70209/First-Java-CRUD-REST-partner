package pl.edu.vistula.task1;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GreetingHttpTests {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void rootReturnsTextInsteadOfResolvingAView() throws Exception {
        var response = get("/");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type").orElseThrow()).startsWith("text/plain");
        assertThat(response.body()).isEqualTo("Hello Vistula, in my first Spring controller.");
    }

    @Test
    void greetingRendersDefaultAndCustomNames() throws Exception {
        var response = get("/greeting");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type").orElseThrow()).startsWith("text/html");
        assertThat(response.body()).contains("Hello, World!", "/images/vistula.png");
        assertThat(get("/greeting?name=Vistula").body()).contains("Hello, Vistula!");
        assertThat(get("/greeting?name=").body()).contains("Hello, World!");
    }

    @Test
    void userInputIsEscapedInTheRenderedPage() throws Exception {
        var response = get("/greeting?name=%3Cscript%3Ealert(1)%3C%2Fscript%3E");
        assertThat(response.body()).contains("Hello, &lt;script&gt;alert(1)&lt;/script&gt;!")
                .doesNotContain("<script>alert(1)</script>");
    }

    @Test
    void imageAndStylesheetAreServed() throws Exception {
        var image = client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port
                + "/images/vistula.png")).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        assertThat(image.statusCode()).isEqualTo(200);
        assertThat(image.headers().firstValue("Content-Type").orElseThrow()).startsWith("image/png");
        assertThat(image.body()).startsWith((byte) 0x89, (byte) 0x50, (byte) 0x4e, (byte) 0x47);
        assertThat(get("/css/style.css").statusCode()).isEqualTo(200);
    }
}
