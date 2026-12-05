package dev.masanting.rjaycarl.torrestrace.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.controller.TorresTraceAdminController;
import dev.masanting.rjaycarl.torrestrace.advice.TraceAspect;
import dev.masanting.rjaycarl.torrestrace.controller.TorresTraceController;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.exception.GlobalExceptionHandler;
import dev.masanting.rjaycarl.torrestrace.interceptor.TraceInterceptor;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import dev.masanting.rjaycarl.torrestrace.repository.TraceRepository;
import dev.masanting.rjaycarl.torrestrace.repository.TraceSpecRepository;
import dev.masanting.rjaycarl.torrestrace.service.FileDirectoryStorageService;
import dev.masanting.rjaycarl.torrestrace.service.InspectionService;
import dev.masanting.rjaycarl.torrestrace.service.JpaStorageService;
import dev.masanting.rjaycarl.torrestrace.service.JsonFileStorageService;
import dev.masanting.rjaycarl.torrestrace.service.NoOpStorageService;
import dev.masanting.rjaycarl.torrestrace.service.ReplayService;
import dev.masanting.rjaycarl.torrestrace.service.StorageService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Paths;

/**
 * Main autoconfiguration class for the TorresTrace framework.
 * <p>
 * This autoconfiguration bootstraps the core tracing infrastructure,
 * including interceptor registration, storage integration, and
 * administrative endpoints.
 * </p>
 *
 * <p>
 * The configuration is activated automatically via Spring Boot's
 * {@link org.springframework.boot.autoconfigure.AutoConfiguration}
 * mechanism and is ordered to run after database and JPA initialization
 * to ensure persistence components are available when required.
 * </p>
 *
 * <p>
 * Tracing is conditionally enabled based on {@link TorresTraceProperties}
 * and is applied globally through a {@link org.springframework.web.servlet.HandlerInterceptor}
 * registered with Spring MVC.
 * </p>
 *
 * <p>
 * The auto-configuration supports pluggable storage strategies selected through
 * {@code torres-trace.storage-mode}: JPA, no-op, single JSON file, and file-directory storage.
 * </p>
 *
 * <p>
 * Default exclusions are applied to common infrastructure endpoints
 * (Swagger, Actuator, error handling) and can be further customized
 * through configuration properties.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@AutoConfiguration
@AutoConfigureAfter({
        HibernateJpaAutoConfiguration.class,
        DataSourceAutoConfiguration.class
})
@Import({
        AuditConfig.class,
        FilterConfig.class,
        RestTemplateConfig.class,
        TorresTraceJacksonConfig.class
})
@EnableConfigurationProperties(TorresTraceProperties.class)
public class TorresTraceAutoConfiguration implements WebMvcConfigurer {

    private final TorresTraceProperties properties;
    private final ApplicationContext applicationContext;

    public TorresTraceAutoConfiguration(TorresTraceProperties properties, ApplicationContext applicationContext) {
        this.properties = properties;
        this.applicationContext = applicationContext;
    }

    /**
     * Registers the TorresTrace {@link org.springframework.web.servlet.HandlerInterceptor}
     * with Spring MVC when tracing is enabled.
     * <p>
     * The interceptor is applied to all request paths except for
     * predefined infrastructure endpoints and user-configured
     * exclusion paths.
     * </p>
     *
     * @param registry the Spring MVC interceptor registry
     */
    @Override
    public void addInterceptors(@NotNull InterceptorRegistry registry) {
        HandlerInterceptor interceptor = applicationContext.getBeanProvider(TraceInterceptor.class).getIfAvailable();
        if (properties.isEnabled() && interceptor != null) {
            registry.addInterceptor(interceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/swagger-resources/**",
                            "/webjars/**",
                            "/favicon.ico",
                            "/error",
                            "/actuator/**",
                            "/api/v1/torres-trace/**")
                    .excludePathPatterns(properties.getExcludePaths());
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceAspect traceAspect() {
        return new TraceAspect();
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public ReplayService replayService(RestTemplate restTemplate,
                                       ObjectMapper objectMapper,
                                       TorresTraceProperties properties) {
        return new ReplayService(restTemplate, objectMapper, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean(name = "traceInterceptor")
    @ConditionalOnMissingBean
    public TraceInterceptor traceInterceptor(StorageService storageService, TorresTraceProperties properties) {
        return new TraceInterceptor(storageService, properties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public TraceMapper traceMapper(ObjectMapper objectMapper) {
        return new TraceMapper(objectMapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public TraceService traceService(StorageService storageService, ObjectMapper objectMapper) {
        return new TraceService(storageService, objectMapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public InspectionService inspectionService(StorageService storageService, TraceMapper traceMapper) {
        return new InspectionService(storageService, traceMapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public TorresTraceAdminController torresTraceAdminController(ReplayService replayService, InspectionService inspectionService, TraceMapper traceMapper, TraceService traceService) {
        return new TorresTraceAdminController(replayService, inspectionService, traceMapper, traceService);
    }

    @Bean
    @ConditionalOnProperty(prefix = "torres-trace", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public TorresTraceController torresTraceController(ReplayService replayService, TraceMapper traceMapper, TraceService traceService) {
        return new TorresTraceController(replayService, traceMapper, traceService);
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springdoc.core.customizers.OpenApiCustomizer")
    public static class OpenApiVisibilityConfiguration {

        @Bean
        @ConditionalOnProperty(prefix = "torres-trace.openapi", name = "expose", havingValue = "false", matchIfMissing = true)
        public org.springdoc.core.customizers.OpenApiCustomizer hideTorresTraceEndpointsFromOpenApi() {
            return openApi -> {
                if (openApi.getPaths() == null) {
                    return;
                }
                openApi.getPaths().keySet().removeIf(path -> path.startsWith("/api/v1/torres-trace"));
            };
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.data.jpa.repository.JpaRepository")
    @ConditionalOnMissingBean(TraceRepository.class)
    @EntityScan(basePackageClasses = TraceEntity.class)
    @EnableJpaRepositories(basePackageClasses = TraceRepository.class)
    public static class JpaRepositoryConfiguration {
    }

    /**
     * Provides the {@link StorageService} bean when Spring Data JPA is present on the classpath.
     * <p>
     * Isolated from {@link TorresTraceAutoConfiguration} so that {@link TraceSpecRepository}
     * (a JPA-only type) is never referenced when {@code spring-data-jpa} is absent, avoiding
     * a hard {@link NoClassDefFoundError} during bean creation for non-JPA storage modes.
     * </p>
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.data.jpa.repository.JpaRepository")
    public static class JpaStorageConfiguration {

        @Bean
        @ConditionalOnMissingBean(StorageService.class)
        public StorageService storageService(TorresTraceProperties properties,
                                              ObjectProvider<TraceSpecRepository> traceSpecRepository,
                                              ObjectMapper objectMapper) {
            StorageMode mode = properties.getStorageMode();
            TraceSpecRepository repository = traceSpecRepository.getIfAvailable();

            return switch (mode) {
                case JPA -> {
                    if (repository == null) {
                        throw new IllegalStateException("torres-trace.storage-mode=jpa requires Spring Data JPA repositories");
                    }
                    yield new JpaStorageService(repository);
                }
                case JSON_FILE -> new JsonFileStorageService(Paths.get(properties.getJsonStorageFile()), objectMapper);
                case FILE_DIRECTORY -> new FileDirectoryStorageService(Paths.get(properties.getFileStorageDirectory()), objectMapper);
                case NONE -> new NoOpStorageService();
                case AUTO -> repository != null ? new JpaStorageService(repository) : new NoOpStorageService();
            };
        }
    }

    /**
     * Provides the {@link StorageService} bean when Spring Data JPA is absent from the classpath.
     * <p>
     * Supports every {@link StorageMode} except {@link StorageMode#JPA}, which requires
     * {@code spring-data-jpa} to be present.
     * </p>
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnMissingClass("org.springframework.data.jpa.repository.JpaRepository")
    public static class NonJpaStorageConfiguration {

        @Bean
        @ConditionalOnMissingBean(StorageService.class)
        public StorageService storageService(TorresTraceProperties properties, ObjectMapper objectMapper) {
            StorageMode mode = properties.getStorageMode();

            return switch (mode) {
                case JPA -> throw new IllegalStateException("torres-trace.storage-mode=jpa requires Spring Data JPA repositories");
                case JSON_FILE -> new JsonFileStorageService(Paths.get(properties.getJsonStorageFile()), objectMapper);
                case FILE_DIRECTORY -> new FileDirectoryStorageService(Paths.get(properties.getFileStorageDirectory()), objectMapper);
                case NONE, AUTO -> new NoOpStorageService();
            };
        }
    }

}