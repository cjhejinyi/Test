/**
 * Fault 接口封装，与 docs/contract.md「Fault 接口」一一对应。
 */
import { getJson, patchJson, postJson } from './client'
import type {
  Fault,
  FaultCreatePayload,
  FaultDetail,
  FaultListQuery,
  FaultUpdatePayload,
  PageResult,
} from '@/types'

/** POST /faults — 创建故障 */
export function createFault(payload: FaultCreatePayload): Promise<Fault> {
  return postJson<Fault>('/faults', payload as unknown as Record<string, unknown>)
}

/** GET /faults — 故障列表（分页/筛选） */
export function listFaults(query: FaultListQuery = {}): Promise<PageResult<Fault>> {
  return getJson<PageResult<Fault>>('/faults', query as Record<string, unknown>)
}

/** GET /faults/{id} — 故障详情（含关联数据） */
export function getFaultDetail(id: string): Promise<FaultDetail> {
  return getJson<FaultDetail>(`/faults/${encodeURIComponent(id)}`)
}

/** PATCH /faults/{id} — 更新故障 */
export function updateFault(
  id: string,
  payload: FaultUpdatePayload,
): Promise<Fault> {
  return patchJson<Fault>(
    `/faults/${encodeURIComponent(id)}`,
    payload as unknown as Record<string, unknown>,
  )
}
