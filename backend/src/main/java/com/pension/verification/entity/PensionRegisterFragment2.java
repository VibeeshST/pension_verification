package com.pension.verification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.Instant;

/**
 * Fragment 2: central pension register (fragmented govt data).
 */
@Entity
@Table(name = "pension_register_fragment_2")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PensionRegisterFragment2 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 12)
    private String aadhaar;

    @Column(name = "beneficiary_name", nullable = false, length = 150)
    private String beneficiaryName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "scheme_id")
    private Long schemeId;

    @Column(name = "scheme_name", length = 200)
    private String schemeName;

    @Column(name = "enrolled_at")
    private Instant enrolledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
