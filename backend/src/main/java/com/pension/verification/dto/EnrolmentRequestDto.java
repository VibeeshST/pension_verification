package com.pension.verification.dto;

import com.pension.verification.entity.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrolmentRequestDto {
    private Long id;
    private Long schemeId;
    private String schemeName;
    private RequestStatus status;
    private String notes;
    private Instant createdAt;
    private String citizenName; // for official list
}
