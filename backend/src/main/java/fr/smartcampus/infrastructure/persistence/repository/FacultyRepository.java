package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Faculty;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    List<Faculty> findByCampusId(Long campusId);
}
