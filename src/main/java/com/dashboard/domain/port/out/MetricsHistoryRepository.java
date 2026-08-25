// domain/port/out — Puerto de salida: repositorio de histórico de métricas
package com.dashboard.domain.port.out;

import com.dashboard.domain.model.SystemSnapshot;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

public interface MetricsHistoryRepository {
    void save(SystemSnapshot snapshot);
    List<SystemSnapshot> findRecent(Duration period);
    Optional<SystemSnapshot> findLatest();
}
