package fr.smartcampus.infrastructure.persistence.repository.ops;

import fr.smartcampus.domain.entity.ops.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    List<AlertRule> findByEnabledTrue();

    List<AlertRule> findByService(String service);

    @Query("SELECT a FROM AlertRule a WHERE a.enabled = true AND (a.service = :service OR a.service IS NULL)")
    List<AlertRule> findActiveByService(String service);
}
