package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("root_cause")
public class RootCause {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String faultId;
    private String category;
    private String title;
    private BigDecimal confidence;
    private String evidenceIds;
    private String summary;
    private String suggestedAction;
    private LocalDateTime createdAt;
}
