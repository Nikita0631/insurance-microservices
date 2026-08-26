package com.insurance.claim.service;

import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.dto.ClaimResponse;

import java.util.List;

public interface ClaimService {
    ClaimResponse fileClaim(ClaimRequest request, String authorizationHeader);
    ClaimResponse getClaimByNumber(String claimNumber);
    ClaimResponse getClaimById(Long id);
    List<ClaimResponse> getClaimsByClaimant(String username);
    List<ClaimResponse> getAllClaims();
    ClaimResponse updateClaimStatus(Long id, String status);
    void deleteClaim(Long id);
}
