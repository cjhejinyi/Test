package com.faultrc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResolutionCreateRequest {
    private String rootCauseId;

    @NotBlank(message = "action must not be blank")
    private String action;

    @NotBlank(message = "actor must not be blank")
    private String actor;

    @NotNull(message = "appliedAt must not be null")
    private LocalDateTime appliedAt;

    private String outcome;
}
