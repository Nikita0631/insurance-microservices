package com.insurance.claim.service.impl;

import com.insurance.claim.client.InsuranceClient;
import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.dto.ClaimResponse;
import com.insurance.claim.dto.PolicyResponse;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.entity.ClaimStatus;
import com.insurance.claim.exception.ResourceNotFoundException;
import com.insurance.claim.repository.ClaimRepository;
import com.insurance.claim.service.ClaimService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimRepository claimRepository;
    private final InsuranceClient insuranceClient;

    @Override
    public ClaimResponse fileClaim(ClaimRequest request, String authorizationHeader) {
        // Verify the policy exists (and grab its details) via Feign before
        // accepting the claim. Wrapped with Resilience4j so a slow/down
        // insurance-service degrades gracefully instead of hanging.
        PolicyResponse policy = verifyPolicy(request.getPolicyNumber(), authorizationHeader);

        Claim claim = Claim.builder()
                .claimNumber(generateClaimNumber())
                .policyNumber(request.getPolicyNumber())
                .claimantUsername(request.getClaimantUsername())
                .claimAmount(request.getClaimAmount())
                .description(request.getDescription())
                .incidentDate(request.getIncidentDate())
                .status(ClaimStatus.SUBMITTED)
                .build();

        Claim saved = claimRepository.save(claim);
        return toResponse(saved, policy);
    }

    @CircuitBreaker(name = "insuranceService", fallbackMethod = "policyFallback")
    @Retry(name = "insuranceService")
    public PolicyResponse verifyPolicy(String policyNumber, String authorizationHeader) {
        return insuranceClient.getPolicyByNumber(policyNumber, authorizationHeader);
    }

    // Resilience4j fallback signature must match + accept the Throwable
    public PolicyResponse policyFallback(String policyNumber, String authorizationHeader, Throwable t) {
        return null; // claim is still recorded; policy snapshot is simply unavailable
    }

    @Override
    public ClaimResponse getClaimByNumber(String claimNumber) {
        Claim claim = claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimNumber));
        return toResponse(claim, null);
    }

    @Override
    public ClaimResponse getClaimById(Long id) {
        return toResponse(findByIdOrThrow(id), null);
    }

    @Override
    public List<ClaimResponse> getClaimsByClaimant(String username) {
        return claimRepository.findByClaimantUsername(username)
                .stream().map(c -> toResponse(c, null)).collect(Collectors.toList());
    }

    @Override
    public List<ClaimResponse> getAllClaims() {
        return claimRepository.findAll().stream().map(c -> toResponse(c, null)).collect(Collectors.toList());
    }

    @Override
    public ClaimResponse updateClaimStatus(Long id, String status) {
        Claim claim = findByIdOrThrow(id);
        claim.setStatus(ClaimStatus.valueOf(status.toUpperCase()));
        return toResponse(claimRepository.save(claim), null);
    }

    @Override
    public void deleteClaim(Long id) {
        claimRepository.delete(findByIdOrThrow(id));
    }

    private Claim findByIdOrThrow(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + id));
    }

    private String generateClaimNumber() {
        return "CLM-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ClaimResponse toResponse(Claim claim, PolicyResponse policySnapshot) {
        return ClaimResponse.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .policyNumber(claim.getPolicyNumber())
                .claimantUsername(claim.getClaimantUsername())
                .claimAmount(claim.getClaimAmount())
                .description(claim.getDescription())
                .incidentDate(claim.getIncidentDate())
                .status(claim.getStatus())
                .policySnapshot(policySnapshot)
                .build();
    }
}
