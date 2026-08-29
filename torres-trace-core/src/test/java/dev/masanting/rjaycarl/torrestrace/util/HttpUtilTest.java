package dev.masanting.rjaycarl.torrestrace.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class HttpUtilTest {

    @Test
    void capturesAnAbsoluteRequestUrlIncludingTheQueryString() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/orders");
        request.setScheme("https");
        request.setServerName("api.example.test");
        request.setServerPort(8443);
        request.setQueryString("page=2");

        var captured = HttpUtil.extractRequest(request, null);

        assertThat(captured.url()).isEqualTo("https://api.example.test:8443/orders?page=2");
    }
}
