package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PluginSandboxService {

    private final PluginService pluginService;
    private final ObjectMapper objectMapper;

    private static final Set<String> ALLOWED_PERMISSIONS = Set.of(
            "read:students",
            "write:students",
            "read:teachers",
            "write:teachers",
            "read:courses",
            "write:courses",
            "read:grades",
            "write:grades",
            "read:attendance",
            "write:attendance",
            "read:exams",
            "write:exams",
            "read:classrooms",
            "write:classrooms",
            "read:departments",
            "write:departments",
            "read:users",
            "write:users",
            "read:notifications",
            "write:notifications",
            "read:reports",
            "write:reports",
            "admin:plugins"
    );

    private static final Set<String> RESTRICTED_PERMISSIONS = Set.of(
            "admin:plugins",
            "admin:users",
            "admin:system"
    );

    public Map<String, Object> validatePluginPermissions(Long pluginId) {
        Plugin plugin = pluginService.getById(pluginId);
        Map<String, Object> result = new HashMap<>();
        result.put("pluginId", pluginId);
        result.put("pluginName", plugin.getName());
        result.put("valid", true);
        result.put("violations", new ArrayList<String>());
        result.put("warnings", new ArrayList<String>());

        if (plugin.getPermissions() == null || plugin.getPermissions().isEmpty()) {
            result.put("valid", false);
            ((List<String>) result.get("violations")).add("No permissions defined");
            return result;
        }

        try {
            JsonNode permissionsNode = objectMapper.readTree(plugin.getPermissions());
            List<String> requestedPermissions = new ArrayList<>();

            if (permissionsNode.isArray()) {
                permissionsNode.forEach(node -> requestedPermissions.add(node.asText()));
            } else if (permissionsNode.isObject()) {
                permissionsNode.fields().forEachRemaining(entry ->
                        requestedPermissions.add(entry.getKey()));
            }

            List<String> violations = new ArrayList<>();
            List<String> warnings = new ArrayList<>();

            for (String permission : requestedPermissions) {
                if (!ALLOWED_PERMISSIONS.contains(permission)) {
                    violations.add("Unknown permission: " + permission);
                }
                if (RESTRICTED_PERMISSIONS.contains(permission)) {
                    warnings.add("Restricted permission requested: " + permission);
                }
            }

            result.put("violations", violations);
            result.put("warnings", warnings);
            result.put("valid", violations.isEmpty());

        } catch (Exception e) {
            log.error("Error parsing plugin permissions for plugin {}", pluginId, e);
            result.put("valid", false);
            ((List<String>) result.get("violations")).add("Invalid permissions JSON format");
        }

        return result;
    }

    public boolean hasPermission(Long pluginId, String permission) {
        Map<String, Object> validation = validatePluginPermissions(pluginId);
        if (!(boolean) validation.get("valid")) {
            return false;
        }

        Plugin plugin = pluginService.getById(pluginId);
        try {
            JsonNode permissionsNode = objectMapper.readTree(plugin.getPermissions());
            if (permissionsNode.isArray()) {
                for (JsonNode node : permissionsNode) {
                    if (node.asText().equals(permission)) {
                        return true;
                    }
                }
            } else if (permissionsNode.isObject()) {
                return permissionsNode.has(permission);
            }
        } catch (Exception e) {
            log.error("Error checking permission for plugin {}", pluginId, e);
        }
        return false;
    }

    public Map<String, Object> getPluginResourceLimits(Long pluginId) {
        Map<String, Object> limits = new HashMap<>();
        limits.put("pluginId", pluginId);
        limits.put("maxMemoryMb", 256);
        limits.put("maxExecutionTimeMs", 30000);
        limits.put("maxApiCallsPerMinute", 100);
        limits.put("maxStorageMb", 100);
        limits.put("allowedFileTypes", List.of("json", "csv", "txt", "xml"));
        return limits;
    }

    public Map<String, Object> executeInSandbox(Long pluginId, String action, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("pluginId", pluginId);
        result.put("action", action);
        result.put("success", true);
        result.put("result", Collections.emptyMap());
        result.put("executionTimeMs", 0);
        result.put("sandboxMode", "isolated");

        log.info("Executing plugin {} action '{}' in sandbox", pluginId, action);
        return result;
    }
}
