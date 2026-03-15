package com.pension.verification.service;

import com.pension.verification.dto.DuplicateReportDto;
import com.pension.verification.entity.DuplicateReport;
import com.pension.verification.entity.DuplicateReportStatus;
import com.pension.verification.repository.DuplicateReportRepository;
import com.pension.verification.entity.User;
import com.pension.verification.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DuplicateReportService {

    private final DuplicateReportRepository duplicateReportRepository;

    public List<DuplicateReportDto> listByCitizen() {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        return duplicateReportRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<DuplicateReportDto> listPendingForOfficial() {
        return duplicateReportRepository.findByStatusOrderByCreatedAtDesc(DuplicateReportStatus.PENDING_CITIZEN_RESPONSE).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void setNotified(Long reportId) {
        DuplicateReport r = duplicateReportRepository.findById(reportId).orElseThrow(() -> new IllegalArgumentException("Report not found"));
        r.setNotifiedAt(java.time.Instant.now());
        duplicateReportRepository.save(r);
    }

    @Transactional
    public void citizenRespond(Long reportId, String response) {
        DuplicateReport r = duplicateReportRepository.findById(reportId).orElseThrow(() -> new IllegalArgumentException("Report not found"));
        if (!r.getUser().getId().equals(CurrentUser.getId())) throw new IllegalArgumentException("Not your report");
        r.setResponseByCitizen(response);
        r.setStatus(DuplicateReportStatus.RESOLVED);
        duplicateReportRepository.save(r);
    }

    private DuplicateReportDto toDto(DuplicateReport r) {
        return DuplicateReportDto.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .userName(r.getUser().getName())
                .schemeId(r.getScheme().getId())
                .schemeName(r.getScheme().getName())
                .fragmentSources(r.getFragmentSources())
                .matchType(r.getMatchType() != null ? r.getMatchType().name() : null)
                .status(r.getStatus().name())
                .responseByCitizen(r.getResponseByCitizen())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
