package com.insurance.claim.client.fallback;

import com.insurance.claim.client.InsuranceClient;
import com.insurance.claim.dto.PolicyResponse;
import com.insurance.claim.exception.PolicyServiceUnavailableException;
import org.springframework.stereotype.Component;

/**
 * Resilience4j circuit-breaker fallback: if insurance-service is down or
 * times out, fail fast with a clear message instead of letting the
 * caller hang or bubble up a raw Feign/connection exception.
 */
@Component
public class InsuranceClientFallback implements InsuranceClient {

    @Override
    public PolicyResponse getPolicyByNumber(String policyNumber, String authorizationHeader) {
        throw new PolicyServiceUnavailableException(
                "insurance-service is currently unavailable. Could not verify policy: " + policyNumber);
    }
}
