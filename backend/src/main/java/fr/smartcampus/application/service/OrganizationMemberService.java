package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.OrganizationInvitation;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationInvitationRepository;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationMemberRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrganizationMemberService {

    private final OrganizationMemberRepository memberRepository;
    private final OrganizationInvitationRepository invitationRepository;
    private final EmailService emailService;

    public OrganizationMember addMember(Long organizationId, Long userId, String role) {
        if (memberRepository.existsByOrganizationIdAndUserId(organizationId, userId)) {
            throw new BadRequestException("User is already a member of this organization");
        }

        OrganizationMember member = OrganizationMember.builder()
                .organizationId(organizationId)
                .userId(userId)
                .role(role)
                .build();

        OrganizationMember saved = memberRepository.save(member);
        log.info("User {} added to organization {} with role {}", userId, organizationId, role);
        return saved;
    }

    public void removeMember(Long organizationId, Long userId) {
        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember"));

        if (member.isOwner()) {
            throw new BadRequestException("Cannot remove the organization owner");
        }

        memberRepository.delete(member);
        log.info("User {} removed from organization {}", userId, organizationId);
    }

    public OrganizationMember updateRole(Long organizationId, Long userId, String newRole) {
        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember"));

        member.setRole(newRole);
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public List<OrganizationMember> getMembers(Long organizationId) {
        return memberRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public List<OrganizationMember> getMembersByRole(Long organizationId, String role) {
        return memberRepository.findByOrganizationIdAndRole(organizationId, role);
    }

    @Transactional(readOnly = true)
    public OrganizationMember getMember(Long organizationId, Long userId) {
        return memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember"));
    }

    @Transactional(readOnly = true)
    public boolean isOwner(Long organizationId, Long userId) {
        return memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .map(OrganizationMember::isOwner)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean hasRole(Long organizationId, Long userId, String role) {
        return memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .map(m -> m.getRole().equals(role))
                .orElse(false);
    }
}
