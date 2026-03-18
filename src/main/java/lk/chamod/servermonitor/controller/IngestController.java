package lk.chamod.servermonitor.controller;

import lk.chamod.servermonitor.dto.request.EventLogRequest;
import lk.chamod.servermonitor.dto.request.SnapshotRequest;
import lk.chamod.servermonitor.dto.response.ApiResponse;
import lk.chamod.servermonitor.dto.response.IngestReceipt;
import lk.chamod.servermonitor.entity.Client;
import lk.chamod.servermonitor.security.ApiKeyAuthFilter;
import lk.chamod.servermonitor.service.IngestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ingest")
@RequiredArgsConstructor
@Tag(name = "Ingest")
public class IngestController {

    private final IngestService ingestService;

    @PostMapping("/snapshot")
    @Operation(summary = "Submit a server resource snapshot")
    public ResponseEntity<ApiResponse> ingestSnapshot(
            @Valid @RequestBody SnapshotRequest request,
            HttpServletRequest httpRequest) {

        Client client = getClient(httpRequest);
        IngestReceipt receipt = ingestService.ingestSnapshot(client, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Snapshot accepted", receipt));
    }

    @PostMapping("/events")
    @Operation(summary = "Submit event log entries")
    public ResponseEntity<ApiResponse> ingestEvents(
            @Valid @RequestBody EventLogRequest request,
            HttpServletRequest httpRequest) {

        Client client = getClient(httpRequest);
        IngestReceipt receipt = ingestService.ingestEventLogs(client, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Events accepted", receipt));
    }

    private Client getClient(HttpServletRequest request) {
        return (Client) request.getAttribute(ApiKeyAuthFilter.CLIENT_ATTRIBUTE);
    }
}
