package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import java.io.Serializable;
import java.util.Optional;

public class SoftDeleteRepositoryImpl<T extends BaseEntity, ID extends Serializable>
        extends SimpleJpaRepository<T, ID> implements SoftDeleteRepository<T, ID> {

    private final EntityManager entityManager;

    public SoftDeleteRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    @Override
    public void softDeleteById(ID id) {
        findById(id).ifPresent(entity -> {
            entity.softDelete();
            save(entity);
        });
    }

    @Override
    public Optional<T> findByIdAndDeletedFalse(ID id) {
        return findById(id).filter(entity -> !entity.isDeleted());
    }
}
