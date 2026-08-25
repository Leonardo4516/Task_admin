// domain/port/in — Puerto de entrada: caso de uso para obtener lista de procesos
package com.dashboard.domain.port.in;

import com.dashboard.domain.model.ProcessInfo;
import java.util.List;

public interface GetProcessListUseCase {
    List<ProcessInfo> getProcesses(int topN);
}
