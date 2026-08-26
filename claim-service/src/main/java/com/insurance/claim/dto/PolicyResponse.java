package com.insurance.claim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mirrors insurance-service's PolicyResponse. Kept as a small local copy
 * (rather than a shared library) so each microservice stays independently
 * deployable, which is the usual trade-off made with Feign clients.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyResponse {
    private Long id;
    private String policyNumber;
    private String customerUsername;
    private String policyType;
    private BigDecimal premiumAmount;
    private BigDecimal coverageAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
}
