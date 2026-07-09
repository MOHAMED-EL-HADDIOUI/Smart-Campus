package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ApiKey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyHashAndIsActiveTrue(String keyHash);

    List<ApiKey> findByUserIdAndIsActiveTrue(Long userId);

    Page<ApiKey> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT a FROM ApiKey a WHERE a.isActive = true AND a.expiresAt IS NOT NULL AND a.expiresAt < :now")
    List<ApiKey> findExpiredActiveKeys(@Param("now") LocalDateTime now);

    long countByUserIdAndIsActiveTrue(Long userId);
}
