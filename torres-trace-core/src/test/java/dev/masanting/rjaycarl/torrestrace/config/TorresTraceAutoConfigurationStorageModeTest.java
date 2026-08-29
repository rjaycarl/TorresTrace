package dev.masanting.rjaycarl.torrestrace.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.repository.TraceSpecRepository;
import dev.masanting.rjaycarl.torrestrace.service.FileDirectoryStorageService;
import dev.masanting.rjaycarl.torrestrace.service.JpaStorageService;
import dev.masanting.rjaycarl.torrestrace.service.JsonFileStorageService;
import dev.masanting.rjaycarl.torrestrace.service.NoOpStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.ObjectProvider;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TorresTraceAutoConfigurationStorageModeTest {

    @TempDir
    Path tempDir;

    private final TorresTraceAutoConfiguration.JpaStorageConfiguration configuration =
            new TorresTraceAutoConfiguration.JpaStorageConfiguration();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void returnsJpaStorageWhenAutoAndRepositoryAvailable() {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setStorageMode(StorageMode.AUTO);

        TraceSpecRepository repository = mock(TraceSpecRepository.class);
        ObjectProvider<TraceSpecRepository> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(repository);

        assertThat(configuration.storageService(properties, provider, objectMapper))
                .isInstanceOf(JpaStorageService.class);
    }

    @Test
    void returnsNoOpStorageWhenAutoAndRepositoryMissing() {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setStorageMode(StorageMode.AUTO);

        ObjectProvider<TraceSpecRepository> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);

        assertThat(configuration.storageService(properties, provider, objectMapper))
                .isInstanceOf(NoOpStorageService.class);
    }

    @Test
    void createsConfiguredJsonAndDirectoryStorageServices() {
        TorresTraceProperties jsonProperties = new TorresTraceProperties();
        jsonProperties.setStorageMode(StorageMode.JSON_FILE);
        jsonProperties.setJsonStorageFile(tempDir.resolve("trace-data.json").toString());

        ObjectProvider<TraceSpecRepository> provider = mock(ObjectProvider.class);
        assertThat(configuration.storageService(jsonProperties, provider, objectMapper))
                .isInstanceOf(JsonFileStorageService.class);

        TorresTraceProperties directoryProperties = new TorresTraceProperties();
        directoryProperties.setStorageMode(StorageMode.FILE_DIRECTORY);
        directoryProperties.setFileStorageDirectory(tempDir.resolve("trace-dir").toString());

        assertThat(configuration.storageService(directoryProperties, provider, objectMapper))
                .isInstanceOf(FileDirectoryStorageService.class);
    }

    @Test
    void failsFastWhenJpaModeIsForcedWithoutRepository() {
        TorresTraceProperties properties = new TorresTraceProperties();
        properties.setStorageMode(StorageMode.JPA);

        ObjectProvider<TraceSpecRepository> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);

        assertThatThrownBy(() -> configuration.storageService(properties, provider, objectMapper))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("storage-mode=jpa");
    }
}
