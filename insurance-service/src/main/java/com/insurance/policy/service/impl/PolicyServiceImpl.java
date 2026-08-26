package com.insurance.policy.service.impl;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.dto.PolicyResponse;
import com.insurance.policy.entity.Policy;
import com.insurance.policy.entity.PolicyStatus;
import com.insurance.policy.exception.ResourceNotFoundException;
import com.insurance.policy.repository.PolicyRepository;
import com.insurance.policy.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;

    @Override
    public PolicyResponse createPolicy(PolicyRequest request) {
        Policy policy = Policy.builder()
                .policyNumber(generatePolicyNumber())
                .customerUsername(request.getCustomerUsername())
                .policyType(request.getPolicyType())
                .premiumAmount(request.getPremiumAmount())
                .coverageAmount(request.getCoverageAmount())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(PolicyStatus.ACTIVE)
                .build();

        return toResponse(policyRepository.save(policy));
    }

    @Override
    public PolicyResponse getPolicyByNumber(String policyNumber) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found: " + policyNumber));
        return toResponse(policy);
    }

    @Override
    public PolicyResponse getPolicyById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    public List<PolicyResponse> getPoliciesByCustomer(String customerUsername) {
        return policyRepository.findByCustomerUsername(customerUsername)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public PolicyResponse updatePolicy(Long id, PolicyRequest request) {
        Policy policy = findByIdOrThrow(id);
        policy.setPolicyType(request.getPolicyType());
        policy.setPremiumAmount(request.getPremiumAmount());
        policy.setCoverageAmount(request.getCoverageAmount());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        return toResponse(policyRepository.save(policy));
    }

    @Override
    public void deletePolicy(Long id) {
        Policy policy = findByIdOrThrow(id);
        policyRepository.delete(policy);
    }

    private Policy findByIdOrThrow(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + id));
    }

    private String generatePolicyNumber() {
        return "POL-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private PolicyResponse toResponse(Policy policy) {
        return PolicyResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .customerUsername(policy.getCustomerUsername())
                .policyType(policy.getPolicyType())
                .premiumAmount(policy.getPremiumAmount())
                .coverageAmount(policy.getCoverageAmount())
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .status(policy.getStatus())
                .build();
    }
}
