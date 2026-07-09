package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.IntegrationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IntegrationLogRepository extends JpaRepository<IntegrationLog, Long> {

    Page<IntegrationLog> findByIntegrationIdOrderByTimestampDesc(Long integrationId, Pageable pageable);
}
