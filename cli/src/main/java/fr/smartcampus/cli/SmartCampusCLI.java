package fr.smartcampus.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * SmartCampus CLI - Command Line Interface for the SmartCampus PaaS Platform.
 * 
 * Features:
 * - Interactive and command modes
 * - Multiple output formats (JSON, table, CSV)
 * - Full CRUD operations
 * - Authentication management
 * - Pagination support
 */
public class SmartCampusCLI {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/api";
    private static final String VERSION = "4.0.0";

    private String baseUrl;
    private String accessToken;
    private String refreshToken;
    private OutputFormat outputFormat = OutputFormat.TABLE;

    private enum OutputFormat {
        JSON, TABLE, CSV
    }

    public SmartCampusCLI(String baseUrl) {
        this.baseUrl = baseUrl != null ? baseUrl : DEFAULT_BASE_URL;
    }

    // ==================== Main Entry Point ====================

    public static void main(String[] args) {
        SmartCampusCLI cli = new SmartCampusCLI(System.getenv("SMARTCAMPUS_API_URL"));
        
        if (args.length == 0) {
            cli.runInteractiveMode();
        } else {
            cli.runCommandMode(args);
        }
    }

    // ==================== Interactive Mode ====================

    private void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("SmartCampus CLI v" + VERSION);
        System.out.println("Type 'help' for available commands, 'exit' to quit.\n");

        while (true) {
            System.out.print("smartcampus> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;
            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                System.out.println("Goodbye!");
                break;
            }

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            String args = parts.length > 1 ? parts[1] : "";

            try {
                executeCommand(command, args);
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    // ==================== Command Mode ====================

    private void runCommandMode(String[] args) {
        String command = args[0].toLowerCase();
        String argsStr = String.join(" ", args, 1, args.length);

        try {
            executeCommand(command, argsStr);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    // ==================== Command Router ====================

    private void executeCommand(String command, String args) throws Exception {
        switch (command) {
            case "help":
                showHelp();
                break;
            case "version":
                System.out.println("SmartCampus CLI v" + VERSION);
                break;
            case "login":
                handleLogin(args);
                break;
            case "logout":
                handleLogout();
                break;
            case "list":
                handleList(args);
                break;
            case "get":
                handleGet(args);
                break;
            case "create":
                handleCreate(args);
                break;
            case "update":
                handleUpdate(args);
                break;
            case "delete":
                handleDelete(args);
                break;
            case "search":
                handleSearch(args);
                break;
            case "stats":
                handleStats();
                break;
            case "format":
                handleFormat(args);
                break;
            default:
                System.err.println("Unknown command: " + command + ". Type 'help' for available commands.");
        }
    }

    // ==================== Help ====================

    private void showHelp() {
        System.out.println("""
            SmartCampus CLI v""" + VERSION + """
            
            Usage: smartcampus <command> [options]
            
            Commands:
              help                          Show this help message
              version                       Show version
              login <username> <password>   Authenticate with the API
              logout                        Clear authentication
              list <entity> [options]       List entities (departments, filieres, modules, etc.)
              get <entity> <id>             Get a specific entity
              create <entity> <data>        Create a new entity
              update <entity> <id> <data>   Update an entity
              delete <entity> <id>          Delete an entity
              search <query>                Global search
              stats                         Get dashboard statistics
              format <json|table|csv>       Set output format
            
            Entities:
              departments, filieres, accreditations, etapes, modules,
              elements, activites, enseignants, diplomes, annees,
              periodes, reunions, coordinations, affectations
            
            Options:
              --page <n>                    Page number (default: 0)
              --size <n>                    Page size (default: 20)
              --format <json|table|csv>     Output format
            
            Examples:
              smartcampus login admin admin123
              smartcampus list departments --page 0 --size 10
              smartcampus get modules 1
              smartcampus search "informatique"
              smartcampus format json
            """);
    }

    // ==================== Authentication Commands ====================

    private void handleLogin(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.err.println("Usage: login <username> <password>");
            return;
        }

        String username = parts[0];
        String password = parts[1];

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        String response = post("/auth/login", body);
        Map<String, Object> data = parseJson(response);

        this.accessToken = (String) data.get("accessToken");
        this.refreshToken = (String) data.get("refreshToken");

        System.out.println("Login successful!");
        System.out.println("Token type: " + data.get("tokenType"));
    }

    private void handleLogout() {
        this.accessToken = null;
        this.refreshToken = null;
        System.out.println("Logged out successfully.");
    }

    // ==================== List Command ====================

    private void handleList(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 1) {
            System.err.println("Usage: list <entity> [--page <n>] [--size <n>]");
            return;
        }

        String entity = parts[0].toLowerCase();
        int page = parseArg(parts, "--page", 0);
        int size = parseArg(parts, "--size", 20);

        String endpoint = getEntityEndpoint(entity);
        if (endpoint == null) {
            System.err.println("Unknown entity: " + entity);
            return;
        }

        String response = get(endpoint + "?page=" + page + "&size=" + size);
        Map<String, Object> data = parseJson(response);

        outputData(data, entity);
    }

    // ==================== Get Command ====================

    private void handleGet(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.err.println("Usage: get <entity> <id>");
            return;
        }

        String entity = parts[0].toLowerCase();
        String id = parts[1];

        String endpoint = getEntityEndpoint(entity);
        if (endpoint == null) {
            System.err.println("Unknown entity: " + entity);
            return;
        }

        String response = get(endpoint + "/" + id);
        Map<String, Object> data = parseJson(response);

        outputSingleEntity(data, entity);
    }

    // ==================== Create Command ====================

    private void handleCreate(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.err.println("Usage: create <entity> <json-data>");
            return;
        }

        String entity = parts[0].toLowerCase();
        String jsonData = args.substring(parts[0].length()).trim();

        String endpoint = getEntityEndpoint(entity);
        if (endpoint == null) {
            System.err.println("Unknown entity: " + entity);
            return;
        }

        Map<String, Object> body = parseJson(jsonData);
        String response = post(endpoint, body);

        System.out.println("Created successfully:");
        System.out.println(response);
    }

