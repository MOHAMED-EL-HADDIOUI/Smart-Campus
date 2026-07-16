package fr.smartcampus.infrastructure.persistence.repository.cs;

import fr.smartcampus.domain.entity.cs.CustomerHealthScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerHealthScoreRepository extends JpaRepository<CustomerHealthScore, Long> {

    Optional<CustomerHealthScore> findByOrganizationId(Long organizationId);

    List<CustomerHealthScore> findByRiskLevel(String riskLevel);

    @Query("SELECT h FROM CustomerHealthScore h WHERE h.healthScore < :threshold")
    List<CustomerHealthScore> findBelowThreshold(@Param("threshold") int threshold);

    @Query("SELECT AVG(h.healthScore) FROM CustomerHealthScore h")
    Double getAverageHealthScore();

    @Query("SELECT COUNT(h) FROM CustomerHealthScore h WHERE h.riskLevel = :level")
    long countByRiskLevel(@Param("level") String level);
}
