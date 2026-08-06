package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AttendanceRecordService;
import fr.smartcampus.domain.entity.AttendanceRecord;
import fr.smartcampus.infrastructure.persistence.repository.AttendanceRecordRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AttendanceMethod;
import fr.smartcampus.shared.enums.AttendanceStatus;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttendanceRecordService Tests")
class AttendanceRecordServiceTest {

    @Mock
    private AttendanceRecordRepository recordRepository;

    @InjectMocks
    private AttendanceRecordService attendanceRecordService;

    private AttendanceRecord createSampleRecord() {
        return AttendanceRecord.builder()
                .id(1L)
                .attendanceSessionId(10L)
                .studentId(5L)
                .status(AttendanceStatus.PRESENT)
                .method(AttendanceMethod.QR_CODE)
                .isLate(false)
                .lateMinutes(0)
                .justified(false)
                .build();
    }

    @Test
    @DisplayName("Should record attendance and set status")
    void recordAttendance_shouldSaveAttendanceRecord() {
        AttendanceRecord input = AttendanceRecord.builder()
                .attendanceSessionId(10L)
                .studentId(5L)
                .method(AttendanceMethod.QR_CODE)
                .build();

        when(recordRepository.save(any(AttendanceRecord.class))).thenAnswer(inv -> {
            AttendanceRecord r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        AttendanceRecord result = attendanceRecordService.recordAttendance(input);

        assertThat(result).isNotNull();
        assertThat(result.getCheckInTime()).isNotNull();
        assertThat(result.getStatus()).isIn(AttendanceStatus.PRESENT, AttendanceStatus.LATE);
        verify(recordRepository).save(any(AttendanceRecord.class));
    }

    @Test
    @DisplayName("Should get record by ID")
    void getById_shouldReturnRecord() {
        AttendanceRecord record = createSampleRecord();
        when(recordRepository.findById(1L)).thenReturn(Optional.of(record));

        AttendanceRecord result = attendanceRecordService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStudentId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(recordRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceRecordService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AttendanceRecord");
    }

    @Test
    @DisplayName("Should get records by session ID with pagination")
    void getBySession_shouldReturnPaginatedRecords() {
        Pageable pageable = PageRequest.of(0, 10);
        AttendanceRecord record = createSampleRecord();
        Page<AttendanceRecord> page = new PageImpl<>(List.of(record), pageable, 1);

        when(recordRepository.findByAttendanceSessionId(10L, pageable)).thenReturn(page);

        PaginatedResponse<AttendanceRecord> result = attendanceRecordService.getBySession(10L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get records by student ID with pagination")
    void getByStudent_shouldReturnPaginatedRecords() {
        Pageable pageable = PageRequest.of(0, 10);
        AttendanceRecord record = createSampleRecord();
        Page<AttendanceRecord> page = new PageImpl<>(List.of(record), pageable, 1);

        when(recordRepository.findByStudentId(5L, pageable)).thenReturn(page);

        PaginatedResponse<AttendanceRecord> result = attendanceRecordService.getByStudent(5L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStudentId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Should return attendance statistics for student")
    void getAttendanceStats_shouldReturnStatsMap() {
        when(recordRepository.countByStudentId(5L)).thenReturn(20L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.PRESENT)).thenReturn(15L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.LATE)).thenReturn(3L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.ABSENT)).thenReturn(2L);

        Map<String, Object> stats = attendanceRecordService.getAttendanceStats(5L);

        assertThat(stats.get("totalSessions")).isEqualTo(20L);
        assertThat(stats.get("present")).isEqualTo(15L);
        assertThat(stats.get("late")).isEqualTo(3L);
        assertThat(stats.get("absent")).isEqualTo(2L);
        assertThat(stats.get("attendanceRate")).isEqualTo(90.0); // (15+3)/20*100
    }

    @Test
    @DisplayName("Should handle zero sessions in attendance stats")
    void getAttendanceStats_shouldHandleZeroSessions() {
        when(recordRepository.countByStudentId(5L)).thenReturn(0L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.PRESENT)).thenReturn(0L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.LATE)).thenReturn(0L);
        when(recordRepository.countByStudentIdAndStatus(5L, AttendanceStatus.ABSENT)).thenReturn(0L);

        Map<String, Object> stats = attendanceRecordService.getAttendanceStats(5L);

        assertThat(stats.get("totalSessions")).isEqualTo(0L);
        assertThat(stats.get("attendanceRate")).isEqualTo(0.0);
    }
}
