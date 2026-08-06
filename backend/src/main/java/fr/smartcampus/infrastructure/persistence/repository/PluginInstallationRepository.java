package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.PluginInstallation;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface PluginInstallationRepository extends JpaRepository<PluginInstallation, Long> {

    List<PluginInstallation> findByTenantId(Long tenantId);

    Page<PluginInstallation> findByTenantId(Long tenantId, Pageable pageable);

    Optional<PluginInstallation> findByPluginIdAndTenantId(Long pluginId, Long tenantId);

    boolean existsByPluginIdAndTenantId(Long pluginId, Long tenantId);

    long countByPluginId(Long pluginId);

    long countByTenantId(Long tenantId);

    @Query("SELECT pi FROM CampusPluginInstallation pi WHERE pi.tenantId = :tenantId AND pi.enabled = true")
    List<PluginInstallation> findActiveInstallationsByTenantId(@Param("tenantId") Long tenantId);

    @Query("SELECT pi FROM CampusPluginInstallation pi WHERE pi.pluginId = :pluginId AND pi.enabled = true")
    List<PluginInstallation> findActiveInstallationsByPluginId(@Param("pluginId") Long pluginId);
}
