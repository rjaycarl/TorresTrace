package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = "torres-trace.annotation-required=true")
class TorresTraceAnnotationRequiredIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TraceRepository traceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearTraces() {
        traceRepository.deleteAll();
    }

    @Test
    void recordsOnlyAnnotatedControllersWhenAnnotationRequired() throws Exception {
        assertThat(restTemplate.getForEntity("/demo/untraced", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(traceRepository.count()).isEqualTo(1);
        TraceEntity trace = traceRepository.findAll().getFirst();
        HttpRequestData requestData = objectMapper.readValue(trace.getRequestDataJson(), HttpRequestData.class);
        assertThat(requestData.url()).endsWith("/demo/echo");
    }
}
