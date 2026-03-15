package com.pension.verification.service;

import com.pension.verification.dto.CitizenProfileRequest;
import com.pension.verification.dto.EligibilityCheckResponse;
import com.pension.verification.dto.EligibilityResultDto;
import com.pension.verification.entity.CitizenProfile;
import com.pension.verification.entity.EligibilityResult;
import com.pension.verification.entity.Scheme;
import com.pension.verification.entity.User;
import com.pension.verification.repository.CitizenProfileRepository;
import com.pension.verification.repository.EligibilityResultRepository;
import com.pension.verification.repository.SchemeRepository;
import com.pension.verification.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EligibilityService {

    private final CitizenProfileRepository citizenProfileRepository;
    private final SchemeRepository schemeRepository;
    private final EligibilityResultRepository eligibilityResultRepository;

    @Transactional
    public EligibilityCheckResponse submitAndCheck(CitizenProfileRequest req) {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");

        CitizenProfile profile = citizenProfileRepository.findByUser(user).orElse(null);
        if (profile == null) {
            profile = CitizenProfile.builder()
                    .user(user)
                    .build();
        }
        profile.setAadhaar(req.getAadhaar());
        profile.setFullName(req.getFullName());
        profile.setDateOfBirth(req.getDateOfBirth());
        profile.setGender(req.getGender());
        profile.setState(req.getState());
        profile.setDistrict(req.getDistrict());
        profile.setAnnualIncome(req.getAnnualIncome());
        profile.setEmploymentStatus(req.getEmploymentStatus());
        profile = citizenProfileRepository.save(profile);

        eligibilityResultRepository.deleteByCitizenProfile(profile);

        List<Scheme> schemes = schemeRepository.findByIsActiveTrue();
        List<EligibilityResultDto> results = new ArrayList<>();
        int age = req.getDateOfBirth() != null ? Period.between(req.getDateOfBirth(), LocalDate.now()).getYears() : 0;
        BigDecimal income = req.getAnnualIncome() != null ? req.getAnnualIncome() : BigDecimal.ZERO;

        for (Scheme scheme : schemes) {
            boolean eligible = true;
            String reason = null;
            if (scheme.getMinAge() != null && age < scheme.getMinAge()) {
                eligible = false;
                reason = "Minimum age " + scheme.getMinAge() + " required. Your age: " + age;
            }
            if (scheme.getMaxIncome() != null && income.compareTo(scheme.getMaxIncome()) > 0) {
                eligible = false;
                reason = reason != null ? reason + "; " : "";
                reason += "Maximum annual income " + scheme.getMaxIncome() + " exceeded.";
            }
            EligibilityResult er = EligibilityResult.builder()
                    .citizenProfile(profile)
                    .scheme(scheme)
                    .isEligible(eligible)
                    .reason(reason)
                    .build();
            eligibilityResultRepository.save(er);
            results.add(EligibilityResultDto.builder()
                    .schemeId(scheme.getId())
                    .schemeName(scheme.getName())
                    .isEligible(eligible)
                    .reason(reason)
                    .build());
        }
        return EligibilityCheckResponse.builder().results(results).build();
    }

    public EligibilityCheckResponse getLastResults() {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        CitizenProfile profile = citizenProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("No profile submitted yet. Submit eligibility form first."));
        List<EligibilityResult> list = eligibilityResultRepository.findByCitizenProfileOrderByCheckedAtDesc(profile);
        List<EligibilityResultDto> results = list.stream()
                .map(er -> EligibilityResultDto.builder()
                        .schemeId(er.getScheme().getId())
                        .schemeName(er.getScheme().getName())
                        .isEligible(er.getIsEligible())
                        .reason(er.getReason())
                        .build())
                .toList();
        return EligibilityCheckResponse.builder().results(results).build();
    }
}
