package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = "torres-trace.enabled=false")
class TorresTraceDisabledIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TraceRepository traceRepository;

    @BeforeEach
    void clearTraces() {
        traceRepository.deleteAll();
    }

    @Test
    void doesNotPersistTracesWhenDisabled() throws Exception {
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity("/api/v1/torres-trace", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(traceRepository.count()).isZero();
    }
}
