package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class BulkService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void deleteEntities(String entityName, List<Long> ids) {
        Class<?> entityClass = resolveEntityClass(entityName);
        int deletedCount = 0;
        for (Long id : ids) {
            BaseEntity entity = (BaseEntity) entityManager.find(entityClass, id);
            if (entity == null) {
                log.warn("Entity {} with id {} not found, skipping", entityName, id);
                continue;
            }
            if (entity.isDeleted()) {
                log.warn("Entity {} with id {} already deleted, skipping", entityName, id);
                continue;
            }
            entity.softDelete();
            entityManager.merge(entity);
            deletedCount++;
        }
        log.info("Bulk deleted {} {} entities", deletedCount, entityName);
    }

    @Transactional
    public void updateEntities(String entityName, List<Long> ids, Map<String, Object> updates) {
        Class<?> entityClass = resolveEntityClass(entityName);
        int updatedCount = 0;
        for (Long id : ids) {
            BaseEntity entity = (BaseEntity) entityManager.find(entityClass, id);
            if (entity == null) {
                log.warn("Entity {} with id {} not found, skipping", entityName, id);
                continue;
            }
            if (entity.isDeleted()) {
                log.warn("Entity {} with id {} is deleted, skipping", entityName, id);
                continue;
            }
            applyUpdates(entity, updates);
            entityManager.merge(entity);
            updatedCount++;
        }
        log.info("Bulk updated {} {} entities", updatedCount, entityName);
    }

    private Set<String> getAllowedFields(String entityName) {
        return switch (entityName.toLowerCase()) {
            case "departement" -> Set.of("nom");
            case "filiere" -> Set.of("titre", "departementId");
            case "diplome" -> Set.of("titre", "filiereId");
            case "etape" -> Set.of("titre", "diplomeId");
            case "module" -> Set.of("titre", "description", "accreditationId");
            case "user" -> Set.of("email", "enabled");
            default -> Set.of();
        };
    }

    private void applyUpdates(Object entity, Map<String, Object> updates) {
        Set<String> allowedFields = getAllowedFields(entity.getClass().getSimpleName());
        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String fieldName = entry.getKey();
            Object value = entry.getValue();
            if (!allowedFields.contains(fieldName)) {
                log.warn("Field '{}' is not in the allowed update list for {}, skipping", fieldName, entity.getClass().getSimpleName());
                continue;
            }
            try {
                String setterName = "set" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
                Method setter = findSetter(entity.getClass(), setterName, value);
                if (setter != null) {
                    setter.invoke(entity, value);
                } else {
                    log.warn("No setter found for field '{}' in entity {}", fieldName, entity.getClass().getSimpleName());
                }
            } catch (Exception e) {
                log.error("Failed to set field '{}' on {}: {}", fieldName, entity.getClass().getSimpleName(), e.getMessage());
            }
        }
    }

    private Method findSetter(Class<?> clazz, String setterName, Object value) {
        for (Method method : clazz.getMethods()) {
            if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                Class<?> paramType = method.getParameterTypes()[0];
                if (isAssignableFrom(paramType, value)) {
                    return method;
                }
            }
        }
        return null;
    }

    private boolean isAssignableFrom(Class<?> paramType, Object value) {
        if (value == null) return true;
        if (paramType.isPrimitive()) {
            return (paramType == int.class && value instanceof Integer)
                    || (paramType == long.class && value instanceof Long)
                    || (paramType == double.class && value instanceof Double)
                    || (paramType == float.class && value instanceof Float)
                    || (paramType == boolean.class && value instanceof Boolean);
        }
        return paramType.isInstance(value);
    }

    private Class<?> resolveEntityClass(String entityName) {
        try {
            return switch (entityName.toLowerCase()) {
                case "departement" -> Class.forName("fr.smartcampus.domain.entity.Departement");
                case "filiere" -> Class.forName("fr.smartcampus.domain.entity.Filiere");
                case "diplome" -> Class.forName("fr.smartcampus.domain.entity.Diplome");
                case "etape" -> Class.forName("fr.smartcampus.domain.entity.Etape");
                case "module" -> Class.forName("fr.smartcampus.domain.entity.Module");
                case "user" -> Class.forName("fr.smartcampus.domain.entity.User");
                default -> throw new IllegalArgumentException("Unsupported entity type: " + entityName);
            };
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Entity class not found for: " + entityName, e);
        }
    }
}
