package lk.chamod.servermonitor.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventLogRequest {

    @NotBlank(message = "hostname is required")
    private String hostname;

    @NotEmpty(message = "events list must not be empty")
    @Valid
    private List<EventEntry> events;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventEntry {

        @NotNull(message = "event_time is required")
        @JsonProperty("event_time")
        private Instant eventTime;

        private String source;

        @JsonProperty("log_name")
        private String logName;

        @NotBlank(message = "level is required")
        private String level;

        @JsonProperty("event_id")
        private Integer eventId;

        private String message;
    }
}
