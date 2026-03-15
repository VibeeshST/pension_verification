package com.pension.verification.controller;

import com.pension.verification.entity.Role;
import com.pension.verification.repository.EnrolmentRequestRepository;
import com.pension.verification.repository.SchemeRepository;
import com.pension.verification.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final SchemeRepository schemeRepository;
    private final EnrolmentRequestRepository enrolmentRequestRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        long citizens = userRepository.countByRole(Role.CITIZEN);
        long officials = userRepository.countByRole(Role.OFFICIAL);
        long schemes = schemeRepository.count();
        long pendingRequests = enrolmentRequestRepository.findByStatusOrderByCreatedAtDesc(com.pension.verification.entity.RequestStatus.PENDING).size();
        return ResponseEntity.ok(Map.of(
                "citizens", citizens,
                "officials", officials,
                "schemes", schemes,
                "pendingRequests", pendingRequests
        ));
    }
}
