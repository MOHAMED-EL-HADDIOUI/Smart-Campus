package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RagDocumentRepository extends JpaRepository<RagDocument, Long> {

    List<RagDocument> findByOrganizationId(Long organizationId);

    Page<RagDocument> findByOrganizationId(Long organizationId, Pageable pageable);

    List<RagDocument> findByOrganizationIdAndCollectionId(Long organizationId, Long collectionId);

    List<RagDocument> findByOrganizationIdAndStatus(Long organizationId, String status);

    Optional<RagDocument> findByOrganizationIdAndId(Long organizationId, Long id);

    @Query("SELECT d FROM RagDocument d WHERE d.organizationId = :orgId AND d.status = 'pending'")
    List<RagDocument> findPendingDocuments(@Param("orgId") Long organizationId);

    @Query("SELECT d FROM RagDocument d WHERE d.organizationId = :orgId AND d.status = 'processing'")
    List<RagDocument> findProcessingDocuments(@Param("orgId") Long organizationId);

    @Query("SELECT d FROM RagDocument d WHERE d.expiresAt IS NOT NULL AND d.expiresAt < CURRENT_TIMESTAMP")
    List<RagDocument> findExpiredDocuments();

    @Query("SELECT COUNT(d) FROM RagDocument d WHERE d.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);

    @Query("SELECT COALESCE(SUM(d.fileSize), 0) FROM RagDocument d WHERE d.organizationId = :orgId")
    Long getTotalSizeByOrganizationId(@Param("orgId") Long organizationId);

    @Query("SELECT d FROM RagDocument d WHERE d.organizationId = :orgId AND LOWER(d.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<RagDocument> searchByName(@Param("orgId") Long organizationId, @Param("query") String query);

    @Query(value = "SELECT * FROM rag_documents d WHERE d.organization_id = :orgId AND :tag = ANY(d.tags) AND d.deleted = false", nativeQuery = true)
    List<RagDocument> findByTag(@Param("orgId") Long organizationId, @Param("tag") String tag);
}
