package com.pension.verification.dto;

import com.pension.verification.entity.QueryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryDto {
    private Long id;
    private String subject;
    private String message;
    private QueryStatus status;
    private String responseText;
    private Instant createdAt;
    private Instant updatedAt;
}
