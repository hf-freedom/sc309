<template>
  <el-container style="height: 100vh; border: 1px solid #eee">
    <el-header style="background: #409EFF; color: white; display: flex; align-items: center; padding: 0 20px">
      <h2 style="margin: 0">售前线索分配系统</h2>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f5f7fa">
        <el-menu
          :default-active="activeMenu"
          router
          style="height: 100%"
        >
          <el-menu-item index="/">
            <el-icon><Home /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/leads">
            <el-icon><Document /></el-icon>
            <span>线索管理</span>
          </el-menu-item>
          <el-menu-item index="/sales">
            <el-icon><User /></el-icon>
            <span>销售管理</span>
          </el-menu-item>
          <el-menu-item index="/customers">
            <el-icon><OfficeBuilding /></el-icon>
            <span>客户管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
* {
  margin: 0;
  padding: 0;
}
</style>