<script setup lang="ts">
import { RouterView, useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'

const router = useRouter()
const route = useRoute()

const activeIndex = computed(() => route.path)

function goHome() {
  router.push('/faults')
}
</script>

<template>
  <el-container class="app-shell">
    <el-header class="app-header" height="60px">
      <div class="app-title" @click="goHome">
        <el-icon><Warning /></el-icon>
        <span>交付故障根因定位系统</span>
      </div>
      <el-menu mode="horizontal" :default-active="activeIndex" router :ellipsis="false">
        <el-menu-item index="/faults" @click="goHome">故障列表</el-menu-item>
        <el-menu-item index="/faults/new" @click="goHome">故障录入</el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="app-main">
      <RouterView />
    </el-main>
  </el-container>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
}
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
}
.app-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
}
.app-main {
  padding: 20px;
  background: #f5f7fa;
}
</style>
