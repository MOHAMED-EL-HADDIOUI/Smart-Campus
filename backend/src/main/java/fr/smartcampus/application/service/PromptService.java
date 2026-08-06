package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.PromptTemplate;
import fr.smartcampus.infrastructure.persistence.repository.PromptTemplateRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PromptService {

    private final PromptTemplateRepository promptTemplateRepository;

    public PromptTemplate createTemplate(PromptTemplate template) {
        PromptTemplate saved = promptTemplateRepository.save(template);
        log.info("Created prompt template: {} (v{})", saved.getName(), saved.getTemplateVersion());
        return saved;
    }

    @Transactional(readOnly = true)
    public PromptTemplate getTemplate(Long id) {
        return promptTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prompt template not found: " + id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PromptTemplate> listTemplates(Long tenantId, Pageable pageable) {
        Page<PromptTemplate> page = promptTemplateRepository.findByTenantId(tenantId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PromptTemplate> listPublicTemplates(Pageable pageable) {
        Page<PromptTemplate> page = promptTemplateRepository.findByIsPublicTrue(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PromptTemplate> listByCategory(String category, Pageable pageable) {
        Page<PromptTemplate> page = promptTemplateRepository.findByCategory(category, pageable);
        return PaginatedResponse.of(page);
    }

    public PromptTemplate updateTemplate(Long id, PromptTemplate updates) {
        PromptTemplate template = getTemplate(id);
        if (updates.getName() != null) template.setName(updates.getName());
        if (updates.getDescription() != null) template.setDescription(updates.getDescription());
        if (updates.getTemplate() != null) template.setTemplate(updates.getTemplate());
        if (updates.getVariables() != null) template.setVariables(updates.getVariables());
        if (updates.getIsPublic() != null) template.setIsPublic(updates.getIsPublic());
        if (updates.getCategory() != null) template.setCategory(updates.getCategory());
        return promptTemplateRepository.save(template);
    }

    public void deleteTemplate(Long id) {
        PromptTemplate template = getTemplate(id);
        template.softDelete();
        promptTemplateRepository.save(template);
        log.info("Soft-deleted prompt template: {}", id);
    }

    public String renderTemplate(Long templateId, Map<String, String> variables) {
        PromptTemplate template = getTemplate(templateId);

        String rendered = template.getTemplate();
        Pattern pattern = Pattern.compile("\\{\\{(\\w+)}}");
        Matcher matcher = pattern.matcher(rendered);

        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = variables.getOrDefault(varName, "");
            rendered = rendered.replace("{{" + varName + "}}", value);
        }

        template.setUsageCount(template.getUsageCount() + 1);
        promptTemplateRepository.save(template);

        return rendered;
    }

    public String renderTemplate(String templateStr, Map<String, String> variables) {
        String rendered = templateStr;
        Pattern pattern = Pattern.compile("\\{\\{(\\w+)}}");
        Matcher matcher = pattern.matcher(rendered);

        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = variables.getOrDefault(varName, "");
            rendered = rendered.replace("{{" + varName + "}}", value);
        }

        return rendered;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStats(Long tenantId) {
        return Map.of(
                "totalTemplates", promptTemplateRepository.countByTenantId(tenantId)
        );
    }
}
