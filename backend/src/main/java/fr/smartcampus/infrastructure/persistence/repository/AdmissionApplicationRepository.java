package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AdmissionApplication;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, Long> {

    Optional<AdmissionApplication> findByApplicationNumber(String applicationNumber);

    Page<AdmissionApplication> findByStatus(String status, Pageable pageable);

    Page<AdmissionApplication> findByCandidateEmail(String candidateEmail, Pageable pageable);

    boolean existsByApplicationNumber(String applicationNumber);

    long countByStatus(String status);

    @Query("SELECT a.status, COUNT(a) FROM AdmissionApplication a GROUP BY a.status")
    java.util.List<Object[]> countByStatusGrouped();
}
