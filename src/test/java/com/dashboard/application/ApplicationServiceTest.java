// test/application — Tests unitarios de servicios (usando mocks de puertos)
package com.dashboard.application;

import com.dashboard.application.service.ProcessMonitorService;
import com.dashboard.application.service.SystemMetricsService;
import com.dashboard.domain.model.CpuMetric;
import com.dashboard.domain.model.MemoryMetric;
import com.dashboard.domain.model.ProcessInfo;
import com.dashboard.domain.model.SystemSnapshot;
import com.dashboard.domain.port.out.MetricsHistoryRepository;
import com.dashboard.domain.port.out.SystemMetricsProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private SystemMetricsProvider metricsProvider;

    @Mock
    private MetricsHistoryRepository historyRepository;

    private SystemMetricsService metricsService;
    private ProcessMonitorService processService;

    @BeforeEach
    void setUp() {
        metricsService = new SystemMetricsService(metricsProvider, historyRepository);
        processService = new ProcessMonitorService(metricsProvider);
    }

    @Test
    void getMetricsCollectsAndSaves() {
        SystemSnapshot expectedSnapshot = createDummySnapshot();
        when(metricsProvider.collect()).thenReturn(expectedSnapshot);

        SystemSnapshot result = metricsService.getMetrics();

        assertEquals(expectedSnapshot, result);
        verify(metricsProvider).collect();
        verify(historyRepository).save(expectedSnapshot);
    }

    @Test
    void getMetricsPropagatesProviderException() {
        when(metricsProvider.collect()).thenThrow(new RuntimeException("OS error"));

        assertThrows(RuntimeException.class, () -> metricsService.getMetrics());
        verify(historyRepository, never()).save(any());
    }

    @Test
    void getHistoryDelegatesToRepository() {
        Duration period = Duration.ofMinutes(5);
        List<SystemSnapshot> expectedHistory = List.of(createDummySnapshot());
        when(historyRepository.findRecent(period)).thenReturn(expectedHistory);

        List<SystemSnapshot> result = metricsService.getHistory(period);

        assertEquals(expectedHistory, result);
        verify(historyRepository).findRecent(period);
    }

    @Test
    void getProcessesDelegatesToProvider() {
        List<ProcessInfo> expectedProcesses = List.of(
            new ProcessInfo(1, "java", 50.0, 10.0, 1024 * 1024),
            new ProcessInfo(2, "chrome", 30.0, 5.0, 512 * 1024)
        );
        when(metricsProvider.getTopProcesses(10)).thenReturn(expectedProcesses);

        List<ProcessInfo> result = processService.getProcesses(10);

        assertEquals(2, result.size());
        assertEquals("java", result.get(0).name());
        verify(metricsProvider).getTopProcesses(10);
    }

    private SystemSnapshot createDummySnapshot() {
        CpuMetric cpu = new CpuMetric(50.0, 4, 8, 2400.0);
        MemoryMetric mem = new MemoryMetric(16_000_000_000L, 8_000_000_000L, 8_000_000_000L, 50.0);
        return new SystemSnapshot(Instant.now(), cpu, mem, List.of(), List.of(), 50.0);
    }
}
