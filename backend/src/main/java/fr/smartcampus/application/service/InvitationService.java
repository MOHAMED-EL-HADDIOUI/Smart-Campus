package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.OrganizationInvitation;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationInvitationRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvitationService {

    private final OrganizationInvitationRepository invitationRepository;
    private final OrganizationMemberService memberService;
    private final EmailService emailService;

    public OrganizationInvitation invite(Long organizationId, String email, String role, Long invitedBy) {
        // Check if user is already a member
        // Note: This would need user lookup by email, simplified here

        // Check for existing pending invitation
        Optional<OrganizationInvitation> existing = invitationRepository.findByEmailAndOrganizationId(email, organizationId);
        if (existing.isPresent() && existing.get().isValid()) {
            throw new BadRequestException("Invitation already pending for this email");
        }

        String token = UUID.randomUUID().toString();
        OrganizationInvitation invitation = OrganizationInvitation.builder()
                .organizationId(organizationId)
                .email(email)
                .role(role)
                .token(token)
                .invitedBy(invitedBy)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        OrganizationInvitation saved = invitationRepository.save(invitation);

        // Send invitation email
        String invitationLink = "https://smartcampus.app/invite/" + token;
        emailService.sendHtmlEmail(email, "You're invited to join SmartCampus",
                "<p>You've been invited to join an organization on SmartCampus.</p>" +
                "<p><a href=\"" + invitationLink + "\">Click here to accept</a></p>");

        log.info("Invitation sent to {} for organization {}", email, organizationId);
        return saved;
    }

    public void acceptInvitation(String token, Long userId) {
        OrganizationInvitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation"));

        if (!invitation.isValid()) {
            throw new BadRequestException("Invitation is expired or already accepted");
        }

        // Add user as member
        memberService.addMember(invitation.getOrganizationId(), userId, invitation.getRole());

        // Mark invitation as accepted
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);

        log.info("Invitation accepted by user {} for organization {}", userId, invitation.getOrganizationId());
    }

    public void revokeInvitation(Long invitationId, Long organizationId) {
        OrganizationInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation"));

        if (!invitation.getOrganizationId().equals(organizationId)) {
            throw new BadRequestException("Invitation does not belong to this organization");
        }

        invitationRepository.delete(invitation);
        log.info("Invitation {} revoked", invitationId);
    }

    @Transactional(readOnly = true)
    public List<OrganizationInvitation> getPendingInvitations(Long organizationId) {
        return invitationRepository.findPendingByOrganizationId(organizationId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public OrganizationInvitation getInvitationByToken(String token) {
        return invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation"));
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupExpiredInvitations() {
        invitationRepository.deleteExpiredInvitations(LocalDateTime.now());
        log.debug("Cleaned up expired invitations");
    }
}
