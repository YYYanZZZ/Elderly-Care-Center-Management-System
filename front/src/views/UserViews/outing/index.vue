<template>
  <div class="outing-main">
    <!-- 页面切换按钮 -->
    <div class="page-switch">
      <el-button 
        :type="currentPage === 'customer' ? 'primary' : 'default'"
        @click="currentPage = 'customer'"
      >
        客户列表
      </el-button>
      <el-button 
        :type="currentPage === 'outing' ? 'primary' : 'default'"
        @click="currentPage = 'outing'"
      >
        外出申请列表
      </el-button>
    </div>

    <!-- 客户列表页面 -->
    <el-card v-show="currentPage === 'customer'" class="customer-list-card beautify-card"
      style="display: flex; flex-direction: column; flex: 1;">
      <!-- 搜索区 -->
      <div class="card-title">
        <el-icon><User /></el-icon>
        <span>客户信息列表</span>
      </div>
      <el-form :inline="true" @submit.prevent class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="customerSearchQuery" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleCustomerSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 客户列表表格 -->
      <el-table 
        :data="customerList" 
        style="width: 100%; border-radius: 10px;"
        border 
        stripe 
        highlight-current-row
        :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
        :cell-style="{ border: 'none', fontSize: '14px' }"
      >
        <el-table-column prop="name" label="姓名"  />
        <el-table-column prop="phone" label="手机号"  />
        <el-table-column prop="age" label="年龄"  />
        <el-table-column prop="building" label="楼号"  />
        <el-table-column prop="roomName" label="房间名"  />
        <el-table-column prop="bedNo" label="床号"  />
        <el-table-column prop="status" label="客户状态" >
          <template #default="{ row }">
            <el-tag :type="getCustomerStatusTag(row.status)">{{ row.status || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-tooltip 
              v-if="row.status === '外出'" 
              content="该客户已外出，无法申请外出" 
              placement="top"
            >
              <el-button 
                type="primary" 
                size="small" 
                :disabled="row.status === '外出'"
                @click="addOutingApplication(row)"
              >
                申请外出
              </el-button>
            </el-tooltip>
            <el-button 
              v-else
              type="primary" 
              size="small" 
              @click="addOutingApplication(row)"
            >
              申请外出
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination 
        v-if="customerTotal > 0"
        style="margin: 16px 0 0 0; text-align: right;" 
        background
        layout="prev, pager, next, jumper" 
        :total="customerTotal" 
        :page-size="customerSize" 
        :current-page="customerPage"
        @current-change="handleCustomerPageChange" 
      />
    </el-card>

    <!-- 外出申请列表页面 -->
    <el-card v-show="currentPage === 'outing'" class="outing-list-card beautify-card"
      style="display: flex; flex-direction: column; flex: 1;">
      <!-- 搜索区 -->
      <div class="card-title">
        <el-icon><Document /></el-icon>
        <span>外出申请列表</span>
      </div>
      <el-form :inline="true" @submit.prevent class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="outingSearchQuery" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleOutingSearch">查询</el-button>
          <el-button @click="handleOutingReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 外出申请列表表格 -->
      <el-table 
        :data="outingList" 
        style="width: 100%; border-radius: 10px;" 
        border 
        stripe 
        highlight-current-row
        :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
        :cell-style="{ border: 'none', fontSize: '14px' }"
      >
        <el-table-column prop="customerName" label="客户姓名" width="140" />
        <el-table-column prop="goOutApply.reason" label="外出事由" min-width="150" show-overflow-tooltip />
        <el-table-column prop="goOutApply.goOutTime" label="外出时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.goOutTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.expectedReturnTime" label="预计回院时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.expectedReturnTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.comebackTime" label="实际回院时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.comebackTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.approveStatus" label="审批状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.goOutApply.approveStatus)" disable-transitions effect="light">
              {{ getStatusText(row.goOutApply.approveStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.isConfirmed" label="确认状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.goOutApply.isConfirmed === '确认' ? 'success' : 'info'">
              {{ row.goOutApply.isConfirmed === '确认' ? '已确认' : '未确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.approveUserId" label="审核人" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.goOutApply.approveUserId)" disable-transitions effect="light">
              {{ getStatusText(row.goOutApply.approveUserId) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.goOutApply.approveStatus === '不通过'"
              type="primary" 
              size="small"
              @click="resubmitApplication(scope.row)"
            >
              再次提交
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination 
        v-if="outingTotal > 0"
        style="margin: 16px 0 0 0; text-align: right;" 
        background
        layout="prev, pager, next, jumper" 
        :total="outingTotal" 
        :page-size="outingSize" 
        :current-page="outingPage"
        @current-change="handleOutingPageChange" 
      />
    </el-card>

    <!-- 添加外出申请对话框 -->
    <el-dialog
      v-model="outingDialogVisible"
      :title="isResubmit ? '重新提交外出申请' : '添加外出申请'"
      width="500px"
      class="beautify-dialog"
      destroy-on-close
    >
      <el-form
        ref="outingFormRef"
        :model="outingForm"
        :rules="outingFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名">
          <span>{{ outingForm.customerName }}</span>
        </el-form-item>
        <el-form-item label="外出事由" prop="reason">
          <el-input
            v-model="outingForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入外出事由"
          />
        </el-form-item>
        <el-form-item label="外出时间" prop="outingTime">
          <el-date-picker
            v-model="outingForm.outingTime"
            type="datetime"
            placeholder="选择外出时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="预计回院时间" prop="expectedReturnTime">
          <el-date-picker
            v-model="outingForm.expectedReturnTime"
            type="datetime"
            placeholder="选择预计回院时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="outingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOutingApplication">提交申请</el-button>
      </template>
    </el-dialog>


  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { User, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import dayjs from 'dayjs'
import type { FormInstance } from 'element-plus'

// 定义接口类型
interface ApiResponse<T = any> {
  code: number
  msg: string
  result: T
}

interface CustomerItem {
  customer: {
    id: number
    name: string
    phone: string
    age: number
  }
  buildingName: string
  roomName: string
  bedNumber: string
}

interface GoOutApply {
  id: number | null
  customerId: number | null
  caregiverId: number
  reason: string
  goOutTime: string
  expectedReturnTime: string
  applyTime: string
  approveStatus: string
  approveUserId: string
  approveTime: string
  remark: string
  comebackTime: string | null
  isConfirmed: string
}

interface OutingListItem {
  goOutApply: GoOutApply
  customerName: string
}

interface PaginationResult<T> {
  list: T[]
  total: number
  current: number
  pages: number
  size: number
}

// 定义表单接口
interface OutingForm {
  id: number | null
  customerId: number | null
  customerName: string
  reason: string
  outingTime: string
  expectedReturnTime: string
  status: string
}



// 页面切换
const currentPage = ref('customer')

// 客户列表相关
const customerSearchQuery = ref('')
const customerList = ref<any[]>([])
const customerTotal = ref(0)
const customerPage = ref(1)
const customerSize = ref(10)

// 外出申请列表相关
const outingSearchQuery = ref('')
const outingList = ref<OutingListItem[]>([])
const outingTotal = ref(0)
const outingPage = ref(1)
const outingSize = ref(10)

// 外出申请表单相关
const outingDialogVisible = ref(false)
const outingFormRef = ref<FormInstance>()
const isResubmit = ref(false)
const outingForm = ref<OutingForm>({
  id: null,
  customerId: null,
  customerName: '',
  reason: '',
  outingTime: '',
  expectedReturnTime: '',
  status: '待审核'
})



// 表单验证规则
const outingFormRules = {
  reason: [{ required: true, message: '请输入外出事由', trigger: 'blur' }],
  outingTime: [{ required: true, message: '请选择外出时间', trigger: 'change' }],
  expectedReturnTime: [{ required: true, message: '请选择预计回院时间', trigger: 'change' }]
}



// 搜索客户列表
async function handleCustomerSearch() {
  try {
    const res = await request.get<ApiResponse<PaginationResult<CustomerItem>>>('/customerservice/customers-by-caregiverId', {
      params: {
        page: customerPage.value,
        size: customerSize.value,
        name: customerSearchQuery.value || undefined,
        signal:1
      }
    })
    
    if (res.code === 200 && res.result) {
      customerTotal.value = res.result.total
      customerList.value = (res.result.list || []).map((item: CustomerItem) => ({
        id: item.customer.id,
        name: item.customer.name,
        phone: item.customer.phone,
        age: item.customer.age,
        building: item.buildingName,
        roomName: item.roomName,
        bedNo: item.bedNumber,
        status: item.customer.status || '未知', // 添加客户状态
      }))
    } else {
      customerList.value = []
    }
  } catch (e) {
    console.error('获取客户列表失败:', e)
    customerList.value = []
  }
}

// 客户列表分页切换
function handleCustomerPageChange(val: number) {
  customerPage.value = val
  handleCustomerSearch()
}

// 重置客户搜索
function handleReset() {
  customerSearchQuery.value = ''
  customerPage.value = 1
  handleCustomerSearch()
}

// 搜索外出申请列表
async function handleOutingSearch() {
  try {
    const res = await request.get<ApiResponse<PaginationResult<OutingListItem>>>('/customerservice/go-out-list', {
      params: {
        page: outingPage.value,
        size: outingSize.value,
        customerName: outingSearchQuery.value || undefined,
        signal: 1
     
      }
    })
    
    if (res.code === 200 && res.result) {
      outingTotal.value = res.result.total
      outingList.value = res.result.list || []
    } else {
      outingList.value = []
    }
  } catch (e) {
    console.error('获取外出申请列表失败:', e)
    outingList.value = []
  }
}

// 外出申请列表分页切换
function handleOutingPageChange(val: number) {
  outingPage.value = val
  handleOutingSearch()
}

// 重置外出申请搜索
function handleOutingReset() {
  outingSearchQuery.value = ''
  outingPage.value = 1
  handleOutingSearch()
}

// 添加外出申请
function addOutingApplication(row: any) {
  // 检查客户状态
  if (row.status === '外出') {
    ElMessage.warning('该客户已外出，无法申请外出')
    return
  }
  
  isResubmit.value = false
  outingForm.value = {
    id: null,
    customerId: row.id,
    customerName: row.name,
    reason: '',
    outingTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    expectedReturnTime: '',
    status: '待审核'
  }
  outingDialogVisible.value = true
}

// 重新提交申请
function resubmitApplication(row: OutingListItem) {
  isResubmit.value = true
  outingForm.value = {
    id: row.goOutApply.id,
    customerId: row.goOutApply.customerId,
    customerName: row.customerName,
    reason: '',
    outingTime: '',
    expectedReturnTime: '',
    status: '待审核'
  }
  outingDialogVisible.value = true
}

// 提交外出申请
async function submitOutingApplication() {
  if (!outingFormRef.value) return
  
  try {
    await outingFormRef.value.validate()
    
    const submitData = {
      id: outingForm.value.id,
      customerId: outingForm.value.customerId,
      caregiverId: null,
      reason: outingForm.value.reason,
      goOutTime: dayjs(outingForm.value.outingTime).toISOString(),
      expectedReturnTime: dayjs(outingForm.value.expectedReturnTime).toISOString(),
      applyTime: dayjs().toISOString(),
      approveStatus: '待审核',
      approveUserId: null,
      approveTime: null,
      remark: '',
      comebackTime: null
    }

    const res = await request.post<ApiResponse>('/customerservice/go-out-apply', submitData)
    
    if (res.code === 200) {
      ElMessage.success(isResubmit.value ? '重新提交成功' : '外出申请提交成功')
      outingDialogVisible.value = false
      
      // 先切换到外出申请列表页面
      currentPage.value = 'outing'
      // 重置外出申请列表的搜索条件
      outingSearchQuery.value = ''
      outingPage.value = 1
      // 然后刷新外出申请列表
      await handleOutingSearch()
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (error: any) {
    if (error.message) {
      ElMessage.error(error.message)
    }
  }
}



// 格式化日期时间
function formatDateTime(dateStr: string) {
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

// 获取状态类型
function getStatusType(status: string) {
  switch (status) {
    case '待审核':
      return 'info'
    case '通过':
      return 'success'
    case '不通过':
      return 'danger'
    default:
      return 'info'
  }
}

// 根据客户状态返回 ElTag 的主题
function getCustomerStatusTag(status: string | null | undefined): string {
  if (!status) return 'info'
  switch (status) {
    case '在住':
      return 'success' // 绿色
    case '外出':
      return 'warning' // 黄色
    case '退住':
      return 'danger' // 红色
    case '保留床位':
      return 'info' // 灰色
    case '暂时退住':
      return 'warning' // 黄色
    default:
      return 'info'
  }
}

// 获取状态文本
function getStatusText(status: string) {
  return status || '未知'
}

onMounted(() => {
  handleCustomerSearch()
  handleOutingSearch()
})
</script>

<style scoped>
.outing-main {
width: 100%;
  margin: 0 auto;
  padding: 30px 0;
  background: #f7fafd;
}

.page-switch {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
  gap: 10px;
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

.search-form {
  padding: 0 8px;
  margin-bottom: 16px;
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

:deep(.el-dialog__body) {
  padding: 20px 30px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>
