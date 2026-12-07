<script setup lang="ts">
/** SeverityTag — 故障等级标签。 */
import type { Severity } from '@/types'

defineProps<{ severity: Severity }>()

const tagTypes: Record<Severity, 'danger' | 'warning' | 'primary' | 'info'> = {
  P0: 'danger',
  P1: 'warning',
  P2: 'primary',
  P3: 'info',
}
</script>

<template>
  <el-tag :type="tagTypes[severity]" effect="dark" size="small">{{ severity }}</el-tag>
</template>
