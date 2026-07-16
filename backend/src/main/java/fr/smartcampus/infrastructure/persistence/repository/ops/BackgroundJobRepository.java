package fr.smartcampus.infrastructure.persistence.repository.ops;

import fr.smartcampus.domain.entity.ops.BackgroundJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BackgroundJobRepository extends JpaRepository<BackgroundJob, Long> {

    List<BackgroundJob> findByStatus(String status);

    List<BackgroundJob> findByJobType(String jobType);

    @Query("SELECT j FROM BackgroundJob j WHERE j.status = 'pending' ORDER BY j.priority DESC, j.createdAt ASC")
    List<BackgroundJob> findPendingJobs();

    @Query("SELECT j FROM BackgroundJob j WHERE j.status = 'failed' AND j.retryCount < j.maxRetries")
    List<BackgroundJob> findRetryableJobs();

    @Query("SELECT j FROM BackgroundJob j WHERE j.status = 'running' AND j.startedAt < :timeout")
    List<BackgroundJob> findStuckJobs(@Param("timeout") LocalDateTime timeout);

    @Query("SELECT COUNT(j) FROM BackgroundJob j WHERE j.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT j.jobType, COUNT(j) FROM BackgroundJob j WHERE j.createdAt >= :since GROUP BY j.jobType")
    List<Object[]> countByTypeSince(@Param("since") LocalDateTime since);
}
