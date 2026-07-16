package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.rag.*;
import fr.smartcampus.domain.entity.rag.RagCollection;
import fr.smartcampus.domain.entity.rag.RagDocument;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/rag")
@RequiredArgsConstructor
@Tag(name = "RAG Platform", description = "Retrieval-Augmented Generation")
public class RagController extends BaseApiController {

    private final DocumentService documentService;
    private final CollectionService collectionService;
    private final RetrievalService retrievalService;
    private final EmbeddingService embeddingService;

    // ============ Documents ============

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document uploaded"),
            @ApiResponse(responseCode = "400", description = "Invalid file")
    })
    public ResponseEntity<RagDocument> uploadDocument(
            @RequestParam Long organizationId,
            @RequestParam(required = false) Long collectionId,
            @RequestParam("file") MultipartFile file) throws IOException {
        
        RagDocument document = documentService.uploadDocument(
                organizationId, collectionId, file, getCurrentUserId());
        return ResponseEntity.ok(document);
    }

    @GetMapping("/documents/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List documents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documents retrieved")
    })
    public ResponseEntity<Page<RagDocument>> getDocuments(
            @PathVariable Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(documentService.getDocuments(organizationId, PageRequest.of(page, size)));
    }

    @GetMapping("/documents/{organizationId}/{documentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document found"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<RagDocument> getDocument(
            @PathVariable Long organizationId,
            @PathVariable Long documentId) {
        return ResponseEntity.ok(documentService.getDocument(organizationId, documentId));
    }

    @GetMapping("/documents/{organizationId}/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search documents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results")
    })
    public ResponseEntity<List<RagDocument>> searchDocuments(
            @PathVariable Long organizationId,
            @RequestParam String query) {
        return ResponseEntity.ok(documentService.searchDocuments(organizationId, query));
    }

    @PutMapping("/documents/{organizationId}/{documentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document updated")
    })
    public ResponseEntity<RagDocument> updateDocument(
            @PathVariable Long organizationId,
            @PathVariable Long documentId,
            @RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        @SuppressWarnings("unchecked")
        List<String> tagsList = (List<String>) request.get("tags");
        String[] tags = tagsList != null ? tagsList.toArray(new String[0]) : null;
        
        return ResponseEntity.ok(documentService.updateDocument(organizationId, documentId, name, tags));
    }

    @DeleteMapping("/documents/{organizationId}/{documentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Document deleted")
    })
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long organizationId,
            @PathVariable Long documentId) {
        documentService.deleteDocument(organizationId, documentId);
        return ResponseEntity.noContent().build();
    }

    // ============ Collections ============

    @PostMapping("/collections/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create collection")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Collection created")
    })
    public ResponseEntity<RagCollection> createCollection(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        Long parentId = request.get("parentId") != null ? 
                Long.valueOf(request.get("parentId").toString()) : null;
        
        RagCollection collection = collectionService.createCollection(
                organizationId, name, description, parentId, getCurrentUserId());
        return ResponseEntity.ok(collection);
    }

    @GetMapping("/collections/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List collections")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Collections retrieved")
    })
    public ResponseEntity<List<RagCollection>> getCollections(@PathVariable Long organizationId) {
        return ResponseEntity.ok(collectionService.getCollections(organizationId));
    }

    @GetMapping("/collections/{organizationId}/{collectionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get collection")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Collection found")
    })
    public ResponseEntity<RagCollection> getCollection(
            @PathVariable Long organizationId,
            @PathVariable Long collectionId) {
        return ResponseEntity.ok(collectionService.getCollection(organizationId, collectionId));
    }

    @PutMapping("/collections/{organizationId}/{collectionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update collection")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Collection updated")
    })
    public ResponseEntity<RagCollection> updateCollection(
            @PathVariable Long organizationId,
            @PathVariable Long collectionId,
            @RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        String visibility = (String) request.get("visibility");
        
        return ResponseEntity.ok(collectionService.updateCollection(
                organizationId, collectionId, name, description, visibility));
    }

    @DeleteMapping("/collections/{organizationId}/{collectionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete collection")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Collection deleted")
    })
    public ResponseEntity<Void> deleteCollection(
            @PathVariable Long organizationId,
            @PathVariable Long collectionId) {
        collectionService.deleteCollection(organizationId, collectionId);
        return ResponseEntity.noContent().build();
    }

    // ============ Search ============

    @PostMapping("/search/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Hybrid search")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results")
    })
    public ResponseEntity<RetrievalService.RetrievalResult> search(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String query = (String) request.get("query");
        @SuppressWarnings("unchecked")
        Map<String, Object> filters = (Map<String, Object>) request.get("filters");
        int topK = request.containsKey("topK") ? 
                Integer.parseInt(request.get("topK").toString()) : 10;
        
        return ResponseEntity.ok(retrievalService.hybridSearch(organizationId, query, filters, topK));
    }

    // ============ Statistics ============

    @GetMapping("/stats/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get RAG statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved")
    })
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable Long organizationId) {
        return ResponseEntity.ok(Map.of(
                "documents", documentService.getDocumentCount(organizationId),
                "storageBytes", documentService.getTotalSize(organizationId),
                "collections", collectionService.getCollections(organizationId).size(),
                "embeddings", embeddingService.getEmbeddingCount(organizationId),
                "searches", retrievalService.getSearchCount(organizationId)
        ));
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }
}
