<script setup lang="ts">
/**
 * FaultCreate — 故障录入表单。
 */
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createFault } from '@/api/fault'
import type { Fault, FaultSource, Severity } from '@/types'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  title: '',
  severity: 'P1' as Severity,
  source: 'ci' as FaultSource,
  occurredAt: new Date().toISOString().slice(0, 16),
  reportedBy: '',
  description: '',
})

const rules = {
  title: [{ required: true, message: '请输入故障标题', trigger: 'blur' }],
  severity: [{ required: true, message: '请选择等级', trigger: 'change' }],
  source: [{ required: true, message: '请选择来源', trigger: 'change' }],
  reportedBy: [{ required: true, message: '请输入上报人', trigger: 'blur' }],
}

const severityOptions: Severity[] = ['P0', 'P1', 'P2', 'P3']
const sourceOptions: { label: string; value: FaultSource }[] = [
  { label: 'CI', value: 'ci' },
  { label: '部署', value: 'deploy' },
  { label: '运行时', value: 'runtime' },
  { label: '用户上报', value: 'user_report' },
]

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      ...form,
      occurredAt: new Date(form.occurredAt).toISOString(),
    }
    const fault: Fault = await createFault(payload)
    ElMessage.success(`故障创建成功：${fault.id}`)
    router.push({ name: 'fault-detail', params: { id: fault.id } })
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="fault-create">
    <el-card>
      <template #header><strong>录入故障</strong></template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 640px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="一句话描述故障" />
        </el-form-item>
        <el-form-item label="等级" prop="severity">
          <el-select v-model="form.severity" style="width: 100%">
            <el-option v-for="s in severityOptions" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源" prop="source">
          <el-select v-model="form.source" style="width: 100%">
            <el-option v-for="opt in sourceOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="发生时间" prop="occurredAt">
          <el-date-picker
            v-model="form.occurredAt"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm"
            placeholder="选择发生时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="上报人" prop="reportedBy">
          <el-input v-model="form.reportedBy" placeholder="上报人姓名" />
        </el-form-item>
        <el-form-item label="补充描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">提交</el-button>
          <el-button @click="router.push({ name: 'fault-list' })">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
