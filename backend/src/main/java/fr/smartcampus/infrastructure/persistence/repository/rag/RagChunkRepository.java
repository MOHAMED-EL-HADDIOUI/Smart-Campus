package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RagChunkRepository extends JpaRepository<RagChunk, Long> {

    List<RagChunk> findByDocumentId(Long documentId);

    List<RagChunk> findByOrganizationId(Long organizationId);

    Optional<RagChunk> findByDocumentIdAndChunkIndex(Long documentId, Integer chunkIndex);

    @Query("SELECT c FROM RagChunk c WHERE c.documentId = :docId ORDER BY c.chunkIndex")
    List<RagChunk> findByDocumentIdOrderByIndex(@Param("docId") Long documentId);

    @Query("SELECT c FROM RagChunk c WHERE c.contentHash = :hash AND c.organizationId = :orgId")
    List<RagChunk> findByContentHash(@Param("hash") String hash, @Param("orgId") Long organizationId);

    @Query("SELECT COUNT(c) FROM RagChunk c WHERE c.documentId = :docId")
    long countByDocumentId(@Param("docId") Long documentId);

    @Query("SELECT COUNT(c) FROM RagChunk c WHERE c.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);

    void deleteByDocumentId(Long documentId);
}
