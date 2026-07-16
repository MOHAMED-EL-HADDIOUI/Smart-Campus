package fr.smartcampus.infrastructure.persistence.repository.ent;

import fr.smartcampus.domain.entity.ent.FeatureFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

    Optional<FeatureFlag> findByKey(String key);

    List<FeatureFlag> findByFlagType(String flagType);

    @Query("SELECT f FROM FeatureFlag f WHERE f.isEnabled = true")
    List<FeatureFlag> findAllEnabled();

    @Query("SELECT f FROM FeatureFlag f WHERE f.flagType = 'global' AND f.isEnabled = true")
    List<FeatureFlag> findGlobalEnabled();

    @Query("SELECT f FROM FeatureFlag f WHERE f.flagType = 'tenant' AND f.tenantId = :tenantId AND f.isEnabled = true")
    List<FeatureFlag> findTenantEnabled(Long tenantId);

    boolean existsByKey(String key);
}
