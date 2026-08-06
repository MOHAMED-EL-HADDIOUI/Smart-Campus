package fr.smartcampus.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Enterprise AI response sanitizer.
 * Protects against XSS, HTML injection, script injection, and sensitive data disclosure.
 */
@Component
@Slf4j
public class AiResponseSanitizer {

    // Patterns to detect and remove
    private static final Pattern SCRIPT_TAG = Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern EVENT_HANDLER = Pattern.compile("\\bon\\w+\\s*=", Pattern.CASE_INSENSITIVE);
    private static final Pattern JAVASCRIPT_URL = Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE);
    private static final Pattern DATA_URL = Pattern.compile("data:text/html", Pattern.CASE_INSENSITIVE);
    private static final Pattern SVG_TAG = Pattern.compile("<svg[^>]*>.*?</svg>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern IFRAME_TAG = Pattern.compile("<iframe[^>]*>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern OBJECT_TAG = Pattern.compile("<object[^>]*>.*?</object>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern EMBED_TAG = Pattern.compile("<embed[^>]*>.*?</embed>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    // Sensitive patterns to redact
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b");
    private static final Pattern SSN_PATTERN = Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b");
    private static final Pattern CREDIT_CARD = Pattern.compile("\\b\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b");

    /**
     * Sanitize AI response for safe display.
     */
    public String sanitize(String response) {
        if (response == null || response.isEmpty()) {
            return "";
        }

        String sanitized = response;

        // Remove dangerous HTML elements
        sanitized = SCRIPT_TAG.matcher(sanitized).replaceAll("");
        sanitized = SVG_TAG.matcher(sanitized).replaceAll("");
        sanitized = IFRAME_TAG.matcher(sanitized).replaceAll("");
        sanitized = OBJECT_TAG.matcher(sanitized).replaceAll("");
        sanitized = EMBED_TAG.matcher(sanitized).replaceAll("");

        // Remove event handlers
        sanitized = EVENT_HANDLER.matcher(sanitized).replaceAll("");

        // Remove javascript: URLs
        sanitized = JAVASCRIPT_URL.matcher(sanitized).replaceAll("");

        // Remove data: URLs with HTML
        sanitized = DATA_URL.matcher(sanitized).replaceAll("");

        // Encode special characters for HTML safety
        sanitized = sanitized.replace("&", "&amp;");
        sanitized = sanitized.replace("<", "&lt;");
        sanitized = sanitized.replace(">", "&gt;");
        sanitized = sanitized.replace("\"", "&quot;");
        sanitized = sanitized.replace("'", "&#x27;");

        return sanitized;
    }

    /**
     * Sanitize response but preserve markdown formatting for AI responses.
     */
    public String sanitizeForMarkdown(String response) {
        if (response == null || response.isEmpty()) {
            return "";
        }

        String sanitized = response;

        // Remove dangerous elements but allow basic markdown
        sanitized = SCRIPT_TAG.matcher(sanitized).replaceAll("");
        sanitized = EVENT_HANDLER.matcher(sanitized).replaceAll("");
        sanitized = JAVASCRIPT_URL.matcher(sanitized).replaceAll("");

        // Allow safe HTML tags for markdown rendering
        // But encode user-controlled content within tags

        return sanitized;
    }

    /**
     * Check if response contains potentially harmful content.
     */
    public boolean containsHarmfulContent(String response) {
        if (response == null || response.isEmpty()) {
            return false;
        }

        // Check for script tags
        if (SCRIPT_TAG.matcher(response).find()) {
            log.warn("Script tag detected in AI response");
            return true;
        }

        // Check for event handlers
        if (EVENT_HANDLER.matcher(response).find()) {
            log.warn("Event handler detected in AI response");
            return true;
        }

        // Check for JavaScript URLs
        if (JAVASCRIPT_URL.matcher(response).find()) {
            log.warn("JavaScript URL detected in AI response");
            return true;
        }

        // Check for SVG injection
        if (SVG_TAG.matcher(response).find()) {
            log.warn("SVG tag detected in AI response");
            return true;
        }

        // Check for iframe injection
        if (IFRAME_TAG.matcher(response).find()) {
            log.warn("IFrame tag detected in AI response");
            return true;
        }

        return false;
    }

    /**
     * Redact sensitive information from response.
     */
    public String redactSensitiveInfo(String response) {
        if (response == null || response.isEmpty()) {
            return "";
        }

        String redacted = response;

        // Redact emails
        redacted = EMAIL_PATTERN.matcher(redacted).replaceAll("[REDACTED_EMAIL]");

        // Redact phone numbers
        redacted = PHONE_PATTERN.matcher(redacted).replaceAll("[REDACTED_PHONE]");

        // Redact SSNs
        redacted = SSN_PATTERN.matcher(redacted).replaceAll("[REDACTED_SSN]");

        // Redact credit cards
        redacted = CREDIT_CARD.matcher(redacted).replaceAll("[REDACTED_CARD]");

        return redacted;
    }
}
