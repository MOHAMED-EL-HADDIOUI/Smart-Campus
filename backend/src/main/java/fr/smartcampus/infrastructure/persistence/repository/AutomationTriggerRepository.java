package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AutomationTrigger;
import fr.smartcampus.shared.enums.TriggerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AutomationTriggerRepository extends JpaRepository<AutomationTrigger, Long> {

    List<AutomationTrigger> findByWorkflowId(Long workflowId);

    List<AutomationTrigger> findByType(TriggerType type);
}
