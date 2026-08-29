package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;

@TorresTraceConsumerIntegrationTest
@TestPropertySource(properties = {
        "torres-trace.storage-mode=file_directory",
        "torres-trace.file-storage-directory=target/torres-trace-consumer-file-storage"
})
class TorresTraceStorageFileDirectoryIntegrationTest {

    private static final Path STORAGE_DIR = Path.of("target/torres-trace-consumer-file-storage");

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void clearStorageDirectory() throws Exception {
        if (Files.exists(STORAGE_DIR)) {
            try (var stream = Files.walk(STORAGE_DIR)) {
                stream.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
            }
        }
        Files.createDirectories(STORAGE_DIR);
    }

    @Test
    void persistsTracesAsIndividualFilesWhenDirectoryModeIsUsed() throws Exception {
        assertThat(restTemplate.getForEntity("/demo/echo", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(Files.exists(STORAGE_DIR)).isTrue();
        try (var files = Files.list(STORAGE_DIR)) {
            assertThat(files.anyMatch(path -> path.getFileName().toString().endsWith(".json"))).isTrue();
        }
        assertThat(restTemplate.getForEntity("/api/v1/torres-trace", String.class).getBody()).contains("/demo/echo");
    }
}
