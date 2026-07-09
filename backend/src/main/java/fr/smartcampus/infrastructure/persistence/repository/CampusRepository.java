package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Campus;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface CampusRepository extends JpaRepository<Campus, Long> {
    List<Campus> findByTenantId(Long tenantId);
}
