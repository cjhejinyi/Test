package com.faultrc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.faultrc.common.ApiException;
import com.faultrc.dto.EvidenceCreateRequest;
import com.faultrc.entity.Evidence;
import com.faultrc.mapper.EvidenceMapper;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.SymptomMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EvidenceService {

    private static final List<String> KINDS = List.of("log", "metric", "diff", "config", "trace");

    private final EvidenceMapper evidenceMapper;
    private final FaultMapper faultMapper;
    private final SymptomMapper symptomMapper;
    private final IdGenerator idGenerator;
    private final TimelineRecorder timelineRecorder;

    public EvidenceService(EvidenceMapper evidenceMapper, FaultMapper faultMapper, SymptomMapper symptomMapper,
                           IdGenerator idGenerator, TimelineRecorder timelineRecorder) {
        this.evidenceMapper = evidenceMapper;
        this.faultMapper = faultMapper;
        this.symptomMapper = symptomMapper;
        this.idGenerator = idGenerator;
        this.timelineRecorder = timelineRecorder;
    }

    @Transactional
    public Evidence createEvidence(String faultId, EvidenceCreateRequest req) {
        requireFault(faultId);
        if (!KINDS.contains(req.getKind())) {
            throw ApiException.badRequest("INVALID_KIND", "invalid evidence kind: " + req.getKind());
        }
        if (req.getSymptomId() != null && symptomMapper.selectById(req.getSymptomId()) == null) {
            throw ApiException.badRequest("INVALID_SYMPTOM_ID", "症状不存在: " + req.getSymptomId());
        }

        Evidence evidence = new Evidence();
        evidence.setId(idGenerator.next("EV"));
        evidence.setFaultId(faultId);
        evidence.setSymptomId(req.getSymptomId());
        evidence.setKind(req.getKind());
        evidence.setContent(req.getContent());
        evidence.setWeight(req.getWeight());
        evidence.setCreatedAt(LocalDateTime.now());
        evidenceMapper.insert(evidence);

        timelineRecorder.record(faultId, "evidence_added", "system",
                "新增证据 " + evidence.getId() + " (kind=" + evidence.getKind() + ")");
        return evidence;
    }

    public List<Evidence> listEvidences(String faultId) {
        requireFault(faultId);
        return evidenceMapper.selectList(
                new LambdaQueryWrapper<Evidence>().eq(Evidence::getFaultId, faultId).orderByAsc(Evidence::getCreatedAt));
    }

    private void requireFault(String faultId) {
        if (faultMapper.selectById(faultId) == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }
    }
}
