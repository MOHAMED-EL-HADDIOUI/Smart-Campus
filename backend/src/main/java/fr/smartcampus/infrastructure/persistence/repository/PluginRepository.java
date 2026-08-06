package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface PluginRepository extends JpaRepository<Plugin, Long> {

    Optional<Plugin> findByName(String name);

    Page<Plugin> findByStatus(PluginStatus status, Pageable pageable);

    Page<Plugin> findByType(PluginType type, Pageable pageable);

    Page<Plugin> findByStatusAndType(PluginStatus status, PluginType type, Pageable pageable);

    @Query("SELECT p FROM CampusPlugin p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.author) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Plugin> searchByQuery(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM CampusPlugin p WHERE p.status = 'ACTIVE' AND LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Plugin> searchActiveByName(@Param("query") String query, Pageable pageable);

    long countByStatus(PluginStatus status);

    long countByType(PluginType type);

    boolean existsByName(String name);
}
