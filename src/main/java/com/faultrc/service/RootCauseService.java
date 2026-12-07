package com.faultrc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.faultrc.common.ApiException;
import com.faultrc.dto.DiagnoseRequest;
import com.faultrc.entity.Fault;
import com.faultrc.entity.RootCause;
import com.faultrc.mapper.FaultMapper;
import com.faultrc.mapper.EvidenceMapper;
import com.faultrc.mapper.RootCauseMapper;
import com.faultrc.rule.RuleDiagnosticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class RootCauseService {

    private final RootCauseMapper rootCauseMapper;
    private final FaultMapper faultMapper;
    private final EvidenceMapper evidenceMapper;
    private final RuleDiagnosticsService ruleDiagnosticsService;
    private final TimelineRecorder timelineRecorder;

    public RootCauseService(RootCauseMapper rootCauseMapper, FaultMapper faultMapper,
                            EvidenceMapper evidenceMapper,
                            RuleDiagnosticsService ruleDiagnosticsService,
                            TimelineRecorder timelineRecorder) {
        this.rootCauseMapper = rootCauseMapper;
        this.faultMapper = faultMapper;
        this.evidenceMapper = evidenceMapper;
        this.ruleDiagnosticsService = ruleDiagnosticsService;
        this.timelineRecorder = timelineRecorder;
    }

    /**
     * 触发根因分析。基于 RuleDiagnosticsService 规则匹配 evidence 生成 RootCause。
     * 若故障不存在抛 404；若证据为空，返回 400 提示无证据可分析。
     */
    @Transactional
    public List<RootCause> diagnose(String faultId, DiagnoseRequest req) {
        Fault fault = faultMapper.selectById(faultId);
        if (fault == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }

        List<RootCause> newRootCauses = ruleDiagnosticsService.diagnose(faultId, req.getRuleVersion(), req.getTrigger());

        if (newRootCauses.isEmpty()) {
            // 检查是否真的没有 evidence
            long evidenceCount = evidenceMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.faultrc.entity.Evidence>()
                            .eq(com.faultrc.entity.Evidence::getFaultId, faultId));
            if (evidenceCount == 0) {
                throw ApiException.badRequest("NO_EVIDENCE",
                        "故障尚无证据，无法触发根因分析");
            }
            // 有证据但规则未命中，仍记一条时间线
            timelineRecorder.record(faultId, "diagnose_started", "system", "触发根因分析（无匹配规则）");
            timelineRecorder.record(faultId, "diagnose_finished", "system", "根因分析完成，未匹配到规则");
            return List.of();
        }

        timelineRecorder.record(faultId, "diagnose_started", "system",
                "触发根因分析 ruleVersion=" + req.getRuleVersion() + " trigger=" + req.getTrigger());
        timelineRecorder.record(faultId, "diagnose_finished", "system",
                "根因分析完成，生成 " + newRootCauses.size() + " 条根因");

        // 若故障状态为 open，自动流转到 diagnosing
        if ("open".equals(fault.getStatus())) {
            fault.setStatus("diagnosing");
            faultMapper.updateById(fault);
        }

        return newRootCauses;
    }

    public List<RootCause> listRootCauses(String faultId) {
        requireFault(faultId);
        return rootCauseMapper.selectList(
                new LambdaQueryWrapper<RootCause>().eq(RootCause::getFaultId, faultId).orderByAsc(RootCause::getCreatedAt));
    }

    private void requireFault(String faultId) {
        if (faultMapper.selectById(faultId) == null) {
            throw ApiException.notFound("FAULT_NOT_FOUND", "故障不存在: " + faultId);
        }
    }
}
