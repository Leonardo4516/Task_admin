// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

public record MemoryMetric(
    long totalBytes,
    long usedBytes,
    long availableBytes,
    double usagePercent
) {
    public MemoryMetric {
        if (usagePercent < 0 || usagePercent > 100) {
            throw new IllegalArgumentException("Memory usage must be between 0 and 100");
        }
    }

    public double totalGigabytes() {
        return totalBytes / (1024.0 * 1024 * 1024);
    }

    public double usedGigabytes() {
        return usedBytes / (1024.0 * 1024 * 1024);
    }
}
