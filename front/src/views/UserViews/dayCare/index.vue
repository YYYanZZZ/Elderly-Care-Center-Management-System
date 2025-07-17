<template>
  <div class="care-main">
      <!-- 客户搜索栏 -->
      <el-card class="search-card beautify-card">
          <el-form :inline="true" @submit.prevent>
              <el-form-item label="客户名称">
                  <el-input v-model="searchName" placeholder="请输入客户名称" clearable />
              </el-form-item>
              <el-form-item>
                  <el-button type="primary" @click="handleSearch">查询</el-button>
                  <el-button @click="handleReset">重置</el-button>
              </el-form-item>
          </el-form>
      </el-card>

      <!-- 客户列表 -->
      <el-card v-if="!showProjectList" class="customer-list-card beautify-card"
          style="height: 370px; display: flex; flex-direction: column;">
          <div class="card-title">
              <el-icon>
                  <User />
              </el-icon>
              <span>客户信息列表</span>
          </div>
          <el-table :data="customerList" style="flex: 1 1 auto; width: 100%; border-radius: 10px;" height="100%"
              border stripe highlight-current-row
              :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
              :cell-style="{ border: 'none', fontSize: '14px' }">
              <el-table-column prop="name" label="姓名"  />
              <el-table-column prop="phone" label="手机号"  />
              <el-table-column prop="familyPhone" label="家属联系方式"  />
              <el-table-column prop="gender" label="性别"  />
              <el-table-column prop="building" label="楼号"  />
              <el-table-column prop="roomName" label="房间名"  />
              <el-table-column prop="bedNo" label="床号"  />
              <el-table-column prop="status" label="客户状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusTag(row.status)">{{ row.status || '未知' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作">
                  <template #default="{ row }">
                      <el-button type="primary" size="small" @click="showProjects(row)">查看护理项目</el-button>
                  </template>
              </el-table-column>
          </el-table>
          <el-pagination v-if="total > size" style="margin: 16px 0 0 0; text-align: right;" background
              layout="prev, pager, next, jumper" :total="total" :page-size="size" :current-page="page"
              @current-change="handlePageChange" />
      </el-card>

      <!-- 护理项目列表 -->
      <el-card v-if="showProjectList" class="project-list-card beautify-card"
          style="height: 370px; display: flex; flex-direction: column;">
          <div class="card-title">
              <el-button type="text" icon="el-icon-arrow-left" @click="backToCustomerList"
                  style="color: #409EFF; font-size: 15px;">返回客户列表</el-button>
              <el-icon style="margin-left: 10px;">
                  <FirstAidKit />
              </el-icon>
              <span style="margin-left: 6px;">{{ selectedCustomer?.name }} 的护理项目</span>
          </div>
          <el-table :data="projectList" style="flex: 1 1 auto; width: 100%; border-radius: 10px;" height="100%" border
              stripe highlight-current-row
              :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
              :cell-style="{ border: 'none', fontSize: '14px' }">
              <el-table-column prop="projectName" label="项目名称" />
              <el-table-column prop="executionCycle" label="执行周期" />
              <el-table-column prop="executionTimes" label="周期内执行次数" />
              <el-table-column prop="quantity" label="剩余次数" />
              <el-table-column prop="endDate" label="到期日期">
                  <template #default="{ row }">
                      {{ formatDate(row.endDate) }}
                  </template>
              </el-table-column>
              <el-table-column label="操作">
                  <template #default="{ row }">
                      <el-button 
                          type="success" 
                          size="small" 
                          :disabled="!checkProjectStatus(row).canCare || selectedCustomer?.status !== '在住'"
                          @click="handleCareClick(row)"
                      >
                          护理
                      </el-button>
                      <el-tooltip 
                          v-if="!checkProjectStatus(row).canCare || selectedCustomer?.status !== '在住'" 
                          :content="getCareButtonTooltip(row)" 
                          placement="top"
                      >
                          <el-icon style="margin-left: 5px; color: #F56C6C;"><Warning /></el-icon>
                      </el-tooltip>
                  </template>
              </el-table-column>
          </el-table>
      </el-card>

      <!-- 护理记录弹窗 -->
      <el-dialog 
        v-model="showCareDialog" 
        title="添加护理记录" 
        width="500px" 
        class="beautify-dialog"
        :close-on-click-modal="false"
        @closed="resetForm"
      >
        <el-form 
          ref="careFormRef"
          :model="careForm" 
          label-width="100px"
          :rules="{
            startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
            endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
            careCount: [{ required: true, message: '请输入护理数量', trigger: 'blur' }]
          }"
        >
          <el-form-item label="护理项目">
            <el-input v-model="careForm.projectName" disabled />
          </el-form-item>
          
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="careForm.startTime"
              type="datetime"
              placeholder="选择开始时间"
              style="width: 100%"
              :disabled-date="(date) => date > new Date()"
              value-format="YYYY-MM-DDTHH:mm:ss"
            />
          </el-form-item>
          
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="careForm.endTime"
              type="datetime"
              placeholder="选择结束时间"
              style="width: 100%"
              :disabled-date="(date) => date > new Date()"
              value-format="YYYY-MM-DDTHH:mm:ss"
            />
          </el-form-item>
          
          <el-form-item label="护理时长">
            <el-input v-model="careForm.duration" disabled>
              <template #append>小时</template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="护理数量" prop="careCount">
            <el-input-number
              v-model="careForm.careCount"
              :min="1"
              :max="selectedProject?.quantity || 1"
              style="width: 100%"
            />
            <div class="form-tip">剩余可护理次数：{{ selectedProject?.quantity || 0 }}</div>
          </el-form-item>
          
          <el-form-item label="护工备注">
            <el-input
              v-model="careForm.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入护理备注信息"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        
        <template #footer>
          <el-button @click="showCareDialog = false">取消</el-button>
          <el-button type="primary" @click="handleCareSubmit">提交</el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { User, FirstAidKit, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'

// 定义接口返回类型
interface ApiResponse<T> {
  code: number
  result: T
  message?: string
}

const searchName = ref('')
const customerList = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const selectedCustomer = ref<any>(null)
const showProjectList = ref(false)
const projectList = ref<any>(null)
const showCareDialog = ref(false)
const selectedProject = ref<any>(null)
const careForm = ref({
  projectName: '',
  startTime: '',
  endTime: '',
  duration: '', // 自动计算的护理时长
  careCount: 1,
  remark: ''
})

// 添加表单引用
const careFormRef = ref<FormInstance>()

// 根据客户状态返回 ElTag 的主题
function getStatusTag(status: string | null | undefined): string {
  if (!status) return 'info'
  switch (status) {
    case '在住':
      return 'success' // 绿色
    case '退住':
      return 'danger' // 红色
    case '保留床位':
      return 'warning' // 黄色
    case '暂时退住':
      return 'warning' // 黄色
    default:
      return 'info'
  }
}

// 重命名函数避免冲突
function checkProjectStatus(project: any) {
  const now = new Date()
  const endDate = new Date(project.endDate)
  
  if (project.quantity <= 0) {
    return { canCare: false, reason: '已欠费，无法护理' }
  }
  if (endDate < now) {
    return { canCare: false, reason: '已过期，无法护理' }
  }
  return { canCare: true, reason: '' }
}

// 获取护理按钮的提示信息
function getCareButtonTooltip(project: any): string {
  if (selectedCustomer.value?.status !== '在住') {
    return `该客户状态为"${selectedCustomer.value?.status}"，不在住，无法护理`
  }
  const { reason } = checkProjectStatus(project)
  return reason || ''
}

// 格式化日期函数
function formatDate(dateStr: string) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).replace(/\//g, '-')
}

function handleReset() {
  searchName.value = ''
  page.value = 1
  handleSearch()
}

async function handleSearch() {
  try {
    const res = await request.get('/customerservice/customers-by-caregiverId', {
      params: {
        page: page.value,
        size: size.value,
        name: searchName.value || undefined,
        signal:1
      }
    })
    console.log('客户列表接口返回数据:', res) // 添加日志查看返回数据
    
    if (res.code === 200 && res.result) {
      total.value = res.result.total
      customerList.value = (res.result.list || []).map((item: any) => ({
        id: item.customer.id,
        name: item.customer.name,
        phone: item.customer.phone,
        familyPhone: item.customer.familyContact,
        gender: item.customer.gender,
        building: item.buildingName,
        roomName: item.roomName,
        bedNo: item.bedNumber,
        status: item.customer.status || '未知', // 添加客户状态
      }))
    } else {
      console.warn('客户列表接口返回数据格式不正确:', res.data)
      customerList.value = []
    }
  } catch (e) {
    console.error('获取客户列表失败:', e)
    customerList.value = []
  }
}

function handlePageChange(val: number) {
  page.value = val
  handleSearch()
}

async function showProjects(row: any) {
  selectedCustomer.value = row
  showProjectList.value = true
  try {
    const res = await request.get('/careservice/query-ones-project', {
      params: { customerId: row.id }
    })
    console.log('护理项目接口返回数据:', res)
    
    if (res.code === 200 && res.result) {
      const projectData = Array.isArray(res.result) ? res.result : res.result.list || []
      projectList.value = projectData.map((item: any) => ({
        projectName: item.projectName,
        executionCycle: item.executionCycle,
        executionTimes: item.executionTimes,
        quantity: item.clientProjectDetail?.quantity || 0,
        id: item.clientProjectDetail?.id,
        endDate: item.clientProjectDetail?.endDate,
        status: computed(() => checkProjectStatus({
          quantity: item.clientProjectDetail?.quantity || 0,
          endDate: item.clientProjectDetail?.endDate
        }))
      }))
      console.log('处理后的项目列表:', projectList.value)
    } else {
      console.warn('护理项目接口返回数据格式不正确:', res)
      projectList.value = []
    }
  } catch (e) {
    console.error('获取护理项目列表失败:', e)
    projectList.value = []
  }
}

function backToCustomerList() {
  showProjectList.value = false
  selectedCustomer.value = null
}

function openCareDialog(project: any) {
  console.log('打开护理弹窗:', project) // 添加日志
  selectedProject.value = project
  careForm.value = {
    projectName: project.projectName,
    startTime: '',
    endTime: '',
    duration: '',
    careCount: 1,
    remark: ''
  }
  showCareDialog.value = true
}

// 监听时间变化，自动计算时长
watch([() => careForm.value.startTime, () => careForm.value.endTime], ([start, end]) => {
  if (start && end) {
    const startDate = new Date(start)
    const endDate = new Date(end)
    if (endDate < startDate) {
      ElMessage.warning('结束时间不能早于开始时间')
      careForm.value.endTime = ''
      careForm.value.duration = ''
      return
    }
    const diffHours = (endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60)
    careForm.value.duration = diffHours.toFixed(1) + '小时'
  } else {
    careForm.value.duration = ''
  }
})

async function handleCareSubmit() {
  if (!careFormRef.value) return
  
  try {
    await careFormRef.value.validate()
    
    if (!careForm.value.startTime || !careForm.value.endTime) {
      ElMessage.warning('请选择护理开始和结束时间')
      return
    }
    if (careForm.value.careCount <= 0) {
      ElMessage.warning('护理数量必须大于0')
      return
    }
    
    const params = {
      detailId: selectedProject.value.id,
      customerId: selectedCustomer.value.id,
      careStartTime: careForm.value.startTime,
      careEndTime: careForm.value.endTime,
      recordTime: careForm.value.duration,
      quantity: careForm.value.careCount,
      mark: careForm.value.remark
    }
    console.log('提交护理记录:', params)
    
    // TODO: 这里添加实际的提交逻辑
    const res = await request.post('/careservice/add-nurse-record', params)
    
    ElMessage.success('护理记录添加成功')
    showCareDialog.value = false
    resetForm()
    
    // 刷新项目列表
    await showProjects(selectedCustomer.value)
  } catch (e) {
    console.error('提交护理记录失败:', e)
    ElMessage.error('提交失败，请重试')
  }
}

// 修改护理按钮点击处理函数
async function handleCareClick(project: any) {
  console.log('点击护理按钮:', project) // 添加日志
  
  // 检查客户状态
  if (selectedCustomer.value?.status !== '在住') {
    ElMessage.warning(`该客户状态为"${selectedCustomer.value?.status}"，不在住，无法护理`)
    return
  }
  
  const { canCare, reason } = checkProjectStatus(project)
  if (!canCare) {
    ElMessage.warning(reason)
    return
  }
  try {
    selectedProject.value = project
    openCareDialog(project)
  } catch (e) {
    console.error('打开护理弹窗失败:', e)
    ElMessage.error('操作失败，请重试')
  }
}

// 重置表单
function resetForm() {
  if (careFormRef.value) {
    careFormRef.value.resetFields()
  }
  careForm.value = {
    projectName: '',
    startTime: '',
    endTime: '',
    duration: '',
    careCount: 1,
    remark: ''
  }
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped>
.care-main {
   width: 100%;
  margin: 0 auto;
  padding: 30px 0;
  background: #f7fafd;
}

.beautify-card {
  border-radius: 12px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.07);
  border: none;
  margin-bottom: 28px;
  transition: box-shadow 0.3s;
}

.beautify-card:hover {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.13);
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
  padding: 8px 0 0 8px;
}

.el-table th {
  background: #f6f8fa !important;
}

.el-table .el-table__row:hover td {
  background: #eaf6ff !important;
}

.el-table .el-button {
  font-size: 13px;
  padding: 4px 14px;
  border-radius: 6px;
}

.el-dialog.beautify-dialog .el-dialog__header {
  background: #f6f8fa;
  border-radius: 12px 12px 0 0;
  font-size: 18px;
  font-weight: 600;
}

.el-dialog.beautify-dialog .el-dialog__body {
  background: #fafdff;
  border-radius: 0 0 12px 12px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.el-input-number {
  width: 100%;
}

:deep(.el-dialog__body) {
  padding: 20px 30px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-input.is-disabled .el-input__inner) {
  background-color: #f5f7fa;
  color: #606266;
}
</style>