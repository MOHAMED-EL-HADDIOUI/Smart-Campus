package fr.smartcampus.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
@Slf4j
public class PasswordPolicy {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;
    private static final int MIN_UPPERCASE = 1;
    private static final int MIN_LOWERCASE = 1;
    private static final int MIN_DIGITS = 1;
    private static final int MIN_SPECIAL = 1;

    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    // Common weak passwords to reject
    private static final List<String> COMMON_PASSWORDS = List.of(
            "password", "123456", "12345678", "qwerty", "abc123",
            "monkey", "master", "dragon", "login", "princess",
            "football", "shadow", "sunshine", "trustno1", "iloveyou",
            "batman", "access", "hello", "charlie", "donald",
            "password1", "admin", "admin123", "letmein", "welcome"
    );

    public PasswordValidationResult validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            return new PasswordValidationResult(false, List.of("Password is required"));
        }

        if (password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters long");
        }

        if (password.length() > MAX_LENGTH) {
            errors.add("Password must not exceed " + MAX_LENGTH + " characters");
        }

        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least " + MIN_UPPERCASE + " uppercase letter(s)");
        }

        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least " + MIN_LOWERCASE + " lowercase letter(s)");
        }

        if (!DIGIT_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least " + MIN_DIGITS + " digit(s)");
        }

        if (!SPECIAL_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least " + MIN_SPECIAL + " special character(s)");
        }

        if (COMMON_PASSWORDS.contains(password.toLowerCase())) {
            errors.add("Password is too common. Please choose a stronger password");
        }

        // Check for sequential characters
        if (hasSequentialChars(password, 3)) {
            errors.add("Password must not contain 3+ sequential characters (e.g., 'abc', '123')");
        }

        // Check for repeated characters
        if (hasRepeatedChars(password, 3)) {
            errors.add("Password must not contain 3+ repeated characters (e.g., 'aaa')");
        }

        boolean valid = errors.isEmpty();
        if (!valid) {
            log.warn("Password validation failed with {} error(s)", errors.size());
        }

        return new PasswordValidationResult(valid, errors);
    }

    public boolean isValid(String password) {
        return validate(password).isValid();
    }

    private boolean hasSequentialChars(String password, int threshold) {
        for (int i = 0; i <= password.length() - threshold; i++) {
            boolean sequential = true;
            for (int j = 1; j < threshold; j++) {
                if (password.charAt(i + j) != password.charAt(i + j - 1) + 1) {
                    sequential = false;
                    break;
                }
            }
            if (sequential) return true;
        }
        return false;
    }

    private boolean hasRepeatedChars(String password, int threshold) {
        for (int i = 0; i <= password.length() - threshold; i++) {
            boolean repeated = true;
            for (int j = 1; j < threshold; j++) {
                if (password.charAt(i + j) != password.charAt(i)) {
                    repeated = false;
                    break;
                }
            }
            if (repeated) return true;
        }
        return false;
    }

    public record PasswordValidationResult(boolean isValid, List<String> errors) {}
}
