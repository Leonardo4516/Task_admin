// domain/port/out — Puerto de salida: notificador de alertas (placeholder futuro)
package com.dashboard.domain.port.out;

public interface AlertNotifier {
    void notifyCpuThreshold(double usagePercent, double threshold);
    void notifyMemoryThreshold(double usagePercent, double threshold);
}
