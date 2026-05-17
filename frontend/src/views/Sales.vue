<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
      <h2>销售管理</h2>
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        新增销售
      </el-button>
    </div>

    <el-table :data="salespersons" border stripe>
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="level" label="级别" width="120">
        <template #default="scope">
          <el-tag :type="scope.row.level === 'SENIOR' ? 'danger' : 'primary'">
            {{ scope.row.level === 'SENIOR' ? '高级销售' : '初级销售' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="dailyLeadLimit" label="日线索上限" width="120" />
      <el-table-column prop="maxOpportunityQuota" label="商机额度" width="120" />
      <el-table-column prop="weight" label="分配权重" width="100">
        <template #default="scope">
          {{ scope.row.weight?.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="conversionRate" label="成交率" width="100">
        <template #default="scope">
          {{ ((scope.row.conversionRate || 0) * 100).toFixed(1) }}%
        </template>
      </el-table-column>
      <el-table-column prop="totalLeads" label="总线索数" width="100" />
      <el-table-column prop="convertedLeads" label="已转化" width="100" />
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新增销售" width="500px">
      <el-form :model="salesForm" label-width="100px">
        <el-form-item label="姓名" required>
          <el-input v-model="salesForm.name" />
        </el-form-item>
        <el-form-item label="电话" required>
          <el-input v-model="salesForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="salesForm.email" />
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="salesForm.level" style="width: 100%">
            <el-option label="初级销售" value="JUNIOR" />
            <el-option label="高级销售" value="SENIOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="日线索上限">
          <el-input-number v-model="salesForm.dailyLeadLimit" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商机额度">
          <el-input-number v-model="salesForm.maxOpportunityQuota" :min="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createSalesperson">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const salespersons = ref([])
const createDialogVisible = ref(false)
const salesForm = ref({
  name: '',
  phone: '',
  email: '',
  level: 'JUNIOR',
  dailyLeadLimit: 10,
  maxOpportunityQuota: 5
})

const loadSalespersons = async () => {
  try {
    const res = await api.getSalespersons()
    salespersons.value = res.data
  } catch (error) {
    ElMessage.error('加载销售数据失败')
  }
}

const showCreateDialog = () => {
  salesForm.value = {
    name: '',
    phone: '',
    email: '',
    level: 'JUNIOR',
    dailyLeadLimit: 10,
    maxOpportunityQuota: 5
  }
  createDialogVisible.value = true
}

const createSalesperson = async () => {
  if (!salesForm.value.name || !salesForm.value.phone) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await api.createSalesperson(salesForm.value)
    ElMessage.success('销售创建成功')
    createDialogVisible.value = false
    loadSalespersons()
  } catch (error) {
    ElMessage.error('创建销售失败')
  }
}

onMounted(() => {
  loadSalespersons()
})
</script>