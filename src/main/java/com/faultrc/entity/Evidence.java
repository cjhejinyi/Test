package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("evidence")
public class Evidence {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String faultId;
    private String symptomId;
    private String kind;
    private String content;
    private BigDecimal weight;
    private LocalDateTime createdAt;
}
