package dev.masanting.rjaycarl.torrestrace.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace;
import dev.masanting.rjaycarl.torrestrace.config.TorresTraceProperties;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.service.StorageService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class TraceInterceptorTest {

    @Test
    void persistsCappedPayloadsWithTheRecordedDuration() throws Exception {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setMaxPayloadSize(4);
        StorageService storageService = mock(StorageService.class);
        TraceInterceptor interceptor = new TraceInterceptor(storageService, properties);

        MockHttpServletRequest rawRequest = new MockHttpServletRequest("POST", "/orders");
        rawRequest.setCharacterEncoding(StandardCharsets.UTF_8.name());
        rawRequest.setContent("request-body".getBytes(StandardCharsets.UTF_8));
        ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(rawRequest, properties.getMaxPayloadSize());
        request.getInputStream().readAllBytes();
        request.setAttribute("X-TorresTraceStartTime", System.currentTimeMillis() - 50);

        MockHttpServletResponse rawResponse = new MockHttpServletResponse();
        rawResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(rawResponse);
        response.getWriter().write("response-body");

        HandlerMethod handler = new HandlerMethod(new TestController(), TestController.class.getMethod("handle"));
        interceptor.afterCompletion(request, response, handler, null);

        ArgumentCaptor<TraceEntity> traceCaptor = ArgumentCaptor.forClass(TraceEntity.class);
        verify(storageService).saveTrace(traceCaptor.capture());

        TraceEntity trace = traceCaptor.getValue();
        ObjectMapper objectMapper = new ObjectMapper();
        HttpRequestData requestData = objectMapper.readValue(trace.getRequestDataJson(), HttpRequestData.class);
        HttpResponseData responseData = objectMapper.readValue(trace.getResponseDataJson(), HttpResponseData.class);

        assertThat(trace.getDurationMs()).isGreaterThanOrEqualTo(40);
        assertThat(requestData.body()).isEqualTo("requ");
        assertThat(responseData.body()).isEqualTo("resp");
    }

    @Test
    void doesNotPersistReplayedRequests() throws Exception {
        StorageService storageService = mock(StorageService.class);
        TraceInterceptor interceptor = new TraceInterceptor(storageService, new TorresTraceProperties());
        MockHttpServletRequest rawRequest = new MockHttpServletRequest("GET", "/orders");
        rawRequest.addHeader("X-TorresTrace-Replay", "true");
        ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(rawRequest, new TorresTraceProperties().getMaxPayloadSize());
        ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(new MockHttpServletResponse());
        HandlerMethod handler = new HandlerMethod(new TestController(), TestController.class.getMethod("handle"));

        interceptor.afterCompletion(request, response, handler, null);

        verifyNoInteractions(storageService);
    }

    @Test
    void requiresEnableTorresTraceWhenAnnotationModeIsOn() throws Exception {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setAnnotationRequired(true);
        StorageService storageService = mock(StorageService.class);
        TraceInterceptor interceptor = new TraceInterceptor(storageService, properties);

        ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(new MockHttpServletRequest("GET", "/orders"), properties.getMaxPayloadSize());
        request.setAttribute("X-TorresTraceStartTime", System.currentTimeMillis() - 5);
        ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(new MockHttpServletResponse());

        HandlerMethod nonAnnotatedHandler = new HandlerMethod(new TestController(), TestController.class.getMethod("handle"));
        interceptor.afterCompletion(request, response, nonAnnotatedHandler, null);
        verifyNoInteractions(storageService);
    }

    @Test
    void recordsWhenEnableTorresTraceIsPresentAndAnnotationModeIsOn() throws Exception {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setAnnotationRequired(true);
        StorageService storageService = mock(StorageService.class);
        TraceInterceptor interceptor = new TraceInterceptor(storageService, properties);

        MockHttpServletRequest rawRequest = new MockHttpServletRequest("GET", "/orders");
        rawRequest.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(rawRequest, properties.getMaxPayloadSize());
        request.setAttribute("X-TorresTraceStartTime", System.currentTimeMillis() - 5);
        ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(new MockHttpServletResponse());

        HandlerMethod annotatedHandler = new HandlerMethod(new AnnotatedTestController(), AnnotatedTestController.class.getMethod("handle"));
        interceptor.afterCompletion(request, response, annotatedHandler, null);

        verify(storageService).saveTrace(org.mockito.ArgumentMatchers.any(TraceEntity.class));
    }

    private static final class TestController {

        public void handle() {
        }
    }

    @EnableTorresTrace
    private static final class AnnotatedTestController {

        public void handle() {
        }
    }
}
