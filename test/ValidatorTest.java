package test;

import com.guessquest.util.Validator;

/**
 * Lightweight verification harness for input validation rules.
 * Runs standalone without external test runners.
 */
public class ValidatorTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running Validator unit verifications...");

        // 1. Username tests
        assertValid(Validator.validateUsername("Player_294"), "Valid handle");
        assertValid(Validator.validateUsername("Alex_99"), "Valid handle");
        assertInvalid(Validator.validateUsername("ab"), "Too short");
        assertInvalid(Validator.validateUsername("this_handle_is_way_too_long"), "Too long");
        assertInvalid(Validator.validateUsername("user name"), "Contains space");
        assertInvalid(Validator.validateUsername("user!@#"), "Invalid symbols");

        // 2. Port tests
        assertValid(Validator.validatePort("5294"), "Default port 5294");
        assertValid(Validator.validatePort("1024"), "Min non-privileged port");
        assertValid(Validator.validatePort("65535"), "Max valid port");
        assertInvalid(Validator.validatePort("80"), "Reserved port (< 1024)");
        assertInvalid(Validator.validatePort("70000"), "Out of range port");
        assertInvalid(Validator.validatePort("abc"), "Non-numeric port");

        // 3. Host tests
        assertValid(Validator.validateHost("localhost"), "Localhost");
        assertValid(Validator.validateHost("127.0.0.1"), "IPv4 loopback");
        assertValid(Validator.validateHost("192.168.1.10"), "IPv4 LAN");
        assertInvalid(Validator.validateHost("999.999.999.999"), "Invalid IPv4 octets");
        assertInvalid(Validator.validateHost(""), "Empty host");

        System.out.println("[Test] All Validator tests passed successfully!");
    }

    private static void assertValid(Validator.ValidationResult result, String scenario) {
        if (!result.isValid()) {
            throw new AssertionError("Expected VALID for scenario: " + scenario + " but got: " + result.getMessage());
        }
    }

    private static void assertInvalid(Validator.ValidationResult result, String scenario) {
        if (result.isValid()) {
            throw new AssertionError("Expected INVALID for scenario: " + scenario);
        }
    }
}
