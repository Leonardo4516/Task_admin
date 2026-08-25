// domain/port/in — Puerto de entrada: caso de uso para obtener histórico de métricas
package com.dashboard.domain.port.in;

import com.dashboard.domain.model.SystemSnapshot;
import java.time.Duration;
import java.util.List;

public interface GetHistoricalMetricsUseCase {
    List<SystemSnapshot> getHistory(Duration period);
}
