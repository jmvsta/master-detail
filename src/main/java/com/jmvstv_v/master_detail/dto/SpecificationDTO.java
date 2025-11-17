package com.jmvstv_v.master_detail.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "Спецификация (Detail)")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecificationDTO {
    @Schema(description = "ID спецификации", example = "1")
    private Long id;

    @Schema(description = "Наименование спецификации", example = "Товар 1", required = true)
    @NotBlank(message = "Наименование обязательно")
    private String name;

    @Schema(description = "Сумма спецификации", example = "100.00", required = true)
    @NotNull(message = "Сумма обязательна")
    private BigDecimal amount;

    public SpecificationDTO() {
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
}

