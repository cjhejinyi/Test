package com.faultrc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("timeline_event")
public class TimelineEvent {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String faultId;
    private String type;
    private String actor;
    private String detail;
    private LocalDateTime at;
}
