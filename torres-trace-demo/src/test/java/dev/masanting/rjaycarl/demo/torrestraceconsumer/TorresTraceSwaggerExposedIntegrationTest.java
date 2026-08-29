package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = "torres-trace.openapi.expose=true")
class TorresTraceSwaggerExposedIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void includesTorresTraceEndpointsWhenExplicitlyEnabled() {
        var apiDocs = restTemplate.getForEntity("/v3/api-docs", String.class);

        assertThat(apiDocs.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(apiDocs.getBody()).contains(
                "/api/v1/torres-trace",
                "/api/v1/torres-trace/admin/traces"
        );
    }
}
