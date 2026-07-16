package fr.smartcampus.infrastructure.persistence.repository.ai;

import fr.smartcampus.domain.entity.ai.AiFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiFeedbackRepository extends JpaRepository<AiFeedback, Long> {

    List<AiFeedback> findByMessageId(Long messageId);

    List<AiFeedback> findByOrganizationId(Long organizationId);

    Optional<AiFeedback> findByMessageIdAndUserId(Long messageId, Long userId);

    @Query("SELECT f FROM AiFeedback f WHERE f.organizationId = :orgId AND f.rating >= 4")
    List<AiFeedback> findPositiveByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT f FROM AiFeedback f WHERE f.organizationId = :orgId AND f.rating <= 2")
    List<AiFeedback> findNegativeByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT AVG(f.rating) FROM AiFeedback f WHERE f.organizationId = :orgId")
    Double getAverageRating(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(f) FROM AiFeedback f WHERE f.organizationId = :orgId AND f.isHallucination = true")
    long countHallucinations(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(f) FROM AiFeedback f WHERE f.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);
}
