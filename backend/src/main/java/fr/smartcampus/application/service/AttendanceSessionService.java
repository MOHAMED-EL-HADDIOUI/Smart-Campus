package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AttendanceSession;
import fr.smartcampus.infrastructure.persistence.repository.AttendanceSessionRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AttendanceSessionService {

    private final AttendanceSessionRepository sessionRepository;

    public AttendanceSession create(AttendanceSession session) {
        session.setQrCode(UUID.randomUUID().toString());
        session.setActive(true);
        log.info("Attendance session created with QR: {}", session.getQrCode());
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public AttendanceSession getById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AttendanceSession", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AttendanceSession> getAll(Pageable pageable) {
        Page<AttendanceSession> page = sessionRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AttendanceSession> getByDate(LocalDate date, Pageable pageable) {
        Page<AttendanceSession> page = sessionRepository.findByDate(date, pageable);
        return PaginatedResponse.of(page);
    }

    public String generateQrCode(Long sessionId) {
        AttendanceSession session = getById(sessionId);
        session.setQrCode(UUID.randomUUID().toString());
        sessionRepository.save(session);
        return session.getQrCode();
    }

    public void deactivate(Long sessionId) {
        AttendanceSession session = getById(sessionId);
        session.setActive(false);
        sessionRepository.save(session);
        log.info("Attendance session {} deactivated", sessionId);
    }
}
