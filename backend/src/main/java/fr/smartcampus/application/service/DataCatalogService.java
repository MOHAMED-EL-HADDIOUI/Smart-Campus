package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.DataAsset;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DataCatalogService {

    private final fr.smartcampus.infrastructure.persistence.repository.DataAssetRepository dataAssetRepository;

    public DataAsset create(DataAsset asset) {
        log.info("Registering new data asset: {}", asset.getName());
        return dataAssetRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public DataAsset getById(Long id) {
        return dataAssetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DataAsset", id));
    }

    @Transactional(readOnly = true)
    public Page<DataAsset> getAll(Pageable pageable) {
        return dataAssetRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<DataAsset> getByType(DataAsset.DataAssetType type, Pageable pageable) {
        return dataAssetRepository.findByType(type, pageable);
    }

    @Transactional(readOnly = true)
    public Page<DataAsset> getByClassification(DataAsset.DataClassification classification, Pageable pageable) {
        return dataAssetRepository.findByClassification(classification, pageable);
    }

    @Transactional(readOnly = true)
    public Page<DataAsset> search(String query, Pageable pageable) {
        return dataAssetRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query, pageable);
    }

    @Transactional(readOnly = true)
    public List<DataAsset> getByOwner(String owner) {
        return dataAssetRepository.findByOwner(owner);
    }

    public DataAsset update(Long id, DataAsset updated) {
        DataAsset asset = getById(id);
        asset.setName(updated.getName());
        asset.setDescription(updated.getDescription());
        asset.setType(updated.getType());
        asset.setSchemaJson(updated.getSchemaJson());
        asset.setOwner(updated.getOwner());
        asset.setTags(updated.getTags());
        asset.setClassification(updated.getClassification());
        asset.setSourceSystem(updated.getSourceSystem());
        return dataAssetRepository.save(asset);
    }

    public void delete(Long id) {
        DataAsset asset = getById(id);
        asset.softDelete();
        dataAssetRepository.save(asset);
    }

    public DataAsset updateRowCount(Long id, Long count) {
        DataAsset asset = getById(id);
        asset.setRowCount(count);
        asset.setLastRefreshedAt(LocalDateTime.now());
        return dataAssetRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCatalogStats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalAssets", dataAssetRepository.count());
        stats.put("byType", dataAssetRepository.countByType());
        stats.put("byClassification", dataAssetRepository.countByClassification());
        stats.put("byOwner", dataAssetRepository.countByOwner());
        return stats;
    }

    @Transactional(readOnly = true)
    public List<DataAsset> getRecentlyUpdated() {
        return dataAssetRepository.findTop10ByOrderByUpdatedAtDesc();
    }
}
