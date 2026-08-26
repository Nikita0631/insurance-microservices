package com.insurance.claim.service;

import com.insurance.claim.client.InsuranceClient;
import com.insurance.claim.dto.ClaimRequest;
import com.insurance.claim.dto.PolicyResponse;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.entity.ClaimStatus;
import com.insurance.claim.exception.ResourceNotFoundException;
import com.insurance.claim.repository.ClaimRepository;
import com.insurance.claim.service.impl.ClaimServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceImplTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private InsuranceClient insuranceClient;

    @InjectMocks
    private ClaimServiceImpl claimService;

    private ClaimRequest request;
    private Claim savedClaim;

    @BeforeEach
    void setUp() {
        request = new ClaimRequest("POL-2026-ABCD1234", "johndoe", new BigDecimal("2000"),
                "Rear bumper damage", LocalDate.now());

        savedClaim = Claim.builder()
                .id(1L)
                .claimNumber("CLM-2026-XYZ98765")
                .policyNumber("POL-2026-ABCD1234")
                .claimantUsername("johndoe")
                .claimAmount(new BigDecimal("2000"))
                .description("Rear bumper damage")
                .incidentDate(LocalDate.now())
                .status(ClaimStatus.SUBMITTED)
                .build();
    }

    @Test
    void fileClaim_shouldSaveClaim_whenPolicyIsValid() {
        PolicyResponse policyResponse = new PolicyResponse(1L, "POL-2026-ABCD1234", "johndoe",
                "VEHICLE", new BigDecimal("500"), new BigDecimal("10000"), LocalDate.now(),
                LocalDate.now().plusYears(1), "ACTIVE");

        when(insuranceClient.getPolicyByNumber(anyString(), anyString())).thenReturn(policyResponse);
        when(claimRepository.save(any(Claim.class))).thenReturn(savedClaim);

        var response = claimService.fileClaim(request, "Bearer dummy-token");

        assertEquals("johndoe", response.getClaimantUsername());
        assertEquals(ClaimStatus.SUBMITTED, response.getStatus());
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test
    void getClaimById_shouldThrow_whenNotFound() {
        when(claimRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> claimService.getClaimById(99L));
    }

    @Test
    void updateClaimStatus_shouldUpdateAndReturn() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(savedClaim));
        savedClaim.setStatus(ClaimStatus.APPROVED);
        when(claimRepository.save(any(Claim.class))).thenReturn(savedClaim);

        var response = claimService.updateClaimStatus(1L, "APPROVED");

        assertEquals(ClaimStatus.APPROVED, response.getStatus());
    }
}
