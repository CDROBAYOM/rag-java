package com.poc.rag.domain.exception;

public class SanitizationException extends RuntimeException {
    public SanitizationException(String message, Throwable cause) {
        super(message, cause);
    }
}