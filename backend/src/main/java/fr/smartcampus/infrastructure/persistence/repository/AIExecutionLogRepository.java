package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AIExecutionLog;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface AIExecutionLogRepository extends JpaRepository<AIExecutionLog, Long> {

    Page<AIExecutionLog> findByEntityIdAndEntityType(Long entityId, String entityType, Pageable pageable);

    Page<AIExecutionLog> findByTenantId(Long tenantId, Pageable pageable);

    List<AIExecutionLog> findByExecutionTypeAndCreatedAtBetween(
            String executionType, LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(l.cost) FROM AIExecutionLog l WHERE l.tenantId = :tenantId " +
            "AND l.createdAt BETWEEN :start AND :end")
    Double sumCostByTenantAndDateRange(
            @Param("tenantId") Long tenantId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT SUM(l.tokensUsed) FROM AIExecutionLog l WHERE l.tenantId = :tenantId " +
            "AND l.createdAt BETWEEN :start AND :end")
    Long sumTokensByTenantAndDateRange(
            @Param("tenantId") Long tenantId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    long countBySuccessTrueAndCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    long countBySuccessFalseAndCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
