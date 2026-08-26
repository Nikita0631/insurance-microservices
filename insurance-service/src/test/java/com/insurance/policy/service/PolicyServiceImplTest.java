package com.insurance.policy.service;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.entity.Policy;
import com.insurance.policy.entity.PolicyStatus;
import com.insurance.policy.entity.PolicyType;
import com.insurance.policy.exception.ResourceNotFoundException;
import com.insurance.policy.repository.PolicyRepository;
import com.insurance.policy.service.impl.PolicyServiceImpl;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceImplTest {

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private PolicyServiceImpl policyService;

    private Policy policy;
    private PolicyRequest request;

    @BeforeEach
    void setUp() {
        policy = Policy.builder()
                .id(1L)
                .policyNumber("POL-2026-ABCD1234")
                .customerUsername("johndoe")
                .policyType(PolicyType.VEHICLE)
                .premiumAmount(new BigDecimal("500"))
                .coverageAmount(new BigDecimal("10000"))
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .status(PolicyStatus.ACTIVE)
                .build();

        request = new PolicyRequest("johndoe", PolicyType.VEHICLE, new BigDecimal("500"),
                new BigDecimal("10000"), LocalDate.now(), LocalDate.now().plusYears(1));
    }

    @Test
    void createPolicy_shouldSaveAndReturnResponse() {
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);

        var response = policyService.createPolicy(request);

        assertEquals("johndoe", response.getCustomerUsername());
        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
        verify(policyRepository, times(1)).save(any(Policy.class));
    }

    @Test
    void getPolicyById_shouldThrow_whenNotFound() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> policyService.getPolicyById(99L));
    }

    @Test
    void getPolicyById_shouldReturnPolicy_whenFound() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        var response = policyService.getPolicyById(1L);

        assertEquals("POL-2026-ABCD1234", response.getPolicyNumber());
    }
}
