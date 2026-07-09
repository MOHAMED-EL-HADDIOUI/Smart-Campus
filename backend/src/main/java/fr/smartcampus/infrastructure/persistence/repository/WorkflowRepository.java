package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Workflow;
import fr.smartcampus.shared.enums.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Page<Workflow> findByStatus(WorkflowStatus status, Pageable pageable);

    List<Workflow> findByStatus(WorkflowStatus status);

    Page<Workflow> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
