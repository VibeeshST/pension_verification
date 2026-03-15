package com.pension.verification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CitizenProfileRequest {
    private String aadhaar;
    @NotBlank
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String state;
    private String district;
    private BigDecimal annualIncome;
    private String employmentStatus;
}
