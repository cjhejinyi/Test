# 交付故障根因定位系统 — 本体模型

## 核心实体

### Fault（故障）
一次交付过程中可被观测的异常事件。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | 系统生成，格式 `F-<yyyyMMdd>-<seq>` |
| title | string | 是 | 一句话标题 |
| severity | enum | 是 | `P0` / `P1` / `P2` / `P3` |
| status | enum | 是 | `open` / `diagnosing` / `resolved` / `closed` |
| source | string | 是 | 故障来源：`ci` / `deploy` / `runtime` / `user_report` |
| occurredAt | ISO8601 | 是 | 故障发生时间 |
| reportedBy | string | 是 | 上报人 |
| description | string | 否 | 补充描述 |
| createdAt | ISO8601 | 是 | 记录创建时间 |
| updatedAt | ISO8601 | 是 | 最近更新时间 |

### Symptom（症状）
故障的可观测表现，由监控/日志/CI 等采集。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | `SYM-<seq>` |
| faultId | string | 是 | 所属故障 |
| name | string | 是 | 症状名，如 `build_failure` / `pod_crash_loop` / `latency_spike` |
| observedAt | ISO8601 | 是 | 观测时间 |
| source | string | 是 | `ci_log` / `k8s_event` / `metric` / `manual` |
| detail | string | 否 | 原始日志片段或指标快照 |

### Evidence（证据）
支持根因定位的结构化证据条目。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | `EV-<seq>` |
| faultId | string | 是 | 所属故障 |
| symptomId | string | 否 | 关联症状 |
| kind | enum | 是 | `log` / `metric` / `diff` / `config` / `trace` |
| content | string | 是 | 证据内容（文本或 JSON 字符串） |
| weight | number | 是 | 置信度权重 0~1 |
| createdAt | ISO8601 | 是 | 采集时间 |

### RootCause（根因）
对故障根因的结构化结论。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | `RC-<seq>` |
| faultId | string | 是 | 所属故障 |
| category | enum | 是 | `code` / `config` / `infra` / `dependency` / `process` |
| title | string | 是 | 根因标题 |
| confidence | number | 是 | 置信度 0~1 |
| evidenceIds | string[] | 是 | 关联证据 ID 列表 |
| summary | string | 是 | 一句话结论 |
| suggestedAction | string | 否 | 建议处置动作 |
| createdAt | ISO8601 | 是 | 结论时间 |

### TimelineEvent（时间线事件）
故障处理过程中的关键动作记录。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | `TL-<seq>` |
| faultId | string | 是 | 所属故障 |
| type | enum | 是 | `created` / `symptom_observed` / `evidence_added` / `diagnose_started` / `diagnose_finished` / `resolution_applied` / `status_changed` |
| actor | string | 是 | 操作人 |
| detail | string | 否 | 事件详情 |
| at | ISO8601 | 是 | 发生时间 |

### Resolution（处置记录）
针对根因采取的行动。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| id | string | 是 | `RES-<seq>` |
| faultId | string | 是 | 所属故障 |
| rootCauseId | string | 否 | 关联根因 |
| action | string | 是 | 处置动作描述 |
| actor | string | 是 | 执行人 |
| appliedAt | ISO8601 | 是 | 执行时间 |
| outcome | string | 否 | 处置结果 |

## 关系图

```
Fault 1 ──< Symptom
Fault 1 ──< Evidence >── Symptom (可选)
Fault 1 ──< RootCause >── Evidence (多对多)
Fault 1 ──< TimelineEvent
Fault 1 ──< Resolution >── RootCause (可选)
```

## MVP 范围

- 支持故障录入、症状采集、证据挂载
- 支持触发根因分析（基于规则匹配 evidence → root cause）
- 支持时间线自动记录关键事件
- 支持处置记录与状态流转
- 暂不涉及：自动告警、多故障关联、知识图谱
