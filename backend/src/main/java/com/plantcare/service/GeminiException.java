package com.plantcare.service;

/**
 * Exception thrown when Gemini vision analysis encounters an error.
 * Encapsulates a machine-readable fallback reason code (e.g., "no_api_key",
 * "quota", "network", "invalid_key", "safety_block", "invalid_response")
 * so the frontend and fallback handlers can display clear, user-friendly indicators.
 */
public class GeminiException extends Exception {

    private final String fallbackReason;

    public GeminiException(String fallbackReason, String message) {
        super(message);
        this.fallbackReason = fallbackReason;
    }

    public GeminiException(String fallbackReason, String message, Throwable cause) {
        super(message, cause);
        this.fallbackReason = fallbackReason;
    }

    public String getFallbackReason() {
        return fallbackReason;
    }
}
