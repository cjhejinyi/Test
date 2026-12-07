/**
 * Evidence 接口封装，与 docs/contract.md「Evidence 接口」一一对应。
 */
import { getJson, postJson } from './client'
import type { Evidence, EvidenceCreatePayload } from '@/types'

/** POST /faults/{faultId}/evidences — 添加证据 */
export function addEvidence(
  faultId: string,
  payload: EvidenceCreatePayload,
): Promise<Evidence> {
  return postJson<Evidence>(
    `/faults/${encodeURIComponent(faultId)}/evidences`,
    payload as unknown as Record<string, unknown>,
  )
}

/** GET /faults/{faultId}/evidences — 证据列表 */
export function listEvidences(faultId: string): Promise<{ items: Evidence[] }> {
  return getJson<{ items: Evidence[] }>(
    `/faults/${encodeURIComponent(faultId)}/evidences`,
  )
}
