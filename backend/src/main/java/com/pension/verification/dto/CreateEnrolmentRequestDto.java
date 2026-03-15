package com.pension.verification.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateEnrolmentRequestDto {
    @NotNull
    private Long schemeId;
}
