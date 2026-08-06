package fr.smartcampus.infrastructure.persistence.repository.cs;

import fr.smartcampus.domain.entity.cs.KnowledgeArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    Optional<KnowledgeArticle> findBySlug(String slug);

    Page<KnowledgeArticle> findByStatus(String status, Pageable pageable);

    List<KnowledgeArticle> findByCategoryId(Long categoryId);

    @Query("SELECT a FROM KnowledgeArticle a WHERE a.status = 'published' AND LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<KnowledgeArticle> searchByTitle(@Param("query") String query);

    @Query(value = "SELECT * FROM cs_knowledge_articles a WHERE a.status = 'published' AND :tag = ANY(a.tags) AND a.deleted = false", nativeQuery = true)
    List<KnowledgeArticle> findByTag(@Param("tag") String tag);

    @Query("SELECT a FROM KnowledgeArticle a WHERE a.status = 'published' ORDER BY a.viewCount DESC")
    List<KnowledgeArticle> findPopular();

    @Query("SELECT a FROM KnowledgeArticle a WHERE a.status = 'published' AND a.helpfulCount > a.notHelpfulCount ORDER BY a.helpfulCount DESC")
    List<KnowledgeArticle> findMostHelpful();

    @Query("SELECT COUNT(a) FROM KnowledgeArticle a WHERE a.status = 'published'")
    long countPublished();

    @Query("SELECT SUM(a.viewCount) FROM KnowledgeArticle a WHERE a.status = 'published'")
    Long getTotalViews();
}
