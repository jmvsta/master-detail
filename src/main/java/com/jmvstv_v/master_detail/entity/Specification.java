package com.jmvstv_v.master_detail.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "specifications")
public class Specification {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "specification_seq")
    @SequenceGenerator(name = "specification_seq", sequenceName = "specification_seq", allocationSize = 1)
    private Long id;

    @NotBlank(message = "Наименование обязательно")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Сумма обязательна")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @OneToMany(mappedBy = "specification", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentSpecification> documents = new ArrayList<>();

    public Specification() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public List<DocumentSpecification> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentSpecification> documents) {
        this.documents = documents;
    }
}