    // ==================== Update Command ====================

    private void handleUpdate(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 3) {
            System.err.println("Usage: update <entity> <id> <json-data>");
            return;
        }

        String entity = parts[0].toLowerCase();
        String id = parts[1];
        String jsonData = args.substring(parts[0].length() + parts[1].length()).trim();

        String endpoint = getEntityEndpoint(entity);
        if (endpoint == null) {
            System.err.println("Unknown entity: " + entity);
            return;
        }

        Map<String, Object> body = parseJson(jsonData);
        String response = put(endpoint + "/" + id, body);

        System.out.println("Updated successfully:");
        System.out.println(response);
    }

    // ==================== Delete Command ====================

    private void handleDelete(String args) throws Exception {
        String[] parts = args.split("\\s+");
        if (parts.length < 2) {
            System.err.println("Usage: delete <entity> <id>");
            return;
        }

        String entity = parts[0].toLowerCase();
        String id = parts[1];

        String endpoint = getEntityEndpoint(entity);
        if (endpoint == null) {
            System.err.println("Unknown entity: " + entity);
            return;
        }

        delete(endpoint + "/" + id);
        System.out.println("Deleted successfully.");
    }

    // ==================== Search Command ====================

    private void handleSearch(String args) throws Exception {
        if (args.isEmpty()) {
            System.err.println("Usage: search <query>");
            return;
        }

        String encodedQuery = URLEncoder.encode(args.trim(), StandardCharsets.UTF_8);
        String response = get("/search?q=" + encodedQuery);
        
        System.out.println("Search results:");
        System.out.println(response);
    }

    // ==================== Stats Command ====================

    private void handleStats() throws Exception {
        String response = get("/dashboard/stats");
        Map<String, Object> data = parseJson(response);

        System.out.println("Dashboard Statistics:");
        System.out.println("─────────────────────");
        System.out.println("Total Departments:      " + data.get("totalDepartments"));
        System.out.println("Total Programs:         " + data.get("totalPrograms"));
        System.out.println("Total Modules:          " + data.get("totalModules"));
        System.out.println("Total Teachers:         " + data.get("totalTeachers"));
        System.out.println("Active Accreditations:  " + data.get("activeAccreditations"));
        System.out.println("Upcoming Activities:    " + data.get("upcomingActivities"));
    }

    // ==================== Format Command ====================

    private void handleFormat(String args) {
        String format = args.trim().toLowerCase();
        switch (format) {
            case "json":
                outputFormat = OutputFormat.JSON;
                System.out.println("Output format set to JSON");
                break;
            case "table":
                outputFormat = OutputFormat.TABLE;
                System.out.println("Output format set to TABLE");
                break;
            case "csv":
                outputFormat = OutputFormat.CSV;
                System.out.println("Output format set to CSV");
                break;
            default:
                System.err.println("Unknown format: " + format + ". Use json, table, or csv.");
        }
    }

    // ==================== Entity Endpoints ====================

    private String getEntityEndpoint(String entity) {
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("departments", "/departements");
        endpoints.put("filieres", "/filieres");
        endpoints.put("accreditations", "/accreditations");
        endpoints.put("etapes", "/etapes");
        endpoints.put("modules", "/modules");
        endpoints.put("elements", "/elements");
        endpoints.put("activites", "/activites");
        endpoints.put("enseignants", "/enseignants");
        endpoints.put("diplomes", "/diplomes");
        endpoints.put("annees", "/annees-universitaires");
        endpoints.put("periodes", "/periodes");
        endpoints.put("reunions", "/reunions");
        endpoints.put("coordinations", "/coordinations");
        endpoints.put("affectations", "/affectations-enseignement");
        endpoints.put("notifications", "/notifications");
        endpoints.put("audit-logs", "/audit-logs");

        return endpoints.get(entity);
    }

    // ==================== Output Formatting ====================

    private void outputData(Map<String, Object> data, String entity) {
        switch (outputFormat) {
            case JSON:
                System.out.println(toJsonString(data));
                break;
            case CSV:
                outputCsv(data, entity);
                break;
            case TABLE:
            default:
                outputTable(data, entity);
                break;
        }
    }

    private void outputSingleEntity(Map<String, Object> data, String entity) {
        switch (outputFormat) {
            case JSON:
                System.out.println(toJsonString(data));
                break;
            case CSV:
                outputSingleCsv(data);
                break;
            case TABLE:
            default:
                outputSingleTable(data);
                break;
        }
    }

    @SuppressWarnings("unchecked")
    private void outputTable(Map<String, Object> data, String entity) {
        var content = (java.util.List<Map<String, Object>>) data.get("content");
        if (content == null || content.isEmpty()) {
            System.out.println("No data found.");
            return;
        }

        // Print pagination info
        System.out.println("Page " + data.get("page") + " of " + data.get("totalPages") + 
                          " (Total: " + data.get("totalElements") + " records)");
        System.out.println("─".repeat(60));

        // Print headers
        Map<String, Object> firstRow = content.get(0);
        String[] headers = firstRow.keySet().toArray(new String[0]);
        
        StringBuilder headerLine = new StringBuilder();
        StringBuilder separator = new StringBuilder();
        for (String header : headers) {
            String col = String.format("%-20s", header);
            headerLine.append(col).append(" │ ");
            separator.append("─".repeat(20)).append("─┼─");
        }
        
        System.out.println(headerLine);
        System.out.println(separator);

        // Print rows
        for (Map<String, Object> row : content) {
            StringBuilder rowLine = new StringBuilder();
            for (String header : headers) {
                Object value = row.get(header);
                String cell = String.format("%-20s", value != null ? value.toString() : "null");
                rowLine.append(cell).append(" │ ");
            }
            System.out.println(rowLine);
        }
    }

    @SuppressWarnings("unchecked")
    private void outputSingleTable(Map<String, Object> data) {
        System.out.println("─".repeat(40));
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            System.out.printf("%-20s │ %s%n", entry.getKey(), entry.getValue());
        }
        System.out.println("─".repeat(40));
    }

    @SuppressWarnings("unchecked")
    private void outputCsv(Map<String, Object> data, String entity) {
        var content = (java.util.List<Map<String, Object>>) data.get("content");
        if (content == null || content.isEmpty()) {
            return;
        }

        // Print CSV header
        Map<String, Object> firstRow = content.get(0);
        System.out.println(String.join(",", firstRow.keySet()));

        // Print CSV rows
        for (Map<String, Object> row : content) {
            StringBuilder line = new StringBuilder();
            boolean first = true;
            for (Object value : row.values()) {
                if (!first) line.append(",");
                line.append(escapeCsv(value != null ? value.toString() : ""));
                first = false;
            }
            System.out.println(line);
        }
    }

    private void outputSingleCsv(Map<String, Object> data) {
        System.out.println(String.join(",", data.keySet()));
        StringBuilder line = new StringBuilder();
        boolean first = true;
        for (Object value : data.values()) {
            if (!first) line.append(",");
            line.append(escapeCsv(value != null ? value.toString() : ""));
            first = false;
        }
        System.out.println(line);
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ==================== HTTP Methods ====================

    private String get(String path) throws Exception {
        HttpURLConnection conn = createConnection(path, "GET");
        return readResponse(conn);
    }

    private String post(String path, Map<String, String> body) throws Exception {
        HttpURLConnection conn = createConnection(path, "POST");
        conn.setDoOutput(true);
        
        String jsonBody = toJsonString(body);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
        
        return readResponse(conn);
    }

    private String put(String path, Map<String, String> body) throws Exception {
        HttpURLConnection conn = createConnection(path, "PUT");
        conn.setDoOutput(true);
        
        String jsonBody = toJsonString(body);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
        
        return readResponse(conn);
    }

    private void delete(String path) throws Exception {
        HttpURLConnection conn = createConnection(path, "DELETE");
        readResponse(conn);
    }

    private HttpURLConnection createConnection(String path, String method) throws Exception {
        URL url = new URL(baseUrl + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);

        if (accessToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        }

        return conn;
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        int statusCode = conn.getResponseCode();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream()))) {
            
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            if (statusCode >= 400) {
                throw new Exception("HTTP " + statusCode + ": " + response.toString());
            }

            return response.toString();
        }
    }

    // ==================== JSON Helpers ====================

    private String toJsonString(Object obj) {
        // Simple JSON serialization - in production use Jackson/Gson
        if (obj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) obj;
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(escapeJson(entry.getKey())).append("\":");
                sb.append("\"").append(escapeJson(entry.getValue())).append("\"");
                first = false;
            }
            return sb.append("}").toString();
        }
        return obj.toString();
    }

    private String escapeJson(String str) {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJson(String json) {
        // Simple JSON parser - in production use Jackson/Gson
        // This is a placeholder implementation
        Map<String, Object> map = new HashMap<>();
        // For now, return the raw string in a map
        map.put("_raw", json);
        return map;
    }

    // ==================== Argument Helpers ====================

    private int parseArg(String[] args, String flag, int defaultValue) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(flag)) {
                try {
                    return Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }
}
