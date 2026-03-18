package lk.chamod.servermonitor.repository;

import lk.chamod.servermonitor.entity.Snapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SnapshotRepository extends JpaRepository<Snapshot, Long> {
}
