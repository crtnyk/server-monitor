package lk.chamod.servermonitor.repository;

import lk.chamod.servermonitor.entity.EventLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventLogRepository extends JpaRepository<EventLog, Long> {
}
