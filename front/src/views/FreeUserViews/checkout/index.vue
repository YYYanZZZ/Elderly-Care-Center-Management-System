<template>
  <div class="checkout-main">
    <!-- 页面切换按钮 -->
    <div class="page-switch">
      <el-button 
        :type="currentPage === 'customer' ? 'primary' : 'default'"
        @click="currentPage = 'customer'"
      >
        客户列表
      </el-button>
      <el-button 
        :type="currentPage === 'checkout' ? 'primary' : 'default'"
        @click="currentPage = 'checkout'"
      >
        退住申请列表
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
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="addCheckoutApplication(row)">申请退住</el-button>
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

    <!-- 退住申请列表页面 -->
    <el-card v-show="currentPage === 'checkout'" class="checkout-list-card beautify-card"
      style="display: flex; flex-direction: column; flex: 1;">
      <!-- 搜索区 -->
      <div class="card-title">
        <el-icon><Document /></el-icon>
        <span>退住申请列表</span>
      </div>
      <el-form :inline="true" @submit.prevent class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="checkoutSearchQuery" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleCheckoutSearch">查询</el-button>
          <el-button @click="handleCheckoutReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 退住申请列表表格 -->
      <el-table 
        :data="checkoutList" 
        style="width: 100%; border-radius: 10px;"
        border 
        stripe 
        highlight-current-row
        :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
        :cell-style="{ border: 'none', fontSize: '14px' }"
      >
        <el-table-column prop="customerName" label="客户姓名" width="140" />
        <el-table-column prop="checkOutApply.outType" label="退住类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getCheckoutTypeTag(row.checkOutApply.outType)" disable-transitions effect="light">
              {{ getCheckoutTypeText(row.checkOutApply.outType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.reason" label="退住原因" min-width="150" show-overflow-tooltip />
        <el-table-column prop="checkOutApply.applyTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.checkOutApply.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.approveStatus" label="审批状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.checkOutApply.approveStatus || '')" disable-transitions effect="light">
              {{ getStatusText(row.checkOutApply.approveStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.approveUserId" label="审核人" width="100">
          <template #default="{ row }">
            {{ row.checkOutApply.approveUserId || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.checkOutApply.approveStatus === '不通过'"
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
        v-if="checkoutTotal > 0"
        style="margin: 16px 0 0 0; text-align: right;" 
        background
        layout="prev, pager, next, jumper" 
        :total="checkoutTotal" 
        :page-size="checkoutSize" 
        :current-page="checkoutPage"
        @current-change="handleCheckoutPageChange" 
      />
    </el-card>

    <!-- 添加退住申请对话框 -->
    <el-dialog
      v-model="checkoutDialogVisible"
      :title="isResubmit ? '重新提交退住申请' : '添加退住申请'"
      width="500px"
      class="beautify-dialog"
      destroy-on-close
    >
      <el-form
        ref="checkoutFormRef"
        :model="checkoutForm"
        :rules="checkoutFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名">
          <span>{{ checkoutForm.customerName }}</span>
        </el-form-item>
        <el-form-item label="退住类型" prop="type">
          <el-select v-model="checkoutForm.type" placeholder="请选择退住类型" style="width: 100%">
            <el-option label="正常退住" value="正常退住" />
            <el-option label="死亡退住" value="死亡退住" />
            <el-option label="保留床位" value="保留床位" />
          </el-select>
        </el-form-item>
        <el-form-item label="退住原因" prop="reason">
          <el-input
            v-model="checkoutForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入退住原因"
          />
        </el-form-item>
        <el-form-item label="退住时间" prop="checkoutTime">
          <el-date-picker
            v-model="checkoutForm.checkoutTime"
            type="datetime"
            placeholder="选择退住时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCheckoutApplication">提交申请</el-button>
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

interface CheckoutApply {
  id: number | null
  customerId: number | null
  caregiverId: number
  outType: string
  reason: string
  applyTime: string
  approveStatus: string | null
  approveUserId: string | null
  approveTime: string | null
  remark: string | null
}

interface CheckoutListItem {
  checkOutApply: CheckoutApply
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
interface CheckoutForm {
  id: number | null
  customerId: number | null
  customerName: string
  type: string
  reason: string
  checkoutTime: string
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

// 退住申请列表相关
const checkoutSearchQuery = ref('')
const checkoutList = ref<CheckoutListItem[]>([])
const checkoutTotal = ref(0)
const checkoutPage = ref(1)
const checkoutSize = ref(10)

// 退住申请表单相关
const checkoutDialogVisible = ref(false)
const checkoutFormRef = ref<FormInstance>()
const isResubmit = ref(false)
const checkoutForm = ref<CheckoutForm>({
  id: null,
  customerId: null,
  customerName: '',
  type: '',
  reason: '',
  checkoutTime: '',
  status: '待审核'
})

// 表单验证规则
const checkoutFormRules = {
  type: [{ required: true, message: '请选择退住类型', trigger: 'change' }],
  reason: [{ required: true, message: '请输入退住原因', trigger: 'blur' }],
  checkoutTime: [{ required: true, message: '请选择退住时间', trigger: 'change' }]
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

// 搜索退住申请列表
async function handleCheckoutSearch() {
  try {
    console.log('开始获取退住申请列表...')
    const res = await request.get<ApiResponse<PaginationResult<CheckoutListItem>>>('/customerservice/check-out-list', {
      params: {
        page: checkoutPage.value,
        size: checkoutSize.value,
        customerName: checkoutSearchQuery.value || undefined,
        signal: 1
      }
    })
    
    console.log('退住申请列表原始响应:', res)
    
    if (res.code === 200 && res.result) {
      checkoutTotal.value = res.result.total
      checkoutList.value = res.result.list || []
      console.log('处理后的退住申请列表数据:', checkoutList.value)
    } else {
      console.log('获取退住申请列表失败:', res)
      checkoutList.value = []
    }
  } catch (e) {
    console.error('获取退住申请列表异常:', e)
    checkoutList.value = []
  }
}

// 退住申请列表分页切换
function handleCheckoutPageChange(val: number) {
  checkoutPage.value = val
  handleCheckoutSearch()
}

// 重置退住申请搜索
function handleCheckoutReset() {
  checkoutSearchQuery.value = ''
  checkoutPage.value = 1
  handleCheckoutSearch()
}

// 添加退住申请
function addCheckoutApplication(row: any) {
  isResubmit.value = false
  checkoutForm.value = {
    id: null,
    customerId: row.id,
    customerName: row.name,
    type: '',
    reason: '',
    checkoutTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    status: '待审核'
  }
  checkoutDialogVisible.value = true
}

// 重新提交申请
function resubmitApplication(row: CheckoutListItem) {
  isResubmit.value = true
  checkoutForm.value = {
    id: row.checkOutApply.id,
    customerId: row.checkOutApply.customerId,
    customerName: row.customerName,
    type: row.checkOutApply.outType,
    reason: '',
    checkoutTime: '',
    status: '待审核'
  }
  checkoutDialogVisible.value = true
}

// 提交退住申请
async function submitCheckoutApplication() {
  if (!checkoutFormRef.value) return
  
  try {
    await checkoutFormRef.value.validate()
    
    const submitData = {
      id: checkoutForm.value.id,
      customerId: checkoutForm.value.customerId,
      caregiverId: null,
      outType: checkoutForm.value.type,
      reason: checkoutForm.value.reason,
      applyTime: dayjs().toISOString(),
      approveStatus: '待审核',
      approveUserId: null,
      approveTime: null,
      remark: ''
    }

    const res = await request.post<ApiResponse>('/customerservice/check-out-apply', submitData)
    
    if (res.code === 200) {
      ElMessage.success(isResubmit.value ? '重新提交成功' : '退住申请提交成功')
      checkoutDialogVisible.value = false
      
      // 先切换到退住申请列表页面
      currentPage.value = 'checkout'
      // 重置退住申请列表的搜索条件
      checkoutSearchQuery.value = ''
      checkoutPage.value = 1
      // 然后刷新退住申请列表
      await handleCheckoutSearch()
    } else {
      ElMessage.error(res.data?.msg || '提交失败')
    }
  } catch (error: any) {
    console.error('提交退住申请失败:', error)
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
function getStatusType(status: string | null) {
  if (!status) return 'info'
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

// 获取状态文本
function getStatusText(status: string | null) {
  return status || '待审核'
}

// 获取退住类型标签样式
function getCheckoutTypeTag(type: string) {
  switch (type) {
    case '正常退住':
      return 'success'
    case '死亡退住':
      return 'danger'
    case '保留床位':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取退住类型文本
function getCheckoutTypeText(type: string) {
  return type || '未知'
}

onMounted(() => {
  handleCustomerSearch()
  handleCheckoutSearch()
})
</script>

<style scoped>
.checkout-main {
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
