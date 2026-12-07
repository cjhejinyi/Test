package com.faultrc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.faultrc.common.ApiException;
import com.faultrc.dto.ResolutionCreateRequest;
import com.faultrc.entity.Fault;
import com.faultrc.entity.Resolution;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.ResolutionMapper;
import com.faultrc.mapper.RootCauseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResolutionService {

    private final ResolutionMapper resolutionMapper;
    private final FaultMapper faultMapper;
    private final RootCauseMapper rootCauseMapper;
    private final IdGenerator idGenerator;
    private final TimelineRecorder timelineRecorder;

    public ResolutionService(ResolutionMapper resolutionMapper, FaultMapper faultMapper,
                             RootCauseMapper rootCauseMapper,
                             IdGenerator idGenerator, TimelineRecorder timelineRecorder) {
        this.resolutionMapper = resolutionMapper;
        this.faultMapper = faultMapper;
        this.rootCauseMapper = rootCauseMapper;
        this.idGenerator = idGenerator;
        this.timelineRecorder = timelineRecorder;
    }

    @Transactional
    public Resolution createResolution(String faultId, ResolutionCreateRequest req) {
        Fault fault = requireFault(faultId);
        if (req.getRootCauseId() != null && rootCauseMapper.selectById(req.getRootCauseId()) == null) {
            throw ApiException.badRequest("ROOT_CAUSE_NOT_FOUND",
                    "根因不存在: " + req.getRootCauseId());
        }

        Resolution resolution = new Resolution();
        resolution.setId(idGenerator.next("RES"));
        resolution.setFaultId(faultId);
        resolution.setRootCauseId(req.getRootCauseId());
        resolution.setAction(req.getAction());
        resolution.setActor(req.getActor());
        resolution.setAppliedAt(req.getAppliedAt());
        resolution.setOutcome(req.getOutcome());
        resolutionMapper.insert(resolution);

        timelineRecorder.record(faultId, "resolution_applied", req.getActor(),
                "处置: " + req.getAction());

        // 若故障状态为 diagnosing 且已添加处置记录，自动流转到 resolved
        if ("diagnosing".equals(fault.getStatus())) {
            fault.setStatus("resolved");
            fault.setUpdatedAt(java.time.LocalDateTime.now());
            faultMapper.updateById(fault);
        }

        return resolution;
    }

    public List<Resolution> listResolutions(String faultId) {
        requireFault(faultId);
        return resolutionMapper.selectList(
                new LambdaQueryWrapper<Resolution>().eq(Resolution::getFaultId, faultId).orderByAsc(Resolution::getAppliedAt));
    }

    private Fault requireFault(String faultId) {
        Fault fault = faultMapper.selectById(faultId);
        if (fault == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }
        return fault;
    }
}
