package com.jmvstv_v.master_detail.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jmvstv_v.master_detail.dto.DocumentDTO;
import com.jmvstv_v.master_detail.dto.SpecificationDTO;
import com.jmvstv_v.master_detail.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DocumentService documentService;

    @Autowired
    private ObjectMapper objectMapper;

    private DocumentDTO testDocumentDTO;
    private SpecificationDTO testSpecificationDTO;

    @BeforeEach
    void setUp() {
        testDocumentDTO = new DocumentDTO();
        testDocumentDTO.setId(1L);
        testDocumentDTO.setNumber("DOC-001");
        testDocumentDTO.setDate(LocalDate.now());
        testDocumentDTO.setAmount(new BigDecimal("100.00"));
        testDocumentDTO.setNote("Test note");
        testDocumentDTO.setSpecifications(new ArrayList<>());

        testSpecificationDTO = new SpecificationDTO();
        testSpecificationDTO.setId(1L);
        testSpecificationDTO.setName("Test Specification");
        testSpecificationDTO.setAmount(new BigDecimal("100.00"));
    }

    @Test
    void testGetAllDocuments() throws Exception {
        // Given
        List<DocumentDTO> documents = List.of(testDocumentDTO);
        when(documentService.getAllDocuments()).thenReturn(documents);

        // When & Then
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].number").value("DOC-001"))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(documentService, times(1)).getAllDocuments();
    }

    @Test
    void testGetDocumentById_Success() throws Exception {
        // Given
        when(documentService.getDocumentById(1L)).thenReturn(testDocumentDTO);

        // When & Then
        mockMvc.perform(get("/api/documents/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.number").value("DOC-001"))
                .andExpect(jsonPath("$.note").value("Test note"));

        verify(documentService, times(1)).getDocumentById(1L);
    }

    @Test
    void testGetDocumentById_NotFound() throws Exception {
        // Given
        when(documentService.getDocumentById(999L))
                .thenThrow(new RuntimeException("Документ не найден с id: 999"));

        // When & Then
        mockMvc.perform(get("/api/documents/999"))
                .andExpect(status().isBadRequest());

        verify(documentService, times(1)).getDocumentById(999L);
    }

    @Test
    void testCreateDocument_Success() throws Exception {
        // Given
        DocumentDTO newDocument = new DocumentDTO();
        newDocument.setNumber("DOC-002");
        newDocument.setDate(LocalDate.now());
        newDocument.setNote("New document");

        DocumentDTO createdDocument = new DocumentDTO();
        createdDocument.setId(2L);
        createdDocument.setNumber("DOC-002");
        createdDocument.setDate(LocalDate.now());
        createdDocument.setNote("New document");
        createdDocument.setAmount(BigDecimal.ZERO);

        when(documentService.createDocument(any(DocumentDTO.class))).thenReturn(createdDocument);

        // When & Then
        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newDocument)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.number").value("DOC-002"));

        verify(documentService, times(1)).createDocument(any(DocumentDTO.class));
    }

    @Test
    void testCreateDocument_ValidationError() throws Exception {
        // Given
        DocumentDTO invalidDocument = new DocumentDTO();
        // Missing required fields: number and date

        // When & Then
        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDocument)))
                .andExpect(status().isBadRequest());

        verify(documentService, never()).createDocument(any(DocumentDTO.class));
    }

    @Test
    void testUpdateDocument_Success() throws Exception {
        // Given
        DocumentDTO updateDTO = new DocumentDTO();
        updateDTO.setNumber("DOC-001-UPDATED");
        updateDTO.setDate(LocalDate.now());
        updateDTO.setNote("Updated note");

        DocumentDTO updatedDocument = new DocumentDTO();
        updatedDocument.setId(1L);
        updatedDocument.setNumber("DOC-001-UPDATED");
        updatedDocument.setDate(LocalDate.now());
        updatedDocument.setNote("Updated note");
        updatedDocument.setAmount(new BigDecimal("100.00"));

        when(documentService.updateDocument(eq(1L), any(DocumentDTO.class))).thenReturn(updatedDocument);

        // When & Then
        mockMvc.perform(put("/api/documents/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.number").value("DOC-001-UPDATED"))
                .andExpect(jsonPath("$.note").value("Updated note"));

        verify(documentService, times(1)).updateDocument(eq(1L), any(DocumentDTO.class));
    }

    @Test
    void testUpdateDocument_NotFound() throws Exception {
        // Given
        when(documentService.updateDocument(eq(999L), any(DocumentDTO.class)))
                .thenThrow(new RuntimeException("Документ не найден с id: 999"));

        // When & Then
        mockMvc.perform(put("/api/documents/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDocumentDTO)))
                .andExpect(status().isBadRequest());

        verify(documentService, times(1)).updateDocument(eq(999L), any(DocumentDTO.class));
    }

    @Test
    void testDeleteDocument_Success() throws Exception {
        // Given
        doNothing().when(documentService).deleteDocument(1L);

        // When & Then
        mockMvc.perform(delete("/api/documents/1"))
                .andExpect(status().isNoContent());

        verify(documentService, times(1)).deleteDocument(1L);
    }

    @Test
    void testDeleteDocument_NotFound() throws Exception {
        // Given
        doThrow(new RuntimeException("Документ не найден с id: 999"))
                .when(documentService).deleteDocument(999L);

        // When & Then
        mockMvc.perform(delete("/api/documents/999"))
                .andExpect(status().isBadRequest());

        verify(documentService, times(1)).deleteDocument(999L);
    }

    @Test
    void testAddSpecification_Success() throws Exception {
        // Given
        SpecificationDTO newSpec = new SpecificationDTO();
        newSpec.setName("New Specification");
        newSpec.setAmount(new BigDecimal("50.00"));

        DocumentDTO updatedDocument = new DocumentDTO();
        updatedDocument.setId(1L);
        updatedDocument.setNumber("DOC-001");
        updatedDocument.setAmount(new BigDecimal("150.00"));
        List<SpecificationDTO> specs = new ArrayList<>();
        specs.add(testSpecificationDTO);
        specs.add(newSpec);
        updatedDocument.setSpecifications(specs);

        when(documentService.addSpecificationToDocument(eq(1L), any(SpecificationDTO.class)))
                .thenReturn(updatedDocument);

        // When & Then
        mockMvc.perform(post("/api/documents/1/specifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newSpec)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.specifications").isArray());

        verify(documentService, times(1)).addSpecificationToDocument(eq(1L), any(SpecificationDTO.class));
    }

    @Test
    void testRemoveSpecification_Success() throws Exception {
        // Given
        DocumentDTO updatedDocument = new DocumentDTO();
        updatedDocument.setId(1L);
        updatedDocument.setNumber("DOC-001");
        updatedDocument.setAmount(BigDecimal.ZERO);
        updatedDocument.setSpecifications(new ArrayList<>());

        when(documentService.removeSpecificationFromDocument(1L, 1L)).thenReturn(updatedDocument);

        // When & Then
        mockMvc.perform(delete("/api/documents/1/specifications/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));

        verify(documentService, times(1)).removeSpecificationFromDocument(1L, 1L);
    }

    @Test
    void testAddSpecification_ValidationError() throws Exception {
        // Given
        SpecificationDTO invalidSpec = new SpecificationDTO();
        // Missing required fields: name and amount

        // When & Then
        mockMvc.perform(post("/api/documents/1/specifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidSpec)))
                .andExpect(status().isBadRequest());

        verify(documentService, never()).addSpecificationToDocument(anyLong(), any(SpecificationDTO.class));
    }
}

