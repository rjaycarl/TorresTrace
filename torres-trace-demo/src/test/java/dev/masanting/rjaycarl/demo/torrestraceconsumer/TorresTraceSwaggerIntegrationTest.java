package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
class TorresTraceSwaggerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void keepsTorresTraceEndpointsOutOfOpenApiByDefault() {
        var swaggerUi = restTemplate.getForEntity("/swagger-ui/index.html", String.class);
        var apiDocs = restTemplate.getForEntity("/v3/api-docs", String.class);

        assertThat(swaggerUi.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(swaggerUi.getBody()).contains("swagger-ui");
        assertThat(apiDocs.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(apiDocs.getBody()).contains("/demo/echo");
        assertThat(apiDocs.getBody()).doesNotContain(
                "/api/v1/torres-trace",
                "/api/v1/torres-trace/admin/traces"
        );
    }
}
