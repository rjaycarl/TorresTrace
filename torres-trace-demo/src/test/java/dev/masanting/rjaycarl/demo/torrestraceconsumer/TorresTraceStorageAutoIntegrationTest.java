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
@TestPropertySource(properties = "torres-trace.storage-mode=auto")
class TorresTraceStorageAutoIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TraceRepository traceRepository;

    @BeforeEach
    void clearTraces() {
        traceRepository.deleteAll();
    }

    @Test
    void persistsTracesWhenAutoStorageModeResolvesToJpa() {
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(traceRepository.count()).isEqualTo(1);
    }
}
