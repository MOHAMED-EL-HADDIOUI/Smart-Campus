package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.DataAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface DataAssetRepository extends JpaRepository<DataAsset, Long> {

    Page<DataAsset> findByType(DataAsset.DataAssetType type, Pageable pageable);

    Page<DataAsset> findByClassification(DataAsset.DataClassification classification, Pageable pageable);

    List<DataAsset> findByOwner(String owner);

    Page<DataAsset> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name, String description, Pageable pageable);

    List<DataAsset> findTop10ByOrderByUpdatedAtDesc();

    @Query("SELECT d.type as type, COUNT(d) as count FROM DataAsset d WHERE d.deleted = false GROUP BY d.type")
    List<Object[]> countByType();

    @Query("SELECT d.classification as classification, COUNT(d) as count FROM DataAsset d WHERE d.deleted = false GROUP BY d.classification")
    List<Object[]> countByClassification();

    @Query("SELECT d.owner as owner, COUNT(d) as count FROM DataAsset d WHERE d.deleted = false AND d.owner IS NOT NULL GROUP BY d.owner")
    List<Object[]> countByOwner();
}
