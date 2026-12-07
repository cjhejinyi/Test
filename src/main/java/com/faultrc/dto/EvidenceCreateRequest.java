package com.faultrc.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EvidenceCreateRequest {
    private String symptomId;

    @NotBlank(message = "kind must not be blank")
    private String kind;

    @NotBlank(message = "content must not be blank")
    private String content;

    @NotNull(message = "weight must not be null")
    @DecimalMin(value = "0.0", message = "weight must be >= 0")
    @DecimalMax(value = "1.0", message = "weight must be <= 1")
    private BigDecimal weight;
}
