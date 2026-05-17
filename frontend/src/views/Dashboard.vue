<template>
  <div>
    <h2 style="margin-bottom: 20px">系统仪表盘</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 48px; color: #409EFF">{{ leadsCount }}</div>
            <div>总线索数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 48px; color: #67C23A">{{ salesCount }}</div>
            <div>销售人数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 48px; color: #E6A23C">{{ customersCount }}</div>
            <div>客户数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 48px; color: #F56C6C">{{ highValueLeadsCount }}</div>
            <div>高价值线索</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>系统扫描结果</span>
          <el-button type="primary" size="small" @click="triggerScan">手动触发扫描</el-button>
        </div>
      </template>
      
      <div v-if="scanResult">
        <p>扫描时间: {{ scanResult.scanTime }}</p>
        
        <el-divider />
        
        <h4>即将超时线索 ({{ scanResult.expiringSoonLeads?.length || 0 }})</h4>
        <el-table :data="scanResult.expiringSoonLeads || []" size="small" style="margin-bottom: 20px">
          <el-table-column prop="companyName" label="公司名称" />
          <el-table-column prop="contactName" label="联系人" />
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <h4>高价值线索 ({{ scanResult.highValueLeads?.length || 0 }})</h4>
        <el-table :data="scanResult.highValueLeads || []" size="small" style="margin-bottom: 20px">
          <el-table-column prop="companyName" label="公司名称" />
          <el-table-column prop="contactName" label="联系人" />
          <el-table-column prop="score" label="评分" />
          <el-table-column prop="estimatedAmount" label="预估金额(万)" />
        </el-table>

        <h4>已回收线索 ({{ scanResult.recycledLeads?.length || 0 }})</h4>
        <el-table :data="scanResult.recycledLeads || []" size="small">
          <el-table-column prop="companyName" label="公司名称" />
          <el-table-column prop="contactName" label="联系人" />
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag type="info">{{ getStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const leadsCount = ref(0)
const salesCount = ref(0)
const customersCount = ref(0)
const highValueLeadsCount = ref(0)
const scanResult = ref(null)

const loadData = async () => {
  try {
    const [leadsRes, salesRes, customersRes] = await Promise.all([
      api.getLeads(),
      api.getSalespersons(),
      api.getCustomers()
    ])
    
    leadsCount.value = leadsRes.data.length
    salesCount.value = salesRes.data.length
    customersCount.value = customersRes.data.length
    highValueLeadsCount.value = leadsRes.data.filter(l => l.score >= 80).length
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const loadScanResult = async () => {
  try {
    const res = await api.getScanResult()
    scanResult.value = res.data
  } catch (error) {
    console.error('加载扫描结果失败:', error)
  }
}

const triggerScan = async () => {
  try {
    await api.triggerScan()
    ElMessage.success('扫描已触发')
    await loadData()
    await loadScanResult()
  } catch (error) {
    ElMessage.error('扫描失败')
  }
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    ASSIGNED: 'primary',
    FOLLOWING: 'success',
    CONVERTED: 'success',
    RECYCLED: 'info',
    CLOSED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待分配',
    ASSIGNED: '已分配',
    FOLLOWING: '跟进中',
    CONVERTED: '已转商机',
    RECYCLED: '已回收',
    CLOSED: '已关闭'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
  loadScanResult()
})
</script>