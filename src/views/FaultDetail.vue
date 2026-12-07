<script setup lang="ts">
/**
 * FaultDetail — 故障详情：症状 / 证据 / 根因 / 时间线 / 处置 五个 Tab。
 * 支持触发根因分析（diagnose）。
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFaultDetail } from '@/api/fault'
import { diagnoseFault } from '@/api/rootcause'
import { addEvidence as addEvidenceApi } from '@/api/evidence'
import { addSymptom as addSymptomApi } from '@/api/symptom'
import type {
  DiagnosePayload,
  Evidence,
  EvidenceKind,
  FaultDetail as FaultDetailData,
  RootCauseCategory,
  Symptom,
  SymptomSource,
} from '@/types'
import EvidenceCard from '@/components/EvidenceCard.vue'
import TimelineItem from '@/components/TimelineItem.vue'
import SeverityTag from '@/components/SeverityTag.vue'
import StatusTag from '@/components/StatusTag.vue'

const props = defineProps<{ id: string }>()
const router = useRouter()

const detail = ref<FaultDetailData | null>(null)
const loading = ref(false)
const activeTab = ref('symptoms')
const diagnosing = ref(false)

/** 添加症状 / 证据的内联表单 */
const symptomForm = ref<{ name: string; observedAt: string; source: SymptomSource; detail: string }>({
  name: '',
  observedAt: '',
  source: 'ci_log',
  detail: '',
})
const symptomAdding = ref(false)

const evidenceForm = ref<{ symptomId: string; kind: EvidenceKind; content: string; weight: number }>({
  symptomId: '',
  kind: 'log',
  content: '',
  weight: 0.5,
})
const evidenceAdding = ref(false)

async function fetchDetail() {
  loading.value = true
  try {
    detail.value = await getFaultDetail(props.id)
  } finally {
    loading.value = false
  }
}

async function submitSymptom() {
  if (!symptomForm.value.name || !symptomForm.value.observedAt) {
    ElMessage.warning('请填写症状名与观测时间')
    return
  }
  symptomAdding.value = true
  try {
    const symptom: Symptom = await addSymptomApi(props.id, {
      name: symptomForm.value.name,
      observedAt: new Date(symptomForm.value.observedAt).toISOString(),
      source: symptomForm.value.source,
      detail: symptomForm.value.detail || undefined,
    })
    if (detail.value) detail.value.symptoms.push(symptom)
    symptomForm.value = { name: '', observedAt: '', source: 'ci_log', detail: '' }
    ElMessage.success(`症状已添加：${symptom.id}`)
  } finally {
    symptomAdding.value = false
  }
}

async function submitEvidence() {
  if (!evidenceForm.value.content) {
    ElMessage.warning('请填写证据内容')
    return
  }
  evidenceAdding.value = true
  try {
    const evidence: Evidence = await addEvidenceApi(props.id, {
      symptomId: evidenceForm.value.symptomId || undefined,
      kind: evidenceForm.value.kind,
      content: evidenceForm.value.content,
      weight: evidenceForm.value.weight,
    })
    if (detail.value) detail.value.evidences.push(evidence)
    evidenceForm.value = { symptomId: '', kind: 'log', content: '', weight: 0.5 }
    ElMessage.success(`证据已挂载：${evidence.id}`)
  } finally {
    evidenceAdding.value = false
  }
}

async function runDiagnose() {
  const payload: DiagnosePayload = { ruleVersion: 'v1', trigger: 'manual' }
  diagnosing.value = true
  try {
    const rootCause = await diagnoseFault(props.id, payload)
    if (detail.value) detail.value.rootCauses.push(rootCause)
    activeTab.value = 'rootcauses'
    ElMessage.success(`根因分析完成：${rootCause.id}`)
  } finally {
    diagnosing.value = false
  }
}

