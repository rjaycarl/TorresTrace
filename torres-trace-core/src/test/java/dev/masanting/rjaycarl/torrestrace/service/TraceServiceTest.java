package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TraceServiceTest {

    private final StorageService storageService = mock(StorageService.class);
    private final TraceService traceService = new TraceService(storageService, new ObjectMapper());

    @Test
    void serializesAndSavesRecordedTraceData() throws Exception {
        HttpRequestData request = new HttpRequestData("POST", "/orders", null, "request", "correlation");
        HttpResponseData response = new HttpResponseData(201, null, "response", null);
        when(storageService.saveTrace(any(TraceEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        traceService.recordTrace(request, response, 12);

        ArgumentCaptor<TraceEntity> traceCaptor = ArgumentCaptor.forClass(TraceEntity.class);
        verify(storageService).saveTrace(traceCaptor.capture());
        TraceEntity saved = traceCaptor.getValue();
        ObjectMapper objectMapper = new ObjectMapper();
        assertThat(objectMapper.readValue(saved.getRequestDataJson(), HttpRequestData.class)).isEqualTo(request);
        assertThat(objectMapper.readValue(saved.getResponseDataJson(), HttpResponseData.class)).isEqualTo(response);
        assertThat(saved.getDurationMs()).isEqualTo(12);
    }

    @Test
    void delegatesFilteredTraceQueriesToStorageService() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<TraceEntity> page = Page.empty(pageable);
        when(storageService.findTraces("/orders", "GET", 200, pageable)).thenReturn(page);

        assertThat(traceService.findTraces("/orders", "GET", 200, pageable)).isSameAs(page);
    }

    @Test
    void exposesRepositoryLookupAndListingOperations() {
        TraceEntity trace = new TraceEntity();
        when(storageService.findAll()).thenReturn(List.of(trace));
        when(storageService.findById(4L)).thenReturn(Optional.of(trace));

        assertThat(traceService.findAllTraces()).containsExactly(trace);
        assertThat(traceService.findTrace(4L)).contains(trace);
        assertThat(traceService.findTrace(5L)).isEmpty();
    }

    @Test
    void deletesExistingTracesAndRejectsUnknownOnes() {
        when(storageService.findById(4L)).thenReturn(Optional.of(new TraceEntity()));
        traceService.deleteTrace(4L);
        verify(storageService).deleteById(4L);

        when(storageService.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> traceService.deleteTrace(5L))
                .isInstanceOf(TraceNotFoundException.class);
    }
}
