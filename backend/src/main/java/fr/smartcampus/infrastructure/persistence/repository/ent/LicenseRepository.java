package fr.smartcampus.infrastructure.persistence.repository.ent;

import fr.smartcampus.domain.entity.ent.License;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseRepository extends JpaRepository<License, Long> {

    Optional<License> findByLicenseKey(String licenseKey);

    Optional<License> findByOrganizationId(Long organizationId);

    List<License> findByStatus(String status);

    @Query("SELECT l FROM License l WHERE l.organizationId = :orgId AND l.status = 'active'")
    License findActiveByOrganization(Long orgId);

    @Query("SELECT COUNT(l) FROM License l WHERE l.status = :status")
    long countByStatus(String status);

    @Query("SELECT SUM(l.usedSeats) FROM License l WHERE l.status = 'active'")
    Long getTotalUsedSeats();
}
