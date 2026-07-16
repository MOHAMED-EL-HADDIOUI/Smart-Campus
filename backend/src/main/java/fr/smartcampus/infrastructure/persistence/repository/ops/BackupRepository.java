package fr.smartcampus.infrastructure.persistence.repository.ops;

import fr.smartcampus.domain.entity.ops.Backup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BackupRepository extends JpaRepository<Backup, Long> {

    List<Backup> findByBackupType(String backupType);

    List<Backup> findByStatus(String status);

    @Query("SELECT b FROM Backup b WHERE b.backupType = :type ORDER BY b.createdAt DESC")
    List<Backup> findRecentByType(@Param("type") String type);

    @Query("SELECT b FROM Backup b WHERE b.status = 'completed' AND b.backupType = :type ORDER BY b.completedAt DESC LIMIT 1")
    Backup findLatestCompleted(@Param("type") String type);

    @Query("SELECT COUNT(b) FROM Backup b WHERE b.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT SUM(b.sizeBytes) FROM Backup b WHERE b.status = 'completed'")
    Long getTotalBackupSize();
}
