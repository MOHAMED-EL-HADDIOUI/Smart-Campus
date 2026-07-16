package fr.smartcampus.application.service.cs;

import fr.smartcampus.domain.entity.cs.KnowledgeArticle;
import fr.smartcampus.infrastructure.persistence.repository.cs.KnowledgeArticleRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class KnowledgeBaseService {

    private final KnowledgeArticleRepository articleRepository;

    public KnowledgeArticle createArticle(String title, String content, Long categoryId,
                                            String[] tags, Long authorId) {
        String slug = generateSlug(title);

        KnowledgeArticle article = KnowledgeArticle.builder()
                .title(title)
                .slug(slug)
                .content(content)
                .categoryId(categoryId)
                .tags(tags != null ? tags : new String[0])
                .authorId(authorId)
                .status(KnowledgeArticle.STATUS_DRAFT)
                .build();

        return articleRepository.save(article);
    }

    @Transactional(readOnly = true)
    public KnowledgeArticle getArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));
    }

    @Transactional(readOnly = true)
    public KnowledgeArticle getArticleBySlug(String slug) {
        return articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "slug", slug));
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeArticle> getPublishedArticles(Pageable pageable) {
        return articleRepository.findByStatus(KnowledgeArticle.STATUS_PUBLISHED, pageable);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeArticle> searchArticles(String query) {
        return articleRepository.searchByTitle(query);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeArticle> getArticlesByTag(String tag) {
        return articleRepository.findByTag(tag);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeArticle> getPopularArticles() {
        return articleRepository.findPopular();
    }

    public KnowledgeArticle publishArticle(Long id) {
        KnowledgeArticle article = getArticle(id);
        article.publish();
        return articleRepository.save(article);
    }

    public KnowledgeArticle updateArticle(Long id, String title, String content, String[] tags) {
        KnowledgeArticle article = getArticle(id);

        if (title != null) article.setTitle(title);
        if (content != null) article.setContent(content);
        if (tags != null) article.setTags(tags);

        return articleRepository.save(article);
    }

    public void deleteArticle(Long id) {
        KnowledgeArticle article = getArticle(id);
        articleRepository.delete(article);
        log.info("Article {} deleted", id);
    }

    public void incrementViews(Long id) {
        KnowledgeArticle article = getArticle(id);
        article.incrementViews();
        articleRepository.save(article);
    }

    public void markHelpful(Long id, boolean helpful) {
        KnowledgeArticle article = getArticle(id);
        if (helpful) {
            article.markHelpful();
        } else {
            article.markNotHelpful();
        }
        articleRepository.save(article);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getKnowledgeBaseStats() {
        long published = articleRepository.countPublished();
        Long totalViews = articleRepository.getTotalViews();
        List<KnowledgeArticle> popular = articleRepository.findPopular();

        return Map.of(
                "publishedArticles", published,
                "totalViews", totalViews != null ? totalViews : 0L,
                "topArticles", popular.stream().limit(5).toList()
        );
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
