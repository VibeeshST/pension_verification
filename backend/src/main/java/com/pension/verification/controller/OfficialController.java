package com.pension.verification.controller;

import com.pension.verification.dto.*;
import com.pension.verification.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/official")
@PreAuthorize("hasRole('OFFICIAL')")
@RequiredArgsConstructor
public class OfficialController {

    private final EnrolmentRequestService enrolmentRequestService;
    private final DuplicateReportService duplicateReportService;
    private final QueryService queryService;

    @GetMapping("/requests")
    public ResponseEntity<List<EnrolmentRequestDto>> listPendingRequests() {
        return ResponseEntity.ok(enrolmentRequestService.listPendingForOfficial());
    }

    @PostMapping("/requests/{id}/approve")
    public ResponseEntity<Void> approveRequest(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        enrolmentRequestService.approve(id, body != null ? body.get("notes") : null);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<Void> rejectRequest(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        enrolmentRequestService.reject(id, body != null ? body.get("notes") : null);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/requests/{id}/flag-duplicate")
    public ResponseEntity<Void> flagDuplicate(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        enrolmentRequestService.flagDuplicate(id, body != null ? body.get("notes") : null);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/duplicates")
    public ResponseEntity<List<DuplicateReportDto>> listPendingDuplicates() {
        return ResponseEntity.ok(duplicateReportService.listPendingForOfficial());
    }

    @PatchMapping("/duplicates/{id}/notified")
    public ResponseEntity<Void> setNotified(@PathVariable Long id) {
        duplicateReportService.setNotified(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/queries")
    public ResponseEntity<List<QueryDto>> listOpenQueries() {
        return ResponseEntity.ok(queryService.listOpenForOfficial());
    }

    @PostMapping("/queries/{id}/respond")
    public ResponseEntity<Void> respondToQuery(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String response = body.get("responseText");
        if (response == null) response = body.get("response");
        queryService.respond(id, response != null ? response : "");
        return ResponseEntity.noContent().build();
    }
}
