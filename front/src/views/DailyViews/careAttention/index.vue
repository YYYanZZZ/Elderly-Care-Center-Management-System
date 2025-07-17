<template>
  <div class="care-attention-container">
    <!-- 搜索区 -->
    <div class="search-bar-row">
      <span class="search-label">客户姓名</span>
      <el-input v-model="customerSearchQuery" placeholder="请输入客户姓名" class="search-input" clearable />
      <el-button type="primary" @click="handleCustomerSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格卡片区域 -->
    <el-card class="table-wrapper">
      <template #header>
        <div class="table-title">客户管理列表</div>
      </template>
      <el-table :data="customerList" style="width: 100%" v-loading="loading" border>
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column prop="name" label="客户姓名" min-width="120" align="center" />
        <el-table-column prop="phone" label="联系电话" min-width="150" align="center" />
        <el-table-column prop="age" label="年龄" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '在住' ? 'success' : 'info'" disable-transitions effect="light">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="viewCareProjects(scope.row)">查看护理项目</el-button>
            <el-button type="primary" link @click="buyCareProjects(scope.row)">购买护理项目</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.current" :page-size="pagination.size" :total="pagination.total"
        @current-change="handleCustomerSearch" />
    </el-card>

    <el-dialog v-model="projectDialogVisible" title="护理服务项目列表" width="800px" destroy-on-close>
      <el-table :data="projectList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="projectName" label="项目名称" min-width="120" align="center" />
        <el-table-column prop="clientProjectDetail.quantity" label="数量" width="80" align="center">
          <template #default="{ row }">
            {{ row.clientProjectDetail.quantity }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTagType(getProjectStatus(row))" disable-transitions effect="light">
              {{ getProjectStatus(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="clientProjectDetail.startDate" label="开始时间" min-width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.clientProjectDetail.startDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="clientProjectDetail.endDate" label="结束时间" min-width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.clientProjectDetail.endDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleRenew(row)">续费</el-button>
            <el-button type="danger" link @click="handleRemove(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    <!-- 续费护理服务项目对话框 -->
   <el-dialog
  v-model="buyDialogVisible"
  title="可购买护理项目"
  width="800px"
  destroy-on-close
>
  <div style="font-weight:bold; margin-bottom:8px; color:#409EFF;">
    请选择要购买的项目（可多选）
  </div>
  <el-table
    :data="buyProjectList"
    border
    style="width: 100%; margin-bottom: 20px"
    highlight-current-row
    @selection-change="handleBuySelectionChange"
    :row-key="row => row.id"
    ref="buyTableRef"
  >
    <el-table-column type="selection" width="50" align="center" />
    <el-table-column type="index" label="序号" width="60" align="center" />
    <el-table-column prop="name" label="项目名称" min-width="120" align="center" />
    <el-table-column prop="price" label="价格" width="100" align="center" />
    <el-table-column prop="executionCycle" label="执行周期" width="100" align="center" />
    <el-table-column prop="executionTimes" label="执行次数" width="100" align="center" />
    <el-table-column prop="status" label="状态" width="80" align="center" />
  </el-table>

  <el-divider content-position="left">填写购买信息</el-divider>
  <el-form v-if="selectedBuyProjects.length" label-width="90px" style="margin-top: 10px;">
    <template v-for="(item, idx) in selectedBuyProjects" :key="item.id">
      <el-row :gutter="10" style="margin-bottom: 8px;">
        <el-col :span="5">
          <el-input v-model="buyAssignForm[item.id].name" disabled />
        </el-col>
        <el-col :span="5">
          <el-input v-model="buyAssignForm[item.id].quantity" type="number" min="1" placeholder="数量" />
        </el-col>
        <el-col :span="6">
          <el-date-picker v-model="buyAssignForm[item.id].startDate" type="date" placeholder="开始时间" style="width: 100%;" />
        </el-col>
        <el-col :span="6">
          <el-date-picker v-model="buyAssignForm[item.id].endDate" type="date" placeholder="结束时间" style="width: 100%;" />
        </el-col>
      </el-row>
    </template>
  </el-form>
  <div v-else style="color: #bbb; text-align: center; margin: 32px 0 16px 0;">
    请先在上方表格中选择要购买的项目
  </div>
  <template #footer>
    <el-button @click="buyDialogVisible = false">取消</el-button>
    <el-button
      type="primary"
      :disabled="!selectedBuyProjects.length || !canBatchBuy"
      @click="handleBatchBuySubmit"
    >确认购买</el-button>
  </template>
</el-dialog>

    <!-- 续费对话框 -->
    <el-dialog
      v-model="renewDialogVisible"
      title="续费护理服务项目"
      width="500px"
      destroy-on-close
    >
      <el-form
        :model="renewForm"
        label-width="120px"
        style="padding: 20px 30px;"
      >
        <el-form-item label="项目名称">
          <span>{{ renewForm.projectName }}</span>
        </el-form-item>
        <el-form-item label="当前数量">
          <span>{{ renewForm.currentQuantity }}</span>
        </el-form-item>
        <el-form-item label="增加数量" required>
          <el-input-number
            v-model="renewForm.addQuantity"
            :min="1"
            :max="999"
            placeholder="请输入增加的数量"
          />
        </el-form-item>
        <el-form-item label="新的结束时间" required>
          <el-date-picker
            v-model="renewForm.newEndDate"
            type="date"
            placeholder="选择新的结束时间"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRenewSave">确认续费</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import dayjs from 'dayjs'

const customerSearchQuery = ref('')
const customerList = ref([])
const loading = ref(false)

const pagination = ref({
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

const projectDialogVisible = ref(false)
const projectList = ref([])
const currentCustomerId = ref(null)

const renewDialogVisible = ref(false)
const renewForm = ref({
  projectId: null,
  projectName: '',
  currentQuantity: 0,
  addQuantity: '',
  newEndDate: ''
})
//加载购买 项目 卧槽了 写蒙蔽了 
const buyDialogVisible = ref(false)
const buyProjectList = ref([])
const buyCustomerId = ref(null)
const buyTableRef = ref(null)
const selectedBuyProjects = ref([])
const buyAssignForm = ref({})

const handleBuySelectionChange = (rows) => {
  selectedBuyProjects.value = rows
  // 初始化/保留已填写的表单
  const newForm = {}
  rows.forEach(item => {
    newForm[item.id] = buyAssignForm.value[item.id] || {
      name: item.name,
      quantity: '',
      startDate: '',
      endDate: ''
    }
  })
  buyAssignForm.value = newForm
}

const canBatchBuy = computed(() => {
  return selectedBuyProjects.value.length > 0 && selectedBuyProjects.value.every(item => {
    const form = buyAssignForm.value[item.id]
    return form && form.quantity && form.startDate && form.endDate
  })
})

const handleBatchBuySubmit = async () => {
  if (!canBatchBuy.value) {
    ElMessage.warning('请填写所有选中项目的数量和开始/结束时间')
    return
  }
  try {
    let allSuccess = true
    for (const item of selectedBuyProjects.value) {
      const form = buyAssignForm.value[item.id]
      const projectDetail = {
        projectId: item.id,
        quantity: Number(form.quantity),
        startDate: dayjs(form.startDate).format('YYYY-MM-DDTHH:mm:ss'),
        endDate: dayjs(form.endDate).format('YYYY-MM-DDTHH:mm:ss')
      }
      const res = await request.post('/careservice/purchase', projectDetail, {
        params: {
          customerId: buyCustomerId.value
        }
      })
      if (res.code !== 200) {
        allSuccess = false
        ElMessage.error(res.msg || `购买项目【${item.name}】失败`)
      }
    }
    if (allSuccess) {
      ElMessage.success('批量购买成功')
      buyDialogVisible.value = false
      if (currentCustomerId.value) {
        viewCareProjects({ id: currentCustomerId.value })
      }
    }
  } catch (e) {
    ElMessage.error('批量购买失败')
  }
}

const handleCustomerSearch = async () => {
  try {
    loading.value = true
    const response = await request.get('/customerservice/manager-query-customers', {
      params: {
        page: pagination.value.current,
        size: pagination.value.size,
        customerName: customerSearchQuery.value || '',
        signal:1 ,
      },
      headers: {
        'Accept': 'application/json'
      }
    })
    if (!response || typeof response !== 'object') {
      throw new Error('接口返回数据格式错误')
    }
    if (response.code === 200 && response.result) {
      const { records, total, size, current, pages } = response.result
      if (!Array.isArray(records)) {
        throw new Error('返回的 records 不是数组')
      }
      customerList.value = records
      pagination.value = {
        current,
        size,
        total,
        pages
      }
    } else {
      ElMessage.error(response.msg || '查询失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '查询客户失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  customerSearchQuery.value = ''
  pagination.value.current = 1
  handleCustomerSearch()
}

const viewCareProjects = async (row) => {
  try {
    const res = await request.get('/careservice/query-ones-project', {
      params: { customerId: row.id }
    })
    if (res.code === 200 && Array.isArray(res.result)) {
      projectList.value = res.result
      projectDialogVisible.value = true
      currentCustomerId.value = row.id
    } else {
      projectList.value = []
      projectDialogVisible.value = false
    }
  } catch (e) {
    projectList.value = []
    projectDialogVisible.value = false
  }
}

const getProjectStatus = (row) => {
  const now = new Date()
  const end = new Date(row.clientProjectDetail.endDate)
  const quantity = row.clientProjectDetail.quantity
  if (end < now) {
    return '到期'
  }
  if (quantity < 0) {
    return '欠费'
  }
  if (quantity > 5) {
    return '数量正常'
  }
  return '未到期'
}

const getTagType = (status) => {
  switch (status) {
    case '到期':
      return 'danger'
    case '欠费':
      return 'warning'
    case '数量正常':
      return 'success'
    case '未到期':
      return 'info'
    default:
      return 'info'
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.split('T')[0]
}

const handleRenew = (row) => {
  renewForm.value.projectId = row.clientProjectDetail.id
  renewForm.value.projectName = row.projectName
  renewForm.value.currentQuantity = row.clientProjectDetail.quantity
  renewForm.value.addQuantity = ''
  renewForm.value.newEndDate = ''
  renewDialogVisible.value = true
}

const handleRenewSave = async () => {
  const projectId = renewForm.value.projectId
  const quantity = Number(renewForm.value.addQuantity)
  const endTime = renewForm.value.newEndDate
    ? dayjs(renewForm.value.newEndDate).format('YYYY-MM-DDTHH:mm:ss')
    : ''
  if (!projectId || !quantity || !endTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    const res = await request.post('/careservice/project-detail-update', null, {
      params: {
        projectId,
        quantity,
        endTime
      }
    })
    if (res.code === 200) {
      ElMessage.success('续费成功')
      renewDialogVisible.value = false
      // 刷新项目列表
      if (currentCustomerId.value) {
        viewCareProjects({ id: currentCustomerId.value })
      }
    } else {
      ElMessage.error(res.msg || '续费失败')
    }
  } catch (e) {
    ElMessage.error('续费失败')
  }
}

const handleRemove = async (row) => {
  if (!row.clientProjectDetail.id) {
    ElMessage.warning('未找到项目ID')
    return
  }
  try {
    await ElMessageBox.confirm(
      '确定要移除该护理服务项目吗？此操作不可撤销！',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await request.post('/careservice/project-detail-delete', null, {
      params: {
        projectId: row.clientProjectDetail.id
      }
    })
    if (res.code === 200) {
      ElMessage.success('移除成功')
      // 刷新项目列表
      if (currentCustomerId.value) {
        viewCareProjects({ id: currentCustomerId.value })
      }
    } else {
      ElMessage.error(res.msg || '移除失败')
    }
  } catch (e) {
    ElMessage.error('移除失败')
  }
}

const buyCareProjects = async (row) => {
  buyCustomerId.value = row.id
  selectedBuyProjects.value = []
  buyAssignForm.value = {}
  try {
    const res = await request.get('/careservice/project-unassign', {
      params: { customerId: row.id }
    })
    if (res.code === 200 && Array.isArray(res.result)) {
      buyProjectList.value = res.result
      buyDialogVisible.value = true
    } else {
      buyProjectList.value = []
      buyDialogVisible.value = false
      ElMessage.error(res.msg || '加载可购买项目失败')
    }
  } catch (e) {
    buyProjectList.value = []
    buyDialogVisible.value = false
    ElMessage.error('加载可购买项目失败')
  }
}

onMounted(() => {
  handleCustomerSearch()
})
</script>

<style scoped>
.care-attention-container {
  padding: 24px;
  background: #f7f8fa;
  min-height: 100vh;
  margin: 0 auto;
  box-sizing: border-box;
}

.search-bar-row {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  background: #fff;
  padding: 18px 24px 12px 24px;
  border-radius: 6px;
  box-shadow: 0 2px 8px #f0f1f2;
}

.search-label {
  margin-right: 8px;
  font-size: 15px;
  color: #333;
}

.search-input {
  width: 220px;
  margin-right: 12px;
}

.table-wrapper {
  margin-top: 20px;
  margin-bottom: 20px;
}

.table-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  text-align: left;
}

.el-table {
  background: #fff;
  border-radius: 6px;
  font-size: 15px;
  box-shadow: 0 2px 8px #f0f1f2;
  width: 100%;
}

.el-table th {
  font-weight: bold;
  background: #f5f7fa;
  color: #222;
  font-size: 15px;
}

.el-table td {
  text-align: center;
  padding: 10px 0;
}

.el-table .cell {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pagination-container {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
  background: #fff;
  padding: 12px 0 0 0;
  border-radius: 0 0 6px 6px;
  box-shadow: none;
  width: 100%;
  box-sizing: border-box;
}

@media (max-width: 1200px) {
  .care-attention-container {
    max-width: 100vw;
    padding: 8px;
  }
}
</style>