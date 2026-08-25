// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

public record DiskMetric(
    String mount,
    String volume,
    long totalBytes,
    long usedBytes,
    long availableBytes,
    double usagePercent
) {
    public DiskMetric {
        if (usagePercent < 0 || usagePercent > 100) {
            throw new IllegalArgumentException("Disk usage must be between 0 and 100");
        }
    }

    public double totalGigabytes() {
        return totalBytes / (1024.0 * 1024 * 1024);
    }

    public double usedGigabytes() {
        return usedBytes / (1024.0 * 1024 * 1024);
    }
}
