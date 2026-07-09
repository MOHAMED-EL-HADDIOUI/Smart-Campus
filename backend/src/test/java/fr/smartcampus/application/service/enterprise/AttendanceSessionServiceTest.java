package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AttendanceSessionService;
import fr.smartcampus.domain.entity.AttendanceSession;
import fr.smartcampus.infrastructure.persistence.repository.AttendanceSessionRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AttendanceSessionType;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttendanceSessionService Tests")
class AttendanceSessionServiceTest {

    @Mock
    private AttendanceSessionRepository sessionRepository;

    @InjectMocks
    private AttendanceSessionService attendanceSessionService;

    private AttendanceSession createSampleSession() {
        return AttendanceSession.builder()
                .id(1L)
                .date(LocalDate.of(2026, 7, 7))
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(10, 0))
                .moduleId(5L)
                .teacherId(3L)
                .type(AttendanceSessionType.LECTURE)
                .qrCode("test-qr-code")
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should create session and auto-generate QR code")
    void create_shouldReturnSavedSession() {
        AttendanceSession input = AttendanceSession.builder()
                .date(LocalDate.of(2026, 7, 7))
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(10, 0))
                .moduleId(5L)
                .teacherId(3L)
                .type(AttendanceSessionType.LECTURE)
                .build();

        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> {
            AttendanceSession s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        AttendanceSession result = attendanceSessionService.create(input);

        assertThat(result).isNotNull();
        assertThat(result.getQrCode()).isNotNull();
        assertThat(result.isActive()).isTrue();
        verify(sessionRepository).save(any(AttendanceSession.class));
    }

    @Test
    @DisplayName("Should get session by ID")
    void getById_shouldReturnSession() {
        AttendanceSession session = createSampleSession();
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));

        AttendanceSession result = attendanceSessionService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getModuleId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when session not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(sessionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceSessionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AttendanceSession");
    }

    @Test
    @DisplayName("Should get all sessions with pagination")
    void getAll_shouldReturnPaginatedSessions() {
        Pageable pageable = PageRequest.of(0, 10);
        AttendanceSession session = createSampleSession();
        Page<AttendanceSession> page = new PageImpl<>(List.of(session), pageable, 1);

        when(sessionRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AttendanceSession> result = attendanceSessionService.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get sessions by date with pagination")
    void getByDate_shouldReturnFilteredSessions() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDate date = LocalDate.of(2026, 7, 7);
        AttendanceSession session = createSampleSession();
        Page<AttendanceSession> page = new PageImpl<>(List.of(session), pageable, 1);

        when(sessionRepository.findByDate(date, pageable)).thenReturn(page);

        PaginatedResponse<AttendanceSession> result = attendanceSessionService.getByDate(date, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getDate()).isEqualTo(date);
    }

    @Test
    @DisplayName("Should generate new QR code for session")
    void generateQrCode_shouldReturnNewQrCode() {
        AttendanceSession session = createSampleSession();
        String oldQrCode = session.getQrCode();
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> inv.getArgument(0));

        String newQrCode = attendanceSessionService.generateQrCode(1L);

        assertThat(newQrCode).isNotNull();
        assertThat(newQrCode).isNotEqualTo(oldQrCode);
        verify(sessionRepository).save(session);
    }

    @Test
    @DisplayName("Should deactivate session")
    void deactivate_shouldSetSessionInactive() {
        AttendanceSession session = createSampleSession();
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> inv.getArgument(0));

        attendanceSessionService.deactivate(1L);

        assertThat(session.isActive()).isFalse();
        verify(sessionRepository).save(session);
    }
}
