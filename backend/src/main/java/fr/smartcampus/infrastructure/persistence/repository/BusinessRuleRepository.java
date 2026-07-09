package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.BusinessRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessRuleRepository extends JpaRepository<BusinessRule, Long> {

    List<BusinessRule> findByEnabledTrueOrderByPriorityDesc();

    Page<BusinessRule> findByNameContainingIgnoreCase(String name, Pageable pageable);

    long countByEnabled(boolean enabled);
}
