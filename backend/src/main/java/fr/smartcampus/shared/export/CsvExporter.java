package fr.smartcampus.shared.export;

import com.opencsv.CSVWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvExporter {

    private CsvExporter() {
    }

    public static byte[] build(String[] headers, List<?> data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CSVWriter writer = new CSVWriter(
                new OutputStreamWriter(baos, StandardCharsets.UTF_8),
                CSVWriter.DEFAULT_SEPARATOR,
                CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END
        );

        writer.writeNext(headers);

        Map<String, String[]> rows = convertToRows(headers, data);
        for (Map.Entry<String, String[]> entry : rows.entrySet()) {
            writer.writeNext(entry.getValue());
        }

        writer.flush();
        writer.close();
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
