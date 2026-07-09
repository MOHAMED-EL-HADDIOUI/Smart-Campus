package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ActivitePedagogique;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface ActivitePedagogiqueRepository extends JpaRepository<ActivitePedagogique, Long> {
    List<ActivitePedagogique> findByElementDeModuleId(Long elementDeModuleId);
    Page<ActivitePedagogique> findByElementDeModuleId(Long elementDeModuleId, Pageable pageable);
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
