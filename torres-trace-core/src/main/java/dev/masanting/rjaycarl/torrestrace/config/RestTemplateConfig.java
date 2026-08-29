package dev.masanting.rjaycarl.torrestrace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.web.client.RestTemplate;

/**
 * Spring configuration class that provides a {@link org.springframework.web.client.RestTemplate}
 * bean for HTTP client operations.
 * <p>
 * This configuration exposes a centrally managed {@link RestTemplate} instance
 * that can be reused across the application for invoking external REST services.
 * </p>
 *
 * <p>
 * Applications may customize or override this bean to add interceptors,
 * message converters, error handlers, or client-side tracing integrations.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Creates a default {@link RestTemplate} instance.
     *
     * @return a new {@link RestTemplate}
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
