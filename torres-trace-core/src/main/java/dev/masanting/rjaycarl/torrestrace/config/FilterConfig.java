package dev.masanting.rjaycarl.torrestrace.config;

import dev.masanting.rjaycarl.torrestrace.filter.TorresTraceRequestResponseWrapperFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration class responsible for registering the
 * {@link dev.masanting.rjaycarl.torrestrace.filter.TorresTraceRequestResponseWrapperFilter}.
 * <p>
 * This filter wraps incoming {@link jakarta.servlet.http.HttpServletRequest}
 * and {@link jakarta.servlet.http.HttpServletResponse} objects with content-caching
 * wrappers, allowing request and response bodies to be safely read multiple times
 * during the request lifecycle.
 * </p>
 *
 * <p>
 * The filter is configured to run early in the filter chain to ensure that
 * downstream components such as interceptors, aspects, and exception handlers
 * can reliably access cached request and response content for tracing purposes.
 * </p>
 *
 * <p>
 * This configuration is a foundational component of the TorresTrace
 * infrastructure and is required for full request/response body capture.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Configuration
public class FilterConfig {

    /**
     * Registers the TorresTrace request/response wrapper filter.
     *
     * @return a {@link org.springframework.boot.web.servlet.FilterRegistrationBean}
     * configured with a high precedence order
     */
    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<TorresTraceRequestResponseWrapperFilter> traceWrapperFilter(TorresTraceProperties properties) {
        FilterRegistrationBean<TorresTraceRequestResponseWrapperFilter> registrationBean =
                new FilterRegistrationBean<>(new TorresTraceRequestResponseWrapperFilter(properties.getMaxPayloadSize()));
        registrationBean.setOrder(1); // ensure filter runs early
        return registrationBean;
    }

}
