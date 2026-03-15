package com.pension.verification.service;

import com.pension.verification.dto.SchemeRequest;
import com.pension.verification.dto.SchemeResponse;
import com.pension.verification.entity.Scheme;
import com.pension.verification.entity.User;
import com.pension.verification.repository.SchemeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchemeService {

    private final SchemeRepository schemeRepository;

    public List<SchemeResponse> findAllActive() {
        return schemeRepository.findByIsActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<SchemeResponse> findAll() {
        return schemeRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public SchemeResponse getById(Long id) {
        Scheme s = schemeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Scheme not found"));
        return toResponse(s);
    }

    @Transactional
    public SchemeResponse create(SchemeRequest req, Long adminId) {
        Scheme s = Scheme.builder()
                .name(req.getName())
                .description(req.getDescription())
                .minAge(req.getMinAge())
                .maxIncome(req.getMaxIncome())
                .category(req.getCategory())
                .eligibilityRulesJson(req.getEligibilityRulesJson())
                .isActive(req.getIsActive())
                .createdBy(adminId)
                .build();
        s = schemeRepository.save(s);
        return toResponse(s);
    }

    @Transactional
    public SchemeResponse update(Long id, SchemeRequest req) {
        Scheme s = schemeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Scheme not found"));
        s.setName(req.getName());
        s.setDescription(req.getDescription());
        s.setMinAge(req.getMinAge());
        s.setMaxIncome(req.getMaxIncome());
        s.setCategory(req.getCategory());
        s.setEligibilityRulesJson(req.getEligibilityRulesJson());
        s.setIsActive(req.getIsActive());
        s = schemeRepository.save(s);
        return toResponse(s);
    }

    @Transactional
    public void delete(Long id) {
        if (!schemeRepository.existsById(id)) throw new IllegalArgumentException("Scheme not found");
        schemeRepository.deleteById(id);
    }

    private SchemeResponse toResponse(Scheme s) {
        return SchemeResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .minAge(s.getMinAge())
                .maxIncome(s.getMaxIncome())
                .category(s.getCategory())
                .eligibilityRulesJson(s.getEligibilityRulesJson())
                .isActive(s.getIsActive())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
