// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

import java.time.Instant;
import java.util.List;

/**
 * Snapshot completo del estado del sistema en un momento dado.
 * Agrega todas las métricas individuales en una sola entidad inmutable.
 */
public record SystemSnapshot(
    Instant timestamp,
    CpuMetric cpu,
    MemoryMetric memory,
    List<DiskMetric> disks,
    List<NetworkMetric> networkInterfaces,
    double overallCpuUsage
) {
    public SystemSnapshot {
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp must not be null");
        }
    }
}
