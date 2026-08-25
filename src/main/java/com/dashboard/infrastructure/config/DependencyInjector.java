// infrastructure/config — Wiring manual: conecta adaptadores con los puertos (sin framework DI)
package com.dashboard.infrastructure.config;

import com.dashboard.application.service.ProcessMonitorService;
import com.dashboard.application.service.SystemMetricsService;
import com.dashboard.domain.port.in.GetHistoricalMetricsUseCase;
import com.dashboard.domain.port.in.GetProcessListUseCase;
import com.dashboard.domain.port.in.GetSystemMetricsUseCase;
import com.dashboard.domain.port.out.MetricsHistoryRepository;
import com.dashboard.domain.port.out.SystemMetricsProvider;
import com.dashboard.infrastructure.adapter.out.oshi.OshiSystemMetricsAdapter;
import com.dashboard.infrastructure.adapter.out.persistence.InMemoryMetricsHistoryRepository;

/**
 * Contenedor manual de dependencias.
 * Crea todas las instancias y conecta adaptadores con puertos.
 * No usa Spring ni ningún framework de DI — todo es {@code new} explícito.
 */
public class DependencyInjector {

    private final SystemMetricsProvider metricsProvider;
    private final MetricsHistoryRepository historyRepository;
    private final GetSystemMetricsUseCase getSystemMetrics;
    private final GetProcessListUseCase getProcessList;
    private final GetHistoricalMetricsUseCase getHistoricalMetrics;

    public DependencyInjector() {
        // Adaptadores de salida (infraestructura)
        this.metricsProvider = new OshiSystemMetricsAdapter();
        this.historyRepository = new InMemoryMetricsHistoryRepository();

        // Servicios de aplicación (casos de uso)
        SystemMetricsService metricsService = new SystemMetricsService(metricsProvider, historyRepository);
        ProcessMonitorService processService = new ProcessMonitorService(metricsProvider);

        this.getSystemMetrics = metricsService;
        this.getProcessList = processService;
        this.getHistoricalMetrics = metricsService;
    }

    public GetSystemMetricsUseCase getSystemMetrics() {
        return getSystemMetrics;
    }

    public GetProcessListUseCase getProcessList() {
        return getProcessList;
    }

    public GetHistoricalMetricsUseCase getHistoricalMetrics() {
        return getHistoricalMetrics;
    }
}
