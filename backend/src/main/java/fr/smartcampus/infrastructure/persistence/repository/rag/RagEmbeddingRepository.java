package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RagEmbeddingRepository extends JpaRepository<RagEmbedding, Long> {

    Optional<RagEmbedding> findByChunkIdAndModel(Long chunkId, String model);

    List<RagEmbedding> findByOrganizationId(Long organizationId);

    List<RagEmbedding> findByChunkIdIn(List<Long> chunkIds);

    @Query("SELECT e FROM RagEmbedding e WHERE e.organizationId = :orgId AND e.model = :model")
    List<RagEmbedding> findByOrganizationIdAndModel(@Param("orgId") Long organizationId, @Param("model") String model);

    @Query("SELECT COUNT(e) FROM RagEmbedding e WHERE e.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);

    @Query("SELECT e FROM RagEmbedding e WHERE e.chunkId IN :chunkIds AND e.model = :model")
    List<RagEmbedding> findByChunkIdsAndModel(@Param("chunkIds") List<Long> chunkIds, @Param("model") String model);
}
