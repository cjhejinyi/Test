/** Fault 相关 Pinia store：列表查询条件与分页状态 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { FaultListQuery, FaultSource, FaultStatus, Severity } from '@/types'

export type FaultFilterKey = 'status' | 'severity' | 'source' | 'keyword'

export const useFaultStore = defineStore('fault', () => {
  const query = ref<FaultListQuery>({
    page: 1,
    pageSize: 10,
  })
  const filters = ref<{
    status?: FaultStatus
    severity?: Severity
    source?: FaultSource
    keyword?: string
  }>({})

  /** 组装发送给 GET /faults 的查询参数（空值剔除） */
  function buildQuery(): FaultListQuery {
    const merged: FaultListQuery = { ...query.value }
    const picked = filters.value as Record<FaultFilterKey, unknown>
    for (const key of Object.keys(picked) as FaultFilterKey[]) {
      const value = picked[key]
      if (value !== undefined && value !== '') {
        merged[key] = value as never
      }
    }
    return merged
  }

  function setFilter(key: FaultFilterKey, value: unknown) {
    ;(filters.value as Record<FaultFilterKey, unknown>)[key] = value
    query.value.page = 1
  }

  function setPage(page: number, pageSize?: number) {
    query.value.page = page
    if (pageSize !== undefined) query.value.pageSize = pageSize
  }

  function resetFilters() {
    filters.value = {}
    query.value.page = 1
  }

  return { query, filters, buildQuery, setFilter, setPage, resetFilters }
})
