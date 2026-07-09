package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Classroom;
import fr.smartcampus.infrastructure.persistence.repository.ClassroomRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.ClassroomType;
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
public class ClassroomService {

    private final ClassroomRepository classroomRepository;

    @CacheEvict(value = "classrooms", allEntries = true)
    public Classroom create(Classroom classroom) {
        if (classroomRepository.findByCode(classroom.getCode()).isPresent()) {
            throw new BadRequestException("Une salle avec le code '" + classroom.getCode() + "' existe déjà");
        }
        return classroomRepository.save(classroom);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "classrooms", key = "#id")
    public Classroom getById(Long id) {
        return classroomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", id));
    }

    @Transactional(readOnly = true)
    public Classroom getByCode(String code) {
        return classroomRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", "code", code));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "classrooms", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Classroom> getAll(Pageable pageable) {
        Page<Classroom> page = classroomRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<Classroom> getByType(ClassroomType type) {
        return classroomRepository.findByType(type);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Classroom> getByType(ClassroomType type, Pageable pageable) {
        Page<Classroom> page = classroomRepository.findByType(type, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<Classroom> getByBuilding(String building) {
        return classroomRepository.findByBuilding(building);
    }

    @Transactional(readOnly = true)
    public List<Classroom> getAvailableByCapacity(Integer minCapacity) {
        return classroomRepository.findByCapacityGreaterThanEqual(minCapacity);
    }

    @Transactional(readOnly = true)
    public List<Classroom> getWithProjector() {
        return classroomRepository.findByHasProjectorTrue();
    }

    @Transactional(readOnly = true)
    public List<Classroom> search(String keyword) {
        return classroomRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword);
    }

    @CacheEvict(value = "classrooms", allEntries = true)
    public Classroom update(Long id, Classroom updated) {
        Classroom classroom = getById(id);
        classroom.setName(updated.getName());
        classroom.setCapacity(updated.getCapacity());
        classroom.setBuilding(updated.getBuilding());
        classroom.setFloor(updated.getFloor());
        classroom.setHasProjector(updated.getHasProjector());
        classroom.setHasWhiteboard(updated.getHasWhiteboard());
        classroom.setType(updated.getType());
        return classroomRepository.save(classroom);
    }

    @CacheEvict(value = "classrooms", allEntries = true)
    public void delete(Long id) {
        Classroom classroom = getById(id);
        classroom.softDelete();
        classroomRepository.save(classroom);
    }

    @CacheEvict(value = "classrooms", allEntries = true)
    public void restore(Long id) {
        Classroom classroom = classroomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", id));
        classroom.restore();
        classroomRepository.save(classroom);
    }
}
