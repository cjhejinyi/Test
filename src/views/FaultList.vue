<script setup lang="ts">
/**
 * FaultList — 故障列表：分页 + 状态/等级/来源/关键字筛选。
 */
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { listFaults } from '@/api/fault'
import { useFaultStore } from '@/stores/fault'
import type { Fault, FaultSource, FaultStatus, Severity } from '@/types'
import SeverityTag from '@/components/SeverityTag.vue'
import StatusTag from '@/components/StatusTag.vue'

const router = useRouter()
const store = useFaultStore()

const faults = ref<Fault[]>([])
const total = ref(0)
const loading = ref(false)

const severityOptions: Severity[] = ['P0', 'P1', 'P2', 'P3']
const statusOptions: { label: string; value: FaultStatus }[] = [
  { label: '待处理', value: 'open' },
  { label: '诊断中', value: 'diagnosing' },
  { label: '已解决', value: 'resolved' },
  { label: '已关闭', value: 'closed' },
]
const sourceOptions: { label: string; value: FaultSource }[] = [
  { label: 'CI', value: 'ci' },
  { label: '部署', value: 'deploy' },
  { label: '运行时', value: 'runtime' },
  { label: '用户上报', value: 'user_report' },
]

async function fetchList() {
  loading.value = true
  try {
    const result = await listFaults(store.buildQuery())
    faults.value = result.items
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function search() {
  store.setPage(1)
  fetchList()
}

function reset() {
  store.resetFilters()
  fetchList()
}

function openDetail(fault: Fault) {
  router.push({ name: 'fault-detail', params: { id: fault.id } })
}

function pageChange(page: number) {
  store.setPage(page)
  fetchList()
}

onMounted(fetchList)

// 筛选条件变化时自动重新查询
watch(
  () => store.filters,
  () => {
    store.setPage(1)
    fetchList()
  },
  { deep: true },
)
</script>

<template>
  <div class="fault-list">
    <div class="filter-bar">
      <el-input
        :model-value="store.filters.keyword ?? ''"
        placeholder="按标题关键字搜索"
        clearable
        style="width: 220px"
        @update:model-value="store.setFilter('keyword', $event)"
        @keyup.enter="search"
      />
      <el-select
        :model-value="store.filters.status"
        placeholder="状态"
        clearable
        style="width: 140px"
        @update:model-value="store.setFilter('status', $event)"
      >
        <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-select
        :model-value="store.filters.severity"
        placeholder="等级"
        clearable
        style="width: 120px"
        @update:model-value="store.setFilter('severity', $event)"
      >
        <el-option v-for="s in severityOptions" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select
        :model-value="store.filters.source"
        placeholder="来源"
        clearable
        style="width: 140px"
        @update:model-value="store.setFilter('source', $event)"
      >
        <el-option v-for="opt in sourceOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button type="success" @click="router.push({ name: 'fault-create' })">录入故障</el-button>
    </div>

    <el-table v-loading="loading" :data="faults" stripe style="width: 100%">
      <el-table-column prop="id" label="编号" width="170" />
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column label="等级" width="90">
        <template #default="{ row }"><SeverityTag :severity="row.severity" /></template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><StatusTag :status="row.status" /></template>
      </el-table-column>
      <el-table-column prop="source" label="来源" width="110" />
      <el-table-column prop="reportedBy" label="上报人" width="110" />
      <el-table-column prop="occurredAt" label="发生时间" width="190" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      :current-page="store.query.page"
      :page-size="store.query.pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="pageChange"
    />
  </div>
</template>

<style scoped>
.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
