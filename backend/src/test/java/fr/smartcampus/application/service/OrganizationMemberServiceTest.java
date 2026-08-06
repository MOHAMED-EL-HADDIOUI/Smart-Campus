package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationInvitationRepository;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationMemberRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationMemberServiceTest {

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private OrganizationInvitationRepository invitationRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private OrganizationMemberService memberService;

    @Test
    void addMember_shouldReturnSavedMember() {
        // Arrange
        OrganizationMember member = OrganizationMember.builder()
                .organizationId(1L)
                .userId(1L)
                .role("MEMBER")
                .build();

        OrganizationMember saved = OrganizationMember.builder()
                .id(1L)
                .organizationId(1L)
                .userId(1L)
                .role("MEMBER")
                .build();

        when(memberRepository.existsByOrganizationIdAndUserId(1L, 1L)).thenReturn(false);
        when(memberRepository.save(any(OrganizationMember.class))).thenReturn(saved);

        // Act
        OrganizationMember result = memberService.addMember(1L, 1L, "MEMBER");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getRole()).isEqualTo("MEMBER");
        verify(memberRepository).save(any(OrganizationMember.class));
    }

    @Test
    void addMember_shouldThrowWhenAlreadyMember() {
        when(memberRepository.existsByOrganizationIdAndUserId(1L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> memberService.addMember(1L, 1L, "MEMBER"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already a member");
    }

    @Test
    void removeMember_shouldRemoveMember() {
        OrganizationMember member = OrganizationMember.builder()
                .id(1L)
                .organizationId(1L)
                .userId(1L)
                .isOwner(false)
                .build();

        when(memberRepository.findByOrganizationIdAndUserId(1L, 1L)).thenReturn(Optional.of(member));

        memberService.removeMember(1L, 1L);

        verify(memberRepository).delete(member);
    }

    @Test
    void removeMember_shouldThrowWhenOwner() {
        OrganizationMember member = OrganizationMember.builder()
                .id(1L)
                .organizationId(1L)
                .userId(1L)
                .isOwner(true)
                .build();

        when(memberRepository.findByOrganizationIdAndUserId(1L, 1L)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> memberService.removeMember(1L, 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Cannot remove the organization owner");
    }

    @Test
    void isOwner_shouldReturnTrueWhenOwner() {
        OrganizationMember member = OrganizationMember.builder()
                .isOwner(true)
                .build();

        when(memberRepository.findByOrganizationIdAndUserId(1L, 1L)).thenReturn(Optional.of(member));

        boolean result = memberService.isOwner(1L, 1L);

        assertThat(result).isTrue();
    }

    @Test
    void isOwner_shouldReturnFalseWhenNotOwner() {
        OrganizationMember member = OrganizationMember.builder()
                .isOwner(false)
                .build();

        when(memberRepository.findByOrganizationIdAndUserId(1L, 1L)).thenReturn(Optional.of(member));

        boolean result = memberService.isOwner(1L, 1L);

        assertThat(result).isFalse();
    }
}
