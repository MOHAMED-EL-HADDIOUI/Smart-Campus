package fr.smartcampus.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class StudentEnrolledEvent extends BaseEvent {

    private Long studentId;
    private String studentEmail;
    private Long programId;
    private String programName;
    private Long academicYearId;

    public static StudentEnrolledEvent of(Long studentId, String studentEmail,
                                          Long programId, String programName,
                                          Long academicYearId, String tenantId) {
        return StudentEnrolledEvent.builder()
                .eventType("student.enrolled")
                .studentId(studentId)
                .studentEmail(studentEmail)
                .programId(programId)
                .programName(programName)
                .academicYearId(academicYearId)
                .tenantId(tenantId)
                .build();
    }
}
