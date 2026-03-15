package com.pension.verification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SchemeRequest {
    @NotBlank
    private String name;
    private String description;
    private Integer minAge;
    private BigDecimal maxIncome;
    private String category;
    private String eligibilityRulesJson;
    @NotNull
    private Boolean isActive = true;
}
