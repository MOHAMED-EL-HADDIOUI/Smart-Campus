package fr.smartcampus.infrastructure.persistence.repository.mkt;

import fr.smartcampus.domain.entity.mkt.PluginInstallation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("mktPluginInstallationRepository")
public interface MktPluginInstallationRepository extends JpaRepository<PluginInstallation, Long> {

    List<PluginInstallation> findByOrganizationId(Long organizationId);

    Optional<PluginInstallation> findByOrganizationIdAndPluginId(Long organizationId, Long pluginId);

    @Query("SELECT i FROM PluginInstallation i WHERE i.organizationId = :orgId AND i.status = 'active'")
    List<PluginInstallation> findActiveByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(i) FROM PluginInstallation i WHERE i.organizationId = :orgId AND i.status = 'active'")
    long countActiveByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(i) FROM PluginInstallation i WHERE i.status = 'active'")
    long countActive();
}
