package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = "torres-trace.max-payload-size=4")
class TorresTraceMaxPayloadIntegrationTest {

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
    void truncatesCapturedRequestBodyToConfiguredMaxPayloadSize() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "text/plain");
        var response = restTemplate.exchange(
                "/demo/payload", HttpMethod.POST, new HttpEntity<>("abcdefgh", headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(traceRepository.count()).isEqualTo(1);

        TraceEntity trace = traceRepository.findAll().getFirst();
        HttpRequestData requestData = objectMapper.readValue(trace.getRequestDataJson(), HttpRequestData.class);
        assertThat(requestData.body()).isEqualTo("abcd");
    }
}
