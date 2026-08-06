package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.OrganizationInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitation, Long> {

    Optional<OrganizationInvitation> findByToken(String token);

    List<OrganizationInvitation> findByOrganizationId(Long organizationId);

    Optional<OrganizationInvitation> findByEmailAndOrganizationId(String email, Long organizationId);

    @Query("SELECT i FROM OrganizationInvitation i WHERE i.email = :email AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    List<OrganizationInvitation> findPendingByEmail(@Param("email") String email, @Param("now") LocalDateTime now);

    @Query("SELECT i FROM OrganizationInvitation i WHERE i.organizationId = :orgId AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    List<OrganizationInvitation> findPendingByOrganizationId(@Param("orgId") Long organizationId, @Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM OrganizationInvitation i WHERE i.expiresAt < :now AND i.acceptedAt IS NULL")
    void deleteExpiredInvitations(@Param("now") LocalDateTime now);
}
