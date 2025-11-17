package com.jmvstv_v.master_detail.controller;

import com.jmvstv_v.master_detail.dto.DocumentDTO;
import com.jmvstv_v.master_detail.dto.SpecificationDTO;
import com.jmvstv_v.master_detail.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@Tag(name = "Documents", description = "API для управления документами")
@CrossOrigin(origins = "http://localhost:3000")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @GetMapping
    @Operation(summary = "Получить все документы", description = "Возвращает список всех документов с их спецификациями")
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<DocumentDTO> documents = documentService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить документ по ID", description = "Возвращает документ с указанным ID")
    public ResponseEntity<DocumentDTO> getDocumentById(
            @Parameter(description = "ID документа") @PathVariable Long id) {
        DocumentDTO document = documentService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    @PostMapping
    @Operation(summary = "Создать новый документ", description = "Создает новый документ с указанными данными и спецификациями")
    public ResponseEntity<DocumentDTO> createDocument(
            @Parameter(description = "Данные документа") @Valid @RequestBody DocumentDTO documentDTO) {
        DocumentDTO created = documentService.createDocument(documentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить документ", description = "Обновляет существующий документ. Сумма пересчитывается автоматически")
    public ResponseEntity<DocumentDTO> updateDocument(
            @Parameter(description = "ID документа") @PathVariable Long id,
            @Parameter(description = "Обновленные данные документа") @Valid @RequestBody DocumentDTO documentDTO) {
        DocumentDTO updated = documentService.updateDocument(id, documentDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить документ", description = "Удаляет документ с указанным ID")
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "ID документа") @PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{documentId}/specifications")
    @Operation(summary = "Добавить спецификацию к документу", description = "Добавляет новую спецификацию к документу и пересчитывает сумму")
    public ResponseEntity<DocumentDTO> addSpecification(
            @Parameter(description = "ID документа") @PathVariable Long documentId,
            @Parameter(description = "Данные спецификации") @Valid @RequestBody SpecificationDTO specificationDTO) {
        DocumentDTO updated = documentService.addSpecificationToDocument(documentId, specificationDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{documentId}/specifications/{specificationId}")
    @Operation(summary = "Удалить спецификацию из документа", description = "Удаляет спецификацию из документа и пересчитывает сумму")
    public ResponseEntity<DocumentDTO> removeSpecification(
            @Parameter(description = "ID документа") @PathVariable Long documentId,
            @Parameter(description = "ID спецификации") @PathVariable Long specificationId) {
        DocumentDTO updated = documentService.removeSpecificationFromDocument(documentId, specificationId);
        return ResponseEntity.ok(updated);
    }
}

