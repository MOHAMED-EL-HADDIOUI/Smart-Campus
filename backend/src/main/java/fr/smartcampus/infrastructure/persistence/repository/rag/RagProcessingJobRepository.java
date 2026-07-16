package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagProcessingJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RagProcessingJobRepository extends JpaRepository<RagProcessingJob, Long> {

    List<RagProcessingJob> findByOrganizationId(Long organizationId);

    List<RagProcessingJob> findByDocumentId(Long documentId);

    List<RagProcessingJob> findByStatus(String status);

    @Query("SELECT j FROM RagProcessingJob j WHERE j.organizationId = :orgId AND j.status = :status")
    List<RagProcessingJob> findByOrganizationIdAndStatus(@Param("orgId") Long organizationId, @Param("status") String status);

    @Query("SELECT j FROM RagProcessingJob j WHERE j.status IN ('pending', 'running') ORDER BY j.createdAt")
    List<RagProcessingJob> findPendingJobs();

    @Query("SELECT COUNT(j) FROM RagProcessingJob j WHERE j.organizationId = :orgId AND j.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") Long organizationId, @Param("status") String status);

    @Query("SELECT j FROM RagProcessingJob j WHERE j.documentId = :docId AND j.status = 'running'")
    List<RagProcessingJob> findRunningJobsByDocument(@Param("docId") Long documentId);
}
