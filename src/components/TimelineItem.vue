<script setup lang="ts">
/**
 * TimelineItem — 时间线事件项：图标 + 类型 + 操作人 + 详情 + 时间。
 */
import type { TimelineEventType } from '@/types'

defineProps<{
  type: TimelineEventType
  actor: string
  detail?: string
  at: string
}>()

const typeLabels: Record<TimelineEventType, string> = {
  created: '故障创建',
  symptom_observed: '症状观测',
  evidence_added: '证据挂载',
  diagnose_started: '开始诊断',
  diagnose_finished: '诊断完成',
  resolution_applied: '处置执行',
  status_changed: '状态流转',
}

const typeTagTypes: Record<
  TimelineEventType,
  'primary' | 'success' | 'warning' | 'info' | 'danger'
> = {
  created: 'info',
  symptom_observed: 'warning',
  evidence_added: 'warning',
  diagnose_started: 'primary',
  diagnose_finished: 'success',
  resolution_applied: 'success',
  status_changed: 'danger',
}
</script>

<template>
  <div class="timeline-item">
    <div class="timeline-dot">
      <el-tag :type="typeTagTypes[type]" size="small">{{ typeLabels[type] }}</el-tag>
    </div>
    <div class="timeline-body">
      <div class="timeline-meta">
        <span class="timeline-actor">{{ actor }}</span>
        <span class="timeline-time">{{ at }}</span>
      </div>
      <div v-if="detail" class="timeline-detail">{{ detail }}</div>
    </div>
  </div>
</template>

<style scoped>
.timeline-item {
  display: flex;
  gap: 12px;
  padding: 8px 0;
}
.timeline-dot {
  flex-shrink: 0;
}
.timeline-body {
  flex: 1;
  min-width: 0;
}
.timeline-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}
.timeline-actor {
  font-weight: 600;
}
.timeline-time {
  font-size: 12px;
  color: #909399;
}
.timeline-detail {
  margin-top: 4px;
  font-size: 13px;
  color: #606266;
  word-break: break-all;
}
</style>
