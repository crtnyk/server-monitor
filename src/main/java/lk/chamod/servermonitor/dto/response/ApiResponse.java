package lk.chamod.servermonitor.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

    private String status;
    private String message;
    private Object data;

    @Builder.Default
    private Instant timestamp = Instant.now();

    public static ApiResponse ok(String message) {
        return ApiResponse.builder().status("ok").message(message).build();
    }

    public static ApiResponse ok(String message, Object data) {
        return ApiResponse.builder().status("ok").message(message).data(data).build();
    }

    public static ApiResponse error(String message) {
        return ApiResponse.builder().status("error").message(message).build();
    }
}
