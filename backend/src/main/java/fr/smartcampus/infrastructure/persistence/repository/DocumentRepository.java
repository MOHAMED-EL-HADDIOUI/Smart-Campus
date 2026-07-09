package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Document;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface DocumentRepository extends JpaRepository<Document, Long> {

    Page<Document> findByKnowledgeBaseId(Long knowledgeBaseId, Pageable pageable);

    List<Document> findByKnowledgeBaseIdAndIsIndexedTrue(Long knowledgeBaseId);

    long countByKnowledgeBaseId(Long knowledgeBaseId);

    void deleteByKnowledgeBaseId(Long knowledgeBaseId);
}
