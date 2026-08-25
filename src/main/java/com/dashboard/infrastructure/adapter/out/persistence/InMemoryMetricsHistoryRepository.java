// infrastructure/adapter/out/persistence — Implementación en memoria del repositorio de histórico
package com.dashboard.infrastructure.adapter.out.persistence;

import com.dashboard.domain.model.SystemSnapshot;
import com.dashboard.domain.port.out.MetricsHistoryRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryMetricsHistoryRepository implements MetricsHistoryRepository {

    private static final int MAX_ENTRIES = 600; // ~10 min a 1 snapshot/seg
    private final List<SystemSnapshot> snapshots = new CopyOnWriteArrayList<>();

    @Override
    public void save(SystemSnapshot snapshot) {
        snapshots.add(snapshot);
        if (snapshots.size() > MAX_ENTRIES) {
            snapshots.subList(0, snapshots.size() - MAX_ENTRIES).clear();
        }
    }

    @Override
    public List<SystemSnapshot> findRecent(Duration period) {
        Instant cutoff = Instant.now().minus(period);
        return snapshots.stream()
            .filter(s -> s.timestamp().isAfter(cutoff))
            .sorted(Comparator.comparing(SystemSnapshot::timestamp))
            .toList();
    }

    @Override
    public Optional<SystemSnapshot> findLatest() {
        return snapshots.isEmpty()
            ? Optional.empty()
            : Optional.of(snapshots.get(snapshots.size() - 1));
    }
}
