package com.insurance.claim.client;

import com.insurance.claim.client.fallback.InsuranceClientFallback;
import com.insurance.claim.dto.PolicyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign client for insurance-service. "name" + "url" (rather than
 * discovery-based lookup) is used since this project runs without Eureka:
 * the URL comes from application.yml / the INSURANCE_SERVICE_URL env var,
 * which docker-compose points at the insurance-service container.
 */
@FeignClient(
        name = "insurance-service",
        url = "${insurance.service.url}",
        fallback = InsuranceClientFallback.class
)
public interface InsuranceClient {

    @GetMapping("/api/policies/number/{policyNumber}")
    PolicyResponse getPolicyByNumber(@PathVariable("policyNumber") String policyNumber,
                                      @RequestHeader("Authorization") String authorizationHeader);
}
