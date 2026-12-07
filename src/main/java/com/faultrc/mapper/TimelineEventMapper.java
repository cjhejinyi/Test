package com.faultrc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.faultrc.entity.TimelineEvent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TimelineEventMapper extends BaseMapper<TimelineEvent> {
}
