package dev.masanting.rjaycarl.torrestrace.filter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class TorresTraceRequestResponseWrapperFilterTest {

    @Test
    void zeroCacheLimitKeepsRequestCachingBounded() throws Exception {
        TorresTraceRequestResponseWrapperFilter filter = new TorresTraceRequestResponseWrapperFilter(0);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/");
        byte[] requestBody = "request body".getBytes(StandardCharsets.UTF_8);
        request.setContent(requestBody);
        byte[][] cachedBody = new byte[1][];

        filter.doFilterInternal(request, new MockHttpServletResponse(), (wrappedRequest, wrappedResponse) -> {
            ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) wrappedRequest;
            assertThat(wrapper.getInputStream().readAllBytes()).containsExactly(requestBody);
            cachedBody[0] = wrapper.getContentAsByteArray();
        });

        assertThat(cachedBody[0]).hasSize(1);
    }
}
