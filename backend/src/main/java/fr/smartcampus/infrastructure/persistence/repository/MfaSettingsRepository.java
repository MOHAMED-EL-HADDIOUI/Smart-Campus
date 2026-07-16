package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.MfaSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MfaSettingsRepository extends JpaRepository<MfaSettings, Long> {

    Optional<MfaSettings> findByUserId(Long userId);

    boolean existsByUserIdAndMfaEnabledTrue(Long userId);
}
