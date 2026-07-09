package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.shared.enums.IntegrationStatus;
import fr.smartcampus.shared.enums.IntegrationType;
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
public interface IntegrationRepository extends JpaRepository<Integration, Long> {

    Optional<Integration> findByName(String name);

    Page<Integration> findByStatus(IntegrationStatus status, Pageable pageable);

    Page<Integration> findByType(IntegrationType type, Pageable pageable);

    Page<Integration> findByStatusAndType(IntegrationStatus status, IntegrationType type, Pageable pageable);

    @Query("SELECT i FROM Integration i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Integration> searchByQuery(@Param("query") String query, Pageable pageable);

    long countByStatus(IntegrationStatus status);

    long countByType(IntegrationType type);

    boolean existsByName(String name);
}
