<template>
  <div>
    <h2 style="margin-bottom: 20px">客户管理</h2>

    <el-table :data="customers" border stripe>
      <el-table-column prop="companyName" label="公司名称" width="200" />
      <el-table-column prop="contactName" label="联系人" width="120" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="contactEmail" label="邮箱" width="200" />
      <el-table-column label="关联线索数" width="120">
        <template #default="scope">
          <el-tag type="info">{{ scope.row.leadIds?.length || 0 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="200">
        <template #default="scope">
          {{ formatTime(scope.row.createTime) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const customers = ref([])

const loadCustomers = async () => {
  try {
    const res = await api.getCustomers()
    customers.value = res.data
  } catch (error) {
    ElMessage.error('加载客户数据失败')
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadCustomers()
})
</script>