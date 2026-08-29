package dev.masanting.rjaycarl.torrestrace.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveDataRedactorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void masksDefaultHeadersAndNestedConfiguredJsonFields() throws Exception {
        HttpRequestData request = new HttpRequestData(
                "POST",
                "https://example.test/login",
                Map.of("Authorization", "Bearer secret", "X-Request-ID", "request-1"),
                "{\"password\":\"p@ssword\",\"profile\":{\"token\":\"secret-token\"}}",
                null
        );

        HttpRequestData redacted = SensitiveDataRedactor.redact(
                request,
                List.of("Authorization"),
                List.of("password", "token")
        );
        JsonNode body = objectMapper.readTree(redacted.body());

        assertThat(redacted.headers())
                .containsEntry("Authorization", SensitiveDataRedactor.REDACTED_VALUE)
                .containsEntry("X-Request-ID", "request-1");
        assertThat(body.at("/password").asText()).isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
        assertThat(body.at("/profile/token").asText()).isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
    }

    @Test
    void redactsKeyValueBodiesAndResponseHeaders() {
        HttpResponseData response = new HttpResponseData(
                200,
                Map.of("Set-Cookie", "session=secret", "Content-Type", "text/plain"),
                "password=plain-secret&message=plain-response",
                null
        );

        HttpResponseData redacted = SensitiveDataRedactor.redact(response, List.of(), List.of("token"));

        assertThat(redacted.headers().get("Set-Cookie")).isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
        assertThat(redacted.headers().get("Content-Type")).isEqualTo("text/plain");
        assertThat(redacted.body()).isEqualTo("password=***REDACTED***&message=plain-response");
    }

    @Test
    void retainsDefaultFieldRedactionWhenCustomFieldsAreConfigured() throws Exception {
        HttpRequestData request = new HttpRequestData(
                "POST",
                "https://example.test/login",
                Map.of(),
                "{\"password\":\"p@ssword\",\"tenantSecret\":\"tenant-value\"}",
                null
        );

        HttpRequestData redacted = SensitiveDataRedactor.redact(
                request,
                List.of(),
                List.of("tenantSecret")
        );
        JsonNode body = objectMapper.readTree(redacted.body());

        assertThat(body.at("/password").asText()).isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
        assertThat(body.at("/tenantSecret").asText()).isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
    }

    @Test
    void retainsDefaultFieldRedactionWhenCustomFieldConfigurationIsEmpty() throws Exception {
        HttpRequestData request = new HttpRequestData(
                "POST",
                "https://example.test/login",
                Map.of(),
                "{\"password\":\"p@ssword\"}",
                null
        );

        HttpRequestData redacted = SensitiveDataRedactor.redact(request, List.of(), List.of());

        assertThat(objectMapper.readTree(redacted.body()).at("/password").asText())
                .isEqualTo(SensitiveDataRedactor.REDACTED_VALUE);
    }
}
