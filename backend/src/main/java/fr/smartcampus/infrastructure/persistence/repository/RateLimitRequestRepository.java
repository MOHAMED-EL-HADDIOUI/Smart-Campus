package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.RateLimitRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RateLimitRequestRepository extends JpaRepository<RateLimitRequest, Long> {

    Optional<RateLimitRequest> findByClientKeyAndWindowStart(String clientKey, long windowStart);

    @Modifying
    @Query("DELETE FROM RateLimitRequest r WHERE r.expiresAt < :now")
    int deleteExpired(@Param("now") long now);
}
