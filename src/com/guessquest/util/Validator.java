package com.guessquest.util;

import java.util.regex.Pattern;

/**
 * Validation engine for GuessQuest.
 * Enforces business rules for player usernames, network ports, and IP/hostnames.
 * Returns structured ValidationResult objects for friendly inline UI feedback.
 */
public final class Validator {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$");
    private static final Pattern HOSTNAME_PATTERN = Pattern.compile(
            "^(([a-zA-Z0-9]|[a-zA-Z0-9][a-zA-Z0-9\\-]*[a-zA-Z0-9])\\.)*([A-Za-z0-9]|[A-Za-z0-9][A-Za-z0-9\\-]*[A-Za-z0-9])$");

    private Validator() {
        // Utility class
    }

    /**
     * Validates a player handle/username.
     * Rules: 3 to 16 characters, only alphanumeric characters and underscores.
     */
    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return ValidationResult.failure("Username cannot be empty.");
        }
        String trimmed = username.trim();
        if (trimmed.length() < 3) {
            return ValidationResult.failure("Username must be at least 3 characters.");
        }
        if (trimmed.length() > 16) {
            return ValidationResult.failure("Username cannot exceed 16 characters.");
        }
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.failure("Only letters, numbers, and underscores allowed.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates a network port.
     * Rules: Must be an integer between 1024 and 65535 (non-privileged user ports).
     */
    public static ValidationResult validatePort(String portStr) {
        if (portStr == null || portStr.trim().isEmpty()) {
            return ValidationResult.failure("Port number is required.");
        }
        try {
            int port = Integer.parseInt(portStr.trim());
            if (port < 1024) {
                return ValidationResult.failure("Port must be >= 1024 (ports 0-1023 are reserved).");
            }
            if (port > 65535) {
                return ValidationResult.failure("Port cannot exceed 65535.");
            }
            return ValidationResult.success();
        } catch (NumberFormatException e) {
            return ValidationResult.failure("Port must be a valid numeric integer.");
        }
    }

    /**
     * Validates a server IP address or hostname.
     * Rules: "localhost", standard alphanumeric hostname, or valid IPv4 address (0-255 per octet).
     */
    public static ValidationResult validateHost(String hostStr) {
        if (hostStr == null || hostStr.trim().isEmpty()) {
            return ValidationResult.failure("Server address is required.");
        }
        String trimmed = hostStr.trim();
        if (trimmed.equalsIgnoreCase("localhost")) {
            return ValidationResult.success();
        }

        // If it looks like an IP address (digits and dots)
        String[] parts = trimmed.split("\\.", -1);
        boolean allNumeric = true;
        for (String part : parts) {
            if (part.isEmpty() || !part.matches("\\d+")) {
                allNumeric = false;
                break;
            }
        }

        if (allNumeric) {
            if (parts.length != 4) {
                return ValidationResult.failure("IPv4 address must contain exactly 4 octets.");
            }
            for (String part : parts) {
                try {
                    int val = Integer.parseInt(part);
                    if (val < 0 || val > 255) {
                        return ValidationResult.failure("IP octet " + val + " is out of range (0-255).");
                    }
                } catch (NumberFormatException e) {
                    return ValidationResult.failure("Invalid IP octet: " + part);
                }
            }
            return ValidationResult.success();
        }

        // Otherwise check valid RFC hostname format
        if (HOSTNAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.success();
        }

        return ValidationResult.failure("Enter a valid IPv4 address (e.g. 127.0.0.1) or hostname.");
    }

    /**
     * Value object representing the outcome of a validation check.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, "");
        }

        public static ValidationResult failure(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}
