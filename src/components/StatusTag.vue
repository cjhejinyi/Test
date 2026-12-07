<script setup lang="ts">
/** StatusTag — 故障状态标签。 */
import type { FaultStatus } from '@/types'

defineProps<{ status: FaultStatus }>()

const labels: Record<FaultStatus, string> = {
  open: '待处理',
  diagnosing: '诊断中',
  resolved: '已解决',
  closed: '已关闭',
}

const tagTypes: Record<FaultStatus, 'danger' | 'warning' | 'success' | 'info'> = {
  open: 'danger',
  diagnosing: 'warning',
  resolved: 'success',
  closed: 'info',
}
</script>

<template>
  <el-tag :type="tagTypes[status]" size="small">{{ labels[status] }}</el-tag>
</template>
