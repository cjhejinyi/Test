/**
 * RootCause 接口封装，与 docs/contract.md「RootCause 接口」一一对应。
 */
import { getJson, postJson } from './client'
import type { DiagnosePayload, RootCause } from '@/types'

/** POST /faults/{faultId}/diagnose — 触发根因分析 */
export function diagnoseFault(
  faultId: string,
  payload: DiagnosePayload,
): Promise<RootCause> {
  return postJson<RootCause>(
    `/faults/${encodeURIComponent(faultId)}/diagnose`,
    payload as unknown as Record<string, unknown>,
  )
}

/** GET /faults/{faultId}/rootcauses — 根因列表 */
export function listRootCauses(
  faultId: string,
): Promise<{ items: RootCause[] }> {
  return getJson<{ items: RootCause[] }>(
    `/faults/${encodeURIComponent(faultId)}/rootcauses`,
  )
}
