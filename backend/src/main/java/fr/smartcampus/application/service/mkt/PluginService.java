package fr.smartcampus.application.service.mkt;

import fr.smartcampus.domain.entity.mkt.Plugin;
import fr.smartcampus.infrastructure.persistence.repository.mkt.MktPluginRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service("mktPluginService")
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PluginService {

    private final MktPluginRepository pluginRepository;

    public Plugin createPlugin(String name, String description, String category,
                                String version, Long developerId) {
        String slug = generateSlug(name);

        Plugin plugin = Plugin.builder()
                .slug(slug)
                .name(name)
                .description(description)
                .shortDescription(description != null && description.length() > 500 ?
                        description.substring(0, 500) : description)
                .category(category)
                .version(version)
                .developerId(developerId)
                .status(Plugin.STATUS_DRAFT)
                .build();

        Plugin saved = pluginRepository.save(plugin);
        log.info("Plugin created: {} ({})", name, slug);
        return saved;
    }

    @Transactional(readOnly = true)
    public Plugin getPlugin(Long id) {
        return pluginRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", id));
    }

    @Transactional(readOnly = true)
    public Plugin getPluginBySlug(String slug) {
        return pluginRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", "slug", slug));
    }

    @Transactional(readOnly = true)
    public Page<Plugin> getPublishedPlugins(Pageable pageable) {
        return pluginRepository.findByStatus(Plugin.STATUS_PUBLISHED, pageable);
    }

    @Transactional(readOnly = true)
    public List<Plugin> getFeaturedPlugins() {
        return pluginRepository.findFeatured();
    }

    @Transactional(readOnly = true)
    public List<Plugin> getPopularPlugins() {
        return pluginRepository.findPopular();
    }

    @Transactional(readOnly = true)
    public List<Plugin> getTopRatedPlugins() {
        return pluginRepository.findTopRated();
    }

    @Transactional(readOnly = true)
    public List<Plugin> searchPlugins(String query) {
        return pluginRepository.searchByName(query);
    }

    @Transactional(readOnly = true)
    public List<Plugin> getPluginsByCategory(String category) {
        return pluginRepository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public List<Plugin> getPluginsByDeveloper(Long developerId) {
        return pluginRepository.findByDeveloperId(developerId);
    }

    public Plugin updatePlugin(Long id, Map<String, Object> updates) {
        Plugin plugin = getPlugin(id);

        if (updates.containsKey("name")) {
            plugin.setName((String) updates.get("name"));
        }
        if (updates.containsKey("description")) {
            plugin.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("category")) {
            plugin.setCategory((String) updates.get("category"));
        }
        if (updates.containsKey("version")) {
            plugin.setVersion((String) updates.get("version"));
        }
        if (updates.containsKey("pricingModel")) {
            plugin.setPricingModel((String) updates.get("pricingModel"));
        }
        if (updates.containsKey("priceMonthly")) {
            plugin.setPriceMonthly(new java.math.BigDecimal(updates.get("priceMonthly").toString()));
        }
        if (updates.containsKey("priceYearly")) {
            plugin.setPriceYearly(new java.math.BigDecimal(updates.get("priceYearly").toString()));
        }

        return pluginRepository.save(plugin);
    }

    public Plugin submitForReview(Long id) {
        Plugin plugin = getPlugin(id);
        plugin.setStatus(Plugin.STATUS_PENDING);
        return pluginRepository.save(plugin);
    }

    public Plugin approvePlugin(Long id) {
        Plugin plugin = getPlugin(id);
        plugin.setStatus(Plugin.STATUS_APPROVED);
        return pluginRepository.save(plugin);
    }

    public Plugin publishPlugin(Long id) {
        Plugin plugin = getPlugin(id);
        plugin.setStatus(Plugin.STATUS_PUBLISHED);
        return pluginRepository.save(plugin);
    }

    public Plugin rejectPlugin(Long id) {
        Plugin plugin = getPlugin(id);
        plugin.setStatus(Plugin.STATUS_REJECTED);
        return pluginRepository.save(plugin);
    }

    public void incrementInstalls(Long id) {
        Plugin plugin = getPlugin(id);
        plugin.incrementInstalls();
        pluginRepository.save(plugin);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getMarketplaceStats() {
        long published = pluginRepository.countPublished();
        Long totalInstalls = pluginRepository.getTotalInstalls();

        return Map.of(
                "publishedPlugins", published,
                "totalInstalls", totalInstalls != null ? totalInstalls : 0L
        );
    }

    private String generateSlug(String name) {
        String baseSlug = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        String slug = baseSlug;
        int counter = 1;
        while (pluginRepository.findBySlug(slug).isPresent()) {
            slug = baseSlug + "-" + counter;
            counter++;
        }
        return slug;
    }
}
