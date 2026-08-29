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

class JsonFileStorageServiceTest {

    @TempDir
    Path tempDir;

    private final ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void savesLoadsFiltersAndDeletesTraces() {
        JsonFileStorageService storage = new JsonFileStorageService(tempDir.resolve("traces.json"), objectMapper);

        TraceEntity ordersTrace = storage.saveTrace(trace("GET", "http://localhost/orders", 200));
        TraceEntity usersTrace = storage.saveTrace(trace("POST", "http://localhost/users", 201));

        assertThat(ordersTrace.getId()).isNotNull();
        assertThat(usersTrace.getId()).isGreaterThan(ordersTrace.getId());
        assertThat(storage.findById(ordersTrace.getId()))
                .hasValueSatisfying(found -> assertThat(found.getId()).isEqualTo(ordersTrace.getId()));

        var filtered = storage.findTraces("/orders", "GET", 200, PageRequest.of(0, 10));
        assertThat(filtered.getContent()).extracting(TraceEntity::getId).containsExactly(ordersTrace.getId());

        storage.deleteById(usersTrace.getId());
        assertThat(storage.findById(usersTrace.getId())).isEmpty();

        assertThatThrownBy(() -> storage.deleteById(9999L))
                .isInstanceOf(TraceNotFoundException.class);
    }

    private TraceEntity trace(String method, String url, int status) {
        TraceEntity entity = new TraceEntity();
        entity.setRequestDataJson(objectMapper.valueToTree(new HttpRequestData(method, url, null, "req", "cid")).toString());
        entity.setResponseDataJson(objectMapper.valueToTree(new HttpResponseData(status, null, "res", null)).toString());
        entity.setDurationMs(20L);
        return entity;
    }
}
