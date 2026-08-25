// domain/model — Entidad pura del dominio, cero dependencias externas
package com.dashboard.domain.model;

public record NetworkMetric(
    String interfaceName,
    long bytesSent,
    long bytesReceived,
    long speedBps
) {
    public double sentMegabytes() {
        return bytesSent / (1024.0 * 1024);
    }

    public double receivedMegabytes() {
        return bytesReceived / (1024.0 * 1024);
    }
}
