package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.EnseignantPermanent;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Where(clause = "deleted = false")
public interface EnseignantPermanentRepository extends JpaRepository<EnseignantPermanent, Long> {
}
