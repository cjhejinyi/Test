package com.faultrc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.faultrc.common.ApiException;
import com.faultrc.common.PageData;
import com.faultrc.common.ResponseData;
import com.faultrc.entity.TimelineEvent;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.TimelineEventMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faults/{faultId}/timeline")
public class TimelineController {

    private final FaultMapper faultMapper;
    private final TimelineEventMapper timelineMapper;

    public TimelineController(FaultMapper faultMapper, TimelineEventMapper timelineMapper) {
        this.faultMapper = faultMapper;
        this.timelineMapper = timelineMapper;
    }

    @GetMapping
    public ResponseData<PageData<TimelineEvent>> list(@PathVariable String faultId) {
        if (faultMapper.selectById(faultId) == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }
        // contract.md: 响应 data 为 { items: [...] } 结构
        List<TimelineEvent> items = timelineMapper.selectList(
                new LambdaQueryWrapper<TimelineEvent>()
                        .eq(TimelineEvent::getFaultId, faultId)
                        .orderByAsc(TimelineEvent::getAt));
        return ResponseData.ok(new PageData<>(items, items.size(), 1, items.size()));
    }
}
