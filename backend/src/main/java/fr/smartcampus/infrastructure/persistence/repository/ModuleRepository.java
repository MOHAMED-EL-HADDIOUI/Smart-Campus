package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Module;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findByAccreditationId(Long accreditationId);
    Page<Module> findByAccreditationId(Long accreditationId, Pageable pageable);
    long countByAccreditationId(Long accreditationId);
    List<Module> findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String titre, String description);

    @EntityGraph(attributePaths = {"coordinations.enseignant", "coordinations.anneeUniversitaire", "elementDeModules.activitePedagogiques"})
    @Query("SELECT m FROM Module m WHERE m.id = :id")
    Optional<Module> findByIdWithCoordinationsAndElements(Long id);

    @EntityGraph(attributePaths = {"elementDeModules.activitePedagogiques"})
    @Query("SELECT m FROM Module m WHERE m.id = :id")
    Optional<Module> findByIdWithElementDeModules(Long id);
}
