package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.TypeActivite;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "activite_pedagogique")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE activite_pedagogique SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ActivitePedagogique extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeActivite type;

    @Column(name = "volume_horaire", nullable = false)
    private Integer volumeHoraire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "element_de_module_id", nullable = false)
    private ElementDeModule elementDeModule;
}
