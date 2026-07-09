package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.FederatedIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FederatedIdentityRepository extends JpaRepository<FederatedIdentity, Long> {

    List<FederatedIdentity> findByUserId(Long userId);

    Optional<FederatedIdentity> findByProviderIdAndExternalId(Long providerId, String externalId);

    Optional<FederatedIdentity> findByUserIdAndProviderId(Long userId, Long providerId);
}
