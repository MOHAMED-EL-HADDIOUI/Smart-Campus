package fr.smartcampus.infrastructure.persistence.repository.mkt;

import fr.smartcampus.domain.entity.mkt.Plugin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("mktPluginRepository")
public interface MktPluginRepository extends JpaRepository<Plugin, Long> {

    Optional<Plugin> findBySlug(String slug);

    Page<Plugin> findByStatus(String status, Pageable pageable);

    List<Plugin> findByCategory(String category);

    List<Plugin> findByDeveloperId(Long developerId);

    @Query("SELECT p FROM Plugin p WHERE p.status = 'published' AND p.isFeatured = true")
    List<Plugin> findFeatured();

    @Query("SELECT p FROM Plugin p WHERE p.status = 'published' ORDER BY p.installCount DESC")
    List<Plugin> findPopular();

    @Query("SELECT p FROM Plugin p WHERE p.status = 'published' ORDER BY p.ratingAvg DESC")
    List<Plugin> findTopRated();

    @Query("SELECT p FROM Plugin p WHERE p.status = 'published' AND LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Plugin> searchByName(@Param("query") String query);

    @Query("SELECT COUNT(p) FROM Plugin p WHERE p.status = 'published'")
    long countPublished();

    @Query("SELECT SUM(p.installCount) FROM Plugin p WHERE p.status = 'published'")
    Long getTotalInstalls();
}
