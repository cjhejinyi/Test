<script setup lang="ts">
/**
 * EvidenceCard — 证据卡片：展示 kind、置信度权重、内容。
 */
import type { EvidenceKind } from '@/types'

const props = defineProps<{
  kind: EvidenceKind
  content: string
  weight: number
  createdAt?: string
}>()

const kindLabels: Record<EvidenceKind, string> = {
  log: '日志',
  metric: '指标',
  diff: '差异',
  config: '配置',
  trace: '链路',
}

const kindTagTypes: Record<EvidenceKind, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
  log: 'info',
  metric: 'success',
  diff: 'warning',
  config: 'primary',
  trace: 'danger',
}
</script>

<template>
  <el-card class="evidence-card" shadow="hover">
    <div class="evidence-head">
      <el-tag :type="kindTagTypes[props.kind]" size="small">
        {{ kindLabels[props.kind] }}
      </el-tag>
      <el-progress
        class="evidence-weight"
        :percentage="Math.round(props.weight * 100)"
        :stroke-width="8"
        :show-text="false"
      />
      <span class="evidence-weight-label">{{ props.weight.toFixed(2) }}</span>
      <span v-if="props.createdAt" class="evidence-time">{{ props.createdAt }}</span>
    </div>
    <pre class="evidence-content">{{ props.content }}</pre>
  </el-card>
</template>

<style scoped>
.evidence-card {
  margin-bottom: 12px;
}
.evidence-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.evidence-weight {
  flex: 1;
  max-width: 240px;
}
.evidence-weight-label {
  font-size: 12px;
  color: #909399;
  width: 40px;
}
.evidence-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}
.evidence-content {
  margin: 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 220px;
  overflow: auto;
}
</style>
