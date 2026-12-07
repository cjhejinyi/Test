/**
 * 与 T4 工作树 docs/ontology.md 对齐的 TypeScript 类型定义。
 * 枚举值与 docs/contract.md「枚举值」一节保持一致。
 */

/** 故障等级 */
export type Severity = 'P0' | 'P1' | 'P2' | 'P3'

/** 故障状态 */
export type FaultStatus = 'open' | 'diagnosing' | 'resolved' | 'closed'

/** 故障来源 */
export type FaultSource = 'ci' | 'deploy' | 'runtime' | 'user_report'

/** 症状来源 */
export type SymptomSource = 'ci_log' | 'k8s_event' | 'metric' | 'manual'

/** 证据类型 */
export type EvidenceKind = 'log' | 'metric' | 'diff' | 'config' | 'trace'

/** 根因分类 */
export type RootCauseCategory =
  | 'code'
  | 'config'
  | 'infra'
  | 'dependency'
  | 'process'

/** 时间线事件类型 */
export type TimelineEventType =
  | 'created'
  | 'symptom_observed'
  | 'evidence_added'
  | 'diagnose_started'
  | 'diagnose_finished'
  | 'resolution_applied'
  | 'status_changed'

/** Fault 故障 */
export interface Fault {
  id: string
  title: string
  severity: Severity
  status: FaultStatus
  source: FaultSource
  occurredAt: string
  reportedBy: string
  description?: string
  createdAt: string
  updatedAt: string
}

/** Fault 创建请求体 */
export interface FaultCreatePayload {
  title: string
  severity: Severity
  source: FaultSource
  occurredAt: string
  reportedBy: string
  description?: string
}

/** Fault 更新请求体 */
export interface FaultUpdatePayload {
  title?: string
  severity?: Severity
  status?: FaultStatus
  description?: string
}

/** Symptom 症状 */
export interface Symptom {
  id: string
  faultId: string
  name: string
  observedAt: string
  source: SymptomSource
  detail?: string
}

/** Symptom 创建请求体 */
export interface SymptomCreatePayload {
  name: string
  observedAt: string
  source: SymptomSource
  detail?: string
}

/** Evidence 证据 */
export interface Evidence {
  id: string
  faultId: string
  symptomId?: string
  kind: EvidenceKind
  content: string
  weight: number
  createdAt: string
}

/** Evidence 创建请求体 */
export interface EvidenceCreatePayload {
  symptomId?: string
  kind: EvidenceKind
  content: string
  weight: number
}

/** RootCause 根因 */
export interface RootCause {
  id: string
  faultId: string
  category: RootCauseCategory
  title: string
  confidence: number
  evidenceIds: string[]
  summary: string
  suggestedAction?: string
  createdAt: string
}

/** 触发根因分析请求体 */
export interface DiagnosePayload {
  ruleVersion: string
  trigger: 'manual'
}

/** TimelineEvent 时间线事件 */
export interface TimelineEvent {
  id: string
  faultId: string
  type: TimelineEventType
  actor: string
  detail?: string
  at: string
}

/** Resolution 处置记录 */
export interface Resolution {
  id: string
  faultId: string
  rootCauseId?: string
  action: string
  actor: string
  appliedAt: string
  outcome?: string
}

/** Resolution 创建请求体 */
export interface ResolutionCreatePayload {
  rootCauseId?: string
  action: string
  actor: string
  appliedAt: string
  outcome?: string
}

/** 通用成功响应 */
export interface ApiEnvelope<T> {
  data: T
  requestId: string
}

/** 通用错误响应 */
export interface ApiError {
  code: string
  message: string
  details: Record<string, unknown>
}

/** Fault 列表查询参数 */
export interface FaultListQuery {
  page?: number
  pageSize?: number
  status?: FaultStatus
  severity?: Severity
  source?: FaultSource
  keyword?: string
}

/** 分页结果 */
export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
}

/** Fault 详情（含全部关联数据） */
export interface FaultDetail extends Fault {
  symptoms: Symptom[]
  evidences: Evidence[]
  rootCauses: RootCause[]
  timeline: TimelineEvent[]
  resolutions: Resolution[]
}
