package fr.smartcampus.infrastructure.persistence.repository.rag;

import fr.smartcampus.domain.entity.rag.RagCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RagCollectionRepository extends JpaRepository<RagCollection, Long> {

    List<RagCollection> findByOrganizationId(Long organizationId);

    Optional<RagCollection> findByOrganizationIdAndId(Long organizationId, Long id);

    List<RagCollection> findByParentId(Long parentId);

    @Query("SELECT c FROM RagCollection c WHERE c.organizationId = :orgId AND c.parentId IS NULL")
    List<RagCollection> findRootCollections(@Param("orgId") Long organizationId);

    @Query("SELECT c FROM RagCollection c WHERE c.organizationId = :orgId AND c.visibility = 'organization'")
    List<RagCollection> findOrganizationVisible(@Param("orgId") Long organizationId);

    @Query("SELECT c FROM RagCollection c WHERE c.organizationId = :orgId AND LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<RagCollection> searchByName(@Param("orgId") Long organizationId, @Param("query") String query);
}
