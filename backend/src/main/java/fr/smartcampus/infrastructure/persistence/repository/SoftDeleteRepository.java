package fr.smartcampus.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

@NoRepositoryBean
public interface SoftDeleteRepository<T, ID> extends JpaRepository<T, ID> {

    void softDeleteById(ID id);

    Optional<T> findByIdAndDeletedFalse(ID id);
}
