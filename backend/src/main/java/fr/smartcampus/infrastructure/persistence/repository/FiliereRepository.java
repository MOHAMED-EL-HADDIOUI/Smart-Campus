package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Filiere;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface FiliereRepository extends JpaRepository<Filiere, Long> {
    List<Filiere> findByDepartementId(Long departementId);
    Page<Filiere> findByDepartementId(Long departementId, Pageable pageable);
    List<Filiere> findByTitreContainingIgnoreCase(String titre);
    long countByDepartementId(Long departementId);
}
