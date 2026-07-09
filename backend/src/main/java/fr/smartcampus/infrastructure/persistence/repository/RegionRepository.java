package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Region;
import fr.smartcampus.shared.enums.CloudProviderType;
import fr.smartcampus.shared.enums.RegionStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface RegionRepository extends JpaRepository<Region, Long> {

    Optional<Region> findByName(String name);

    List<Region> findByProvider(CloudProviderType provider);

    List<Region> findByStatus(RegionStatus status);

    List<Region> findByIsPrimaryTrue();

    boolean existsByName(String name);
}
