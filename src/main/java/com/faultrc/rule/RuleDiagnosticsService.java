package com.faultrc.rule;

import com.faultrc.common.ApiException;
import com.faultrc.entity.Evidence;
import com.faultrc.entity.RootCause;
import com.faultrc.mapper.EvidenceMapper;
import com.faultrc.mapper.RootCauseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MVP 规则引擎：基于 evidence.kind + weight 阈值匹配生成 RootCause。
 * 规则表（kind -> category、title、summary、suggestedAction、threshold）硬编码在代码中，
 * 后续可替换为数据库驱动或外部规则文件。
 */
@Slf4j
@Service
public class RuleDiagnosticsService {

    private static final BigDecimal DEFAULT_CONFIDENCE = new BigDecimal("0.70");
    private static final BigDecimal HIGH_CONFIDENCE = new BigDecimal("0.85");

    private final EvidenceMapper evidenceMapper;
    private final RootCauseMapper rootCauseMapper;

    public RuleDiagnosticsService(EvidenceMapper evidenceMapper, RootCauseMapper rootCauseMapper) {
        this.evidenceMapper = evidenceMapper;
        this.rootCauseMapper = rootCauseMapper;
    }

    /**
     * 对指定故障运行规则匹配，返回生成的根因。
     * 若无任何证据，返回空列表；若已有根因，追加新根因（不覆盖旧结论）。
     */
    public List<RootCause> diagnose(String faultId, String ruleVersion, String trigger) {
        log.info("diagnose faultId={}, ruleVersion={}, trigger={}", faultId, ruleVersion, trigger);

        List<Evidence> evidences = evidenceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Evidence>()
                        .eq(Evidence::getFaultId, faultId));

        if (evidences.isEmpty()) {
            return List.of();
        }

        Map<String, List<Evidence>> byKind = evidences.stream()
                .collect(Collectors.groupingBy(Evidence::getKind));

        List<RootCause> results = new java.util.ArrayList<>();
        for (Map.Entry<String, List<Evidence>> entry : byKind.entrySet()) {
            String kind = entry.getKey();
            List<Evidence> group = entry.getValue();

            RuleSpec spec = ruleFor(kind);
            if (spec == null) continue;

            double avgWeight = group.stream()
                    .mapToDouble(e -> e.getWeight() == null ? 0 : e.getWeight().doubleValue())
                    .average()
                    .orElse(0);

            if (avgWeight >= spec.threshold) {
                RootCause rc = buildRootCause(faultId, spec, group, avgWeight);
                rootCauseMapper.insert(rc);
                results.add(rc);
            }
        }

        log.info("diagnose produced {} root cause(s) for fault {}", results.size(), faultId);
        return results;
    }

    private RootCause buildRootCause(String faultId, RuleSpec spec, List<Evidence> group, double avgWeight) {
        RootCause rc = new RootCause();
        rc.setFaultId(faultId);
        rc.setCategory(spec.category);
        rc.setTitle(spec.title);
        rc.setConfidence(BigDecimal.valueOf(avgWeight).setScale(2, RoundingMode.HALF_UP));
        rc.setEvidenceIds(group.stream().map(Evidence::getId).collect(Collectors.joining(",")));
        rc.setSummary(spec.summary);
        rc.setSuggestedAction(spec.suggestedAction);
        rc.setCreatedAt(LocalDateTime.now());
        return rc;
    }

    /**
     * 规则定义：kind -> category / title / summary / suggestedAction / threshold。
     * MVP 阶段硬编码，后续可外置到数据库或配置文件。
     */
    private RuleSpec ruleFor(String kind) {
        return switch (kind) {
            case "log" -> new RuleSpec("code",
                    "代码变更引发故障",
                    "基于日志证据定位到代码层面问题",
                    "回滚最近一次代码变更，排查相关 commit 的 diff 与 CI 失败日志",
                    0.60);
            case "metric" -> new RuleSpec("infra",
                    "基础设施指标异常",
                    "监控指标（延迟/错误率/资源）超出阈值，疑似基础设施问题",
                    "检查节点负载、网络策略、Pod 资源配额，必要时扩容或迁移实例",
                    0.65);
            case "diff" -> new RuleSpec("config",
                    "配置变更导致故障",
                    "配置 diff 证据指向最近的配置修改",
                    "回滚配置到上一个稳定版本，审查配置项变更影响范围",
                    0.55);
            case "config" -> new RuleSpec("config",
                    "配置项异常",
                    "配置类证据表明配置项与预期不符",
                    "核对配置项取值，必要时回滚到上一个稳定配置版本",
                    0.60);
            case "trace" -> new RuleSpec("dependency",
                    "依赖服务调用链异常",
                    "链路追踪证据显示下游依赖调用失败或超时",
                    "检查依赖服务健康状态、限流与熔断配置，必要时降级或切换依赖",
                    0.70);
            default -> null;
        };
    }

    private record RuleSpec(String category, String title, String summary,
                           String suggestedAction, double threshold) {}
}
