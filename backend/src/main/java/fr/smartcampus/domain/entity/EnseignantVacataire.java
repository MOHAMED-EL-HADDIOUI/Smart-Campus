package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("VACATAIRE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EnseignantVacataire extends Enseignant {

    @Column(name = "code_cin", nullable = false, unique = true)
    private String codeCIN;

    @OneToMany(mappedBy = "enseignantVacataire", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @Builder.Default
    private List<Diplome> diplomes = new ArrayList<>();
}
