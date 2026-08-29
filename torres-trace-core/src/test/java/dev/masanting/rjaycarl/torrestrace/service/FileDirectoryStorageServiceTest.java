package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.data.domain.PageRequest;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileDirectoryStorageServiceTest {

    @TempDir
    Path tempDir;

    private final ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void savesLoadsFiltersAndDeletesTraces() {
        FileDirectoryStorageService storage = new FileDirectoryStorageService(tempDir, objectMapper);

        TraceEntity getTrace = storage.saveTrace(trace("GET", "http://localhost/items", 200));
        TraceEntity postTrace = storage.saveTrace(trace("POST", "http://localhost/items", 201));

        assertThat(storage.findById(getTrace.getId()))
                .hasValueSatisfying(found -> assertThat(found.getId()).isEqualTo(getTrace.getId()));
        assertThat(storage.findAll()).extracting(TraceEntity::getId).contains(getTrace.getId(), postTrace.getId());

        var filtered = storage.findTraces("/items", "POST", 201, PageRequest.of(0, 10));
        assertThat(filtered.getContent()).extracting(TraceEntity::getId).containsExactly(postTrace.getId());

        storage.deleteById(getTrace.getId());
        assertThat(storage.findById(getTrace.getId())).isEmpty();

        assertThatThrownBy(() -> storage.deleteById(777L)).isInstanceOf(TraceNotFoundException.class);
    }

    private TraceEntity trace(String method, String url, int status) {
        TraceEntity entity = new TraceEntity();
        entity.setRequestDataJson(objectMapper.valueToTree(new HttpRequestData(method, url, null, "request", "cid")).toString());
        entity.setResponseDataJson(objectMapper.valueToTree(new HttpResponseData(status, null, "response", null)).toString());
        entity.setDurationMs(5L);
        return entity;
    }
}
