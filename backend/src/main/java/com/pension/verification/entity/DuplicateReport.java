package com.pension.verification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "duplicate_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DuplicateReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // citizen

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scheme_id", nullable = false)
    private Scheme scheme;

    @Column(name = "fragment_sources", length = 500)
    private String fragmentSources; // which DBs had matches, comma-separated

    @Enumerated(EnumType.STRING)
    @Column(name = "match_type", length = 20)
    private DuplicateMatchType matchType;

    @Column(name = "details_json", columnDefinition = "JSON")
    private String detailsJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DuplicateReportStatus status = DuplicateReportStatus.PENDING_CITIZEN_RESPONSE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "official_id")
    private User official;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    @Column(name = "response_by_citizen", columnDefinition = "TEXT")
    private String responseByCitizen;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
