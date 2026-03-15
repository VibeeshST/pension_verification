package com.pension.verification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchemeResponse {
    private Long id;
    private String name;
    private String description;
    private Integer minAge;
    private BigDecimal maxIncome;
    private String category;
    private String eligibilityRulesJson;
    private Boolean isActive;
    private Instant createdAt;
}
