package com.pension.verification.controller;

import com.pension.verification.dto.SchemeRequest;
import com.pension.verification.dto.SchemeResponse;
import com.pension.verification.security.CurrentUser;
import com.pension.verification.service.SchemeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schemes")
@RequiredArgsConstructor
public class SchemeController {

    private final SchemeService schemeService;

    @GetMapping("/public")
    public ResponseEntity<List<SchemeResponse>> listActive() {
        return ResponseEntity.ok(schemeService.findAllActive());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SchemeResponse>> listAll() {
        return ResponseEntity.ok(schemeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchemeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(schemeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SchemeResponse> create(@Valid @RequestBody SchemeRequest request) {
        return ResponseEntity.ok(schemeService.create(request, CurrentUser.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SchemeResponse> update(@PathVariable Long id, @Valid @RequestBody SchemeRequest request) {
        return ResponseEntity.ok(schemeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        schemeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
