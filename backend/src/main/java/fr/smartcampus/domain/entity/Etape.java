package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "etape")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE etape SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Etape extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String intitule;

    @Column(nullable = false, unique = true)
    private String abreviation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accreditation_id", nullable = false)
    private Accreditation accreditation;
}
