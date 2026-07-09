package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ServiceLevelIndicator;
import fr.smartcampus.shared.enums.SliSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceLevelIndicatorRepository extends JpaRepository<ServiceLevelIndicator, Long> {

    Page<ServiceLevelIndicator> findAllByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    List<ServiceLevelIndicator> findBySource(SliSource source);
}
