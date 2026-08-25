// application/service — Caso de uso: orquesta obtención de procesos activos
package com.dashboard.application.service;

import com.dashboard.domain.model.ProcessInfo;
import com.dashboard.domain.port.in.GetProcessListUseCase;
import com.dashboard.domain.port.out.SystemMetricsProvider;

import java.util.List;

public class ProcessMonitorService implements GetProcessListUseCase {

    private final SystemMetricsProvider metricsProvider;

    public ProcessMonitorService(SystemMetricsProvider metricsProvider) {
        this.metricsProvider = metricsProvider;
    }

    @Override
    public List<ProcessInfo> getProcesses(int topN) {
        return metricsProvider.getTopProcesses(topN);
    }
}
