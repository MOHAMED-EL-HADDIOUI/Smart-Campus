package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.WorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {

    List<WorkflowStep> findByWorkflowIdOrderByStepOrderAsc(Long workflowId);

    void deleteByWorkflowId(Long workflowId);
}
