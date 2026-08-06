package fr.smartcampus.infrastructure.persistence.repository.ent;

import fr.smartcampus.domain.entity.ent.TenantConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantConfigRepository extends JpaRepository<TenantConfig, Long> {

    List<TenantConfig> findByOrganizationId(Long organizationId);

    Optional<TenantConfig> findByOrganizationIdAndConfigKey(Long organizationId, String configKey);

    @Query("SELECT c FROM TenantConfig c WHERE c.organizationId = :orgId AND c.isSensitive = false")
    List<TenantConfig> findNonSensitiveByOrganization(Long orgId);
}
