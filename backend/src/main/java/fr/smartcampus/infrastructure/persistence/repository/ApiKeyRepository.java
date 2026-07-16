package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyHash(String keyHash);

    List<ApiKey> findByOrganizationId(Long organizationId);

    @Query("SELECT k FROM ApiKey k WHERE k.organizationId = :orgId AND k.isActive = true")
    List<ApiKey> findActiveByOrganizationId(@Param("orgId") Long organizationId);

    boolean existsByKeyHash(String keyHash);

    @Query("SELECT k FROM ApiKey k WHERE k.keyPrefix = :prefix AND k.organizationId = :orgId")
    Optional<ApiKey> findByPrefixAndOrganizationId(@Param("prefix") String prefix, @Param("orgId") Long organizationId);
}
