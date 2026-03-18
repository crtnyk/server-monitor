package lk.chamod.servermonitor.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Snapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "server_id", nullable = false)
    private Server server;

    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;

    @Column(name = "received_at", nullable = false)
    @Builder.Default
    private Instant receivedAt = Instant.now();

    @Column(name = "uptime_seconds")
    private Long uptimeSeconds;

    @Column(name = "cpu_usage_percent")
    private Double cpuUsagePercent;

    @Column(name = "cpu_cores")
    private Integer cpuCores;

    @Column(name = "memory_total_bytes")
    private Long memoryTotalBytes;

    @Column(name = "memory_used_bytes")
    private Long memoryUsedBytes;

    @Column(name = "memory_free_bytes")
    private Long memoryFreeBytes;

    @Column(name = "disk_total_bytes")
    private Long diskTotalBytes;

    @Column(name = "disk_used_bytes")
    private Long diskUsedBytes;

    @Column(name = "disk_free_bytes")
    private Long diskFreeBytes;

    @Column(name = "network_in_bytes")
    private Long networkInBytes;

    @Column(name = "network_out_bytes")
    private Long networkOutBytes;

    @Column(name = "process_count")
    private Integer processCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "top_processes", columnDefinition = "jsonb")
    private String topProcesses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "services_status", columnDefinition = "jsonb")
    private String servicesStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
