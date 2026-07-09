package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ExportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExportJobRepository extends JpaRepository<ExportJob, Long> {

    Optional<ExportJob> findByJobId(String jobId);

    List<ExportJob> findByUserIdAndStatus(Long userId, ExportJob.ExportStatus status);

    List<ExportJob> findByUserIdOrderByCreatedAtDesc(Long userId);
}
