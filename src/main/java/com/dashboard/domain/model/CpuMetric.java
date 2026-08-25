// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

public record CpuMetric(
    double usagePercent,
    int physicalCores,
    int logicalCores,
    double frequencyMhz
) {
    public CpuMetric {
        if (usagePercent < 0 || usagePercent > 100) {
            throw new IllegalArgumentException("CPU usage must be between 0 and 100");
        }
    }
}
