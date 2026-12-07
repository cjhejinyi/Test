package com.faultrc.dto;

import lombok.Data;

@Data
public class FaultUpdateRequest {
    private String title;
    private String severity;
    private String status;
    private String description;
}
