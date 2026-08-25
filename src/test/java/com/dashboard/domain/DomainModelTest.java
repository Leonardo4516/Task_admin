// test/domain — Tests unitarios del modelo de dominio (cero dependencias externas)
package com.dashboard.domain;

import com.dashboard.domain.model.CpuMetric;
import com.dashboard.domain.model.DiskMetric;
import com.dashboard.domain.model.MemoryMetric;
import com.dashboard.domain.model.NetworkMetric;
import com.dashboard.domain.model.ProcessInfo;
import com.dashboard.domain.model.SystemSnapshot;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {

    @Test
    void cpuMetricValidValues() {
        CpuMetric cpu = new CpuMetric(45.5, 8, 16, 3200.0);
        assertEquals(45.5, cpu.usagePercent());
        assertEquals(8, cpu.physicalCores());
        assertEquals(16, cpu.logicalCores());
        assertEquals(3200.0, cpu.frequencyMhz());
    }

    @Test
    void cpuMetricInvalidUsageThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new CpuMetric(101, 8, 16, 3200.0));
        assertThrows(IllegalArgumentException.class,
            () -> new CpuMetric(-1, 8, 16, 3200.0));
    }

    @Test
    void memoryMetricCalculations() {
        MemoryMetric mem = new MemoryMetric(
            16L * 1024 * 1024 * 1024,
            8L * 1024 * 1024 * 1024,
            8L * 1024 * 1024 * 1024,
            50.0
        );
        assertEquals(16.0, mem.totalGigabytes(), 0.01);
        assertEquals(8.0, mem.usedGigabytes(), 0.01);
    }

    @Test
    void memoryMetricInvalidPercentThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new MemoryMetric(100, 50, 50, 101));
    }

    @Test
    void diskMetricCalculations() {
        DiskMetric disk = new DiskMetric("/dev/sda1", "Samsung SSD",
            500L * 1024 * 1024 * 1024,
            200L * 1024 * 1024 * 1024,
            300L * 1024 * 1024 * 1024,
            40.0);
        assertEquals(500.0, disk.totalGigabytes(), 0.1);
        assertEquals(200.0, disk.usedGigabytes(), 0.1);
        assertEquals("Samsung SSD", disk.volume());
    }

    @Test
    void networkMetricCalculations() {
        NetworkMetric net = new NetworkMetric("eth0", 1024 * 1024, 2 * 1024 * 1024, 1_000_000_000L);
        assertEquals(1.0, net.sentMegabytes(), 0.01);
        assertEquals(2.0, net.receivedMegabytes(), 0.01);
    }

    @Test
    void processInfoMemoryCalculation() {
        ProcessInfo proc = new ProcessInfo(1234, "java", 25.0, 5.0, 512L * 1024 * 1024);
        assertEquals(512.0, proc.memoryMegabytes(), 0.01);
    }

    @Test
    void systemSnapshotCreation() {
        CpuMetric cpu = new CpuMetric(50.0, 4, 8, 2400.0);
        MemoryMetric mem = new MemoryMetric(16_000_000_000L, 8_000_000_000L, 8_000_000_000L, 50.0);
        List<DiskMetric> disks = List.of(
            new DiskMetric("/dev/sda1", "SSD", 500_000_000_000L, 200_000_000_000L, 300_000_000_000L, 40.0)
        );
        List<NetworkMetric> nets = List.of(
            new NetworkMetric("eth0", 1000, 2000, 1_000_000_000L)
        );

        SystemSnapshot snapshot = new SystemSnapshot(Instant.now(), cpu, mem, disks, nets, 50.0);

        assertNotNull(snapshot.timestamp());
        assertEquals(50.0, snapshot.overallCpuUsage());
        assertEquals(1, snapshot.disks().size());
        assertEquals(1, snapshot.networkInterfaces().size());
    }

    @Test
    void systemSnapshotNullTimestampThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new SystemSnapshot(null, null, null, List.of(), List.of(), 0.0));
    }
}
