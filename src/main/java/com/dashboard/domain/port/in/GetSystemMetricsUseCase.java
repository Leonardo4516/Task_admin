// domain/port/in — Puerto de entrada: caso de uso para obtener métricas del sistema
package com.dashboard.domain.port.in;

import com.dashboard.domain.model.SystemSnapshot;

public interface GetSystemMetricsUseCase {
    SystemSnapshot getMetrics();
}
