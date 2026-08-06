package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.ClassroomType;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "classroom")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE classroom SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Classroom extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer capacity;

    @Column(length = 100)
    private String building;

    @Column(length = 10)
    private String floor;

    @Column(name = "has_projector")
    @Builder.Default
    private Boolean hasProjector = false;

    @Column(name = "has_whiteboard")
    @Builder.Default
    private Boolean hasWhiteboard = false;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private ClassroomType type = ClassroomType.LECTURE_HALL;
}
