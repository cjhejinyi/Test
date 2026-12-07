package com.faultrc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.faultrc.common.ApiException;
import com.faultrc.common.PageData;
import com.faultrc.dto.FaultCreateRequest;
import com.faultrc.dto.FaultDetailResponse;
import com.faultrc.dto.FaultUpdateRequest;
import com.faultrc.entity.Evidence;
import com.faultrc.entity.Fault;
import com.faultrc.entity.Resolution;
import com.faultrc.entity.RootCause;
import com.faultrc.entity.Symptom;
import com.faultrc.entity.TimelineEvent;
import com.faultrc.mapper.EvidenceMapper;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.ResolutionMapper;
import com.faultrc.mapper.RootCauseMapper;
import com.faultrc.mapper.SymptomMapper;
import com.faultrc.mapper.TimelineEventMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class FaultService {

    private static final List<String> SEVERITIES = List.of("P0", "P1", "P2", "P3");
    private static final List<String> SOURCES = List.of("ci", "deploy", "runtime", "user_report");
    private static final List<String> STATUSES = List.of("open", "diagnosing", "resolved", "closed");

    private final FaultMapper faultMapper;
    private final SymptomMapper symptomMapper;
    private final EvidenceMapper evidenceMapper;
    private final RootCauseMapper rootCauseMapper;
    private final TimelineEventMapper timelineMapper;
    private final ResolutionMapper resolutionMapper;
    private final IdGenerator idGenerator;
    private final TimelineRecorder timelineRecorder;

    public FaultService(FaultMapper faultMapper, SymptomMapper symptomMapper, EvidenceMapper evidenceMapper,
                        RootCauseMapper rootCauseMapper, TimelineEventMapper timelineMapper,
                        ResolutionMapper resolutionMapper, IdGenerator idGenerator,
                        TimelineRecorder timelineRecorder) {
        this.faultMapper = faultMapper;
        this.symptomMapper = symptomMapper;
        this.evidenceMapper = evidenceMapper;
        this.rootCauseMapper = rootCauseMapper;
        this.timelineMapper = timelineMapper;
        this.resolutionMapper = resolutionMapper;
        this.idGenerator = idGenerator;
        this.timelineRecorder = timelineRecorder;
    }

    @Transactional
    public Fault createFault(FaultCreateRequest req) {
        validateEnums(req.getSeverity(), SEVERITIES, "severity");
        validateEnums(req.getSource(), SOURCES, "source");

        Fault fault = new Fault();
        fault.setId(idGenerator.next("F"));
        fault.setTitle(req.getTitle());
        fault.setSeverity(req.getSeverity());
        fault.setStatus("open");
        fault.setSource(req.getSource());
        fault.setOccurredAt(req.getOccurredAt());
        fault.setReportedBy(req.getReportedBy());
        fault.setDescription(req.getDescription());
        fault.setCreatedAt(LocalDateTime.now());
        fault.setUpdatedAt(LocalDateTime.now());
        fault.setDeleted(0);
        faultMapper.insert(fault);

        timelineRecorder.record(fault.getId(), "created", req.getReportedBy(), "故障创建: " + fault.getTitle());
        return fault;
    }

    public PageData<Fault> listFaults(long page, long pageSize, String status, String severity, String source, String keyword) {
        if (status != null && !STATUSES.contains(status)) {
            throw ApiException.badRequest("INVALID_STATUS", "invalid status: " + status);
        }
        if (severity != null && !SEVERITIES.contains(severity)) {
            throw ApiException.badRequest("INVALID_SEVERITY", "invalid severity: " + severity);
        }
        if (source != null && !SOURCES.contains(source)) {
            throw ApiException.badRequest("INVALID_SOURCE", "invalid source: " + source);
        }

        LambdaQueryWrapper<Fault> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Fault::getDeleted, 0);
        if (status != null) wrapper.eq(Fault::getStatus, status);
        if (severity != null) wrapper.eq(Fault::getSeverity, severity);
        if (source != null) wrapper.eq(Fault::getSource, source);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Fault::getTitle, keyword).or().like(Fault::getDescription, keyword));
        }
        wrapper.orderByDesc(Fault::getCreatedAt);

        Page<Fault> p = faultMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return new PageData<>(p.getRecords(), p.getTotal(), p.getCurrent(), p.getSize());
    }

    public Fault getFault(String id) {
        Fault fault = requireFault(id);
        return fault;
    }

    public FaultDetailResponse getFaultDetail(String id) {
        Fault fault = requireFault(id);
        List<Symptom> symptoms = symptomMapper.selectList(
                new LambdaQueryWrapper<Symptom>().eq(Symptom::getFaultId, id).orderByAsc(Symptom::getObservedAt));
        List<Evidence> evidences = evidenceMapper.selectList(
                new LambdaQueryWrapper<Evidence>().eq(Evidence::getFaultId, id).orderByAsc(Evidence::getCreatedAt));
        List<RootCause> rootCauses = rootCauseMapper.selectList(
                new LambdaQueryWrapper<RootCause>().eq(RootCause::getFaultId, id).orderByAsc(RootCause::getCreatedAt));
        List<TimelineEvent> timeline = timelineMapper.selectList(
                new LambdaQueryWrapper<TimelineEvent>().eq(TimelineEvent::getFaultId, id).orderByAsc(TimelineEvent::getAt));
        List<Resolution> resolutions = resolutionMapper.selectList(
                new LambdaQueryWrapper<Resolution>().eq(Resolution::getFaultId, id).orderByAsc(Resolution::getAppliedAt));

        FaultDetailResponse resp = new FaultDetailResponse();
        resp.setFault(fault);
        resp.setSymptoms(symptoms);
        resp.setEvidences(evidences);
        resp.setRootCauses(rootCauses);
        resp.setTimeline(timeline);
        resp.setResolutions(resolutions);
        return resp;
    }

    @Transactional
    public Fault updateFault(String id, FaultUpdateRequest req) {
        Fault fault = requireFault(id);
        if ("closed".equals(fault.getStatus())) {
            throw ApiException.conflict("FAULT_CLOSED", "故障已关闭，不能再更新");
        }
        if (req.getTitle() != null) fault.setTitle(req.getTitle());
        if (req.getSeverity() != null) {
            validateEnums(req.getSeverity(), SEVERITIES, "severity");
            fault.setSeverity(req.getSeverity());
        }
        if (req.getStatus() != null) {
            validateEnums(req.getStatus(), STATUSES, "status");
            String oldStatus = fault.getStatus();
            fault.setStatus(req.getStatus());
            if (!oldStatus.equals(req.getStatus())) {
                timelineRecorder.record(id, "status_changed", "system",
                        "状态从 " + oldStatus + " 变更为 " + req.getStatus());
            }
        }
        if (req.getDescription() != null) fault.setDescription(req.getDescription());
        fault.setUpdatedAt(LocalDateTime.now());
        faultMapper.updateById(fault);
        return fault;
    }

    private Fault requireFault(String id) {
        Fault fault = faultMapper.selectById(id);
        if (fault == null || fault.getDeleted() == 1) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + id);
        }
        return fault;
    }

    private void validateEnums(String value, List<String> allowed, String field) {
        if (!allowed.contains(value)) {
            throw ApiException.badRequest("INVALID_" + field.toUpperCase(),
                    field + " 非法，允许值: " + allowed);
        }
    }
}
