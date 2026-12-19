package com.gerzontoro.backend.security;

import com.gerzontoro.backend.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * EX-30: cookies y encabezados tal como salen del servidor real (ASVS V3.3.1, V3.4.1, V3.2.1 y V14.3.1).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "exsec.facilitator.username=facilitador-navegador",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
class BrowserProtectionTest {

    @Value("${local.server.port}")
    int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder builder) throws IOException, InterruptedException {
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String cookie(HttpResponse<?> response, String name) {
        List<String> cookies = response.headers().allValues("set-cookie");
        return cookies.stream().filter(item -> item.startsWith(name + "="))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No llegó la cookie " + name + ": " + cookies));
    }

    @Test
    void bothCookiesUseTheHostPrefix() throws Exception {
        String csrf = cookie(send(request("/api/auth/csrf")), "__Host-XSRF-TOKEN");
        assertThat(csrf).contains("Secure").contains("Path=/").doesNotContain("Domain=").doesNotContain("HttpOnly");
        String token = csrf.substring(csrf.indexOf('=') + 1, csrf.indexOf(';'));

        HttpResponse<String> login = send(request("/api/auth/login")
                .header("Content-Type", "application/json")
                .header("Cookie", "__Host-XSRF-TOKEN=" + token)
                .header("X-XSRF-TOKEN", token)
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"username\":\"facilitador-navegador\",\"password\":\"clave-de-prueba-1234\"}")));

        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(cookie(login, "__Host-JSESSIONID"))
                .contains("Secure").contains("HttpOnly").contains("SameSite=Strict").contains("Path=/")
                .doesNotContain("Domain=");
    }

    @Test
    void responsesBehindHttpsCarryTheSecurityHeaders() throws Exception {
        // Render termina HTTPS y avisa con este encabezado.
        HttpResponse<String> page = send(request("/api/auth/csrf").header("X-Forwarded-Proto", "https"));

        assertThat(page.headers().firstValue("strict-transport-security")).hasValueSatisfying(value ->
                assertThat(value).contains("max-age=31536000").contains("includeSubDomains"));
        assertThat(page.headers().firstValue("x-content-type-options")).hasValue("nosniff");
        assertThat(page.headers().firstValue("x-frame-options")).hasValue("DENY");
    }

    @Test
    void loggingOutAsksTheBrowserToClearWhatItStored() throws Exception {
        HttpResponse<String> logout = send(request("/api/auth/logout")
                .header("X-Forwarded-Proto", "https")
                .header("Cookie", "__Host-XSRF-TOKEN=token-de-prueba")
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .POST(HttpRequest.BodyPublishers.noBody()));

        assertThat(logout.statusCode()).isEqualTo(204);
        assertThat(logout.headers().firstValue("clear-site-data")).hasValue("\"cache\", \"storage\"");
    }
}
