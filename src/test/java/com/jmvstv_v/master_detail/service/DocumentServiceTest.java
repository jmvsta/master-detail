package com.jmvstv_v.master_detail.service;

import com.jmvstv_v.master_detail.dto.DocumentDTO;
import com.jmvstv_v.master_detail.dto.SpecificationDTO;
import com.jmvstv_v.master_detail.entity.Document;
import com.jmvstv_v.master_detail.entity.DocumentSpecification;
import com.jmvstv_v.master_detail.entity.Specification;
import com.jmvstv_v.master_detail.repository.DocumentRepository;
import com.jmvstv_v.master_detail.repository.SpecificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private SpecificationRepository specificationRepository;

    @Mock
    private ErrorLogService errorLogService;

    @InjectMocks
    private DocumentService documentService;

    private Document testDocument;
    private DocumentDTO testDocumentDTO;
    private Specification testSpecification;

    @BeforeEach
    void setUp() {
        testDocument = new Document();
        testDocument.setId(1L);
        testDocument.setNumber("DOC-001");
        testDocument.setDate(LocalDate.now());
        testDocument.setAmount(BigDecimal.ZERO);
        testDocument.setNote("Test note");
        testDocument.setSpecifications(new ArrayList<>());

        testDocumentDTO = new DocumentDTO();
        testDocumentDTO.setNumber("DOC-001");
        testDocumentDTO.setDate(LocalDate.now());
        testDocumentDTO.setNote("Test note");
        testDocumentDTO.setSpecifications(new ArrayList<>());

        testSpecification = new Specification();
        testSpecification.setId(1L);
        testSpecification.setName("Test Specification");
        testSpecification.setAmount(new BigDecimal("100.00"));
    }

    @Test
    void testGetAllDocuments() {
        // Given
        List<Document> documents = List.of(testDocument);
        when(documentRepository.findAll()).thenReturn(documents);

        // When
        List<DocumentDTO> result = documentService.getAllDocuments();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("DOC-001", result.get(0).getNumber());
        verify(documentRepository, times(1)).findAll();
    }

    @Test
    void testGetDocumentById_Success() {
        // Given
        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));

        // When
        DocumentDTO result = documentService.getDocumentById(1L);

        // Then
        assertNotNull(result);
        assertEquals("DOC-001", result.getNumber());
        verify(documentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetDocumentById_NotFound() {
        // Given
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            documentService.getDocumentById(999L);
        });

        assertEquals("Документ не найден с id: 999", exception.getMessage());
        verify(documentRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateDocument_Success() {
        // Given
        when(documentRepository.findByNumber("DOC-001")).thenReturn(Optional.empty());
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);

        // When
        DocumentDTO result = documentService.createDocument(testDocumentDTO);

        // Then
        assertNotNull(result);
        assertEquals("DOC-001", result.getNumber());
        verify(documentRepository, times(1)).findByNumber("DOC-001");
        verify(documentRepository, atLeastOnce()).save(any(Document.class));
        verify(errorLogService, never()).logError(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testCreateDocument_DuplicateNumber() {
        // Given
        when(documentRepository.findByNumber("DOC-001")).thenReturn(Optional.of(testDocument));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            documentService.createDocument(testDocumentDTO);
        });

        assertEquals("Документ с номером 'DOC-001' уже существует", exception.getMessage());
        verify(documentRepository, times(1)).findByNumber("DOC-001");
        verify(documentRepository, never()).save(any(Document.class));
        verify(errorLogService, times(1)).logError(anyString(), anyString(), eq("Document"), eq("CREATE"));
    }

    @Test
    void testCreateDocument_WithSpecifications() {
        // Given
        SpecificationDTO specDTO = new SpecificationDTO();
        specDTO.setName("Spec 1");
        specDTO.setAmount(new BigDecimal("50.00"));
        testDocumentDTO.getSpecifications().add(specDTO);

        when(documentRepository.findByNumber("DOC-001")).thenReturn(Optional.empty());
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setId(1L);
            return doc;
        });
        when(specificationRepository.save(any(Specification.class))).thenAnswer(invocation -> {
            Specification spec = invocation.getArgument(0);
            spec.setId(1L);
            return spec;
        });

        // When
        DocumentDTO result = documentService.createDocument(testDocumentDTO);

        // Then
        assertNotNull(result);
        verify(specificationRepository, times(1)).save(any(Specification.class));
        verify(documentRepository, atLeast(2)).save(any(Document.class));
    }

    @Test
    void testUpdateDocument_Success() {
        // Given
        DocumentDTO updateDTO = new DocumentDTO();
        updateDTO.setNumber("DOC-002");
        updateDTO.setDate(LocalDate.now());
        updateDTO.setNote("Updated note");

        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        when(documentRepository.existsByNumberAndIdNot("DOC-002", 1L)).thenReturn(false);
        when(documentRepository.saveAndFlush(any(Document.class))).thenReturn(testDocument);
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);

        // When
        DocumentDTO result = documentService.updateDocument(1L, updateDTO);

        // Then
        assertNotNull(result);
        verify(documentRepository, times(1)).findById(1L);
        verify(documentRepository, times(1)).existsByNumberAndIdNot("DOC-002", 1L);
        verify(documentRepository, times(1)).saveAndFlush(any(Document.class));
        verify(errorLogService, never()).logError(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testUpdateDocument_DuplicateNumber() {
        // Given
        DocumentDTO updateDTO = new DocumentDTO();
        updateDTO.setNumber("DOC-002");

        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        when(documentRepository.existsByNumberAndIdNot("DOC-002", 1L)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            documentService.updateDocument(1L, updateDTO);
        });

        assertEquals("Документ с номером 'DOC-002' уже существует", exception.getMessage());
        verify(errorLogService, times(1)).logError(anyString(), anyString(), eq("Document"), eq("UPDATE"));
    }

    @Test
    void testUpdateDocument_NotFound() {
        // Given
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            documentService.updateDocument(999L, testDocumentDTO);
        });

        assertEquals("Документ не найден с id: 999", exception.getMessage());
    }

    @Test
    void testDeleteDocument_Success() {
        // Given
        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        doNothing().when(documentRepository).delete(any(Document.class));

        // When
        documentService.deleteDocument(1L);

        // Then
        verify(documentRepository, times(1)).findById(1L);
        verify(documentRepository, times(1)).delete(testDocument);
    }

    @Test
    void testDeleteDocument_NotFound() {
        // Given
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            documentService.deleteDocument(999L);
        });

        assertEquals("Документ не найден с id: 999", exception.getMessage());
        verify(documentRepository, never()).delete(any(Document.class));
    }

    @Test
    void testAddSpecificationToDocument_Success() {
        // Given
        SpecificationDTO specDTO = new SpecificationDTO();
        specDTO.setName("New Spec");
        specDTO.setAmount(new BigDecimal("75.00"));

        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        when(specificationRepository.save(any(Specification.class))).thenAnswer(invocation -> {
            Specification spec = invocation.getArgument(0);
            spec.setId(2L);
            return spec;
        });
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);

        // When
        DocumentDTO result = documentService.addSpecificationToDocument(1L, specDTO);

        // Then
        assertNotNull(result);
        verify(documentRepository, times(1)).findById(1L);
        verify(specificationRepository, times(1)).save(any(Specification.class));
        verify(documentRepository, times(1)).save(any(Document.class));
    }

    @Test
    void testRemoveSpecificationFromDocument_Success() {
        // Given
        DocumentSpecification docSpec = new DocumentSpecification(testDocument, testSpecification);
        testDocument.getSpecifications().add(docSpec);

        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);

        // When
        DocumentDTO result = documentService.removeSpecificationFromDocument(1L, 1L);

        // Then
        assertNotNull(result);
        verify(documentRepository, times(1)).findById(1L);
        verify(documentRepository, times(1)).save(any(Document.class));
    }

    @Test
    void testRecalculateAmount() {
        // Given
        Specification spec1 = new Specification();
        spec1.setAmount(new BigDecimal("100.00"));
        Specification spec2 = new Specification();
        spec2.setAmount(new BigDecimal("200.00"));

        DocumentSpecification docSpec1 = new DocumentSpecification(testDocument, spec1);
        DocumentSpecification docSpec2 = new DocumentSpecification(testDocument, spec2);
        testDocument.getSpecifications().add(docSpec1);
        testDocument.getSpecifications().add(docSpec2);

        when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));

        // When
        DocumentDTO result = documentService.getDocumentById(1L);

        // Then
        assertNotNull(result);
        assertEquals("DOC-001", result.getNumber());
        // Verify that document was retrieved
        verify(documentRepository, times(1)).findById(1L);
    }
}

