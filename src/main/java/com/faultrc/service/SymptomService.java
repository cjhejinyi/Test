package com.faultrc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.faultrc.common.ApiException;
import com.faultrc.dto.SymptomCreateRequest;
import com.faultrc.entity.Symptom;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.SymptomMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SymptomService {

    private static final List<String> SOURCES = List.of("ci_log", "k8s_event", "metric", "manual");

    private final SymptomMapper symptomMapper;
    private final FaultMapper faultMapper;
    private final IdGenerator idGenerator;
    private final TimelineRecorder timelineRecorder;

    public SymptomService(SymptomMapper symptomMapper, FaultMapper faultMapper,
                          IdGenerator idGenerator, TimelineRecorder timelineRecorder) {
        this.symptomMapper = symptomMapper;
        this.faultMapper = faultMapper;
        this.idGenerator = idGenerator;
        this.timelineRecorder = timelineRecorder;
    }

    @Transactional
    public Symptom createSymptom(String faultId, SymptomCreateRequest req) {
        requireFault(faultId);
        if (!SOURCES.contains(req.getSource())) {
            throw ApiException.badRequest("INVALID_SOURCE", "invalid symptom source: " + req.getSource());
        }
        Symptom symptom = new Symptom();
        symptom.setId(idGenerator.next("SYM"));
        symptom.setFaultId(faultId);
        symptom.setName(req.getName());
        symptom.setObservedAt(req.getObservedAt());
        symptom.setSource(req.getSource());
        symptom.setDetail(req.getDetail());
        symptom.setCreatedAt(LocalDateTime.now());
        symptomMapper.insert(symptom);

        timelineRecorder.record(faultId, "symptom_observed", "system",
                "新增症状 " + symptom.getId() + ": " + symptom.getName());
        return symptom;
    }

    public List<Symptom> listSymptoms(String faultId) {
        requireFault(faultId);
        return symptomMapper.selectList(
                new LambdaQueryWrapper<Symptom>().eq(Symptom::getFaultId, faultId).orderByAsc(Symptom::getObservedAt));
    }

    private void requireFault(String faultId) {
        if (faultMapper.selectById(faultId) == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }
    }
}
