/**
 * Timeline 接口封装，与 docs/contract.md「Timeline 接口」一一对应。
 */
import { getJson } from './client'
import type { TimelineEvent } from '@/types'

/** GET /faults/{faultId}/timeline — 时间线（按 at 升序） */
export function listTimeline(
  faultId: string,
): Promise<{ items: TimelineEvent[] }> {
  return getJson<{ items: TimelineEvent[] }>(
    `/faults/${encodeURIComponent(faultId)}/timeline`,
  )
}
