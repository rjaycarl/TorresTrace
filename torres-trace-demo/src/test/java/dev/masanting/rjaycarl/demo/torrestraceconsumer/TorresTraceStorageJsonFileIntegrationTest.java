package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = {
        "torres-trace.storage-mode=json_file",
        "torres-trace.json-storage-file=target/torres-trace-consumer-json-storage/traces.json"
})
class TorresTraceStorageJsonFileIntegrationTest {

    private static final Path JSON_STORAGE_FILE = Path.of("target/torres-trace-consumer-json-storage/traces.json");

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void clearStorageFile() throws Exception {
        Files.createDirectories(JSON_STORAGE_FILE.getParent());
        Files.writeString(JSON_STORAGE_FILE, "[]");
    }

    @Test
    void persistsTracesIntoConfiguredJsonFileStorage() throws Exception {
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(Files.exists(JSON_STORAGE_FILE)).isTrue();
        assertThat(Files.readString(JSON_STORAGE_FILE)).contains("/demo/echo");
        assertThat(restTemplate.getForEntity("/api/v1/torres-trace", String.class).getBody()).contains("/demo/echo");
    }
}
