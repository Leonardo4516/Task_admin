// infrastructure/adapter/out/oshi — Adaptador que implementa SystemMetricsProvider usando OSHI
package com.dashboard.infrastructure.adapter.out.oshi;

import com.dashboard.domain.model.CpuMetric;
import com.dashboard.domain.model.DiskMetric;
import com.dashboard.domain.model.MemoryMetric;
import com.dashboard.domain.model.NetworkMetric;
import com.dashboard.domain.model.ProcessInfo;
import com.dashboard.domain.model.SystemSnapshot;
import com.dashboard.domain.port.out.SystemMetricsProvider;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HWDiskStore;
import oshi.hardware.NetworkIF;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OshiSystemMetricsAdapter implements SystemMetricsProvider {

    private final SystemInfo systemInfo;
    private final OperatingSystem os;
    private final CentralProcessor processor;
    private final GlobalMemory memory;

    private long[] prevProcessorTicks;
    private long prevTotalTicks;

    public OshiSystemMetricsAdapter() {
        this.systemInfo = new SystemInfo();
        this.os = systemInfo.getOperatingSystem();
        this.processor = systemInfo.getHardware().getProcessor();
        this.memory = systemInfo.getHardware().getMemory();
        this.prevProcessorTicks = processor.getSystemCpuLoadTicks();
        this.prevTotalTicks = calculateTotalTicks(prevProcessorTicks);
    }

    @Override
    public SystemSnapshot collect() {
        CpuMetric cpu = collectCpu();
        MemoryMetric mem = collectMemory();
        List<DiskMetric> disks = collectDisks();
        List<NetworkMetric> network = collectNetwork();

        return new SystemSnapshot(
            Instant.now(),
            cpu,
            mem,
            disks,
            network,
            cpu.usagePercent()
        );
    }

    @Override
    public List<ProcessInfo> getTopProcesses(int topN) {
        List<OSProcess> procs = os.getProcesses(List.of());
        return procs.stream()
            .filter(p -> p.getState() != OSProcess.State.SLEEPING
                      && p.getState() != OSProcess.State.STOPPED
                      && p.getState() != OSProcess.State.ZOMBIE)
            .sorted(Comparator.comparingDouble(OSProcess::getProcessCpuLoadCumulative).reversed())
            .limit(topN)
            .map(p -> new ProcessInfo(
                p.getProcessID(),
                p.getName(),
                Math.max(0, p.getProcessCpuLoadCumulative() * 100),
                p.getResidentSetSize() > 0
                    ? (double) p.getResidentSetSize() / memory.getTotal() * 100
                    : 0.0,
                p.getResidentSetSize()
            ))
            .toList();
    }

    private CpuMetric collectCpu() {
        long[] currentTicks = processor.getSystemCpuLoadTicks();
        long currentTotal = calculateTotalTicks(currentTicks);

        double load = 0;
        if (currentTotal > prevTotalTicks) {
            long totalDelta = currentTotal - prevTotalTicks;
            if (totalDelta > 0) {
                long idleDelta = currentTicks[CentralProcessor.TickType.IDLE.getIndex()]
                    - prevProcessorTicks[CentralProcessor.TickType.IDLE.getIndex()];
                load = (double) (totalDelta - idleDelta) / totalDelta * 100.0;
            }
        }

        prevProcessorTicks = currentTicks;
        prevTotalTicks = currentTotal;

        return new CpuMetric(
            Math.max(0, Math.min(100, load)),
            processor.getPhysicalProcessorCount(),
            processor.getLogicalProcessorCount(),
            processor.getProcessorIdentifier().getVendorFreq() / 1_000_000.0
        );
    }

    private MemoryMetric collectMemory() {
        long total = memory.getTotal();
        long avail = memory.getAvailable();
        long used = total - avail;
        double percent = total > 0 ? (double) used / total * 100.0 : 0.0;

        return new MemoryMetric(total, used, avail, percent);
    }

    private List<DiskMetric> collectDisks() {
        List<DiskMetric> disks = new ArrayList<>();
        for (HWDiskStore diskStore : systemInfo.getHardware().getDiskStores()) {
            long total = diskStore.getSize();
            if (total > 0) {
                disks.add(new DiskMetric(
                    diskStore.getName(),
                    diskStore.getModel(),
                    total,
                    0,
                    total,
                    0.0
                ));
            }
        }
        return disks;
    }

    private List<NetworkMetric> collectNetwork() {
        List<NetworkMetric> interfaces = new ArrayList<>();
        for (NetworkIF net : systemInfo.getHardware().getNetworkIFs()) {
            interfaces.add(new NetworkMetric(
                net.getName(),
                net.getBytesSent(),
                net.getBytesRecv(),
                net.getSpeed()
            ));
        }
        return interfaces;
    }

    private long calculateTotalTicks(long[] ticks) {
        long total = 0;
        for (long tick : ticks) {
            total += tick;
        }
        return total;
    }
}
