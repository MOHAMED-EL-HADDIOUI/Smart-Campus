package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.IdentityProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IdentityProviderRepository extends JpaRepository<IdentityProvider, Long> {

    List<IdentityProvider> findByStatus(IdentityProvider.ProviderStatus status);

    Optional<IdentityProvider> findByNameAndType(String name, IdentityProvider.ProviderType type);

    List<IdentityProvider> findByType(IdentityProvider.ProviderType type);
}
