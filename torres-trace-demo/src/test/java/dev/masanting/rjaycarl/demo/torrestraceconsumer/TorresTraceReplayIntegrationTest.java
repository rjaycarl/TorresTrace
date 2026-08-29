package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
class TorresTraceReplayIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TraceRepository traceRepository;

    @BeforeEach
    void clearTraces() {
        traceRepository.deleteAll();
    }

    @Test
    void replaysAConsumerTraceThroughThePublicTorresTraceEndpoint() {
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        TraceEntity trace = traceRepository.findAll().getFirst();

        var replayResponse = restTemplate.postForEntity(
                "/api/v1/torres-trace/{id}/replay", null, String.class, trace.getId());

        assertThat(replayResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(replayResponse.getBody()).contains("traced");
        assertThat(traceRepository.count()).isEqualTo(1);
    }
}
