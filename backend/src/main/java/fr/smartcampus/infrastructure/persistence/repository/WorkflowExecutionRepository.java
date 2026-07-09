package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.WorkflowExecution;
import fr.smartcampus.shared.enums.WorkflowExecutionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, Long> {

    Page<WorkflowExecution> findByWorkflowId(Long workflowId, Pageable pageable);

    Page<WorkflowExecution> findByStatus(WorkflowExecutionStatus status, Pageable pageable);

    long countByWorkflowIdAndStatus(Long workflowId, WorkflowExecutionStatus status);
}
