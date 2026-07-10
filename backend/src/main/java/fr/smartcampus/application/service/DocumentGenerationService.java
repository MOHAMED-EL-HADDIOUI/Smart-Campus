package fr.smartcampus.application.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceGray;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import fr.smartcampus.domain.entity.*;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.enums.AttendanceStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentGenerationService {

    private static final DeviceRgb UNIVERSITY_BLUE = new DeviceRgb(0, 51, 102);
    private static final DeviceRgb LIGHT_BLUE = new DeviceRgb(220, 230, 241);

    private final StudentRepository studentRepository;
    private final FiliereRepository filiereRepository;
    private final GradeRepository gradeRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnseignantRepository enseignantRepository;
    private final AffectationEnseignementRepository affectationEnseignementRepository;
    private final DepartementRepository departementRepository;
    private final ModuleRepository moduleRepository;

    @Transactional(readOnly = true)
    public byte[] generateEnrollmentCertificate(Long studentId) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        Filiere filiere = filiereRepository.findById(student.getFiliereId()).orElse(null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4);
        document.setMargins(60, 60, 60, 60);

        var font = PdfFontFactory.createFont();
        var boldFont = PdfFontFactory.createFont();

        addUniversityHeader(document, font, boldFont);
        document.add(new Paragraph("\n"));

        document.add(new Paragraph("CERTIFICATE OF ENROLLMENT")
                .setFont(boldFont)
                .setFontSize(20)
                .setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));

        String studentName = student.getFirstName() + " " + student.getLastName();
        String filiereName = filiere != null ? filiere.getTitre() : "N/A";

        document.add(new Paragraph("This is to certify that:")
                .setFont(font).setFontSize(12).setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));

        document.add(new Paragraph(studentName)
                .setFont(boldFont).setFontSize(16).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));

        document.add(new Paragraph("Student Code: " + student.getStudentCode())
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));

        document.add(new Paragraph("is duly enrolled as a student in the program:")
                .setFont(font).setFontSize(12).setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));

        document.add(new Paragraph(filiereName)
                .setFont(boldFont).setFontSize(14).setTextAlignment(TextAlignment.CENTER).setMarginBottom(20));

        if (student.getEnrollmentDate() != null) {
            document.add(new Paragraph("Enrollment Date: " + student.getEnrollmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(5));
        }

        document.add(new Paragraph("Current Level: " + (student.getCurrentLevel() != null ? student.getCurrentLevel() : "N/A"))
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(5));

        document.add(new Paragraph("Status: " + (student.getStatus() != null ? student.getStatus().name() : "N/A"))
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(30));

        addSignatureBlock(document, font);

        document.close();
        return baos.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateTranscript(Long studentId) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        List<Grade> grades = gradeRepository.findByStudentId(studentId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4);
        document.setMargins(40, 40, 40, 40);

        var font = PdfFontFactory.createFont();
        var boldFont = PdfFontFactory.createFont();

        addUniversityHeader(document, font, boldFont);

        document.add(new Paragraph("ACADEMIC TRANSCRIPT")
                .setFont(boldFont).setFontSize(20).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

        String studentName = student.getFirstName() + " " + student.getLastName();
        document.add(new Paragraph("Student: " + studentName + " | Code: " + student.getStudentCode())
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(5));

        document.add(new Paragraph("GPA: " + (student.getGpa() != null ? String.format("%.2f", student.getGpa()) : "N/A")
                        + " | ECTS Credits: " + (student.getEctsCredits() != null ? student.getEctsCredits() : 0))
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

        if (!grades.isEmpty()) {
            Table table = new Table(UnitValue.createPercentArray(new float[]{15, 15, 12, 12, 12, 12, 12, 12}))
                    .useAllAvailableWidth();

            String[] headers = {"Semester", "Module", "CA", "Assign.", "Project", "Practical", "Final", "Overall"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setFont(boldFont).setFontSize(9))
                        .setBackgroundColor(UNIVERSITY_BLUE)
                        .setFontColor(ColorConstants.WHITE)
                        .setPadding(5)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }

            boolean alternate = false;
            for (Grade grade : grades) {
                Object[] values = {
                        grade.getSemester() != null ? "S" + grade.getSemester() : "",
                        String.valueOf(grade.getElementDeModuleId()),
                        String.format("%.1f", grade.getContinuousAssessment()),
                        String.format("%.1f", grade.getAssignment()),
                        String.format("%.1f", grade.getProject()),
                        String.format("%.1f", grade.getPracticalWork()),
                        String.format("%.1f", grade.getFinalExam()),
                        String.format("%.1f", grade.getOverallGrade())
                };
                for (Object val : values) {
                    Cell cell = new Cell()
                            .add(new Paragraph(String.valueOf(val)).setFont(font).setFontSize(9))
                            .setPadding(4);
                    if (alternate) {
                        cell.setBackgroundColor(new DeviceGray(0.95f));
                    }
                    table.addCell(cell);
                }
                alternate = !alternate;
            }
            document.add(table);
        } else {
            document.add(new Paragraph("No grades recorded yet.")
                    .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));
        }

        addSignatureBlock(document, font);
        document.close();
        return baos.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateAttendanceReport(Long studentId) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        long totalSessions = attendanceRecordRepository.countByStudentId(studentId);
        long presentCount = attendanceRecordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        long absentCount = attendanceRecordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.ABSENT);
        long lateCount = attendanceRecordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.LATE);
        long excusedCount = attendanceRecordRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.EXCUSED);
        double attendanceRate = totalSessions > 0 ? (double) presentCount / totalSessions * 100 : 0;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4);
        document.setMargins(60, 60, 60, 60);

        var font = PdfFontFactory.createFont();
        var boldFont = PdfFontFactory.createFont();

        addUniversityHeader(document, font, boldFont);

        document.add(new Paragraph("ATTENDANCE REPORT")
                .setFont(boldFont).setFontSize(20).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

        String studentName = student.getFirstName() + " " + student.getLastName();
        document.add(new Paragraph("Student: " + studentName + " | Code: " + student.getStudentCode())
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(20));

        Table statsTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .useAllAvailableWidth().setMarginBottom(20);

        String[][] stats = {
                {"Total Sessions", String.valueOf(totalSessions)},
                {"Present", String.valueOf(presentCount)},
                {"Absent", String.valueOf(absentCount)},
                {"Late", String.valueOf(lateCount)},
                {"Excused", String.valueOf(excusedCount)},
                {"Attendance Rate", String.format("%.1f%%", attendanceRate)}
        };

        for (String[] row : stats) {
            Cell labelCell = new Cell()
                    .add(new Paragraph(row[0]).setFont(boldFont).setFontSize(11))
                    .setBackgroundColor(LIGHT_BLUE)
                    .setPadding(8);
            Cell valueCell = new Cell()
                    .add(new Paragraph(row[1]).setFont(font).setFontSize(11))
                    .setPadding(8)
                    .setTextAlignment(TextAlignment.RIGHT);
            statsTable.addCell(labelCell);
            statsTable.addCell(valueCell);
        }
        document.add(statsTable);

        document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .setFont(font).setFontSize(9).setFontColor(DeviceGray.GRAY)
                .setTextAlignment(TextAlignment.RIGHT));

        addSignatureBlock(document, font);
        document.close();
        return baos.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateTeacherWorkloadReport(Long teacherId) throws IOException {
        Enseignant enseignant = enseignantRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", teacherId));

        List<AffectationEnseignement> affectations = affectationEnseignementRepository
                .findByEnseignantId(teacherId, org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4);
        document.setMargins(40, 40, 40, 40);

        var font = PdfFontFactory.createFont();
        var boldFont = PdfFontFactory.createFont();

        addUniversityHeader(document, font, boldFont);

        document.add(new Paragraph("TEACHER WORKLOAD REPORT")
                .setFont(boldFont).setFontSize(20).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

        document.add(new Paragraph("Teacher: " + enseignant.getPrenom() + " " + enseignant.getNom())
                .setFont(font).setFontSize(12).setTextAlignment(TextAlignment.CENTER).setMarginBottom(5));

        document.add(new Paragraph("Email: " + enseignant.getEmail())
                .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER).setMarginBottom(20));

        if (!affectations.isEmpty()) {
            Table table = new Table(UnitValue.createPercentArray(new float[]{15, 15, 35, 15, 20}))
                    .useAllAvailableWidth();

            String[] headers = {"ID", "Start Date", "Activity Type", "End Date", "Year"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setFont(boldFont).setFontSize(9))
                        .setBackgroundColor(UNIVERSITY_BLUE)
                        .setFontColor(ColorConstants.WHITE)
                        .setPadding(5)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }

            boolean alternate = false;
            for (AffectationEnseignement aff : affectations) {
                String activityDesc = "N/A";
                if (aff.getActivitePedagogique() != null) {
                    String typeName = aff.getActivitePedagogique().getType() != null
                            ? aff.getActivitePedagogique().getType().name() : "";
                    Integer volume = aff.getActivitePedagogique().getVolumeHoraire();
                    activityDesc = typeName + (volume != null ? " (" + volume + "h)" : "");
                }
                Object[] values = {
                        String.valueOf(aff.getId()),
                        aff.getDateDebut() != null ? aff.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "",
                        activityDesc,
                        aff.getDateFin() != null ? aff.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "",
                        aff.getAnneeUniversitaire() != null ? aff.getAnneeUniversitaire().getLibelle() : ""
                };
                for (Object val : values) {
                    Cell cell = new Cell()
                            .add(new Paragraph(String.valueOf(val)).setFont(font).setFontSize(9))
                            .setPadding(4);
                    if (alternate) {
                        cell.setBackgroundColor(new DeviceGray(0.95f));
                    }
                    table.addCell(cell);
                }
                alternate = !alternate;
            }
            document.add(table);
        } else {
            document.add(new Paragraph("No teaching assignments found.")
                    .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER));
        }

        addSignatureBlock(document, font);
        document.close();
        return baos.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateDepartmentReport(Long departmentId) throws IOException {
        Departement departement = departementRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Departement", departmentId));

        List<Filiere> filieres = filiereRepository.findByDepartementId(departmentId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4);
        document.setMargins(40, 40, 40, 40);

        var font = PdfFontFactory.createFont();
        var boldFont = PdfFontFactory.createFont();

        addUniversityHeader(document, font, boldFont);

        document.add(new Paragraph("DEPARTMENT REPORT")
                .setFont(boldFont).setFontSize(20).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(15));

        document.add(new Paragraph("Department: " + departement.getNom())
                .setFont(boldFont).setFontSize(14).setTextAlignment(TextAlignment.CENTER).setMarginBottom(20));

        document.add(new Paragraph("Filieres (" + filieres.size() + "):")
                .setFont(boldFont).setFontSize(12).setMarginBottom(10));

        if (!filieres.isEmpty()) {
            Table table = new Table(UnitValue.createPercentArray(new float[]{20, 80}))
                    .useAllAvailableWidth();

            String[] headers = {"ID", "Filiere Name"};
            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setFont(boldFont).setFontSize(10))
                        .setBackgroundColor(UNIVERSITY_BLUE)
                        .setFontColor(ColorConstants.WHITE)
                        .setPadding(6)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }

            boolean alternate = false;
            for (Filiere f : filieres) {
                Cell idCell = new Cell()
                        .add(new Paragraph(String.valueOf(f.getId())).setFont(font).setFontSize(9))
                        .setPadding(5);
                Cell nameCell = new Cell()
                        .add(new Paragraph(f.getTitre()).setFont(font).setFontSize(9))
                        .setPadding(5);
                if (alternate) {
                    idCell.setBackgroundColor(new DeviceGray(0.95f));
                    nameCell.setBackgroundColor(new DeviceGray(0.95f));
                }
                table.addCell(idCell);
                table.addCell(nameCell);
                alternate = !alternate;
            }
            document.add(table);
        } else {
            document.add(new Paragraph("No filieres found in this department.")
                    .setFont(font).setFontSize(11).setTextAlignment(TextAlignment.CENTER));
        }

        document.add(new Paragraph("\nReport generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .setFont(font).setFontSize(9).setFontColor(DeviceGray.GRAY)
                .setTextAlignment(TextAlignment.RIGHT));

        addSignatureBlock(document, font);
        document.close();
        return baos.toByteArray();
    }

    private void addUniversityHeader(Document document, PdfFont font, PdfFont boldFont) {
        document.add(new Paragraph("SMARTCAMPUS UNIVERSITY")
                .setFont(boldFont).setFontSize(16).setFontColor(UNIVERSITY_BLUE)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(2));

        document.add(new Paragraph("Excellence in Education")
                .setFont(font).setFontSize(10).setFontColor(DeviceGray.GRAY)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(5));

        Table line = new Table(UnitValue.createPercentArray(1)).useAllAvailableWidth();
        line.addCell(new Cell().setBackgroundColor(UNIVERSITY_BLUE).setHeight(2));
        document.add(line.setMarginBottom(10));
    }

    private void addSignatureBlock(Document document, PdfFont font) {
        document.add(new Paragraph("\n\n"));
        Table sigTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .useAllAvailableWidth();

        Cell leftSig = new Cell()
                .add(new Paragraph("________________________").setFont(font).setFontSize(10))
                .add(new Paragraph("Director of Studies").setFont(font).setFontSize(10))
                .setTextAlignment(TextAlignment.CENTER)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);

        Cell rightSig = new Cell()
                .add(new Paragraph("________________________").setFont(font).setFontSize(10))
                .add(new Paragraph("Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                        .setFont(font).setFontSize(10))
                .setTextAlignment(TextAlignment.CENTER)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);

        sigTable.addCell(leftSig);
        sigTable.addCell(rightSig);
        document.add(sigTable);
    }
}
