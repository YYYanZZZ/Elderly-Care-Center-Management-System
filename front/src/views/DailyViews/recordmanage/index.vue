<template>
  <div class="record-manage-container">
    <!-- 用户列表视图 -->
    <template v-if="viewLevel === 'user'">
      <el-card class="search-card">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="客户名字">
            <el-input v-model="searchForm.name" placeholder="请输入客户名字" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="onSearch">查询</el-button>
            <el-button type="default" @click="onReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      <el-card class="table-card">
        <el-table 
          v-loading="loading"
          :data="customerList" 
          border 
          style="width: 100%"
        >
          <el-table-column prop="customerName" label="客户名字" min-width="120" />
          <el-table-column prop="careLevelName" label="护理级别" min-width="120">
            <template #default="{ row }">
              <span>{{ row.careLevelName || '未设置' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="startDate" label="开始时间" min-width="120">
            <template #default="{ row }">
              <span>{{ row.startDate ? formatDate(row.startDate) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endDate" label="到期时间" min-width="180">
            <template #default="{ row }">
              <span>{{ row.endDate ? formatDate(row.endDate) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="showCustomerRecords(row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          style="margin-top: 16px; text-align: right;"
          background
          layout="prev, pager, next, jumper, total"
          :current-page="pagination.current"
          :page-size="pagination.size"
          :total="pagination.total"
          @current-change="handleCurrentChange"
        />
      </el-card>
    </template>

    <!-- 护理记录视图 -->
    <template v-else-if="viewLevel === 'record' && selectedCustomer">
      <el-card class="table-card">
        <template #header>
          <div class="card-header">
            <el-button type="default" @click="backToUserList" style="margin-right: 16px">返回</el-button>
            <span>护理记录 - {{ selectedCustomer.customerName }}</span>
          </div>
        </template>
        <el-table 
          v-loading="recordLoading"
          :data="recordList" 
          border 
          style="width: 100%"
        >
          <el-table-column prop="projectName" label="护理项目" min-width="120">
            <template #default="{ row }">
              {{ row.projectName || '针灸' }}
            </template>
          </el-table-column>
          <el-table-column prop="caregiverName" label="护理人员" min-width="120" />
          <el-table-column prop="recordTime" label="服务时间" min-width="180">
            <template #default="{ row }">
              {{ row.recordTime ? formatDate(row.recordTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="careStartTime" label="开始时间" min-width="180">
            <template #default="{ row }">
              {{ row.careStartTime ? formatDate(row.careStartTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="careEndTime" label="结束时间" min-width="180">
            <template #default="{ row }">
              {{ row.careEndTime ? formatDate(row.careEndTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" min-width="100">
            <template #default="{ row }">
              {{ row.quantity || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="mark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewDetails(row)">查看</el-button>
              <el-button type="danger" link @click="handleDeleteRecord(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          style="margin-top: 16px; text-align: right;"
          background
          layout="prev, pager, next, jumper, total"
          :current-page="recordPagination.current"
          :page-size="recordPagination.size"
          :total="recordPagination.total"
          @current-change="handleRecordPageChange"
        />
      </el-card>
      <!-- 详细记录弹窗 -->
      <el-dialog
        v-model="detailsDialogVisible"
        title="护理记录详情"
        width="700px"
        destroy-on-close
      >
        <el-descriptions :column="2" border>
          <el-descriptions-item label="客户姓名" :span="2">
            {{ currentRecord?.customerName }}
          </el-descriptions-item>
          <el-descriptions-item label="护理项目">
            {{ currentRecord?.projectName || '针灸' }}
          </el-descriptions-item>
          <el-descriptions-item label="护理人员">
            {{ currentRecord?.caregiverName }}
          </el-descriptions-item>
          <el-descriptions-item label="服务时间">
            {{ currentRecord?.recordTime ? formatDate(currentRecord.recordTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ currentRecord?.careStartTime ? formatDate(currentRecord.careStartTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ currentRecord?.careEndTime ? formatDate(currentRecord.careEndTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="数量">
            {{ currentRecord?.quantity || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentRecord?.mark || '无' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-dialog>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCustomer, type Customer, type ApiResponse } from '@/api/careconfig/index'
import service from '@/utils/request'

// 搜索表单
const searchForm = reactive({ name: '' })

// 加载状态
const loading = ref(false)
const recordLoading = ref(false)

// 客户列表数据
const customerList = ref<Customer[]>([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

// 选中的客户
const selectedCustomer = ref<Customer | null>(null)

// 护理记录列表数据
interface NursingRecord {
  id: number
  caregiverId: number
  caregiverName: string
  recordTime: string | null
  careStartTime: string | null
  careEndTime: string | null
  detailId: number
  quantity: number | null
  customerId: number
  customerName: string
  projectName: string
  mark: string | null
}

// API响应类型
interface RecordListResponse {
  records: NursingRecord[]
  total: number
  size: number
  current: number
  pages: number
}

const recordList = ref<NursingRecord[]>([])
const recordPagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

// 详细记录弹窗
const detailsDialogVisible = ref(false)
const currentRecord = ref<NursingRecord | null>(null)

// 格式化日期
function formatDate(dateStr: string | null) {
  if (!dateStr) return '-'
  // 处理字符串类型的时间，例如 "2024-03-20 08:30:00"
  const date = new Date(dateStr.replace(' ', 'T'))
  if (isNaN(date.getTime())) {
    console.warn('Invalid date string:', dateStr)
    return dateStr // 如果日期无效，直接返回原始字符串
  }
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取客户列表
const fetchCustomerList = async () => {
  loading.value = true
  try {
    const response = await listCustomer({
      page: pagination.current,
      size: pagination.size,
      name: searchForm.name,
      signal:1
    })
    
    if (response.code === 200) {
      const { records, total, size, current, pages } = response.result
      customerList.value = records
      pagination.total = total
      pagination.size = size
      pagination.current = current
      pagination.pages = pages
    } else {
      ElMessage.error(response.msg || '获取数据失败')
    }
  } catch (error) {
    console.error('Error fetching customer list:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 获取护理记录列表
const fetchRecordList = async () => {
  if (!selectedCustomer.value) return
  
  recordLoading.value = true
  try {
    const response = await service.get<ApiResponse<RecordListResponse>>('/careservice/record-list', {
      params: {
        customerId: selectedCustomer.value.customerId,
        page: recordPagination.current,
        size: recordPagination.size
      }
    })
    
    if (response.code === 200) {
      const { records, total, size, current, pages } = response.result
      recordList.value = records
      recordPagination.total = total
      recordPagination.size = size
      recordPagination.current = current
      recordPagination.pages = pages
    } else {
      ElMessage.error(response.msg || '获取护理记录失败')
    }
  } catch (error) {
    console.error('Error fetching record list:', error)
    ElMessage.error('获取护理记录失败')
  } finally {
    recordLoading.value = false
  }
}

// 搜索
const onSearch = () => {
  pagination.current = 1
  fetchCustomerList()
}

// 重置
const onReset = () => {
  searchForm.name = ''
  pagination.current = 1
  fetchCustomerList()
}

// 切换到护理记录视图
const showCustomerRecords = (row: Customer) => {
  selectedCustomer.value = row
  recordPagination.current = 1
  viewLevel.value = 'record'
  fetchRecordList()
}

// 返回用户列表
const backToUserList = () => {
  viewLevel.value = 'user'
  selectedCustomer.value = null
}

// 处理移除记录
const handleRemoveRecord = async (record: NursingRecord) => {
  try {
    await ElMessageBox.confirm('确定要移除这条护理记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // TODO: 调用后端 API 移除记录
    // 这里先模拟移除
    const index = recordList.value.findIndex(item => item.id === record.id)
    if (index > -1) {
      recordList.value.splice(index, 1)
      ElMessage.success('移除成功')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Error removing record:', error)
      ElMessage.error('移除失败')
    }
  }
}

// 分页处理
const handleCurrentChange = (val: number) => {
  pagination.current = val
  fetchCustomerList()
}

const handleRecordPageChange = (val: number) => {
  recordPagination.current = val
  fetchRecordList()
}

// 处理查看详细记录
const handleViewDetails = (record: NursingRecord) => {
  currentRecord.value = record
  detailsDialogVisible.value = true
}

// 删除记录
const handleDeleteRecord = async (record: NursingRecord) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条护理记录吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await service.delete('/careservice/delete-record', {
      params: { id: record.id }
    })
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      // 重新加载记录列表
      await fetchRecordList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Error deleting record:', error)
      ElMessage.error('删除失败')
    }
  }
}

const viewLevel = ref<'user' | 'record'>('user')

onMounted(() => {
  fetchCustomerList()
})
</script>

<style scoped>
.record-manage-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.el-card__header) {
  padding: 12px 20px;
  font-weight: bold;
}

:deep(.el-descriptions__label) {
  width: 100px;
  font-weight: bold;
}

:deep(.el-descriptions__content) {
  padding: 12px 16px;
}
</style>
