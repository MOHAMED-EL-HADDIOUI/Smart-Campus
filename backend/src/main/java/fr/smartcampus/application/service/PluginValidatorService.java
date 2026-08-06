package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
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
public class PluginValidatorService {

    private final PluginService pluginService;
    private final ObjectMapper objectMapper;

    private static final List<String> REQUIRED_MANIFEST_FIELDS = List.of(
            "name", "version", "description", "author", "type"
    );

    private static final List<String> OPTIONAL_MANIFEST_FIELDS = List.of(
            "homepage", "repository", "license", "keywords", "dependencies",
            "minPlatformVersion", "maxPlatformVersion", "entryPoint", "icon"
    );

    public Map<String, Object> validateManifest(Long pluginId) {
        Plugin plugin = pluginService.getById(pluginId);
        Map<String, Object> result = new HashMap<>();
        result.put("pluginId", pluginId);
        result.put("pluginName", plugin.getName());
        result.put("valid", true);
        result.put("errors", new ArrayList<String>());
        result.put("warnings", new ArrayList<String>());

        if (plugin.getManifest() == null || plugin.getManifest().isEmpty()) {
            result.put("valid", false);
            ((List<String>) result.get("errors")).add("Manifest is required");
            return result;
        }

        try {
            JsonNode manifestNode = objectMapper.readTree(plugin.getManifest());
            List<String> errors = new ArrayList<>();
            List<String> warnings = new ArrayList<>();

            for (String field : REQUIRED_MANIFEST_FIELDS) {
                if (!manifestNode.has(field) || manifestNode.get(field).isNull()) {
                    errors.add("Missing required field: " + field);
                }
            }

            if (manifestNode.has("name")) {
                String manifestName = manifestNode.get("name").asText();
                if (!manifestName.equals(plugin.getName())) {
                    warnings.add("Manifest name '" + manifestName + "' does not match plugin name '" + plugin.getName() + "'");
                }
            }

            if (manifestNode.has("version")) {
                String manifestVersion = manifestNode.get("version").asText();
                if (!manifestVersion.equals(plugin.getVersionNumber())) {
                    warnings.add("Manifest version '" + manifestVersion + "' does not match plugin version '" + plugin.getVersionNumber() + "'");
                }
            }

            if (manifestNode.has("type")) {
                String manifestType = manifestNode.get("type").asText();
                try {
                    PluginType.valueOf(manifestType.toUpperCase());
                } catch (IllegalArgumentException e) {
                    errors.add("Invalid plugin type in manifest: " + manifestType);
                }
            }

            if (manifestNode.has("dependencies") && manifestNode.get("dependencies").isArray()) {
                for (JsonNode dep : manifestNode.get("dependencies")) {
                    if (!dep.has("name") || !dep.has("version")) {
                        warnings.add("Invalid dependency entry: " + dep.toString());
                    }
                }
            }

            if (manifestNode.has("minPlatformVersion")) {
                String minVersion = manifestNode.get("minPlatformVersion").asText();
                if (!isValidSemver(minVersion)) {
                    warnings.add("Invalid minPlatformVersion format: " + minVersion);
                }
            }

            if (manifestNode.has("maxPlatformVersion")) {
                String maxVersion = manifestNode.get("maxPlatformVersion").asText();
                if (!isValidSemver(maxVersion)) {
                    warnings.add("Invalid maxPlatformVersion format: " + maxVersion);
                }
            }

            result.put("errors", errors);
            result.put("warnings", warnings);
            result.put("valid", errors.isEmpty());

        } catch (Exception e) {
            log.error("Error validating manifest for plugin {}", pluginId, e);
            result.put("valid", false);
            ((List<String>) result.get("errors")).add("Invalid manifest JSON format");
        }

        return result;
    }

    public Map<String, Object> validatePluginConfig(Long pluginId) {
        Plugin plugin = pluginService.getById(pluginId);
        Map<String, Object> result = new HashMap<>();
        result.put("pluginId", pluginId);
        result.put("valid", true);
        result.put("errors", new ArrayList<String>());

        if (plugin.getConfig() != null && !plugin.getConfig().isEmpty()) {
            try {
                objectMapper.readTree(plugin.getConfig());
            } catch (Exception e) {
                result.put("valid", false);
                ((List<String>) result.get("errors")).add("Invalid config JSON format");
            }
        }

        return result;
    }

    public Map<String, Object> validatePluginFull(Long pluginId) {
        Map<String, Object> fullValidation = new HashMap<>();

        Map<String, Object> manifestValidation = validateManifest(pluginId);
        Map<String, Object> permissionValidation = pluginService.getById(pluginId) != null
                ? new HashMap<>() : new HashMap<>();
        Map<String, Object> configValidation = validatePluginConfig(pluginId);

        fullValidation.put("manifest", manifestValidation);
        fullValidation.put("config", configValidation);
        fullValidation.put("valid",
                (boolean) manifestValidation.get("valid") && (boolean) configValidation.get("valid"));

        return fullValidation;
    }

    public Plugin approvePlugin(Long pluginId) {
        Map<String, Object> validation = validatePluginFull(pluginId);
        if (!(boolean) validation.get("valid")) {
            throw new BadRequestException("Le plugin ne passe pas la validation: " + validation.toString());
        }
        return pluginService.updateStatus(pluginId, PluginStatus.ACTIVE);
    }

    public Plugin rejectPlugin(Long pluginId, String reason) {
        return pluginService.updateStatus(pluginId, PluginStatus.REJECTED);
    }

    private boolean isValidSemver(String version) {
        return version.matches("^\\d+\\.\\d+\\.\\d+(-[a-zA-Z0-9.]+)?(\\+[a-zA-Z0-9.]+)?$");
    }
}
