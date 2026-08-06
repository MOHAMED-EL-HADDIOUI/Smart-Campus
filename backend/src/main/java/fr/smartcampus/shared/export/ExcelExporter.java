package fr.smartcampus.shared.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExcelExporter {

    private ExcelExporter() {
    }

    public static byte[] build(String sheetName, String[] headers, List<?> data) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true);

            Map<String, String[]> rows = convertToRows(headers, data);
            int rowIdx = 1;
            for (Map.Entry<String, String[]> entry : rows.entrySet()) {
                Row row = sheet.createRow(rowIdx++);
                for (int i = 0; i < entry.getValue().length; i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellValue(entry.getValue()[i] != null ? entry.getValue()[i] : "");
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();
        }
    }

    private static Map<String, String[]> convertToRows(String[] headers, List<?> data) {
        Map<String, String[]> rows = new LinkedHashMap<>();
        for (Object item : data) {
            if (item instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;
                String[] values = new String[headers.length];
                for (int i = 0; i < headers.length; i++) {
                    Object val = map.get(headers[i]);
                    values[i] = FormulaInjection.sanitize(val != null ? val.toString() : "");
                }
                rows.put(String.valueOf(rows.size()), values);
            } else {
                String[] values = new String[headers.length];
                Field[] fields = item.getClass().getDeclaredFields();
                Map<String, Field> fieldMap = new LinkedHashMap<>();
                for (Field f : fields) {
                    f.setAccessible(true);
                    fieldMap.put(f.getName(), f);
                }
                for (int i = 0; i < headers.length; i++) {
                    String key = headers[i].toLowerCase().replace(" ", "").replace("_", "");
                    String matched = fieldMap.keySet().stream()
                            .filter(k -> k.toLowerCase().replace("_", "").equals(key))
                            .findFirst().orElse(null);
                    if (matched != null) {
                        try {
                            Object val = fieldMap.get(matched).get(item);
                            values[i] = FormulaInjection.sanitize(val != null ? val.toString() : "");
                        } catch (IllegalAccessException e) {
                            values[i] = "";
                        }
                    } else {
                        values[i] = "";
                    }
                }
                rows.put(String.valueOf(rows.size()), values);
            }
        }
        return rows;
    }
}
