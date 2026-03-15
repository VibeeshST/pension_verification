package com.pension.verification.controller;

import com.pension.verification.dto.*;
import com.pension.verification.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/citizen")
@PreAuthorize("hasRole('CITIZEN')")
@RequiredArgsConstructor
public class CitizenController {

    private final EligibilityService eligibilityService;
    private final EnrolmentRequestService enrolmentRequestService;
    private final NotificationService notificationService;
    private final QueryService queryService;
    private final DuplicateReportService duplicateReportService;

    @PostMapping("/eligibility")
    public ResponseEntity<EligibilityCheckResponse> checkEligibility(@Valid @RequestBody CitizenProfileRequest request) {
        return ResponseEntity.ok(eligibilityService.submitAndCheck(request));
    }

    @GetMapping("/eligibility")
    public ResponseEntity<EligibilityCheckResponse> getLastEligibility() {
        return ResponseEntity.ok(eligibilityService.getLastResults());
    }

    @PostMapping("/requests")
    public ResponseEntity<EnrolmentRequestDto> createRequest(@Valid @RequestBody CreateEnrolmentRequestDto dto) {
        return ResponseEntity.ok(enrolmentRequestService.create(dto.getSchemeId()));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<EnrolmentRequestDto>> listMyRequests() {
        return ResponseEntity.ok(enrolmentRequestService.listMyRequests());
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationService.NotificationDto>> listNotifications() {
        return ResponseEntity.ok(notificationService.listByUser(com.pension.verification.security.CurrentUser.getId()));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markNotificationRead(@PathVariable Long id) {
        notificationService.markRead(id, com.pension.verification.security.CurrentUser.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/queries")
    public ResponseEntity<List<QueryDto>> listMyQueries() {
        return ResponseEntity.ok(queryService.listMyQueries());
    }

    @PostMapping("/queries")
    public ResponseEntity<QueryDto> createQuery(@Valid @RequestBody Map<String, String> body) {
        String subject = body.get("subject");
        String message = body.get("message");
        if (subject == null || message == null) throw new IllegalArgumentException("subject and message required");
        return ResponseEntity.ok(queryService.create(subject, message));
    }

    @GetMapping("/duplicates")
    public ResponseEntity<List<DuplicateReportDto>> listMyDuplicates() {
        return ResponseEntity.ok(duplicateReportService.listByCitizen());
    }

    @PatchMapping("/duplicates/{id}/respond")
    public ResponseEntity<Void> respondToDuplicate(@PathVariable Long id, @RequestBody Map<String, String> body) {
        duplicateReportService.citizenRespond(id, body.getOrDefault("response", ""));
        return ResponseEntity.noContent().build();
    }
}
