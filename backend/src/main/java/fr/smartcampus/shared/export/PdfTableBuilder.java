package fr.smartcampus.shared.export;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceGray;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PdfTableBuilder {

    private PdfTableBuilder() {
    }

    public static byte[] build(String title, String[] headers, List<?> data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
        Document document = new Document(pdfDoc, PageSize.A4.rotate());
        document.setMargins(20, 20, 20, 20);

        try {
            PdfFont font = PdfFontFactory.createFont(com.itextpdf.io.font.constants.StandardFonts.HELVETICA);

            document.add(new Paragraph(title)
                    .setFont(font)
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(5));

            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFont(font)
                    .setFontSize(9)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontColor(DeviceGray.GRAY)
                    .setMarginBottom(15));

            Table table = new Table(UnitValue.createPercentArray(headers.length))
                    .useAllAvailableWidth()
                    .setAutoLayout();

            for (String header : headers) {
                Cell cell = new Cell()
                        .add(new Paragraph(header).setFont(font).setFontSize(10).setBold())
                        .setBackgroundColor(ColorConstants.DARK_GRAY)
                        .setFontColor(ColorConstants.WHITE)
                        .setPadding(6)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(cell);
            }

            Map<String, String[]> rows = convertToRows(headers, data);
            boolean alternate = false;
            for (Map.Entry<String, String[]> entry : rows.entrySet()) {
                for (String value : entry.getValue()) {
                    Cell cell = new Cell()
                            .add(new Paragraph(value != null ? value : "").setFont(font).setFontSize(9))
                            .setPadding(5);
                    if (alternate) {
                        cell.setBackgroundColor(new DeviceGray(0.95f));
                    }
                    table.addCell(cell);
                }
                alternate = !alternate;
            }

            document.add(table);
        } catch (Exception e) {
            throw new IOException("Failed to generate PDF", e);
        }

        document.close();
        return baos.toByteArray();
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
                    values[i] = val != null ? val.toString() : "";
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
                            values[i] = val != null ? val.toString() : "";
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
