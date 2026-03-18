package lk.chamod.servermonitor.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnapshotRequest {

    @NotBlank(message = "hostname is required")
    private String hostname;

    @JsonProperty("ip_address")
    private String ipAddress;

    @JsonProperty("os_type")
    private String osType;

    @JsonProperty("os_version")
    private String osVersion;

    @JsonProperty("agent_version")
    private String agentVersion;

    @NotNull(message = "collected_at is required")
    @JsonProperty("collected_at")
    private Instant collectedAt;

    @JsonProperty("uptime_seconds")
    private Long uptimeSeconds;

    @JsonProperty("cpu_usage_percent")
    private Double cpuUsagePercent;

    @JsonProperty("cpu_cores")
    private Integer cpuCores;

    @JsonProperty("memory_total_bytes")
    private Long memoryTotalBytes;

    @JsonProperty("memory_used_bytes")
    private Long memoryUsedBytes;

    @JsonProperty("memory_free_bytes")
    private Long memoryFreeBytes;

    @JsonProperty("disk_total_bytes")
    private Long diskTotalBytes;

    @JsonProperty("disk_used_bytes")
    private Long diskUsedBytes;

    @JsonProperty("disk_free_bytes")
    private Long diskFreeBytes;

    @JsonProperty("network_in_bytes")
    private Long networkInBytes;

    @JsonProperty("network_out_bytes")
    private Long networkOutBytes;

    @JsonProperty("process_count")
    private Integer processCount;

    @JsonProperty("top_processes")
    private String topProcesses;

    @JsonProperty("services_status")
    private String servicesStatus;
}
