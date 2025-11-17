package com.jmvstv_v.master_detail.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Документ (Master)")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DocumentDTO {
    @Schema(description = "ID документа", example = "1")
    private Long id;

    @Schema(description = "Номер документа", example = "DOC-001", required = true)
    @NotBlank(message = "Номер документа обязателен")
    private String number;

    @Schema(description = "Дата документа", example = "2024-01-15", required = true)
    @NotNull(message = "Дата документа обязательна")
    private LocalDate date;

    @Schema(description = "Сумма документа (автоматически пересчитывается)", example = "1000.00")
    private BigDecimal amount;

    @Schema(description = "Примечание", example = "Тестовый документ")
    private String note;

    @Schema(description = "Список спецификаций")
    private List<SpecificationDTO> specifications = new ArrayList<>();

    public DocumentDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<SpecificationDTO> getSpecifications() {
        return specifications;
    }

    public void setSpecifications(List<SpecificationDTO> specifications) {
        this.specifications = specifications;
    }
}

