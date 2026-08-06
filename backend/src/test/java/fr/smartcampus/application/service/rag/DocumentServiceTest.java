package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagDocument;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagDocumentRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private RagDocumentRepository documentRepository;

    @Mock
    private ProcessingPipelineService processingPipeline;

    @InjectMocks
    private DocumentService documentService;

    @Test
    void getDocument_shouldReturnDocumentWhenFound() {
        RagDocument doc = RagDocument.builder()
                .id(1L)
                .organizationId(1L)
                .name("Test Document")
                .build();

        when(documentRepository.findByOrganizationIdAndId(1L, 1L)).thenReturn(Optional.of(doc));

        RagDocument result = documentService.getDocument(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Document");
    }

    @Test
    void getDocument_shouldThrowWhenNotFound() {
        when(documentRepository.findByOrganizationIdAndId(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.getDocument(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Document");
    }

    @Test
    void getDocumentCount_shouldReturnCount() {
        when(documentRepository.countByOrganizationId(1L)).thenReturn(5L);

        long count = documentService.getDocumentCount(1L);

        assertThat(count).isEqualTo(5);
    }

    @Test
    void deleteDocument_shouldSetStatusDeleted() {
        RagDocument doc = RagDocument.builder()
                .id(1L)
                .organizationId(1L)
                .status(RagDocument.STATUS_INDEXED)
                .build();

        when(documentRepository.findByOrganizationIdAndId(1L, 1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(RagDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        documentService.deleteDocument(1L, 1L);

        assertThat(doc.getStatus()).isEqualTo(RagDocument.STATUS_DELETED);
        assertThat(doc.getDeletedAt()).isNotNull();
    }

    @Test
    void updateDocument_shouldUpdateName() {
        RagDocument doc = RagDocument.builder()
                .id(1L)
                .organizationId(1L)
                .name("Old Name")
                .version(1L)
                .build();

        when(documentRepository.findByOrganizationIdAndId(1L, 1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(RagDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        RagDocument result = documentService.updateDocument(1L, 1L, "New Name", null);

        assertThat(result.getName()).isEqualTo("New Name");
        assertThat(result.getDocVersion()).isEqualTo(2);
    }
}
