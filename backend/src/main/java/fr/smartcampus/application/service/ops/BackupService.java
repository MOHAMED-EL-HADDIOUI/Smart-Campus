package fr.smartcampus.application.service.ops;

import fr.smartcampus.domain.entity.ops.Backup;
import fr.smartcampus.infrastructure.persistence.repository.ops.BackupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BackupService {

    private final BackupRepository backupRepository;

    public Backup createBackup(String backupType) {
        Backup backup = Backup.builder()
                .backupType(backupType)
                .status(Backup.STATUS_PENDING)
                .build();

        Backup saved = backupRepository.save(backup);
        log.info("Backup {} created for type {}", saved.getId(), backupType);
        return saved;
    }

    public void startBackup(Long backupId) {
        Backup backup = backupRepository.findById(backupId).orElse(null);
        if (backup != null) {
            backup.start();
            backupRepository.save(backup);
            log.info("Backup {} started", backupId);
        }
    }

    public void completeBackup(Long backupId, Long sizeBytes, String storagePath, String checksum) {
        Backup backup = backupRepository.findById(backupId).orElse(null);
        if (backup != null) {
            backup.complete(sizeBytes, storagePath, checksum);
            backupRepository.save(backup);
            log.info("Backup {} completed: {} bytes", backupId, sizeBytes);
        }
    }

    public void failBackup(Long backupId, String errorMessage) {
        Backup backup = backupRepository.findById(backupId).orElse(null);
        if (backup != null) {
            backup.fail(errorMessage);
            backupRepository.save(backup);
            log.error("Backup {} failed: {}", backupId, errorMessage);
        }
    }

    public void verifyBackup(Long backupId) {
        Backup backup = backupRepository.findById(backupId).orElse(null);
        if (backup != null) {
            backup.verify();
            backupRepository.save(backup);
            log.info("Backup {} verified", backupId);
        }
    }

    @Transactional(readOnly = true)
    public List<Backup> getRecentBackups(String type) {
        return backupRepository.findRecentByType(type);
    }

    @Transactional(readOnly = true)
    public Backup getLatestBackup(String type) {
        return backupRepository.findLatestCompleted(type);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getBackupStats() {
        long databaseBackups = backupRepository.countByStatus(Backup.STATUS_COMPLETED);
        Long totalSize = backupRepository.getTotalBackupSize();
        Backup latestDatabase = backupRepository.findLatestCompleted(Backup.TYPE_DATABASE);
        Backup latestStorage = backupRepository.findLatestCompleted(Backup.TYPE_STORAGE);

        return Map.of(
                "totalBackups", databaseBackups,
                "totalSizeBytes", totalSize != null ? totalSize : 0L,
                "latestDatabaseBackup", latestDatabase != null ? Map.of(
                        "id", latestDatabase.getId(),
                        "completedAt", latestDatabase.getCompletedAt(),
                        "sizeBytes", latestDatabase.getSizeBytes()
                ) : null,
                "latestStorageBackup", latestStorage != null ? Map.of(
                        "id", latestStorage.getId(),
                        "completedAt", latestStorage.getCompletedAt(),
                        "sizeBytes", latestStorage.getSizeBytes()
                ) : null
        );
    }

    @Scheduled(cron = "0 0 2 * * ?") // Daily at 2 AM
    public void scheduledDatabaseBackup() {
        log.info("Starting scheduled database backup");
        Backup backup = createBackup(Backup.TYPE_DATABASE);
        startBackup(backup.getId());

        // Simulate backup completion
        try {
            Thread.sleep(1000); // Simulate backup time
            completeBackup(backup.getId(), 1024L * 1024 * 100, "/backups/db/" + backup.getId(), "checksum");
        } catch (Exception e) {
            failBackup(backup.getId(), e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 3 * * ?") // Daily at 3 AM
    public void scheduledStorageBackup() {
        log.info("Starting scheduled storage backup");
        Backup backup = createBackup(Backup.TYPE_STORAGE);
        startBackup(backup.getId());

        try {
            Thread.sleep(1000);
            completeBackup(backup.getId(), 1024L * 1024 * 500, "/backups/storage/" + backup.getId(), "checksum");
        } catch (Exception e) {
            failBackup(backup.getId(), e.getMessage());
        }
    }
}
