package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resolution")
public class Resolution {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String faultId;
    private String rootCauseId;
    private String action;
    private String actor;
    private LocalDateTime appliedAt;
    private String outcome;
}
