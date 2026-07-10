package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AttendanceRecord;
import fr.smartcampus.infrastructure.persistence.repository.AttendanceRecordRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AttendanceStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AttendanceRecordService {

    private final AttendanceRecordRepository recordRepository;

    public AttendanceRecord recordAttendance(AttendanceRecord record) {
        record.setCheckInTime(LocalDateTime.now());
        LocalTime expectedStart = LocalTime.of(8, 0);
        if (record.getCheckInTime().toLocalTime().isAfter(expectedStart.plusMinutes(15))) {
            record.setLate(true);
            record.setLateMinutes((int) java.time.Duration.between(expectedStart, record.getCheckInTime()).toMinutes());
            record.setStatus(AttendanceStatus.LATE);
        } else {
            record.setStatus(AttendanceStatus.PRESENT);
        }
        log.info("Attendance recorded for student {} in session {}", record.getStudentId(), record.getAttendanceSessionId());
        return recordRepository.save(record);
    }

    @Transactional(readOnly = true)
    public AttendanceRecord getById(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AttendanceRecord", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AttendanceRecord> getBySession(Long sessionId, Pageable pageable) {
        Page<AttendanceRecord> page = recordRepository.findByAttendanceSessionId(sessionId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AttendanceRecord> getByStudent(Long studentId, Pageable pageable) {
        Page<AttendanceRecord> page = recordRepository.findByStudentId(studentId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAttendanceStats(Long studentId) {
        Map<String, Object> stats = new HashMap<>();
        long total = recordRepository.countByStudentId(studentId);
        long present = recordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        long late = recordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.LATE);
        long absent = recordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.ABSENT);
        stats.put("totalSessions", total);
        stats.put("present", present);
        stats.put("late", late);
        stats.put("absent", absent);
        stats.put("attendanceRate", total > 0 ? (double) (present + late) / total * 100 : 0);
        return stats;
    }
}
