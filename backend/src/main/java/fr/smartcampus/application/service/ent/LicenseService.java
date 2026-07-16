package fr.smartcampus.application.service.ent;

import fr.smartcampus.domain.entity.ent.License;
import fr.smartcampus.infrastructure.persistence.repository.ent.LicenseRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LicenseService {

    private final LicenseRepository licenseRepository;

    public License createLicense(Long organizationId, String licenseType,
                                  Map<String, Object> features, Map<String, Object> limits,
                                  Integer maxSeats, int validityDays) {
        // Check if organization already has an active license
        License existing = licenseRepository.findActiveByOrganization(organizationId);
        if (existing != null) {
            throw new BadRequestException("Organization already has an active license");
        }

        String licenseKey = generateLicenseKey();

        License license = License.builder()
                .licenseKey(licenseKey)
                .organizationId(organizationId)
                .licenseType(licenseType)
                .status(License.STATUS_ACTIVE)
                .features(features)
                .limits(limits)
                .validFrom(LocalDateTime.now())
                .validUntil(LocalDateTime.now().plusDays(validityDays))
                .maxSeats(maxSeats)
                .build();

        License saved = licenseRepository.save(license);
        log.info("License created: {} for organization {}", licenseKey, organizationId);
        return saved;
    }

    @Transactional(readOnly = true)
    public License getLicense(Long id) {
        return licenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("License", id));
    }

    @Transactional(readOnly = true)
    public License getLicenseByKey(String licenseKey) {
        return licenseRepository.findByLicenseKey(licenseKey)
                .orElseThrow(() -> new ResourceNotFoundException("License", "key", licenseKey));
    }

    @Transactional(readOnly = true)
    public License getLicenseByOrganization(Long organizationId) {
        return licenseRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("License", "organizationId", organizationId));
    }

    @Transactional(readOnly = true)
    public boolean validateLicense(Long organizationId) {
        License license = licenseRepository.findByOrganizationId(organizationId).orElse(null);
        return license != null && license.isValid();
    }

    @Transactional(readOnly = true)
    public boolean hasFeature(Long organizationId, String feature) {
        License license = licenseRepository.findByOrganizationId(organizationId).orElse(null);
        if (license == null || !license.isValid()) return false;
        return license.hasFeature(feature);
    }

    public License assignSeat(Long licenseId) {
        License license = getLicense(licenseId);
        if (!license.hasSeatsAvailable()) {
            throw new BadRequestException("No seats available");
        }
        license.assignSeat();
        return licenseRepository.save(license);
    }

    public License releaseSeat(Long licenseId) {
        License license = getLicense(licenseId);
        license.releaseSeat();
        return licenseRepository.save(license);
    }

    public License updateLicense(Long licenseId, Map<String, Object> updates) {
        License license = getLicense(licenseId);

        if (updates.containsKey("features")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> features = (Map<String, Object>) updates.get("features");
            license.setFeatures(features);
        }
        if (updates.containsKey("limits")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> limits = (Map<String, Object>) updates.get("limits");
            license.setLimits(limits);
        }
        if (updates.containsKey("maxSeats")) {
            license.setMaxSeats((Integer) updates.get("maxSeats"));
        }

        return licenseRepository.save(license);
    }

    public void revokeLicense(Long licenseId) {
        License license = getLicense(licenseId);
        license.setStatus(License.STATUS_REVOKED);
        licenseRepository.save(license);
        log.info("License {} revoked", license.getLicenseKey());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLicenseStats() {
        long active = licenseRepository.countByStatus(License.STATUS_ACTIVE);
        long expired = licenseRepository.countByStatus(License.STATUS_EXPIRED);
        Long totalSeats = licenseRepository.getTotalUsedSeats();

        return Map.of(
                "active", active,
                "expired", expired,
                "totalUsedSeats", totalSeats != null ? totalSeats : 0L
        );
    }

    private String generateLicenseKey() {
        return "SC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
