package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.GradeEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("PERMANENT")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EnseignantPermanent extends Enseignant {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GradeEnum grade;

    @OneToMany(mappedBy = "enseignantPermanent", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @Builder.Default
    private List<AffectationDept> affectationDepts = new ArrayList<>();
}
