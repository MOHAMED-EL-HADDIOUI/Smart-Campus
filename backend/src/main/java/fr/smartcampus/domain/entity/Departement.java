package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

/**
 * Academic department entity representing an organizational unit within a university.
 */
@Entity
@Table(name = "departement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Departement extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String nom;

    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @BatchSize(size = 20)
    @Builder.Default
    private List<Filiere> filieres = new ArrayList<>();

    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @BatchSize(size = 20)
    @Builder.Default
    private List<AffectationDept> affectationDepts = new ArrayList<>();

    /**
     * Add a filiere to this department.
     */
    public void addFiliere(Filiere filiere) {
        filieres.add(filiere);
        filiere.setDepartement(this);
    }

    /**
     * Remove a filiere from this department.
     */
    public void removeFiliere(Filiere filiere) {
        filieres.remove(filiere);
        filiere.setDepartement(null);
    }

    @Override
    public String toString() {
        return "Departement{id=" + getId() + ", nom='" + nom + "'}";
    }
}
