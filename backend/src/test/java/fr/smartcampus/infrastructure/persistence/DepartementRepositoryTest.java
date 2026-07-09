package fr.smartcampus.infrastructure.persistence;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.persistence.repository.DepartementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.AUTOMATIC)
@ActiveProfiles("test")
class DepartementRepositoryTest {

    @Autowired
    private DepartementRepository departementRepository;

    @Test
    void save_shouldPersistDepartement() {
        Departement departement = Departement.builder()
                .nom("Informatique")
                .build();

        Departement saved = departementRepository.save(departement);

        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNom()).isEqualTo("Informatique");
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void findById_shouldReturnDepartementWhenExists() {
        Departement departement = Departement.builder()
                .nom("Mathematiques")
                .build();
        Departement saved = departementRepository.save(departement);

        Optional<Departement> found = departementRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getNom()).isEqualTo("Mathematiques");
    }

    @Test
    void findById_shouldReturnEmptyWhenNotExists() {
        Optional<Departement> found = departementRepository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    void save_shouldUpdateTimestamps() {
        Departement departement = Departement.builder()
                .nom("Physique")
                .build();
        Departement saved = departementRepository.save(departement);

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void findAll_shouldReturnAllDepartements() {
        departementRepository.save(Departement.builder().nom("Info").build());
        departementRepository.save(Departement.builder().nom("Maths").build());
        departementRepository.save(Departement.builder().nom("Physique").build());

        var all = departementRepository.findAll();

        assertThat(all).hasSizeGreaterThanOrEqualTo(3);
    }
}
