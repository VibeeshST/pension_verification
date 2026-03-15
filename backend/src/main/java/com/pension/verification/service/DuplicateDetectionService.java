package com.pension.verification.service;

import com.pension.verification.entity.*;
import com.pension.verification.repository.*;
import com.pension.verification.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DuplicateDetectionService {

    private final DuplicateReportRepository duplicateReportRepository;
    private final CitizenProfileRepository citizenProfileRepository;
    private final PensionRegisterFragment1Repository fragment1Repository;
    private final PensionRegisterFragment2Repository fragment2Repository;

    @Transactional
    public DuplicateReport createDuplicateReport(EnrolmentRequest request) {
        CitizenProfile profile = citizenProfileRepository.findByUser(request.getUser()).orElse(null);
        if (profile == null) return null;
        List<String> sources = new ArrayList<>();
        if (profile.getAadhaar() != null && !profile.getAadhaar().isBlank()) {
            long c1 = fragment1Repository.findByAadhaar(profile.getAadhaar().trim()).size();
            long c2 = fragment2Repository.findByAadhaar(profile.getAadhaar().trim()).size();
            if (c1 > 0) sources.add("pension_register_fragment_1");
            if (c2 > 0) sources.add("pension_register_fragment_2");
        }
        DuplicateMatchType matchType = sources.isEmpty() ? DuplicateMatchType.FUZZY : DuplicateMatchType.AADHAAR_EXACT;
        if (sources.isEmpty()) sources.add("fuzzy_match");
        DuplicateReport report = DuplicateReport.builder()
                .user(request.getUser())
                .scheme(request.getScheme())
                .fragmentSources(String.join(",", sources))
                .matchType(matchType)
                .status(DuplicateReportStatus.PENDING_CITIZEN_RESPONSE)
                .official(CurrentUser.get())
                .build();
        return duplicateReportRepository.save(report);
    }

}
