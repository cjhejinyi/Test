package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("symptom")
public class Symptom {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String faultId;
    private String name;
    private LocalDateTime observedAt;
    private String source;
    private String detail;
    private LocalDateTime createdAt;
}
