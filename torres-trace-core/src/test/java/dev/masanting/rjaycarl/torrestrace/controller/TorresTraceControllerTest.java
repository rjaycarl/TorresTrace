package dev.masanting.rjaycarl.torrestrace.controller;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import dev.masanting.rjaycarl.torrestrace.service.InspectionService;
import dev.masanting.rjaycarl.torrestrace.service.ReplayService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TorresTraceControllerTest {

    @Test
    void mapsStoredTracesBeforeReturningThem() {
        ReplayService replayService = mock(ReplayService.class);
        TraceMapper traceMapper = mock(TraceMapper.class);
        TraceService traceService = mock(TraceService.class);
        TorresTraceController controller = new TorresTraceController(replayService, traceMapper, traceService);
        TraceEntity entity = new TraceEntity();
        TraceResponseDTO dto = new TraceResponseDTO(1L, null, null, 10L, Instant.now());

        when(traceService.findAllTraces()).thenReturn(List.of(entity));
        when(traceMapper.toDto(entity)).thenReturn(dto);

        assertThat(controller.getAllTraces()).containsExactly(dto);
    }

    @Test
    void exposesTheAdminTraceListingAtTheDocumentedPath() throws Exception {
        var method = TorresTraceAdminController.class.getMethod(
                "listTraces", String.class, String.class, Integer.class, Pageable.class);
        GetMapping mapping = method.getAnnotation(GetMapping.class);

        assertThat(mapping.value()).containsExactly("/traces");
    }

    @Test
    void returnsNotFoundWhenAStoredTraceDoesNotExist() {
        ReplayService replayService = mock(ReplayService.class);
        TraceMapper traceMapper = mock(TraceMapper.class);
        TraceService traceService = mock(TraceService.class);
        TorresTraceController controller = new TorresTraceController(replayService, traceMapper, traceService);

        assertThat(controller.getTrace(123L).getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void returnsMappedTraceWhenAStoredTraceExists() {
        ReplayService replayService = mock(ReplayService.class);
        TraceMapper traceMapper = mock(TraceMapper.class);
        TraceService traceService = mock(TraceService.class);
        TorresTraceController controller = new TorresTraceController(replayService, traceMapper, traceService);
        TraceEntity entity = new TraceEntity();
        TraceResponseDTO dto = new TraceResponseDTO(1L, null, null, 10L, Instant.now());
        when(traceService.findTrace(1L)).thenReturn(java.util.Optional.of(entity));
        when(traceMapper.toDto(entity)).thenReturn(dto);

        assertThat(controller.getTrace(1L).getBody()).isSameAs(dto);
    }

    @Test
    void replaysStoredTracesAndReturnsNotFoundForUnknownOnes() {
        ReplayService replayService = mock(ReplayService.class);
        TraceMapper traceMapper = mock(TraceMapper.class);
        TraceService traceService = mock(TraceService.class);
        TorresTraceController controller = new TorresTraceController(replayService, traceMapper, traceService);
        TraceEntity entity = new TraceEntity();
        when(traceService.findTrace(1L)).thenReturn(java.util.Optional.of(entity));
        when(replayService.replay(entity)).thenReturn(org.springframework.http.ResponseEntity.ok("replayed"));

        assertThat(controller.replayTrace(1L).getBody()).isEqualTo("replayed");
        verify(replayService).replay(entity);
        assertThat(controller.replayTrace(2L).getStatusCode().value()).isEqualTo(404);
    }
}
