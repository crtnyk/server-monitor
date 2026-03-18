package lk.chamod.servermonitor.service;

import lk.chamod.servermonitor.dto.request.EventLogRequest;
import lk.chamod.servermonitor.dto.request.SnapshotRequest;
import lk.chamod.servermonitor.dto.response.IngestReceipt;
import lk.chamod.servermonitor.entity.Client;
import lk.chamod.servermonitor.entity.EventLog;
import lk.chamod.servermonitor.entity.Server;
import lk.chamod.servermonitor.entity.Snapshot;
import lk.chamod.servermonitor.repository.EventLogRepository;
import lk.chamod.servermonitor.repository.ServerRepository;
import lk.chamod.servermonitor.repository.SnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestService {

    private final ServerRepository serverRepository;
    private final SnapshotRepository snapshotRepository;
    private final EventLogRepository eventLogRepository;

    @Transactional
    public IngestReceipt ingestSnapshot(Client client, SnapshotRequest req) {
        ServerResolution resolution = resolveServer(client, req.getHostname(), req);
        Server server = resolution.server;

        updateServerMetadata(server, req);

        Snapshot snapshot = Snapshot.builder()
                .server(server)
                .collectedAt(req.getCollectedAt())
                .receivedAt(Instant.now())
                .uptimeSeconds(req.getUptimeSeconds())
                .cpuUsagePercent(req.getCpuUsagePercent())
                .cpuCores(req.getCpuCores())
                .memoryTotalBytes(req.getMemoryTotalBytes())
                .memoryUsedBytes(req.getMemoryUsedBytes())
                .memoryFreeBytes(req.getMemoryFreeBytes())
                .diskTotalBytes(req.getDiskTotalBytes())
                .diskUsedBytes(req.getDiskUsedBytes())
                .diskFreeBytes(req.getDiskFreeBytes())
                .networkInBytes(req.getNetworkInBytes())
                .networkOutBytes(req.getNetworkOutBytes())
                .processCount(req.getProcessCount())
                .topProcesses(req.getTopProcesses())
                .servicesStatus(req.getServicesStatus())
                .build();

        snapshot = snapshotRepository.save(snapshot);

        log.info("Snapshot ingested: server={} ({}), snapshot_id={}",
                server.getHostname(), server.getId(), snapshot.getId());

        return IngestReceipt.builder()
                .serverId(server.getId())
                .hostname(server.getHostname())
                .snapshotId(snapshot.getId())
                .serverRegistered(resolution.isNew)
                .build();
    }

    @Transactional
    public IngestReceipt ingestEventLogs(Client client, EventLogRequest req) {
        ServerResolution resolution = resolveServer(client, req.getHostname(), null);
        Server server = resolution.server;

        List<EventLog> logs = req.getEvents().stream()
                .map(e -> EventLog.builder()
                        .server(server)
                        .eventTime(e.getEventTime())
                        .receivedAt(Instant.now())
                        .source(e.getSource())
                        .logName(e.getLogName())
                        .level(e.getLevel().toUpperCase())
                        .eventId(e.getEventId())
                        .message(e.getMessage())
                        .build())
                .toList();

        eventLogRepository.saveAll(logs);

        log.info("Event logs ingested: server={} ({}), count={}",
                server.getHostname(), server.getId(), logs.size());

        return IngestReceipt.builder()
                .serverId(server.getId())
                .hostname(server.getHostname())
                .eventsAccepted(logs.size())
                .serverRegistered(resolution.isNew)
                .build();
    }

    private ServerResolution resolveServer(Client client, String hostname, SnapshotRequest req) {
        Optional<Server> existing = serverRepository.findByClientIdAndHostname(client.getId(), hostname);
        if (existing.isPresent()) {
            Server server = existing.get();
            server.setLastSeenAt(Instant.now());
            return new ServerResolution(serverRepository.save(server), false);
        }

        Server newServer = Server.builder()
                .client(client)
                .hostname(hostname)
                .ipAddress(req != null ? req.getIpAddress() : null)
                .osType(req != null ? req.getOsType() : null)
                .osVersion(req != null ? req.getOsVersion() : null)
                .agentVersion(req != null ? req.getAgentVersion() : null)
                .firstSeenAt(Instant.now())
                .lastSeenAt(Instant.now())
                .build();

        newServer = serverRepository.save(newServer);
        log.info("Server auto-registered: {} for client {} ({})",
                hostname, client.getName(), client.getId());

        return new ServerResolution(newServer, true);
    }

    private void updateServerMetadata(Server server, SnapshotRequest req) {
        if (req.getIpAddress() != null) server.setIpAddress(req.getIpAddress());
        if (req.getOsType() != null) server.setOsType(req.getOsType());
        if (req.getOsVersion() != null) server.setOsVersion(req.getOsVersion());
        if (req.getAgentVersion() != null) server.setAgentVersion(req.getAgentVersion());
    }

    private record ServerResolution(Server server, boolean isNew) {}
}
