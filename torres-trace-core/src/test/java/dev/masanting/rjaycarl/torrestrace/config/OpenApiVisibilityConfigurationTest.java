package dev.masanting.rjaycarl.torrestrace.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiVisibilityConfigurationTest {

    @Test
    void removesTorresTracePathsFromOpenApiDocument() {
        var config = new TorresTraceAutoConfiguration.OpenApiVisibilityConfiguration();
        var customizer = config.hideTorresTraceEndpointsFromOpenApi();

        Paths paths = new Paths();
        paths.addPathItem("/demo/echo", new PathItem());
        paths.addPathItem("/api/v1/torres-trace", new PathItem());
        paths.addPathItem("/api/v1/torres-trace/admin/traces", new PathItem());
        OpenAPI openAPI = new OpenAPI().paths(paths);

        customizer.customise(openAPI);

        assertThat(openAPI.getPaths().keySet()).contains("/demo/echo");
        assertThat(openAPI.getPaths().keySet()).doesNotContain(
                "/api/v1/torres-trace",
                "/api/v1/torres-trace/admin/traces"
        );
    }
}
