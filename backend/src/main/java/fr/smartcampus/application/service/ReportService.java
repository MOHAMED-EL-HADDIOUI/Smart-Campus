package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AffectationDept;
import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.Coordination;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.export.PdfTableBuilder;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ReportService {

    private final DepartementRepository departementRepository;
    private final EnseignantRepository enseignantRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;
    private final ModuleRepository moduleRepository;
    private final CoordinationRepository coordinationRepository;
    private final AffectationEnseignementRepository affectationEnseignementRepository;
    private final ElementDeModuleRepository elementDeModuleRepository;
    private final ActivitePedagogiqueRepository activitePedagogiqueRepository;

    public byte[] generateDepartmentReport(Long departmentId) {
        Departement dept = departementRepository.findByIdWithFilieres(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Departement", departmentId));

        List<Map<String, String>> rows = new ArrayList<>();
        if (dept.getAffectationDepts() != null) {
            for (AffectationDept aff : dept.getAffectationDepts()) {
                Map<String, String> row = new LinkedHashMap<>();
                row.put("ID", String.valueOf(aff.getId()));
                row.put("Enseignant", aff.getEnseignantPermanent().getNom() + " " + aff.getEnseignantPermanent().getPrenom());
                row.put("Email", aff.getEnseignantPermanent().getEmail());
                row.put("Grade", aff.getEnseignantPermanent().getGrade().name());
                row.put("Date Debut", String.valueOf(aff.getDateDebut()));
                row.put("Date Fin", String.valueOf(aff.getDateFin()));
                rows.add(row);
            }
        }

        String[] headers = {"ID", "Enseignant", "Email", "Grade", "Date Debut", "Date Fin"};
        try {
            return PdfTableBuilder.build("Departement Report: " + dept.getNom(), headers, rows);
        } catch (IOException e) {
            log.error("Failed to generate department report", e);
            throw new RuntimeException("Failed to generate department report", e);
        }
    }

    public byte[] generateTeacherWorkloadReport(Long teacherId) {
        Enseignant enseignant = enseignantRepository.findByIdWithCoordinationsAndAffectations(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", teacherId));

        List<Map<String, String>> rows = new ArrayList<>();

        for (Coordination coord : enseignant.getCoordinations()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("Type", "Coordination");
            row.put("Module", coord.getModule().getTitre());
            row.put("Annee", coord.getAnneeUniversitaire().getLibelle());
            row.put("Date Debut", String.valueOf(coord.getDateDebut()));
            row.put("Date Fin", String.valueOf(coord.getDateFin()));
            rows.add(row);
        }

        for (AffectationEnseignement aff : enseignant.getAffectationEnseignements()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("Type", "Enseignement");
            row.put("Activite", aff.getActivitePedagogique().getType().name());
            row.put("Volume Horaire", String.valueOf(aff.getActivitePedagogique().getVolumeHoraire()));
            row.put("Annee", aff.getAnneeUniversitaire().getLibelle());
            row.put("Date Debut", String.valueOf(aff.getDateDebut()));
            row.put("Date Fin", String.valueOf(aff.getDateFin()));
            rows.add(row);
        }

        String[] headers = {"Type", "Module", "Activite", "Annee", "Volume Horaire", "Date Debut", "Date Fin"};
        try {
            return PdfTableBuilder.build(
                    "Workload Report: " + enseignant.getNom() + " " + enseignant.getPrenom(),
                    headers, rows);
        } catch (IOException e) {
            log.error("Failed to generate teacher workload report", e);
            throw new RuntimeException("Failed to generate teacher workload report", e);
        }
    }

    public byte[] generateAcademicYearReport(Long yearId) {
        AnneeUniversitaire annee = anneeUniversitaireRepository.findByIdWithAffectations(yearId)
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire", yearId));

        List<Map<String, String>> rows = new ArrayList<>();

        for (AffectationEnseignement aff : annee.getAffectationEnseignements()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("Enseignant", aff.getEnseignant().getNom() + " " + aff.getEnseignant().getPrenom());
            row.put("Activite", aff.getActivitePedagogique().getType().name());
            row.put("Volume Horaire", String.valueOf(aff.getActivitePedagogique().getVolumeHoraire()));
            row.put("Date Debut", String.valueOf(aff.getDateDebut()));
            row.put("Date Fin", String.valueOf(aff.getDateFin()));
            rows.add(row);
        }

        String[] headers = {"Enseignant", "Activite", "Volume Horaire", "Date Debut", "Date Fin"};
        try {
            return PdfTableBuilder.build("Academic Year Report: " + annee.getLibelle(), headers, rows);
        } catch (IOException e) {
            log.error("Failed to generate academic year report", e);
            throw new RuntimeException("Failed to generate academic year report", e);
        }
    }

    public byte[] generateModuleCoordinationReport(Long moduleId) {
        Module module = moduleRepository.findByIdWithCoordinationsAndElements(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        List<Map<String, String>> rows = new ArrayList<>();

        for (Coordination coord : module.getCoordinations()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("ID", String.valueOf(coord.getId()));
            row.put("Coordinateur", coord.getEnseignant().getNom() + " " + coord.getEnseignant().getPrenom());
            row.put("Email", coord.getEnseignant().getEmail());
            row.put("Annee", coord.getAnneeUniversitaire().getLibelle());
            row.put("Date Debut", String.valueOf(coord.getDateDebut()));
            row.put("Date Fin", String.valueOf(coord.getDateFin()));
            rows.add(row);
        }

        for (ElementDeModule edm : module.getElementDeModules()) {
            for (ActivitePedagogique ap : edm.getActivitePedagogiques()) {
                Map<String, String> row = new LinkedHashMap<>();
                row.put("Element", edm.getTitre());
                row.put("Activite", ap.getType().name());
                row.put("Volume Horaire", String.valueOf(ap.getVolumeHoraire()));
                rows.add(row);
            }
        }

        String[] headers = {"ID", "Coordinateur", "Email", "Annee", "Element", "Activite", "Volume Horaire", "Date Debut", "Date Fin"};
        try {
            return PdfTableBuilder.build("Module Coordination Report: " + module.getTitre(), headers, rows);
        } catch (IOException e) {
            log.error("Failed to generate module coordination report", e);
            throw new RuntimeException("Failed to generate module coordination report", e);
        }
    }
}
