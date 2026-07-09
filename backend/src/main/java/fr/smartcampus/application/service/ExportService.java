package fr.smartcampus.application.service;

import fr.smartcampus.shared.export.CsvExporter;
import fr.smartcampus.shared.export.ExcelExporter;
import fr.smartcampus.shared.export.PdfTableBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
@Slf4j
public class ExportService {

    public byte[] exportToPdf(List<?> data, String[] headers, String title) {
        try {
            return PdfTableBuilder.build(title, headers, data);
        } catch (IOException e) {
            log.error("Failed to generate PDF export", e);
            throw new RuntimeException("Failed to generate PDF export", e);
        }
    }

    public byte[] exportToExcel(List<?> data, String[] headers, String sheetName) {
        try {
            return ExcelExporter.build(sheetName, headers, data);
        } catch (IOException e) {
            log.error("Failed to generate Excel export", e);
            throw new RuntimeException("Failed to generate Excel export", e);
        }
    }

    public byte[] exportToCsv(List<?> data, String[] headers) {
        try {
            return CsvExporter.build(headers, data);
        } catch (IOException e) {
            log.error("Failed to generate CSV export", e);
            throw new RuntimeException("Failed to generate CSV export", e);
        }
    }
}
