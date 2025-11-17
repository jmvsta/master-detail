package com.jmvstv_v.master_detail.service;

import com.jmvstv_v.master_detail.dto.DocumentDTO;
import com.jmvstv_v.master_detail.dto.SpecificationDTO;
import com.jmvstv_v.master_detail.entity.Document;
import com.jmvstv_v.master_detail.entity.DocumentSpecification;
import com.jmvstv_v.master_detail.entity.Specification;
import com.jmvstv_v.master_detail.repository.DocumentRepository;
import com.jmvstv_v.master_detail.repository.SpecificationRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private SpecificationRepository specificationRepository;

    @Autowired
    private ErrorLogService errorLogService;

    public List<DocumentDTO> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public DocumentDTO getDocumentById(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Документ не найден с id: " + id));
        return toDTO(document);
    }

    @Transactional
    public DocumentDTO createDocument(DocumentDTO documentDTO) {
        if (documentRepository.findByNumber(documentDTO.getNumber()).isPresent()) {
            String errorMessage = "Документ с номером '" + documentDTO.getNumber() + "' уже существует";
            errorLogService.logError(errorMessage, 
                    "Попытка создать документ с существующим номером: " + documentDTO.getNumber(),
                    "Document", "CREATE");
            throw new RuntimeException(errorMessage);
        }

        Document document = toEntity(documentDTO);
        document = documentRepository.save(document);

        if (documentDTO.getSpecifications() != null && !documentDTO.getSpecifications().isEmpty()) {
            for (SpecificationDTO specDTO : documentDTO.getSpecifications()) {
                Specification specification = toSpecificationEntity(specDTO);
                specification = specificationRepository.save(specification);
                
                DocumentSpecification docSpec = new DocumentSpecification(document, specification);
                document.getSpecifications().add(docSpec);
            }
        }

        recalculateAmount(document);
        document = documentRepository.save(document);
        
        return toDTO(document);
    }

    @Transactional
    public DocumentDTO updateDocument(Long id, DocumentDTO documentDTO) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Документ не найден с id: " + id));

        if (documentRepository.existsByNumberAndIdNot(documentDTO.getNumber(), id)) {
            String errorMessage = "Документ с номером '" + documentDTO.getNumber() + "' уже существует";
            errorLogService.logError(errorMessage,
                    "Попытка обновить документ с id " + id + " на существующий номер: " + documentDTO.getNumber(),
                    "Document", "UPDATE");
            throw new RuntimeException(errorMessage);
        }

        document.setNumber(documentDTO.getNumber());
        document.setDate(documentDTO.getDate());
        document.setNote(documentDTO.getNote());

        document.getSpecifications().clear();
        documentRepository.saveAndFlush(document);

        if (documentDTO.getSpecifications() != null && !documentDTO.getSpecifications().isEmpty()) {
            for (SpecificationDTO specDTO : documentDTO.getSpecifications()) {
                Specification specification;
                if (specDTO.getId() != null) {
                    specification = specificationRepository.findById(specDTO.getId())
                            .orElseGet(() -> toSpecificationEntity(specDTO));
                    specification.setName(specDTO.getName());
                    specification.setAmount(specDTO.getAmount());
                } else {
                    specification = toSpecificationEntity(specDTO);
                }
                specification = specificationRepository.save(specification);
                
                DocumentSpecification docSpec = new DocumentSpecification(document, specification);
                document.getSpecifications().add(docSpec);
            }
        }

        recalculateAmount(document);
        document = documentRepository.save(document);

        return toDTO(document);
    }

    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Документ не найден с id: " + id));
        documentRepository.delete(document);
    }

    @Transactional
    public DocumentDTO addSpecificationToDocument(Long documentId, SpecificationDTO specificationDTO) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Документ не найден с id: " + documentId));

        Specification specification = toSpecificationEntity(specificationDTO);
        specification = specificationRepository.save(specification);

        DocumentSpecification docSpec = new DocumentSpecification(document, specification);
        document.getSpecifications().add(docSpec);

        recalculateAmount(document);
        document = documentRepository.save(document);

        return toDTO(document);
    }

    @Transactional
    public DocumentDTO removeSpecificationFromDocument(Long documentId, Long specificationId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Документ не найден с id: " + documentId));

        document.getSpecifications().removeIf(ds -> 
            ds.getSpecification().getId().equals(specificationId));

        recalculateAmount(document);
        document = documentRepository.save(document);

        return toDTO(document);
    }

    private void recalculateAmount(Document document) {
        BigDecimal total = document.getSpecifications().stream()
                .map(ds -> ds.getSpecification().getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        document.setAmount(total);
    }

    private DocumentDTO toDTO(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(document.getId());
        dto.setNumber(document.getNumber());
        dto.setDate(document.getDate());
        dto.setAmount(document.getAmount());
        dto.setNote(document.getNote());

        List<SpecificationDTO> specDTOs = document.getSpecifications().stream()
                .map(ds -> {
                    SpecificationDTO specDTO = new SpecificationDTO();
                    specDTO.setId(ds.getSpecification().getId());
                    specDTO.setName(ds.getSpecification().getName());
                    specDTO.setAmount(ds.getSpecification().getAmount());
                    return specDTO;
                })
                .collect(Collectors.toList());
        dto.setSpecifications(specDTOs);

        return dto;
    }

    private Document toEntity(DocumentDTO dto) {
        Document document = new Document();
        document.setNumber(dto.getNumber());
        document.setDate(dto.getDate());
        document.setNote(dto.getNote());
        document.setAmount(BigDecimal.ZERO); // Будет пересчитано
        return document;
    }

    private Specification toSpecificationEntity(SpecificationDTO dto) {
        Specification specification = new Specification();
        specification.setName(dto.getName());
        specification.setAmount(dto.getAmount());
        return specification;
    }
}

