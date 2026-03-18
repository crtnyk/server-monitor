package lk.chamod.servermonitor.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IngestReceipt {

    @JsonProperty("server_id")
    private UUID serverId;

    private String hostname;

    @JsonProperty("snapshot_id")
    private Long snapshotId;

    @JsonProperty("events_accepted")
    private Integer eventsAccepted;

    @JsonProperty("server_registered")
    private Boolean serverRegistered;
}
