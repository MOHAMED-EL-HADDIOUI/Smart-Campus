package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagSearchLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RagSearchLogRepository extends JpaRepository<RagSearchLog, Long> {

    Page<RagSearchLog> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId, Pageable pageable);

    List<RagSearchLog> findByOrganizationIdAndUserId(Long organizationId, Long userId);

    @Query("SELECT s FROM RagSearchLog s WHERE s.organizationId = :orgId AND s.createdAt >= :since")
    List<RagSearchLog> findByOrganizationIdSince(@Param("orgId") Long organizationId, @Param("since") LocalDateTime since);

    @Query("SELECT AVG(s.latencyMs) FROM RagSearchLog s WHERE s.organizationId = :orgId")
    Double getAverageLatency(@Param("orgId") Long organizationId);

    @Query("SELECT AVG(s.resultsCount) FROM RagSearchLog s WHERE s.organizationId = :orgId")
    Double getAverageResultsCount(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(s) FROM RagSearchLog s WHERE s.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);
}
