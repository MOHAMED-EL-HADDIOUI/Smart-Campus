package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Diplome;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface DiplomeRepository extends JpaRepository<Diplome, Long> {
    List<Diplome> findByEnseignantVacataireId(Long enseignantVacataireId);
    Page<Diplome> findByEnseignantVacataireId(Long enseignantVacataireId, Pageable pageable);
}
