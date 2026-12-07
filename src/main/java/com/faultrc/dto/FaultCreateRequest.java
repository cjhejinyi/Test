package com.faultrc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FaultCreateRequest {
    @NotBlank(message = "title must not be blank")
    private String title;

    @NotBlank(message = "severity must not be blank")
    private String severity;

    @NotBlank(message = "source must not be blank")
    private String source;

    @NotNull(message = "occurredAt must not be null")
    private LocalDateTime occurredAt;

    @NotBlank(message = "reportedBy must not be blank")
    private String reportedBy;

    private String description;
}
