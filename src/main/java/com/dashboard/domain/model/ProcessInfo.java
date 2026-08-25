// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

public record ProcessInfo(
    int pid,
    String name,
    double cpuPercent,
    double memoryPercent,
    long residentSetSizeBytes
) {
    public double memoryMegabytes() {
        return residentSetSizeBytes / (1024.0 * 1024);
    }
}
