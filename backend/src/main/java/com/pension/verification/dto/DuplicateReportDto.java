package com.pension.verification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateReportDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long schemeId;
    private String schemeName;
    private String fragmentSources;
    private String matchType;
    private String status;
    private String responseByCitizen;
    private Instant createdAt;
}
