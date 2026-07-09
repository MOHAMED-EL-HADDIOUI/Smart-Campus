package fr.smartcampus.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/v1/i18n")
@RequiredArgsConstructor
@Tag(name = "Internationalization", description = "i18n message management")
public class I18nController {

    private final MessageSource messageSource;

    private static final List<String> MESSAGE_KEYS = List.of(
            "app.name", "student.label", "department.label", "module.label",
            "teacher.label", "grade.label", "exam.label", "attendance.label",
            "admission.label", "dashboard.label", "settings.label", "profile.label",
            "login.label", "logout.label", "save.label", "cancel.label",
            "delete.label", "edit.label", "create.label", "search.label",
            "export.label", "import.label"
    );

    @GetMapping("/messages")
    @Operation(summary = "Get all translated messages for a language")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Messages retrieved successfully")
    })
    public ResponseEntity<Map<String, String>> getMessages(
            @RequestParam(defaultValue = "en") String lang) {

        Locale locale = parseLocale(lang);
        Map<String, String> messages = new LinkedHashMap<>();

        for (String key : MESSAGE_KEYS) {
            String value = messageSource.getMessage(key, null, locale);
            messages.put(key, value);
        }

        return ResponseEntity.ok(messages);
    }

    private Locale parseLocale(String lang) {
        return switch (lang.toLowerCase()) {
            case "fr" -> Locale.FRENCH;
            case "ar" -> new Locale("ar");
            case "es" -> new Locale("es");
            default -> Locale.ENGLISH;
        };
    }
}
