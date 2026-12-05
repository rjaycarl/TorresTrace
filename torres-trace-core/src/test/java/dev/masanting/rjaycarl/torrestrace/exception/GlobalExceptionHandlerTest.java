package dev.masanting.rjaycarl.torrestrace.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void rendersNotFoundErrorsAsStructured404Responses() {
        var response = handler.handleTraceNotFound(new TraceNotFoundException(9L));

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().error()).isEqualTo("TRACE_NOT_FOUND");
    }

    @Test
    void rendersReplayFailuresAsStructured500Responses() {
        var response = handler.handleReplayFailed(new ReplayFailedException(9L, "failed", new IllegalStateException()));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().error()).isEqualTo("REPLAY_FAILED");
    }

    @Test
    void rendersUnhandledErrorsWithTheRequestPath() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/demo/error");
        var response = handler.handleAllExceptions(new IllegalArgumentException("invalid"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().path()).isEqualTo("/demo/error");
    }

    @Test
    void rendersMissingRoutesAs404Responses() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/torres-trace");
        var response = handler.handleNoResourceFound(new NoResourceFoundException(HttpMethod.GET, "/api/v1/torres-trace", "/api/v1/torres-trace"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().error()).isEqualTo("NOT_FOUND");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/torres-trace");
    }
}
