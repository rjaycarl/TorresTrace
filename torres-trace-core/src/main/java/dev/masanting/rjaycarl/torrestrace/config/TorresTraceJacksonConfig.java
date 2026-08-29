package dev.masanting.rjaycarl.torrestrace.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Autoconfiguration class that provides a Jackson {@link com.fasterxml.jackson.databind.ObjectMapper}
 * optimized for TorresTrace serialization needs.
 * <p>
 * This configuration is conditionally activated when Jackson is present
 * on the classpath and supplies a customized {@link ObjectMapper}
 * suitable for serializing HTTP traces, request/response payloads,
 * and audit-related data.
 * </p>
 *
 * <p>
 * The configured {@link ObjectMapper} includes:
 * <ul>
 *     <li>Java 8+ date/time support via {@link com.fasterxml.jackson.datatype.jsr310.JavaTimeModule}</li>
 *     <li>ISO-8601 date serialization (timestamps disabled)</li>
 *     <li>Graceful handling of empty Hibernate proxy objects</li>
 *     <li>Exclusion of {@code null} properties from serialized output</li>
 * </ul>
 * </p>
 *
 * <p>
 * Applications may override this bean to apply additional
 * serialization modules or custom configuration.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Configuration
@ConditionalOnClass(com.fasterxml.jackson.databind.ObjectMapper.class)
public class TorresTraceJacksonConfig {

    /**
     * Creates a customized {@link com.fasterxml.jackson.databind.ObjectMapper}
     * for use within the TorresTrace infrastructure.
     *
     * <p>
     * The mapper is only registered if no other {@link ObjectMapper}
     * bean is already present in the application context.
     * </p>
     *
     * @return a configured {@link ObjectMapper} instance
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper torresTraceObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
                .setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

}
