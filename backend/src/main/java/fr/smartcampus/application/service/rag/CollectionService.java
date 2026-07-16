package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagCollection;
import fr.smartcampus.domain.entity.rag.RagDocument;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagCollectionRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagDocumentRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CollectionService {

    private final RagCollectionRepository collectionRepository;
    private final RagDocumentRepository documentRepository;

    public RagCollection createCollection(Long organizationId, String name, String description,
                                           Long parentId, Long userId) {
        // Check for duplicate name
        List<RagCollection> existing = collectionRepository.findByOrganizationId(organizationId);
        boolean nameExists = existing.stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(name) && 
                       (parentId == null ? c.getParentId() == null : parentId.equals(c.getParentId())));
        
        if (nameExists) {
            throw new BadRequestException("Collection with this name already exists");
        }

        // Validate parent exists if specified
        if (parentId != null) {
            collectionRepository.findByOrganizationIdAndId(organizationId, parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent collection", parentId));
        }

        RagCollection collection = RagCollection.builder()
                .organizationId(organizationId)
                .name(name)
                .description(description)
                .parentId(parentId)
                .createdBy(userId)
                .build();

        RagCollection saved = collectionRepository.save(collection);
        log.info("Collection created: {} (org={})", name, organizationId);
        return saved;
    }

    @Transactional(readOnly = true)
    public RagCollection getCollection(Long organizationId, Long collectionId) {
        return collectionRepository.findByOrganizationIdAndId(organizationId, collectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection", collectionId));
    }

    @Transactional(readOnly = true)
    public List<RagCollection> getCollections(Long organizationId) {
        return collectionRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public List<RagCollection> getRootCollections(Long organizationId) {
        return collectionRepository.findRootCollections(organizationId);
    }

    @Transactional(readOnly = true)
    public List<RagCollection> getChildCollections(Long organizationId, Long parentId) {
        return collectionRepository.findByParentId(parentId);
    }

    @Transactional(readOnly = true)
    public List<RagCollection> searchCollections(Long organizationId, String query) {
        return collectionRepository.searchByName(organizationId, query);
    }

    public RagCollection updateCollection(Long organizationId, Long collectionId,
                                           String name, String description, String visibility) {
        RagCollection collection = getCollection(organizationId, collectionId);

        if (name != null) {
            collection.setName(name);
        }
        if (description != null) {
            collection.setDescription(description);
        }
        if (visibility != null) {
            collection.setVisibility(visibility);
        }

        return collectionRepository.save(collection);
    }

    public void deleteCollection(Long organizationId, Long collectionId) {
        RagCollection collection = getCollection(organizationId, collectionId);

        // Move documents to root
        List<RagDocument> documents = documentRepository.findByOrganizationIdAndCollectionId(organizationId, collectionId);
        for (RagDocument doc : documents) {
            doc.setCollectionId(null);
            documentRepository.save(doc);
        }

        // Move child collections to parent
        List<RagCollection> children = collectionRepository.findByParentId(collectionId);
        for (RagCollection child : children) {
            child.setParentId(collection.getParentId());
            collectionRepository.save(child);
        }

        collectionRepository.delete(collection);
        log.info("Collection deleted: {} (org={})", collectionId, organizationId);
    }

    @Transactional(readOnly = true)
    public long getDocumentCount(Long organizationId, Long collectionId) {
        return documentRepository.findByOrganizationIdAndCollectionId(organizationId, collectionId).size();
    }
}
