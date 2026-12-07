package com.faultrc.service;

import com.faultrc.entity.TimelineEvent;
import com.faultrc.mapper.TimelineEventMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TimelineRecorder {
    private final TimelineEventMapper timelineMapper;
    private final IdGenerator idGenerator;

    public TimelineRecorder(TimelineEventMapper timelineMapper, IdGenerator idGenerator) {
        this.timelineMapper = timelineMapper;
        this.idGenerator = idGenerator;
    }

    public TimelineEvent record(String faultId, String type, String actor, String detail) {
        TimelineEvent event = new TimelineEvent();
        event.setId(idGenerator.next("TL"));
        event.setFaultId(faultId);
        event.setType(type);
        event.setActor(actor);
        event.setDetail(detail);
        event.setAt(LocalDateTime.now());
        timelineMapper.insert(event);
        return event;
    }
}
