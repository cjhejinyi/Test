/**
 * Symptom 接口封装，与 docs/contract.md「Symptom 接口」一一对应。
 */
import { getJson, postJson } from './client'
import type { Symptom, SymptomCreatePayload } from '@/types'

/** POST /faults/{faultId}/symptoms — 添加症状 */
export function addSymptom(
  faultId: string,
  payload: SymptomCreatePayload,
): Promise<Symptom> {
  return postJson<Symptom>(
    `/faults/${encodeURIComponent(faultId)}/symptoms`,
    payload as unknown as Record<string, unknown>,
  )
}

/** GET /faults/{faultId}/symptoms — 症状列表 */
export function listSymptoms(faultId: string): Promise<{ items: Symptom[] }> {
  return getJson<{ items: Symptom[] }>(
    `/faults/${encodeURIComponent(faultId)}/symptoms`,
  )
}
