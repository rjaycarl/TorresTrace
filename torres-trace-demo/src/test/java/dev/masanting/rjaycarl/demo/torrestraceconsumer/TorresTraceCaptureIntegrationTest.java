package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
class TorresTraceCaptureIntegrationTest {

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
    void capturesAnEndpointFromTheConsumerApplication() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Correlation-ID", "consumer-test");
        var httpResponse = restTemplate.exchange(
                "/demo/echo", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertThat(httpResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(httpResponse.getBody()).contains("consumer-test", "traced");

        TraceEntity trace = traceRepository.findAll().getFirst();
        HttpRequestData request = objectMapper.readValue(trace.getRequestDataJson(), HttpRequestData.class);
        HttpResponseData responseData = objectMapper.readValue(trace.getResponseDataJson(), HttpResponseData.class);

        assertThat(traceRepository.count()).isEqualTo(1);
        assertThat(request.method()).isEqualTo("GET");
        assertThat(request.url()).endsWith("/demo/echo");
        assertThat(request.correlationId()).isEqualTo("consumer-test");
        assertThat(responseData.responseStatus()).isEqualTo(200);
        assertThat(responseData.body()).contains("traced");
        assertThat(trace.getDurationMs()).isGreaterThanOrEqualTo(0);
    }
}
