package com.insurance.policy.service;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.dto.PolicyResponse;

import java.util.List;

public interface PolicyService {
    PolicyResponse createPolicy(PolicyRequest request);
    PolicyResponse getPolicyByNumber(String policyNumber);
    PolicyResponse getPolicyById(Long id);
    List<PolicyResponse> getPoliciesByCustomer(String customerUsername);
    List<PolicyResponse> getAllPolicies();
    PolicyResponse updatePolicy(Long id, PolicyRequest request);
    void deletePolicy(Long id);
}
