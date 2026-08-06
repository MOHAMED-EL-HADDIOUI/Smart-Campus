package fr.smartcampus.infrastructure.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CachingConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "departments", "filieres", "modules", "enseignants",
                "anneesUniversitaires", "coordinations", "reunionsAnnuelles",
                "periodesEnseignement", "grades", "students", "users",
                "searchResults", "dashboardStats",
                "examAttendances", "examMarks", "exams", "examSessions",
                "elements", "etapes", "diplomes", "activites",
                "affectationDepts", "affectationEnseignements"
        );
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(10)
                .maximumSize(100)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .recordStats());
        return cacheManager;
    }
}
