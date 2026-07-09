package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Coordination;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Where(clause = "deleted = false")
public interface CoordinationRepository extends JpaRepository<Coordination, Long> {
    Page<Coordination> findByModuleId(Long moduleId, Pageable pageable);
    Page<Coordination> findByEnseignantId(Long enseignantId, Pageable pageable);
}
