<template>
  <div class="app-container">
    <!-- 视图切换区域 -->
    <div class="view-switch">
      <el-radio-group v-model="currentView" @change="handleViewChange">
        <el-radio-button label="customer">客户管理</el-radio-button>
        <el-radio-button label="manager">健康管家列表</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 客户管理视图 -->
    <div v-if="currentView === 'customer'">
      <!-- 搜索区域 -->
      <el-card class="search-wrapper">
        <el-form :model="searchForm" inline>
          <el-form-item label="客户姓名">
            <el-input v-model="searchForm.customerName" placeholder="请输入客户姓名" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="是否护理">
            <el-select v-model="searchForm.isCare" placeholder="请选择" clearable>
              <el-option label="是" value="是" />
              <el-option label="否" value="否" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon>
                <Search />
              </el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon>
                <Refresh />
              </el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 表格区域 -->
      <el-card class="table-wrapper">
        <template #header>
          <div class="card-header">
            <span>客户管理列表</span>
          </div>
        </template>

        <el-table v-loading="loading" :data="tableData" border style="width: 100%">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="customerName" label="客户姓名" min-width="100" />
          <el-table-column prop="phone" label="联系电话" min-width="120" />
          <el-table-column prop="age" label="年龄" width="80" align="center" />
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === '在住' ? 'success' : 'info'">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="healthManager" label="健康管家" min-width="100" />
          <el-table-column prop="hasNursing" label="是否护理" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.hasNursing ? 'success' : 'info'">
                {{ row.hasNursing ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleHealthManager(row)">
                {{ row.healthManager ? '更换健康管家' : '安排健康管家' }}
              </el-button>
              <el-button v-if="row.healthManager" type="danger" link @click="handleRemoveCaregiver(row)">
        移除护工
      </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
          :current-page="pagination.current" :page-size="pagination.size" :total="pagination.total"
          @current-change="handlePageChange" />
      </el-card>

      <!-- 健康管家选择对话框 -->
      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
        <el-table :data="managerList" border style="width: 100%" v-loading="loading">
          <el-table-column label="" width="55">
            <template #default="{ row }">
              <el-radio v-model="selectedManagerId" :label="row.caregiverId"> &nbsp;</el-radio>
            </template>
          </el-table-column>
          <!-- 移除或注释掉下面这行（不显示ID） -->
          <!-- <el-table-column prop="caregiverId" label="ID" width="80" align="center" /> -->
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="caregiverName" label="姓名" min-width="100" />
          <el-table-column prop="customerCount" label="当前服务人数" width="120" align="center" />
          <el-table-column prop="totalProjects" label="服务项目数" width="120" align="center" />
        </el-table>

        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmManager">
              确认
            </el-button>
          </span>
        </template>
      </el-dialog>
    </div>

    <!-- 健康管家列表视图 -->
    <div v-else>
      <el-card class="table-wrapper">
        <template #header>
          <div class="card-header">
            <span>健康管家列表</span>
          </div>
        </template>

        <el-table :data="managerList" border style="width: 100%" v-loading="loading">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="caregiverName" label="姓名" min-width="100" />
          <el-table-column prop="customerCount" label="当前服务人数" width="120" align="center" />
          <el-table-column prop="totalProjects" label="服务项目数" width="120" align="center" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button 
                type="primary" 
                link 
                @click="handleViewCustomers(row)"
                :disabled="row.customerCount === 0"
              >
                查看护理客户
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 查看护理客户对话框 -->
    <el-dialog
      v-model="customerDialogVisible"
      title="护理客户列表"
      width="800px"
      destroy-on-close
    >
      <el-table :data="nursingCustomers" border style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="客户姓名" min-width="100" />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="age" label="年龄" width="80" align="center" />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column prop="familyContact" label="家属电话" min-width="120" />
        <el-table-column prop="bloodType" label="血型" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isCare" label="是否护理" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isCare === '是' ? 'success' : 'info'">
              {{ row.isCare }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="customerDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

interface CaregiverStats {
  caregiverId: number
  caregiverName: string
  customerCount: number
  totalProjects: number
}

// 搜索表单
const searchForm = reactive({
  customerName: '',
  isCare: ''
})

// 表格数据
const loading = ref(false)
const tableData = ref([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const selectedManagerId = ref<number>(0)
const selectedManager = ref<CaregiverStats | null>(null)
const currentCustomer = ref<any>(null)

// 健康管家列表数据
const managerList = ref<CaregiverStats[]>([])

// 添加视图切换状态
const currentView = ref('customer')

// 添加护理客户对话框相关状态
const customerDialogVisible = ref(false)
const nursingCustomers = ref<any[]>([])
const currentManager = ref<CaregiverStats | null>(null)

// 获取表格数据
const getTableData = async () => {
  loading.value = true
  try {
    const res = await request.get('/customerservice/manager-query-customers', {
      params: {
        page: pagination.current,
        size: pagination.size,
        customerName: searchForm.customerName,
        isCare: searchForm.isCare,
        signal:1
      }
    })
    if (res.code === 200) {
      tableData.value = res.result.records.map((item: any) => ({
        id: item.id,
        customerName: item.name,
        phone: item.phone,
        age: item.age,
        status: item.status,
        healthManager: item.caregiverName,
        caregiverId: item.caregiverId,
        hasNursing: item.isCare === '是',
        bedId: item.bedId
      }))
      pagination.total = res.result.total
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取健康管家列表
const getManagerList = async () => {
  try {
    const res = await request.get('/managerservice/caregivers', {
      params: {
        signal:1
      }
      
    }
    )
    console.log('原始响应数据:', res)
    console.log('响应数据类型:', typeof res)
    console.log('响应数据结构:', Object.keys(res))

    // 检查响应数据
    if (res && Array.isArray(res)) {
      managerList.value = res
      console.log('设置后的健康管家列表:', managerList.value)
    } else if (res && res.data && Array.isArray(res.data)) {
      managerList.value = res.data
      console.log('设置后的健康管家列表:', managerList.value)
    } else {
      console.error('健康管家列表数据格式错误:', res)
      ElMessage.error('获取健康管家列表失败：数据格式错误')
    }
  } catch (error: any) {
    console.error('获取健康管家列表失败:', error)
    console.error('错误详情:', error.response || error)
    ElMessage.error('获取健康管家列表失败')
  }
}

// 搜索方法
const handleSearch = () => {
  pagination.current = 1
  getTableData()
}

// 重置方法
const handleReset = () => {
  searchForm.customerName = ''
  searchForm.isCare = ''
  handleSearch()
}

// 分页方法
const handlePageChange = (val: number) => {
  pagination.current = val
  getTableData()
}

// 表格选择变化
watch(selectedManagerId, (newId) => {
  if (newId) {
    selectedManager.value = managerList.value.find(item => item.caregiverId === newId) || null
  } else {
    selectedManager.value = null
  }
})

// 打开对话框
const handleHealthManager = (row: any) => {
  currentCustomer.value = row
  dialogTitle.value = row.healthManager ? '更换健康管家' : '安排健康管家'
  dialogVisible.value = true
  loading.value = true
  getManagerList().finally(() => {
    loading.value = false
  })
}

// 确认选择
const handleConfirmManager = async () => {
  if (!selectedManager.value) {
    ElMessage.warning('请选择健康管家')
    return
  }
  const customerId = currentCustomer.value.id
  const caregiverId = selectedManager.value.caregiverId
  try {
    loading.value = true
    const res = await request.post('/customerservice/update-caregiver', null, {
      params: { customerId, caregiverId }
    })
    if (res && (res.code === 200 || res.success)) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      selectedManagerId.value = 0
      selectedManager.value = null
      getTableData()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '操作失败')
  } finally {
    loading.value = false
  }
}
// 移除护工
const handleRemoveCaregiver = async (row: any) => {
  const customerId = row.id
  const caregiverId = row.caregiverId ? (row.caregiverId || 0) : 0
  if (!caregiverId) {
    ElMessage.warning('当前客户未安排护工')
    return
  }
  try {
    loading.value = true
    const res = await request.post('/customerservice/delete-caregiver', null, { params: { customerId, caregiverId } })
    if (res && (res.code === 200 || res.success)) {
      ElMessage.success('移除护工成功')
      getTableData()
    } else {
      ElMessage.error(res.message || '移除护工失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '移除护工失败')
  } finally {
    loading.value = false
  }
}

// 视图切换处理函数
const handleViewChange = (value: string) => {
  if (value === 'manager') {
    // 切换到健康管家列表时，加载健康管家数据
    loading.value = true
    getManagerList().finally(() => {
      loading.value = false
    })
  } else {
    // 切换到客户管理时，加载客户数据
    getTableData()
  }
}

// 查看护理客户
const handleViewCustomers = async (manager: CaregiverStats) => {
  currentManager.value = manager
  customerDialogVisible.value = true
  loading.value = true
  
  try {
    const res = await request.get('/customerservice/query-by-caregiver', {
      params: { caregiverId: manager.caregiverId }
    })
    
    if (res.code === 200 && Array.isArray(res.result)) {
      nursingCustomers.value = res.result.map((item: any) => ({
        id: item.id,
        name: item.name,
        gender: item.gender,
        age: item.age,
        phone: item.phone,
        familyContact: item.familyContact,
        bloodType: item.bloodType,
        bedId: item.bedId,
        caregiverId: item.caregiverId,
        isCare: item.isCare,
        status: item.status,
        createTime: item.createTime,
        updateTime: item.updateTime,
        checkInTime: item.checkInTime,
        contractEndTime: item.contractEndTime
      }))
    } else {
      ElMessage.error(res.msg || '获取护理客户列表失败')
      nursingCustomers.value = []
    }
  } catch (error: any) {
    console.error('获取护理客户列表失败:', error)
    ElMessage.error('获取护理客户列表失败')
    nursingCustomers.value = []
  } finally {
    loading.value = false
  }
}

// 辅助函数：根据状态返回标签类型
const getStatusTagType = (status: string): 'success' | 'primary' | 'warning' | 'info' | 'danger' => {
  switch (status) {
    case '在住':
      return 'success'
    case '预登记':
      return 'warning'
    case '外出':
      return 'primary'
    case '暂时退住':
      return 'info'
    case '死亡退住':
      return 'danger'
    case '已退房':
      return 'info'
    case '已注销':
      return 'danger'
    case '住院':
      return 'primary'
    default:
      return 'info'
  }
}

// 监听对话框关闭
watch(customerDialogVisible, (newVal) => {
  if (!newVal) {
    // 对话框关闭时清空数据
    nursingCustomers.value = []
    currentManager.value = null
  }
})

// 修改页面初始化
onMounted(() => {
  // 根据当前视图加载相应数据
  if (currentView.value === 'customer') {
    getTableData()
  } else {
    getManagerList()
  }
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}

/* 添加视图切换样式 */
.view-switch {
  margin-bottom: 20px;
}

/* 确保视图切换按钮组样式正确 */
:deep(.el-radio-group) {
  margin-bottom: 20px;
}

:deep(.el-radio-button__inner) {
  padding: 8px 20px;
}

.search-wrapper {
  margin-bottom: 20px;
}

.table-wrapper {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-card__header) {
  padding: 15px 20px;
  border-bottom: 1px solid #ebeef5;
  box-sizing: border-box;
}

:deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 20px;
}

:deep(.el-input),
:deep(.el-select) {
  width: 200px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.el-dialog__body) {
  padding: 20px;
}
</style>
