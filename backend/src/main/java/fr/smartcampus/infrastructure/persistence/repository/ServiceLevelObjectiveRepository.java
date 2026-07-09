package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ServiceLevelObjective;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceLevelObjectiveRepository extends JpaRepository<ServiceLevelObjective, Long> {

    Page<ServiceLevelObjective> findAllByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    List<ServiceLevelObjective> findBySliId(Long sliId);

    @Query("SELECT slo FROM ServiceLevelObjective slo WHERE slo.errorBudget < :threshold AND slo.deleted = false")
    List<ServiceLevelObjective> findBudgetExhausted(@Param("threshold") Double threshold);

    @Query("SELECT COUNT(slo) FROM ServiceLevelObjective slo WHERE slo.deleted = false")
    long countActive();
}
