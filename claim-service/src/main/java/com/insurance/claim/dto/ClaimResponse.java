package com.insurance.claim.dto;

import com.insurance.claim.entity.ClaimStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimResponse {
    private Long id;
    private String claimNumber;
    private String policyNumber;
    private String claimantUsername;
    private BigDecimal claimAmount;
    private String description;
    private LocalDate incidentDate;
    private ClaimStatus status;
    private PolicyResponse policySnapshot;
}
