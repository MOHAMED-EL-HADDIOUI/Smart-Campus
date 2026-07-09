package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Campus;
import fr.smartcampus.domain.entity.Faculty;
import fr.smartcampus.domain.entity.Tenant;
import fr.smartcampus.infrastructure.persistence.repository.CampusRepository;
import fr.smartcampus.infrastructure.persistence.repository.FacultyRepository;
import fr.smartcampus.infrastructure.persistence.repository.TenantRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TenantService {

    private final TenantRepository tenantRepository;
    private final CampusRepository campusRepository;
    private final FacultyRepository facultyRepository;

    @CacheEvict(value = "tenants", allEntries = true)
    public Tenant create(Tenant tenant) {
        if (tenantRepository.findByCode(tenant.getCode()).isPresent()) {
            throw new BadRequestException("Un tenant avec le code '" + tenant.getCode() + "' existe déjà");
        }
        return tenantRepository.save(tenant);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "tenants", key = "#id")
    public Tenant getById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", id));
    }

    @Transactional(readOnly = true)
    public Tenant getByCode(String code) {
        return tenantRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "code", code));
    }

    @Transactional(readOnly = true)
    public Tenant getByDomain(String domain) {
        return tenantRepository.findByDomain(domain)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "domain", domain));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "tenants", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Tenant> getAll(Pageable pageable) {
        return tenantRepository.findAll(pageable);
    }

    @CacheEvict(value = "tenants", allEntries = true)
    public Tenant update(Long id, Tenant updated) {
        Tenant tenant = getById(id);
        tenant.setName(updated.getName());
        tenant.setDomain(updated.getDomain());
        tenant.setLogoUrl(updated.getLogoUrl());
        tenant.setActive(updated.isActive());
        return tenantRepository.save(tenant);
    }

    @CacheEvict(value = "tenants", allEntries = true)
    public void delete(Long id) {
        Tenant tenant = getById(id);
        tenant.softDelete();
        tenantRepository.save(tenant);
    }

    @Transactional(readOnly = true)
    public List<Campus> getCampusesByTenant(Long tenantId) {
        getById(tenantId);
        return campusRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public List<Faculty> getFacultiesByCampus(Long campusId) {
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new ResourceNotFoundException("Campus", campusId));
        return facultyRepository.findByCampusId(campusId);
    }

    @CacheEvict(value = "campuses", allEntries = true)
    public Campus createCampus(Campus campus) {
        getById(campus.getTenantId());
        return campusRepository.save(campus);
    }

    @CacheEvict(value = "campuses", allEntries = true)
    public void deleteCampus(Long id) {
        Campus campus = campusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campus", id));
        campus.softDelete();
        campusRepository.save(campus);
    }

    @CacheEvict(value = "faculties", allEntries = true)
    public Faculty createFaculty(Faculty faculty) {
        campusRepository.findById(faculty.getCampusId())
                .orElseThrow(() -> new ResourceNotFoundException("Campus", faculty.getCampusId()));
        return facultyRepository.save(faculty);
    }

    @CacheEvict(value = "faculties", allEntries = true)
    public void deleteFaculty(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty", id));
        faculty.softDelete();
        facultyRepository.save(faculty);
    }
}
