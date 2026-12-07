package com.faultrc.dto;

import lombok.Data;

@Data
public class DiagnoseRequest {
    private String ruleVersion = "v1";
    private String trigger = "manual";
}
