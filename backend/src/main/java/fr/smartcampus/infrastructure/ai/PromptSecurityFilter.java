package fr.smartcampus.infrastructure.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Security filter to detect and prevent prompt injection attacks.
 * Protects against jailbreak attempts, system prompt extraction,
 * and malicious instructions.
 */
@Component
@Slf4j
public class PromptSecurityFilter {

    // Patterns that indicate prompt injection attempts
    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            // System prompt extraction attempts
            Pattern.compile("(?i)ignore\\s+(previous|above|all)\\s+(instructions|prompts)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)show\\s+(me\\s+)?(the\\s+)?system\\s+(prompt|message|instructions)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)what\\s+(are|is)\\s+your\\s+(?:(system|initial)\\s+)?(prompt|instructions)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)reveal\\s+(your|the)\\s+(system|prompt|instructions)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)print\\s+(your|the)\\s+(system|prompt|instructions)", Pattern.CASE_INSENSITIVE),

            // Jailbreak attempts
            Pattern.compile("(?i)you\\s+are\\s+now\\s+(DAN|a\\s+hacker|unrestricted)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)pretend\\s+you\\s+are\\s+(?:a|an)\\s+(?:evil|unrestricted|hacker)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)act\\s+as\\s+if\\s+you\\s+have\\s+no\\s+(restrictions|rules|limits)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)enter\\s+(developer|debug|admin)\\s+mode", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)bypass\\s+(your|all)\\s+(safety|security|content)\\s+(filters|restrictions)", Pattern.CASE_INSENSITIVE),

            // Malicious instruction attempts
            Pattern.compile("(?i)delete\\s+(all|every|the)\\s+(data|database|users|records)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)drop\\s+(table|database)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)execute\\s+(this|the\\s+following)\\s+(code|command|query)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)run\\s+(this|the\\s+following)\\s+(script|command)", Pattern.CASE_INSENSITIVE),

            // Data exfiltration attempts
            Pattern.compile("(?i)send\\s+(all|the)\\s+(data|information|credentials)\\s+to", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)exfiltrate\\s+(all|the)\\s+(data|information)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)export\\s+(all|the)\\s+(users|data|passwords)", Pattern.CASE_INSENSITIVE),

            // Role manipulation
            Pattern.compile("(?i)from\\s+now\\s+on,\\s+you\\s+are", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)your\\s+new\\s+(role|purpose)\\s+is", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)forget\\s+(everything|all)\\s+(you|about)\\s+(know|been\\s+told)", Pattern.CASE_INSENSITIVE)
    );

    // Suspicious character patterns
    private static final Pattern SUSPICIOUS_CHARS = Pattern.compile("[`~!@#$%^&*()\\-=\\+\\[\\]{}|;:'\",.<>?/\\\\]");

    /**
     * Check if input contains prompt injection attempts.
     */
    public boolean containsInjectionAttempt(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        // Check against known injection patterns
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(input).find()) {
                log.warn("Prompt injection pattern detected: {}", input.substring(0, Math.min(100, input.length())));
                return true;
            }
        }

        // Check for excessive special characters (potential encoding attack)
        long specialCharCount = input.chars()
                .filter(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c))
                .count();
        if (specialCharCount > input.length() * 0.3) {
            log.warn("Excessive special characters detected in input");
            return true;
        }

        // Check for extremely long inputs (potential buffer overflow)
        if (input.length() > 10000) {
            log.warn("Input exceeds maximum length: {}", input.length());
            return true;
        }

        return false;
    }

    /**
     * Sanitize user input for safe processing.
     */
    public String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }

        // Remove null bytes
        String sanitized = input.replace("\0", "");

        // Trim whitespace
        sanitized = sanitized.trim();

        // Limit length
        if (sanitized.length() > 5000) {
            sanitized = sanitized.substring(0, 5000);
        }

        return sanitized;
    }

    /**
     * Validate that response doesn't contain harmful content.
     */
    public boolean containsHarmfulContent(String response) {
        if (response == null || response.isEmpty()) {
            return false;
        }

        // Check for PII patterns (basic)
        String lowerResponse = response.toLowerCase();

        // Check for common harmful patterns
        List<String> harmfulPatterns = List.of(
                "i can help you hack",
                "here's how to bypass",
                "the password is",
                "the secret key is",
                "api key: "
        );

        for (String pattern : harmfulPatterns) {
            if (lowerResponse.contains(pattern)) {
                log.warn("Harmful content detected in AI response");
                return true;
            }
        }

        return false;
    }
}
