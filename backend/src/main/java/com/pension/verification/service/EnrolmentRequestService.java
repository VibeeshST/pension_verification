package com.pension.verification.service;

import com.pension.verification.dto.EnrolmentRequestDto;
import com.pension.verification.entity.CitizenProfile;
import com.pension.verification.entity.DuplicateReport;
import com.pension.verification.entity.EnrolmentRequest;
import com.pension.verification.entity.RequestStatus;
import com.pension.verification.entity.Scheme;
import com.pension.verification.entity.User;
import com.pension.verification.repository.CitizenProfileRepository;
import com.pension.verification.repository.EligibilityResultRepository;
import com.pension.verification.repository.EnrolmentRequestRepository;
import com.pension.verification.repository.SchemeRepository;
import com.pension.verification.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrolmentRequestService {

    private final EnrolmentRequestRepository enrolmentRequestRepository;
    private final SchemeRepository schemeRepository;
    private final CitizenProfileRepository citizenProfileRepository;
    private final EligibilityResultRepository eligibilityResultRepository;
    private final NotificationService notificationService;
    private final DuplicateDetectionService duplicateDetectionService;

    @Transactional
    public EnrolmentRequestDto create(Long schemeId) {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        Scheme scheme = schemeRepository.findById(schemeId).orElseThrow(() -> new IllegalArgumentException("Scheme not found"));
        CitizenProfile profile = citizenProfileRepository.findByUser(user).orElseThrow(() -> new IllegalArgumentException("Submit eligibility form first"));
        var opt = eligibilityResultRepository.findByCitizenProfileOrderByCheckedAtDesc(profile).stream()
                .filter(er -> er.getScheme().getId().equals(schemeId) && Boolean.TRUE.equals(er.getIsEligible()))
                .findFirst();
        if (opt.isEmpty()) throw new IllegalArgumentException("Scheme not eligible or not checked yet");

        EnrolmentRequest req = EnrolmentRequest.builder()
                .user(user)
                .scheme(scheme)
                .status(RequestStatus.PENDING)
                .build();
        req = enrolmentRequestRepository.save(req);
        return toDto(req);
    }

    public List<EnrolmentRequestDto> listMyRequests() {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        return enrolmentRequestRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<EnrolmentRequestDto> listPendingForOfficial() {
        return enrolmentRequestRepository.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING).stream()
                .map(r -> toDto(r, true))
                .collect(Collectors.toList());
    }

    @Transactional
    public void approve(Long requestId, String notes) {
        EnrolmentRequest req = enrolmentRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (req.getStatus() != RequestStatus.PENDING) throw new IllegalArgumentException("Request already processed");
        User official = CurrentUser.get();
        req.setStatus(RequestStatus.APPROVED);
        req.setOfficial(official);
        req.setNotes(notes);
        enrolmentRequestRepository.save(req);
        notificationService.notifyApproval(req.getUser().getId(), req.getId(), req.getScheme().getName());
    }

    @Transactional
    public void reject(Long requestId, String notes) {
        EnrolmentRequest req = enrolmentRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (req.getStatus() != RequestStatus.PENDING) throw new IllegalArgumentException("Request already processed");
        User official = CurrentUser.get();
        req.setStatus(RequestStatus.REJECTED);
        req.setOfficial(official);
        req.setNotes(notes != null ? notes : "Rejected");
        enrolmentRequestRepository.save(req);
        notificationService.notifyRejection(req.getUser().getId(), req.getId(), req.getScheme().getName(), notes);
    }

    @Transactional
    public void flagDuplicate(Long requestId, String notes) {
        EnrolmentRequest req = enrolmentRequestRepository.findById(requestId).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (req.getStatus() != RequestStatus.PENDING) throw new IllegalArgumentException("Request already processed");
        User official = CurrentUser.get();
        req.setStatus(RequestStatus.DUPLICATE_FLAGGED);
        req.setOfficial(official);
        req.setNotes(notes);
        enrolmentRequestRepository.save(req);
        DuplicateReport report = duplicateDetectionService.createDuplicateReport(req);
        if (report != null) {
            notificationService.notifyDuplicate(req.getUser().getId(), report.getId(), req.getScheme().getName());
        }
    }

    private EnrolmentRequestDto toDto(EnrolmentRequest r) {
        return toDto(r, false);
    }

    private EnrolmentRequestDto toDto(EnrolmentRequest r, boolean withCitizen) {
        EnrolmentRequestDto.EnrolmentRequestDtoBuilder b = EnrolmentRequestDto.builder()
                .id(r.getId())
                .schemeId(r.getScheme().getId())
                .schemeName(r.getScheme().getName())
                .status(r.getStatus())
                .notes(r.getNotes())
                .createdAt(r.getCreatedAt());
        if (withCitizen && r.getUser() != null) b.citizenName(r.getUser().getName());
        return b.build();
    }
}
