package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("fault")
public class Fault {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String title;
    private String severity;
    private String status;
    private String source;
    private LocalDateTime occurredAt;
    private String reportedBy;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
