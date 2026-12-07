package com.faultrc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SymptomCreateRequest {
    @NotBlank(message = "name must not be blank")
    private String name;

    @NotNull(message = "observedAt must not be null")
    private LocalDateTime observedAt;

    @NotBlank(message = "source must not be blank")
    private String source;

    private String detail;
}
