package com.insurance.claim.exception;

public class PolicyServiceUnavailableException extends RuntimeException {
    public PolicyServiceUnavailableException(String message) {
        super(message);
    }
}
