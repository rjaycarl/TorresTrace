package dev.masanting.rjaycarl.torrestrace.controller;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.StatusCountDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TopUrlDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TraceStatsDTO;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import dev.masanting.rjaycarl.torrestrace.service.InspectionService;
import dev.masanting.rjaycarl.torrestrace.service.ReplayService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TorresTraceAdminControllerTest {

    private final ReplayService replayService = mock(ReplayService.class);
    private final InspectionService inspectionService = mock(InspectionService.class);
    private final TraceMapper traceMapper = mock(TraceMapper.class);
    private final TraceService traceService = mock(TraceService.class);
    private final TorresTraceAdminController controller = new TorresTraceAdminController(
            replayService, inspectionService, traceMapper, traceService);

    @Test
    void listsFilteredTracesAsDtos() {
        TraceEntity entity = new TraceEntity();
        TraceResponseDTO dto = new TraceResponseDTO(1L, null, null, 3L, Instant.now());
        PageRequest pageable = PageRequest.of(0, 10);
        when(traceService.findTraces("/orders", "GET", 200, pageable))
                .thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        when(traceMapper.toDto(entity)).thenReturn(dto);

        assertThat(controller.listTraces("/orders", "GET", 200, pageable).getContent()).containsExactly(dto);
    }

    @Test
    void replaysExistingTracesAndRejectsUnknownOnes() {
        TraceEntity entity = new TraceEntity();
        when(traceService.findTrace(1L)).thenReturn(Optional.of(entity));
        when(replayService.replay(entity)).thenReturn(ResponseEntity.accepted().body("queued"));

        assertThat(controller.replayTrace(1L).getStatusCode().value()).isEqualTo(202);
        assertThatThrownBy(() -> controller.replayTrace(2L)).isInstanceOf(TraceNotFoundException.class);
    }

    @Test
    void deletesIndividualAndAllTraces() {
        assertThat(controller.deleteTrace(1L).getStatusCode().value()).isEqualTo(204);
        verify(traceService).deleteTrace(1L);

        assertThat(controller.clearAllTraces().getStatusCode().value()).isEqualTo(204);
        verify(traceService).deleteAllTraces();
    }

    @Test
    void returnsAllStatisticEndpoints() {
        LinkedHashMap<Integer, Long> statusCounts = new LinkedHashMap<>();
        statusCounts.put(200, 3L);
        when(inspectionService.countByStatus()).thenReturn(statusCounts);
        when(inspectionService.averageDurationMs()).thenReturn(12.5);
        when(inspectionService.mostCalledUrls(2)).thenReturn(new LinkedHashMap<>(java.util.Map.of("/orders", 3L)));
        TraceStatsDTO stats = new TraceStatsDTO(statusCounts, 12.5, java.util.Map.of("/orders", 3L));
        when(inspectionService.aggregateStats(2)).thenReturn(stats);

        assertThat(controller.statusStats()).containsExactly(new StatusCountDTO(200, 3L));
        assertThat(controller.avgDuration()).isEqualTo(12.5);
        assertThat(controller.topUrls(2)).containsExactly(new TopUrlDTO("/orders", 3L));
        assertThat(controller.stats(2)).isSameAs(stats);
    }
}
