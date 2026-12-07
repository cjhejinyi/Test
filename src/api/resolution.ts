/**
 * Resolution 接口封装，与 docs/contract.md「Resolution 接口」一一对应。
 */
import { getJson, postJson } from './client'
import type { Resolution, ResolutionCreatePayload } from '@/types'

/** POST /faults/{faultId}/resolutions — 添加处置记录 */
export function addResolution(
  faultId: string,
  payload: ResolutionCreatePayload,
): Promise<Resolution> {
  return postJson<Resolution>(
    `/faults/${encodeURIComponent(faultId)}/resolutions`,
    payload as unknown as Record<string, unknown>,
  )
}

/** GET /faults/{faultId}/resolutions — 处置列表 */
export function listResolutions(
  faultId: string,
): Promise<{ items: Resolution[] }> {
  return getJson<{ items: Resolution[] }>(
    `/faults/${encodeURIComponent(faultId)}/resolutions`,
  )
}
