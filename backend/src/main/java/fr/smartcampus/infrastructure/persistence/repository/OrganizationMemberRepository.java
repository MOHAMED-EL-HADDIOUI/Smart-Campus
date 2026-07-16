package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.OrganizationMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, Long> {

    List<OrganizationMember> findByOrganizationId(Long organizationId);

    List<OrganizationMember> findByUserId(Long userId);

    Optional<OrganizationMember> findByOrganizationIdAndUserId(Long organizationId, Long userId);

    boolean existsByOrganizationIdAndUserId(Long organizationId, Long userId);

    @Query("SELECT m FROM OrganizationMember m WHERE m.organizationId = :orgId AND m.role = :role")
    List<OrganizationMember> findByOrganizationIdAndRole(@Param("orgId") Long organizationId, @Param("role") String role);

    @Query("SELECT COUNT(m) FROM OrganizationMember m WHERE m.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);

    @Query("SELECT m FROM OrganizationMember m WHERE m.isOwner = true AND m.organizationId = :orgId")
    Optional<OrganizationMember> findOwnerByOrganizationId(@Param("orgId") Long organizationId);
}
