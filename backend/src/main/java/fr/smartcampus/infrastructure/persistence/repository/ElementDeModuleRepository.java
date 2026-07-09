package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ElementDeModule;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface ElementDeModuleRepository extends JpaRepository<ElementDeModule, Long> {
    List<ElementDeModule> findByModuleId(Long moduleId);
    Page<ElementDeModule> findByModuleId(Long moduleId, Pageable pageable);
}
