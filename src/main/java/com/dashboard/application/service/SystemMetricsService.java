// application/service — Caso de uso: orquesta recolección y persistencia de métricas
package com.dashboard.application.service;

import com.dashboard.domain.model.SystemSnapshot;
import com.dashboard.domain.port.in.GetHistoricalMetricsUseCase;
import com.dashboard.domain.port.in.GetSystemMetricsUseCase;
import com.dashboard.domain.port.out.MetricsHistoryRepository;
import com.dashboard.domain.port.out.SystemMetricsProvider;

import java.time.Duration;
import java.util.List;

public class SystemMetricsService implements GetSystemMetricsUseCase, GetHistoricalMetricsUseCase {

    private final SystemMetricsProvider metricsProvider;
    private final MetricsHistoryRepository historyRepository;

    public SystemMetricsService(SystemMetricsProvider metricsProvider,
                                 MetricsHistoryRepository historyRepository) {
        this.metricsProvider = metricsProvider;
        this.historyRepository = historyRepository;
    }

    @Override
    public SystemSnapshot getMetrics() {
        SystemSnapshot snapshot = metricsProvider.collect();
        historyRepository.save(snapshot);
        return snapshot;
    }

    @Override
    public List<SystemSnapshot> getHistory(Duration period) {
        return historyRepository.findRecent(period);
    }
}