const categoryLabels: Record<RootCauseCategory, string> = {
  code: '代码',
  config: '配置',
  infra: '基础设施',
  dependency: '依赖',
  process: '流程',
}

const symptomSourceOptions: { label: string; value: SymptomSource }[] = [
  { label: 'CI 日志', value: 'ci_log' },
  { label: 'K8s 事件', value: 'k8s_event' },
  { label: '指标', value: 'metric' },
  { label: '人工', value: 'manual' },
]

const evidenceKindOptions: { label: string; value: EvidenceKind }[] = [
  { label: '日志', value: 'log' },
  { label: '指标', value: 'metric' },
  { label: '差异', value: 'diff' },
  { label: '配置', value: 'config' },
  { label: '链路', value: 'trace' },
]

/** 根因引用的证据（用于展示关联关系） */
const referencedEvidenceIds = computed(
  () => new Set(detail.value?.rootCauses.flatMap((rc) => rc.evidenceIds) ?? []),
)

onMounted(fetchDetail)
</script>

<template>
  <div v-loading="loading" class="fault-detail">
    <template v-if="detail">
      <el-page-header :title="'返回列表'" :content="detail.title" @back="router.push({ name: 'fault-list' })" />

      <el-descriptions class="fault-summary" :column="3" border size="small">
        <el-descriptions-item label="编号">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="等级"><SeverityTag :severity="detail.severity" /></el-descriptions-item>
        <el-descriptions-item label="状态"><StatusTag :status="detail.status" /></el-descriptions-item>
        <el-descriptions-item label="来源">{{ detail.source }}</el-descriptions-item>
        <el-descriptions-item label="上报人">{{ detail.reportedBy }}</el-descriptions-item>
        <el-descriptions-item label="发生时间">{{ detail.occurredAt }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="3">{{ detail.description || '—' }}</el-descriptions-item>
      </el-descriptions>

      <el-tabs v-model="activeTab" class="fault-tabs">
        <!-- 症状 -->
        <el-tab-pane label="症状" name="symptoms">
          <el-form class="inline-form" inline>
            <el-form-item label="症状名">
              <el-input v-model="symptomForm.name" placeholder="如 build_failure" style="width: 180px" />
            </el-form-item>
            <el-form-item label="观测时间">
              <el-date-picker v-model="symptomForm.observedAt" type="datetime" value-format="YYYY-MM-DDTHH:mm" style="width: 190px" />
            </el-form-item>
            <el-form-item label="来源">
              <el-select v-model="symptomForm.source" style="width: 140px">
                <el-option v-for="opt in symptomSourceOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="symptomAdding" @click="submitSymptom">添加症状</el-button>
            </el-form-item>
          </el-form>
          <el-table :data="detail.symptoms" stripe>
            <el-table-column prop="id" label="ID" width="120" />
            <el-table-column prop="name" label="症状名" min-width="180" />
            <el-table-column prop="source" label="来源" width="120" />
            <el-table-column prop="observedAt" label="观测时间" width="190" />
            <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
          </el-table>
          <el-empty v-if="detail.symptoms.length === 0" description="暂无症状" />
        </el-tab-pane>

        <!-- 证据 -->
        <el-tab-pane label="证据" name="evidences">
          <el-form class="inline-form" inline>
            <el-form-item label="关联症状">
              <el-select v-model="evidenceForm.symptomId" clearable placeholder="可选" style="width: 160px">
                <el-option v-for="s in detail.symptoms" :key="s.id" :label="`${s.id} · ${s.name}`" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="evidenceForm.kind" style="width: 120px">
                <el-option v-for="opt in evidenceKindOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="权重">
              <el-input-number v-model="evidenceForm.weight" :min="0" :max="1" :step="0.1" style="width: 110px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="evidenceAdding" @click="submitEvidence">挂载证据</el-button>
            </el-form-item>
          </el-form>
          <el-input
            v-model="evidenceForm.content"
            type="textarea"
            :rows="3"
            placeholder="证据内容（文本或 JSON 字符串）"
            class="content-input"
          />
          <div v-for="ev in detail.evidences" :key="ev.id" class="evidence-wrap">
            <EvidenceCard :kind="ev.kind" :content="ev.content" :weight="ev.weight" :created-at="ev.createdAt" />
          </div>
          <el-empty v-if="detail.evidences.length === 0" description="暂无证据" />
        </el-tab-pane>

        <!-- 根因 -->
        <el-tab-pane label="根因" name="rootcauses">
          <div class="tab-actions">
            <el-button type="primary" :loading="diagnosing" @click="runDiagnose">
              触发根因分析
            </el-button>
          </div>
          <el-card v-for="rc in detail.rootCauses" :key="rc.id" class="root-cause-card">
            <div class="rc-head">
              <el-tag size="small">{{ categoryLabels[rc.category] }}</el-tag>
              <strong>{{ rc.title }}</strong>
              <el-progress
                class="rc-confidence"
                :percentage="Math.round(rc.confidence * 100)"
                :stroke-width="8"
              />
              <span class="rc-confidence-label">{{ rc.confidence.toFixed(2) }}</span>
            </div>
            <p class="rc-summary">{{ rc.summary }}</p>
            <div v-if="rc.suggestedAction" class="rc-action">建议处置：{{ rc.suggestedAction }}</div>
            <div class="rc-evidence">
              关联证据：
              <el-tag
                v-for="eid in rc.evidenceIds"
                :key="eid"
                :type="referencedEvidenceIds.has(eid) ? 'success' : 'info'"
                size="small"
              >
                {{ eid }}
              </el-tag>
            </div>
          </el-card>
          <el-empty v-if="detail.rootCauses.length === 0" description="尚未触发根因分析" />
        </el-tab-pane>

        <!-- 时间线 -->
        <el-tab-pane label="时间线" name="timeline">
          <el-timeline>
            <TimelineItem
              v-for="(event, index) in detail.timeline"
              :key="event.id ?? index"
              :type="event.type"
              :actor="event.actor"
              :detail="event.detail"
              :at="event.at"
            />
          </el-timeline>
          <el-empty v-if="detail.timeline.length === 0" description="暂无时间线事件" />
        </el-tab-pane>

        <!-- 处置 -->
        <el-tab-pane label="处置" name="resolutions">
          <el-table :data="detail.resolutions" stripe>
            <el-table-column prop="id" label="ID" width="110" />
            <el-table-column prop="action" label="处置动作" min-width="220" show-overflow-tooltip />
            <el-table-column prop="actor" label="执行人" width="110" />
            <el-table-column prop="appliedAt" label="执行时间" width="190" />
            <el-table-column prop="outcome" label="结果" width="120" />
            <el-table-column prop="rootCauseId" label="关联根因" width="120" />
          </el-table>
          <el-empty v-if="detail.resolutions.length === 0" description="暂无处置记录" />
        </el-tab-pane>
      </el-tabs>
    </template>
  </div>
</template>

<style scoped>
.fault-detail {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}
.fault-summary {
  margin-top: 16px;
}
.fault-tabs {
  margin-top: 16px;
}
.inline-form {
  margin-bottom: 16px;
}
.content-input {
  margin-bottom: 12px;
}
.evidence-wrap {
  margin-bottom: 4px;
}
.tab-actions {
  margin-bottom: 16px;
}
.root-cause-card {
  margin-bottom: 12px;
}
.rc-head {
  display: flex;
  align-items: center;
  gap: 12px;
}
.rc-confidence {
  flex: 1;
  max-width: 240px;
}
.rc-confidence-label {
  font-size: 12px;
  color: #909399;
  width: 40px;
}
.rc-summary {
  margin: 8px 0;
}
.rc-action {
  font-size: 13px;
  color: #e6a23c;
}
.rc-evidence {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #606266;
}
</style>
