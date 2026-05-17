<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
      <h2>线索管理</h2>
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        新增线索
      </el-button>
    </div>

    <el-table :data="leads" border stripe style="margin-bottom: 20px" :row-class-name="tableRowClassName">
      <el-table-column prop="companyName" label="公司名称" width="150">
        <template #default="scope">
          <span>
            <el-icon v-if="scope.row.score >= 80" style="color: #f56c6c; margin-right: 4px"><Star /></el-icon>
            {{ scope.row.companyName }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column prop="source" label="来源" width="100">
        <template #default="scope">
          {{ getSourceText(scope.row.source) }}
        </template>
      </el-table-column>
      <el-table-column prop="region" label="地区" width="100">
        <template #default="scope">
          {{ getRegionText(scope.row.region) }}
        </template>
      </el-table-column>
      <el-table-column prop="industry" label="行业" width="100">
        <template #default="scope">
          {{ getIndustryText(scope.row.industry) }}
        </template>
      </el-table-column>
      <el-table-column prop="estimatedAmount" label="预估金额(万)" width="120" />
      <el-table-column prop="score" label="评分" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.score >= 80 ? 'danger' : scope.row.score >= 60 ? 'warning' : 'info'">
            <el-icon v-if="scope.row.score >= 80"><Star /></el-icon>
            {{ scope.row.score }}
            <span v-if="scope.row.score >= 80"> 高价值</span>
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="分配销售" width="150">
        <template #default="scope">
          <span v-if="getSalespersonName(scope.row.assignedSalesId)">
            {{ getSalespersonName(scope.row.assignedSalesId) }}
            <el-tag 
              size="small" 
              :type="getSalespersonLevel(scope.row.assignedSalesId) === 'SENIOR' ? 'danger' : 'primary'"
              style="margin-left: 4px"
            >
              {{ getSalespersonLevel(scope.row.assignedSalesId) === 'SENIOR' ? '高级' : '初级' }}
            </el-tag>
          </span>
          <span v-else style="color: #909399">未分配</span>
        </template>
      </el-table-column>
      <el-table-column label="跟进状态" width="180">
        <template #default="scope">
          <div v-if="scope.row.status === 'RECYCLED'" style="color: #909399; font-size: 12px">
            <el-icon style="color: #f56c6c"><Warning /></el-icon>
            已超时回收
          </div>
          <div v-else-if="scope.row.status === 'ASSIGNED' || scope.row.status === 'FOLLOWING'">
            <div v-if="isLeadExpiring(scope.row)" style="color: #e6a23c; font-size: 12px">
              <el-icon><Clock /></el-icon>
              即将超时 ({{ getHoursRemaining(scope.row) }}小时)
            </div>
            <div v-else-if="isLeadOverdue(scope.row)" style="color: #f56c6c; font-size: 12px">
              <el-icon><Warning /></el-icon>
              已超时 {{ getOverdueHours(scope.row) }}小时
            </div>
            <div v-else style="color: #67c23a; font-size: 12px">
              <el-icon><CircleCheck /></el-icon>
              跟进正常
            </div>
          </div>
          <div v-else style="color: #909399; font-size: 12px">
            -
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button size="small" @click="showFollowDialog(scope.row)">跟进</el-button>
          <el-button size="small" type="success" @click="convertOpportunity(scope.row.id)" :disabled="scope.row.status === 'CONVERTED'">
            转商机
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新增线索" width="600px">
      <el-form :model="leadForm" label-width="100px">
        <el-form-item label="公司名称" required>
          <el-input v-model="leadForm.companyName" />
        </el-form-item>
        <el-form-item label="联系人" required>
          <el-input v-model="leadForm.contactName" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="leadForm.contactPhone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="leadForm.contactEmail" />
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="leadForm.source" style="width: 100%">
            <el-option label="官网" value="OFFICIAL_WEBSITE" />
            <el-option label="转介绍" value="REFERRAL" />
            <el-option label="展会" value="EXHIBITION" />
            <el-option label="百度广告" value="BAIDU_AD" />
            <el-option label="社交媒体" value="SOCIAL_MEDIA" />
            <el-option label="电话营销" value="TELEMARKETING" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="地区">
          <el-select v-model="leadForm.region" style="width: 100%">
            <el-option label="北京" value="BEIJING" />
            <el-option label="上海" value="SHANGHAI" />
            <el-option label="广州" value="GUANGZHOU" />
            <el-option label="深圳" value="SHENZHEN" />
            <el-option label="杭州" value="HANGZHOU" />
            <el-option label="成都" value="CHENGDU" />
            <el-option label="武汉" value="WUHAN" />
            <el-option label="西安" value="XIAN" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="行业">
          <el-select v-model="leadForm.industry" style="width: 100%">
            <el-option label="金融" value="FINANCE" />
            <el-option label="互联网" value="INTERNET" />
            <el-option label="房地产" value="REAL_ESTATE" />
            <el-option label="制造业" value="MANUFACTURING" />
            <el-option label="教育" value="EDUCATION" />
            <el-option label="医疗健康" value="HEALTHCARE" />
            <el-option label="零售" value="RETAIL" />
            <el-option label="物流" value="LOGISTICS" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="预估金额(万)">
          <el-input-number v-model="leadForm.estimatedAmount" :min="0" style="width: 100%" />
        </el-form-item>

        <el-divider />

        <el-form-item label="预估评分">
          <div style="display: flex; align-items: center; gap: 20px">
            <div style="text-align: center">
              <el-tag :type="getScoreType(estimatedScore)" size="large" style="font-size: 24px; padding: 10px 20px">
                <el-icon v-if="estimatedScore >= 80"><Star /></el-icon>
                {{ estimatedScore }} 分
              </el-tag>
              <div v-if="estimatedScore >= 80" style="margin-top: 8px; color: #f56c6c; font-size: 12px">
                ⭐ 高价值线索，将优先分配给高级销售
              </div>
              <div v-else style="margin-top: 8px; color: #909399; font-size: 12px">
                评分≥80分为高价值线索
              </div>
            </div>
            <div style="flex: 1">
              <div style="margin-bottom: 8px; display: flex; justify-content: space-between">
                <span>来源 ({{ sourceScores[leadForm.source] || 50 }}分 × 30%)</span>
                <el-progress :percentage="sourceScores[leadForm.source] || 50" :show-text="false" style="width: 200px" />
              </div>
              <div style="margin-bottom: 8px; display: flex; justify-content: space-between">
                <span>地区 ({{ regionScores[leadForm.region] || 60 }}分 × 20%)</span>
                <el-progress :percentage="regionScores[leadForm.region] || 60" :show-text="false" style="width: 200px" />
              </div>
              <div style="margin-bottom: 8px; display: flex; justify-content: space-between">
                <span>行业 ({{ industryScores[leadForm.industry] || 60 }}分 × 20%)</span>
                <el-progress :percentage="industryScores[leadForm.industry] || 60" :show-text="false" style="width: 200px" />
              </div>
              <div style="display: flex; justify-content: space-between">
                <span>金额 ({{ getAmountScore(leadForm.estimatedAmount) }}分 × 30%)</span>
                <el-progress :percentage="getAmountScore(leadForm.estimatedAmount)" :show-text="false" style="width: 200px" />
              </div>
            </div>
          </div>
        </el-form-item>

        <el-divider />

        <el-form-item label="销售今日额度">
          <div v-if="estimatedScore >= 80" style="margin-bottom: 10px; padding: 8px 12px; background: #fef0f0; border-radius: 4px; color: #f56c6c; font-size: 13px">
            <el-icon><InfoFilled /></el-icon>
            当前预估为高价值线索，将优先分配给以下高级销售
          </div>
          
          <div style="margin-bottom: 8px; font-weight: bold; color: #f56c6c">
            👑 高级销售（高价值线索优先分配）
          </div>
          <div style="display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 12px">
            <div 
              v-for="sp in salespersons.filter(s => s.level === 'SENIOR')" 
              :key="sp.id"
              style="padding: 8px 12px; border-radius: 4px; border: 2px solid #f56c6c; flex: 1; min-width: 120px;"
              :style="{
                backgroundColor: getTodayLeadCount(sp.id) >= sp.dailyLeadLimit ? '#fef0f0' : '#fff5f5',
                opacity: estimatedScore >= 80 && getTodayLeadCount(sp.id) >= sp.dailyLeadLimit ? 0.5 : 1
              }"
            >
              <div style="font-weight: bold">
                {{ sp.name }}
                <el-tag size="small" type="danger" style="margin-left: 5px">高级</el-tag>
              </div>
              <div style="font-size: 12px; margin-top: 4px">
                今日: {{ getTodayLeadCount(sp.id) }} / {{ sp.dailyLeadLimit }}
                <el-icon v-if="getTodayLeadCount(sp.id) >= sp.dailyLeadLimit" style="color: #f56c6c"><Warning /></el-icon>
              </div>
            </div>
          </div>
          
          <div style="margin-bottom: 8px; font-weight: bold; color: #409EFF">
            👤 初级销售
          </div>
          <div style="display: flex; flex-wrap: wrap; gap: 10px">
            <div 
              v-for="sp in salespersons.filter(s => s.level === 'JUNIOR')" 
              :key="sp.id"
              style="padding: 8px 12px; border-radius: 4px; border: 1px solid #dcdfe6; flex: 1; min-width: 120px;"
              :style="{
                backgroundColor: getTodayLeadCount(sp.id) >= sp.dailyLeadLimit ? '#fef0f0' : '#ecf5ff',
                opacity: estimatedScore >= 80 ? 0.5 : 1
              }"
            >
              <div style="font-weight: bold">
                {{ sp.name }}
                <el-tag size="small" type="primary" style="margin-left: 5px">初级</el-tag>
              </div>
              <div style="font-size: 12px; margin-top: 4px">
                今日: {{ getTodayLeadCount(sp.id) }} / {{ sp.dailyLeadLimit }}
                <el-icon v-if="getTodayLeadCount(sp.id) >= sp.dailyLeadLimit" style="color: #f56c6c"><Warning /></el-icon>
              </div>
            </div>
          </div>
          
          <div v-if="estimatedScore >= 80" style="margin-top: 8px; font-size: 12px; color: #909399">
            * 高价值线索（≥80分）仅在所有高级销售都满额时才考虑分配给初级销售
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createLead">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="followDialogVisible" :title="followDialogTitle" width="600px">
      <el-alert 
        v-if="currentLead?.status === 'RECYCLED'"
        title="该线索已超时被系统自动回收"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      >
        <template #default>
          线索超过24小时未跟进，已被系统自动回收。如需继续跟进，请重新分配。
        </template>
      </el-alert>
      
      <el-alert 
        v-else-if="isLeadOverdue(currentLead)"
        :title="'该线索已超时 ' + getOverdueHours(currentLead) + ' 小时未跟进'"
        type="error"
        :closable="false"
        style="margin-bottom: 16px"
      >
        <template #default>
          请立即跟进，否则将被系统自动回收！
        </template>
      </el-alert>
      
      <el-alert 
        v-else-if="isLeadExpiring(currentLead)"
        :title="'该线索将在 ' + getHoursRemaining(currentLead) + ' 小时后超时'"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      >
        <template #default>
          建议尽快跟进，避免线索被自动回收。
        </template>
      </el-alert>

      <el-form label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="公司">
              <span>{{ currentLead?.companyName }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人">
              <span>{{ currentLead?.contactName }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <span>{{ currentLead?.contactPhone }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评分">
              <el-tag :type="currentLead?.score >= 80 ? 'danger' : currentLead?.score >= 60 ? 'warning' : 'info'">
                {{ currentLead?.score }} 分
              </el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分配时间">
              <span>{{ formatDateTime(currentLead?.assignedTime) }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上次跟进">
              <span>{{ currentLead?.lastFollowTime ? formatDateTime(currentLead.lastFollowTime) : '未跟进' }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="跟进记录">
          <el-input v-model="followNote" type="textarea" :rows="4" placeholder="请输入本次跟进内容..." />
        </el-form-item>

        <el-divider v-if="currentLead?.notes?.length > 0" />
        
        <el-form-item v-if="currentLead?.notes?.length > 0" label="历史记录">
          <div style="max-height: 200px; overflow-y: auto;">
            <div 
              v-for="(note, index) in currentLead.notes.slice().reverse()" 
              :key="index"
              style="padding: 8px; margin-bottom: 8px; background: #f5f7fa; border-radius: 4px; font-size: 13px;"
            >
              {{ note }}
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="submitFollow"
          :disabled="currentLead?.status === 'RECYCLED'"
        >
          {{ currentLead?.status === 'RECYCLED' ? '已回收无法跟进' : '提交跟进' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const leads = ref([])
const salespersons = ref([])
const createDialogVisible = ref(false)
const followDialogVisible = ref(false)
const currentLead = ref(null)
const followNote = ref('')
const leadForm = ref({
  companyName: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  source: 'OTHER',
  region: 'OTHER',
  industry: 'OTHER',
  estimatedAmount: 0
})

const sourceScores = {
  OFFICIAL_WEBSITE: 100,
  REFERRAL: 90,
  EXHIBITION: 80,
  BAIDU_AD: 75,
  SOCIAL_MEDIA: 70,
  TELEMARKETING: 60,
  OTHER: 50
}

const regionScores = {
  BEIJING: 100,
  SHANGHAI: 95,
  GUANGZHOU: 90,
  SHENZHEN: 90,
  HANGZHOU: 85,
  CHENGDU: 80,
  WUHAN: 80,
  XIAN: 75,
  OTHER: 60
}

const industryScores = {
  FINANCE: 100,
  INTERNET: 95,
  REAL_ESTATE: 90,
  MANUFACTURING: 85,
  EDUCATION: 80,
  HEALTHCARE: 85,
  RETAIL: 75,
  LOGISTICS: 70,
  OTHER: 60
}

const getAmountScore = (amount) => {
  if (!amount) return 50
  if (amount >= 100) return 100
  if (amount >= 50) return 90
  if (amount >= 20) return 80
  if (amount >= 10) return 70
  if (amount >= 5) return 60
  return 50
}

const estimatedScore = computed(() => {
  const sourceScore = sourceScores[leadForm.value.source] || 50
  const regionScore = regionScores[leadForm.value.region] || 60
  const industryScore = industryScores[leadForm.value.industry] || 60
  const amountScore = getAmountScore(leadForm.value.estimatedAmount)
  
  const weightedScore = (sourceScore * 30 + regionScore * 20 + industryScore * 20 + amountScore * 30) / 100
  return Math.round(weightedScore)
})

const getScoreType = (score) => {
  if (score >= 80) return 'danger'
  if (score >= 60) return 'warning'
  return 'info'
}

const tableRowClassName = ({ row }) => {
  if (row.status === 'RECYCLED') {
    return 'recycled-row'
  }
  if (isLeadOverdue(row)) {
    return 'overdue-row'
  }
  if (isLeadExpiring(row)) {
    return 'expiring-row'
  }
  if (row.score >= 80) {
    return 'high-value-row'
  }
  return ''
}

const getSalespersonLevel = (salesId) => {
  const sp = salespersons.value.find(s => s.id === salesId)
  return sp ? sp.level : ''
}

const loadLeads = async () => {
  try {
    const [leadsRes, salesRes] = await Promise.all([
      api.getLeads(),
      api.getSalespersons()
    ])
    leads.value = leadsRes.data
    salespersons.value = salesRes.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const getSalespersonName = (salesId) => {
  const sp = salespersons.value.find(s => s.id === salesId)
  return sp ? sp.name : ''
}

const getTodayLeadCount = (salesId) => {
  const today = new Date().toDateString()
  return leads.value.filter(l => 
    l.assignedSalesId === salesId && 
    l.assignedTime && 
    new Date(l.assignedTime).toDateString() === today
  ).length
}

const TIMEOUT_HOURS = 24

const getLastActivityTime = (lead) => {
  if (!lead) return null
  if (lead.lastFollowTime) return new Date(lead.lastFollowTime)
  if (lead.assignedTime) return new Date(lead.assignedTime)
  return null
}

const isLeadOverdue = (lead) => {
  const lastActivity = getLastActivityTime(lead)
  if (!lastActivity) return false
  const now = new Date()
  const hoursDiff = (now - lastActivity) / (1000 * 60 * 60)
  return hoursDiff >= TIMEOUT_HOURS
}

const isLeadExpiring = (lead) => {
  const lastActivity = getLastActivityTime(lead)
  if (!lastActivity) return false
  const now = new Date()
  const hoursDiff = (now - lastActivity) / (1000 * 60 * 60)
  return hoursDiff >= TIMEOUT_HOURS / 2 && hoursDiff < TIMEOUT_HOURS
}

const getOverdueHours = (lead) => {
  const lastActivity = getLastActivityTime(lead)
  if (!lastActivity) return 0
  const now = new Date()
  const hoursDiff = (now - lastActivity) / (1000 * 60 * 60)
  return Math.floor(hoursDiff - TIMEOUT_HOURS)
}

const getHoursRemaining = (lead) => {
  const lastActivity = getLastActivityTime(lead)
  if (!lastActivity) return TIMEOUT_HOURS
  const now = new Date()
  const hoursDiff = (now - lastActivity) / (1000 * 60 * 60)
  return Math.ceil(TIMEOUT_HOURS - hoursDiff)
}

const formatDateTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const followDialogTitle = computed(() => {
  if (!currentLead.value) return '线索跟进'
  if (currentLead.value.status === 'RECYCLED') return '线索跟进 (已回收)'
  if (isLeadOverdue(currentLead.value)) return '线索跟进 (已超时)'
  if (isLeadExpiring(currentLead.value)) return '线索跟进 (即将超时)'
  return '线索跟进'
})

const showCreateDialog = () => {
  leadForm.value = {
    companyName: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    source: 'OTHER',
    region: 'OTHER',
    industry: 'OTHER',
    estimatedAmount: 0
  }
  createDialogVisible.value = true
}

const createLead = async () => {
  if (!leadForm.value.companyName || !leadForm.value.contactName || !leadForm.value.contactPhone) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await api.createLead(leadForm.value)
    ElMessage.success('线索创建成功')
    createDialogVisible.value = false
    loadLeads()
  } catch (error) {
    ElMessage.error('创建线索失败')
  }
}

const showFollowDialog = (lead) => {
  currentLead.value = lead
  followNote.value = ''
  followDialogVisible.value = true
}

const submitFollow = async () => {
  if (!followNote.value.trim()) {
    ElMessage.warning('请填写跟进记录')
    return
  }
  try {
    await api.followUpLead(currentLead.value.id, followNote.value)
    ElMessage.success('跟进成功')
    followDialogVisible.value = false
    loadLeads()
  } catch (error) {
    ElMessage.error('跟进失败')
  }
}

const convertOpportunity = async (id) => {
  try {
    await api.convertToOpportunity(id)
    ElMessage.success('已成功转为商机')
    loadLeads()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '转商机失败')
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

const getSourceText = (source) => {
  const map = {
    OFFICIAL_WEBSITE: '官网',
    REFERRAL: '转介绍',
    EXHIBITION: '展会',
    BAIDU_AD: '百度广告',
    SOCIAL_MEDIA: '社交媒体',
    TELEMARKETING: '电话营销',
    OTHER: '其他'
  }
  return map[source] || source
}

const getRegionText = (region) => {
  const map = {
    BEIJING: '北京',
    SHANGHAI: '上海',
    GUANGZHOU: '广州',
    SHENZHEN: '深圳',
    HANGZHOU: '杭州',
    CHENGDU: '成都',
    WUHAN: '武汉',
    XIAN: '西安',
    OTHER: '其他'
  }
  return map[region] || region
}

const getIndustryText = (industry) => {
  const map = {
    FINANCE: '金融',
    INTERNET: '互联网',
    REAL_ESTATE: '房地产',
    MANUFACTURING: '制造业',
    EDUCATION: '教育',
    HEALTHCARE: '医疗健康',
    RETAIL: '零售',
    LOGISTICS: '物流',
    OTHER: '其他'
  }
  return map[industry] || industry
}

onMounted(() => {
  loadLeads()
})
</script>

<style>
.high-value-row {
  background-color: #fff5f5 !important;
}
.high-value-row:hover > td {
  background-color: #ffe6e6 !important;
}
.recycled-row {
  background-color: #f0f2f5 !important;
  opacity: 0.7;
}
.recycled-row:hover > td {
  background-color: #e9ecef !important;
}
.overdue-row {
  background-color: #fff1f0 !important;
}
.overdue-row:hover > td {
  background-color: #ffccc7 !important;
}
.expiring-row {
  background-color: #fffbe6 !important;
}
.expiring-row:hover > td {
  background-color: #ffe58f !important;
}
</style>