package dev.masanting.rjaycarl.torrestrace.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

/**
 * Autoconfiguration class that provides a default {@link org.springframework.data.domain.AuditorAware}
 * implementation for Spring Data JPA auditing.
 * <p>
 * This configuration is conditionally activated when Spring Data auditing
 * infrastructure is present on the classpath. It supplies a fallback
 * auditor value that can be used for entity auditing fields such as
 * {@code createdBy} and {@code lastModifiedBy}.
 * </p>
 *
 * <p>
 * The default auditor is set to {@code "system"}, which is typically used
 * for background processes, internal operations, or when no authenticated
 * user context is available.
 * </p>
 *
 * <p>
 * Applications may override this bean by defining their own
 * {@link org.springframework.data.domain.AuditorAware} implementation
 * to integrate with security frameworks such as Spring Security.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Configuration
@ConditionalOnClass(name = "org.springframework.data.domain.AuditorAware")
public class AuditConfig {

    /**
     * Provides the current auditor for entity auditing.
     *
     * @return an {@link org.springframework.data.domain.AuditorAware} instance
     * returning {@code "system"} as the default auditor
     */
    @Bean
    @ConditionalOnMissingBean
    public AuditorAware<String> auditorAware() {
        return () -> Optional.of("system"); // default user
    }

}
