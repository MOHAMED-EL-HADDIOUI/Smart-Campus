package fr.smartcampus.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class GradePublishedEvent extends BaseEvent {

    private Long studentId;
    private String studentEmail;
    private Long moduleId;
    private String moduleName;
    private BigDecimal grade;
    private String semester;
    private Long academicYearId;

    public static GradePublishedEvent of(Long studentId, String studentEmail,
                                         Long moduleId, String moduleName,
                                         BigDecimal grade, String semester,
                                         Long academicYearId, String tenantId) {
        return GradePublishedEvent.builder()
                .eventType("grade.published")
                .studentId(studentId)
                .studentEmail(studentEmail)
                .moduleId(moduleId)
                .moduleName(moduleName)
                .grade(grade)
                .semester(semester)
                .academicYearId(academicYearId)
                .tenantId(tenantId)
                .build();
    }
}
