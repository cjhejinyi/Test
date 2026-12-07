# 交付故障根因定位系统 MVP — 接口协议

## 通用约定

- Base URL: `/api/v1`
- 请求/响应均为 JSON（`Content-Type: application/json`）
- 时间字段统一 ISO8601 字符串（UTC）
- 错误响应统一结构：
  ```json
  { "code": "ERROR_CODE", "message": "人类可读信息", "details": {} }
  ```
- 成功响应统一结构：
  ```json
  { "data": <T>, "requestId": "uuid" }
  ```
- 分页响应结构：
  ```json
  { "data": { "items": [...], "total": 0, "page": 1, "pageSize": 20 }, "requestId": "uuid" }
  ```

## 枚举值

- severity: `P0` | `P1` | `P2` | `P3`
- fault.status: `open` | `diagnosing` | `resolved` | `closed`
- fault.source: `ci` | `deploy` | `runtime` | `user_report`
- evidence.kind: `log` | `metric` | `diff` | `config` | `trace`
- rootcause.category: `code` | `config` | `infra` | `dependency` | `process`
- timeline.type: `created` | `symptom_observed` | `evidence_added` | `diagnose_started` | `diagnose_finished` | `resolution_applied` | `status_changed`

## Fault 接口

### POST /faults — 创建故障
请求体：
```json
{
  "title": "string",
  "severity": "P0",
  "source": "ci",
  "occurredAt": "2026-12-07T10:00:00Z",
  "reportedBy": "alice",
  "description": "optional"
}
```
响应 data：`Fault`（含系统生成的 id、status=open、createdAt、updatedAt）

### GET /faults — 故障列表
Query：`page`、`pageSize`、`status?`、`severity?`、`source?`、`keyword?`
响应 data：`{ items: Fault[], total, page, pageSize }`

### GET /faults/{id} — 故障详情
响应 data：完整 Fault + 关联 `symptoms`、`evidences`、`rootCauses`、`timeline`、`resolutions`

### PATCH /faults/{id} — 更新故障
请求体：可更新 `title`、`severity`、`status`、`description`
响应 data：更新后的 Fault

## Symptom 接口

### POST /faults/{faultId}/symptoms — 添加症状
请求体：
```json
{
  "name": "build_failure",
  "observedAt": "2026-12-07T10:01:00Z",
  "source": "ci_log",
  "detail": "optional"
}
```
响应 data：`Symptom`

### GET /faults/{faultId}/symptoms — 症状列表
响应 data：`{ items: Symptom[] }`

## Evidence 接口

### POST /faults/{faultId}/evidences — 添加证据
请求体：
```json
{
  "symptomId": "SYM-001",
  "kind": "log",
  "content": "raw log line",
  "weight": 0.8
}
```
响应 data：`Evidence`

### GET /faults/{faultId}/evidences — 证据列表
响应 data：`{ items: Evidence[] }`

## RootCause 接口

### POST /faults/{faultId}/diagnose — 触发根因分析
请求体：
```json
{
  "ruleVersion": "v1",
  "trigger": "manual"
}
```
响应 data：`RootCause`（系统基于现有 evidence 匹配规则生成）

### GET /faults/{faultId}/rootcauses — 根因列表
响应 data：`{ items: RootCause[] }`

## Timeline 接口

### GET /faults/{faultId}/timeline — 时间线
响应 data：`{ items: TimelineEvent[] }`（按 at 升序）

## Resolution 接口

### POST /faults/{faultId}/resolutions — 添加处置记录
请求体：
```json
{
  "rootCauseId": "RC-001",
  "action": "rollback to commit abc123",
  "actor": "bob",
  "appliedAt": "2026-12-07T11:00:00Z",
  "outcome": "verified"
}
```
响应 data：`Resolution`

### GET /faults/{faultId}/resolutions — 处置列表
响应 data：`{ items: Resolution[] }`

## 状态码

| HTTP | 含义 |
|---|---|
| 200 | 成功 |
| 201 | 创建成功 |
| 400 | 参数错误 |
| 404 | 资源不存在 |
| 409 | 状态冲突（如已 closed 不能再更新） |
| 500 | 服务端错误 |

## 约束

- 任何接口变更必须先改本文件再改代码
- 前端通过 `front/` 工作树实现，后端通过 `backend/` 工作树实现
- 后端技术栈：Spring Boot 4.2.0 + MariaDB + MyBatis-Plus
- 前端技术栈：Vue3 + TypeScript + Vite，组件 PascalCase
