// domain/port/out — Puerto de salida: proveedor de métricas en tiempo real
package com.dashboard.domain.port.out;

import com.dashboard.domain.model.ProcessInfo;
import com.dashboard.domain.model.SystemSnapshot;
import java.util.List;

public interface SystemMetricsProvider {
    SystemSnapshot collect();
    List<ProcessInfo> getTopProcesses(int topN);
}
