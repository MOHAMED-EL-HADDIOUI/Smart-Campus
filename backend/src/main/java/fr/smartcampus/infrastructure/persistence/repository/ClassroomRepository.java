package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Classroom;
import fr.smartcampus.shared.enums.ClassroomType;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    Optional<Classroom> findByCode(String code);
    List<Classroom> findByType(ClassroomType type);
    Page<Classroom> findByType(ClassroomType type, Pageable pageable);
    List<Classroom> findByBuilding(String building);
    List<Classroom> findByCapacityGreaterThanEqual(Integer capacity);
    List<Classroom> findByHasProjectorTrue();
    List<Classroom> findByHasWhiteboardTrue();
    List<Classroom> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);

    @Query("SELECT c FROM Classroom c WHERE c.capacity >= :minCapacity AND c.type = :type")
    List<Classroom> findAvailableByCapacityAndType(@Param("minCapacity") Integer minCapacity, @Param("type") ClassroomType type);
}
