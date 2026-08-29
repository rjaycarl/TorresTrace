package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.config.TorresTraceProperties;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.exception.ReplayFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReplayServiceTest {

    @Test
    void reconstructsAndSendsTheCapturedRequest() throws Exception {
        RestTemplate restTemplate = mock(RestTemplate.class);
        ReplayService replayService = replayService(restTemplate, "example.test");
        TraceEntity trace = trace(7L, new HttpRequestData(
                "POST", "https://example.test/orders", Map.of("X-Request-ID", "abc"), "{\"id\":1}", null));
        when(restTemplate.exchange(eq("https://example.test/orders"), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.status(201).body("created"));

        ResponseEntity<String> response = replayService.replay(trace);

        verify(restTemplate).exchange(
                eq("https://example.test/orders"),
                eq(HttpMethod.POST),
                org.mockito.ArgumentMatchers.<HttpEntity<String>>argThat(entity ->
                        entity.getHeaders().getFirst("X-Request-ID").equals("abc")
                                && entity.getBody().equals("{\"id\":1}")
                                && entity.getHeaders().getFirst("X-TorresTrace-Replay").equals("true")),
                eq(String.class)
        );
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo("created");
    }

    @Test
    void doesNotReplayCapturedSensitiveHeaders() throws Exception {
        RestTemplate restTemplate = mock(RestTemplate.class);
        ReplayService replayService = replayService(restTemplate, "example.test");
        TraceEntity trace = trace(10L, new HttpRequestData(
                "GET",
                "https://example.test/orders",
                Map.of("Authorization", "Bearer secret", "X-Request-ID", "abc"),
                null,
                null
        ));
        when(restTemplate.exchange(eq("https://example.test/orders"), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("replayed"));

        replayService.replay(trace);

        verify(restTemplate).exchange(
                eq("https://example.test/orders"),
                eq(HttpMethod.GET),
                org.mockito.ArgumentMatchers.<HttpEntity<String>>argThat(entity ->
                        entity.getHeaders().getFirst("Authorization") == null
                                && entity.getHeaders().getFirst("X-Request-ID").equals("abc")),
                eq(String.class)
        );
    }

    @Test
    void wrapsInvalidCapturedDataAsReplayFailure() {
        ReplayService replayService = replayService(mock(RestTemplate.class), "example.test");
        TraceEntity trace = new TraceEntity();
        trace.setId(8L);
        trace.setRequestDataJson("not-json");

        assertThatThrownBy(() -> replayService.replay(trace))
                .isInstanceOf(ReplayFailedException.class);
    }

    @Test
    void resolvesExistingRelativeUrlsFromTheirCapturedHostHeader() throws Exception {
        RestTemplate restTemplate = mock(RestTemplate.class);
        ReplayService replayService = replayService(restTemplate, "localhost");
        TraceEntity trace = trace(9L, new HttpRequestData(
                "GET", "/demo/echo", Map.of("Host", "localhost:9020"), null, null));
        when(restTemplate.exchange(eq("http://localhost:9020/demo/echo"), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("replayed"));

        assertThat(replayService.replay(trace).getBody()).isEqualTo("replayed");
    }

    @Test
    void rejectsReplayTargetsThatAreNotExplicitlyAllowed() throws Exception {
        RestTemplate restTemplate = mock(RestTemplate.class);
        ReplayService replayService = replayService(restTemplate);
        TraceEntity trace = trace(11L, new HttpRequestData(
                "GET", "http://169.254.169.254/latest/meta-data", Map.of(), null, null));

        assertThatThrownBy(() -> replayService.replay(trace))
                .isInstanceOf(ReplayFailedException.class)
                .hasMessage("Failed to replay trace");
    }

    private ReplayService replayService(RestTemplate restTemplate, String... allowedHosts) {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setReplayAllowedHosts(java.util.List.of(allowedHosts));
        return new ReplayService(restTemplate, new ObjectMapper(), properties);
    }

    private TraceEntity trace(Long id, HttpRequestData request) throws Exception {
        TraceEntity trace = new TraceEntity();
        trace.setId(id);
        trace.setRequestDataJson(new ObjectMapper().writeValueAsString(request));
        return trace;
    }
}
