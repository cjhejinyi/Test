package com.faultrc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.faultrc.entity.Fault;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FaultMapper extends BaseMapper<Fault> {
}
