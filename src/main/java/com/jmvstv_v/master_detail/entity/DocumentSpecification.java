package com.jmvstv_v.master_detail.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "document_specifications")
public class DocumentSpecification {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "document_specification_seq")
    @SequenceGenerator(name = "document_specification_seq", sequenceName = "document_specification_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specification_id", nullable = false)
    private Specification specification;

    public DocumentSpecification() {
    }

    public DocumentSpecification(Document document, Specification specification) {
        this.document = document;
        this.specification = specification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public Specification getSpecification() {
        return specification;
    }

    public void setSpecification(Specification specification) {
        this.specification = specification;
    }
}

