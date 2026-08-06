package fr.smartcampus.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Advanced security configuration for enterprise hardening.
 */
@Configuration
@EnableScheduling
public class AdvancedSecurityConfig {

    @Bean
    public SessionManager sessionManager() {
        return new SessionManager();
    }

    @Bean
    public BruteForceProtection bruteForceProtection() {
        return new BruteForceProtection();
    }

    @Bean
    public DeviceFingerprintService deviceFingerprintService() {
        return new DeviceFingerprintService();
    }
}
