package lk.chamod.servermonitor.repository;

import lk.chamod.servermonitor.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ServerRepository extends JpaRepository<Server, UUID> {

    Optional<Server> findByClientIdAndHostname(UUID clientId, String hostname);
}
