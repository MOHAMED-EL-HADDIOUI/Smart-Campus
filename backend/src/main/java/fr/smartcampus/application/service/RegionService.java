package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Region;
import fr.smartcampus.infrastructure.persistence.repository.RegionRepository;
import fr.smartcampus.shared.enums.CloudProviderType;
import fr.smartcampus.shared.enums.RegionStatus;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RegionService {

    private final RegionRepository regionRepository;

    public Region create(Region region) {
        if (regionRepository.existsByName(region.getName())) {
            throw new BadRequestException("Region with name '" + region.getName() + "' already exists");
        }
        if (region.isPrimary()) {
            List<Region> existingPrimary = regionRepository.findByIsPrimaryTrue();
            existingPrimary.forEach(r -> {
                r.setPrimary(false);
                regionRepository.save(r);
            });
        }
        return regionRepository.save(region);
    }

    @Transactional(readOnly = true)
    public Region getById(Long id) {
        return regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region", id));
    }

    @Transactional(readOnly = true)
    public Region getByName(String name) {
        return regionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Region", "name", name));
    }

    @Transactional(readOnly = true)
    public Page<Region> getAll(Pageable pageable) {
        return regionRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Region> getByProvider(CloudProviderType provider) {
        return regionRepository.findByProvider(provider);
    }

    @Transactional(readOnly = true)
    public List<Region> getActiveRegions() {
        return regionRepository.findByStatus(RegionStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Region getPrimaryRegion() {
        List<Region> primaries = regionRepository.findByIsPrimaryTrue();
        if (primaries.isEmpty()) {
            throw new ResourceNotFoundException("Primary Region");
        }
        return primaries.get(0);
    }

    public Region update(Long id, Region updated) {
        Region region = getById(id);
        region.setName(updated.getName());
        region.setEndpoint(updated.getEndpoint());
        region.setStatus(updated.getStatus());
        region.setLocation(updated.getLocation());
        region.setAvgLatencyMs(updated.getAvgLatencyMs());
        region.setCapacityPercentage(updated.getCapacityPercentage());
        if (updated.isPrimary() && !region.isPrimary()) {
            List<Region> existingPrimary = regionRepository.findByIsPrimaryTrue();
            existingPrimary.forEach(r -> {
                r.setPrimary(false);
                regionRepository.save(r);
            });
            region.setPrimary(true);
        }
        return regionRepository.save(region);
    }

    public void delete(Long id) {
        Region region = getById(id);
        if (region.isPrimary()) {
            throw new BadRequestException("Cannot delete the primary region");
        }
        region.softDelete();
        regionRepository.save(region);
    }

    public Region failover(Long fromRegionId, Long toRegionId) {
        Region fromRegion = getById(fromRegionId);
        Region toRegion = getById(toRegionId);

        log.warn("Initiating failover from region '{}' to region '{}'", fromRegion.getName(), toRegion.getName());

        fromRegion.setStatus(RegionStatus.FAILOVER);
        toRegion.setStatus(RegionStatus.ACTIVE);
        toRegion.setPrimary(true);
        fromRegion.setPrimary(false);

        regionRepository.save(fromRegion);
        regionRepository.save(toRegion);

        log.warn("Failover completed: '{}' is now primary", toRegion.getName());
        return toRegion;
    }

    public Map<String, Object> getReplicationStatus(Long regionId) {
        Region region = getById(regionId);
        Map<String, Object> status = new HashMap<>();
        status.put("regionId", region.getId());
        status.put("regionName", region.getName());
        status.put("provider", region.getProvider());
        status.put("status", region.getStatus());
        status.put("replicationLagMs", 0);
        status.put("lastSyncTime", java.time.LocalDateTime.now());
        status.put("syncStatus", "HEALTHY");
        return status;
    }
}
