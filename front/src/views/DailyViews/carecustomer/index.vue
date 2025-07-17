<template>
  <div class="carecustomer-container">
    <!-- 查询与操作栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="客户名字">
          <el-input v-model="searchForm.name" placeholder="请输入客户名字" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 客户信息列表 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border 
        style="width: 100%; table-layout: fixed;"
      >
        <el-table-column type="index" label="序号" align="center" width="60" />
        <el-table-column prop="customerName" label="客户名字" align="center" />
        <el-table-column prop="careLevelName" label="护理级别" align="center">
          <template #default="{ row }">
            <span>{{ row.careLevelName || '未设置' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始时间" align="center">
          <template #default="{ row }">
            <span>{{ row.startDate ? formatDate(row.startDate) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="endDate" label="到期时间" align="center">
          <template #default="{ row }">
            <span>{{ row.endDate ? formatDate(row.endDate) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" min-width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="openConfigDialog(row)">配置护理级别</el-button>
            <el-button type="success" link @click="openQuantityDialog(row)">配置项目数量</el-button>
            <el-button v-if="row.careLevelName" type="danger" link @click="openRemoveLevelDialog(row)">移除护理级别</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.current" :page-size="pagination.size" :total="pagination.total"
        @current-change="val => { pagination.current = val; fetchData(); }" />
    </el-card>

    <!-- 配置护理项目对话框 -->
    <el-dialog
      v-model="configDialogVisible"
      title="配置护理项目"
      width="600px"
    >
      <el-form :model="configForm" label-width="100px">
        <el-form-item label="客户名字">
          <el-input v-model="configForm.customerName" disabled />
        </el-form-item>
        <el-form-item label="护理级别">
          <el-select v-model="configForm.levelId" placeholder="请选择护理级别" @change="handleLevelChange">
            <el-option
              v-for="level in careLevels"
              :key="level.id"
              :label="level.name"
              :value="level.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="configForm.startDate"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="configForm.endDate"
            type="datetime"
            placeholder="选择到期时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="关联项目">
          <el-table :data="configForm.projects" border style="width: 100%">
            <el-table-column prop="name" label="项目名称" min-width="120" />
            <el-table-column prop="price" label="价格" min-width="120">
              <template #default="{ row }">
                ¥{{ row.price?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="executionCycle" label="执行周期" min-width="120" />
            <el-table-column prop="executionTimes" label="执行次数" min-width="120">
              <template #default="{ row }">
                {{ row.executionTimes }}次/{{ row.executionCycle }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '启用' ? 'success' : 'info'">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="configDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveConfig">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 配置项目数量对话框 -->
    <el-dialog
      v-model="quantityDialogVisible"
      title="配置项目数量"
      width="800px"
    >
      <el-form :model="quantityForm" label-width="100px">
        <el-form-item label="客户名字">
          <el-input v-model="quantityForm.customerName" disabled />
        </el-form-item>
        <el-form-item label="护理级别">
          <el-input v-model="quantityForm.careLevelName" disabled />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="quantityForm.startDate"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="quantityForm.endDate"
            type="datetime"
            placeholder="选择到期时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="项目列表">
          <el-table :data="quantityForm.projects" border style="width: 100%">
            <el-table-column prop="name" label="项目名称" min-width="120" />
            <el-table-column prop="price" label="价格" min-width="120">
              <template #default="{ row }">
                ¥{{ row.price?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="executionCycle" label="执行周期" min-width="120" />
            <el-table-column prop="executionTimes" label="执行次数" min-width="120">
              <template #default="{ row }">
                {{ row.executionTimes }}次/{{ row.executionCycle }}
              </template>
            </el-table-column>
            <el-table-column label="配置数量" min-width="150">
              <template #default="{ row }">
                <el-input-number 
                  v-model="row.quantity" 
                  :min="0" 
                  :max="999"
                  @change="handleQuantityChange(row)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="quantityDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveQuantities">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 移除护理级别对话框 -->
    <el-dialog
      v-model="removeLevelDialogVisible"
      title="移除护理级别"
      width="400px"
    >
      <div>
        <p>确定要移除该客户的护理级别吗？</p>
        <p class="warning-text">移除后将清空该客户的所有护理项目配置，请谨慎操作！</p>
        <div class="customer-info">
          <p><strong>客户名字：</strong>{{ currentRow?.customerName }}</p>
          <p><strong>当前护理级别：</strong>{{ currentRow?.careLevelName }}</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="removeLevelDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmRemoveLevel">确认移除</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  listCustomer, 
  type Customer, 
  listAssociatedProjectsApi, 
  listCareLevelApi, 
  updateCustomerLevel, 
  type CustomerCareConfigDto,
  addProjectToDetail,
  type ApiResponse,
  type ClientProjectDetail,
  deleteLevel
} from '@/api/careconfig/index'

const loading = ref(false)
const searchForm = reactive({ name: '' })
const tableData = ref<Customer[]>([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

// 护理级别相关
const careLevels = ref<{ id: number; name: string }[]>([])

// 配置对话框相关
const configDialogVisible = ref(false)
const configForm = reactive({
  id: undefined as number | undefined,
  customerId: 0,
  customerName: '',
  levelId: undefined as number | undefined,
  careLevelName: '',
  startDate: '',
  endDate: '',
  projects: [] as any[]
})

// 项目数量配置相关
const quantityDialogVisible = ref(false)
const quantityForm = reactive({
  customerId: 0,
  customerName: '',
  levelId: undefined as number | undefined,
  careLevelName: '',
  startDate: '',
  endDate: '',
  projects: [] as any[]
})

const removeLevelDialogVisible = ref(false)
const currentRow = ref<any>(null)

const renewDialogVisible = ref(false)
const renewForm = ref({
  projectName: '',
  currentQuantity: 0,
  addQuantity: '',
  newEndDate: ''
})

function formatDate(dateStr: string) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchData = async () => {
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
      tableData.value = records
      pagination.total = total
      pagination.size = size
      pagination.current = current
      pagination.pages = pages
    } else {
      ElMessage.error(response.msg || '获取数据失败')
    }
  } catch (error) {
    console.error('Error fetching data:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const onSearch = () => {
  pagination.current = 1
  fetchData()
}

const onReset = () => {
  searchForm.name = ''
  pagination.current = 1
  fetchData()
}

// 打开配置对话框
const openConfigDialog = async (row: Customer) => {
  configForm.id = row.id || undefined
  configForm.customerId = row.customerId
  configForm.customerName = row.customerName
  configForm.levelId = row.levelId || undefined
  configForm.careLevelName = row.careLevelName || ''
  configForm.startDate = row.startDate || ''
  configForm.endDate = row.endDate || ''
  configForm.projects = []
  
  // 获取护理级别列表
  try {
    const response = await listCareLevelApi({signal:1})
    if (response.code === 200) {
      careLevels.value = response.result.list.map((item: any) => ({
        id: item.id,
        name: item.levelName
      }))
      // 如果已有护理级别，设置护理级别名称
      if (configForm.levelId) {
        const selectedLevel = careLevels.value.find(level => level.id === configForm.levelId)
        if (selectedLevel) {
          configForm.careLevelName = selectedLevel.name
        }
      }
    }
  } catch (error) {
    console.error('Error fetching care levels:', error)
    ElMessage.error('获取护理级别列表失败')
  }

  // 如果已有护理级别，获取关联项目
  if (configForm.levelId) {
    await handleLevelChange(configForm.levelId)
  }

  configDialogVisible.value = true
}

// 处理护理级别变更
const handleLevelChange = async (levelId: number) => {
  try {
    const response = await listAssociatedProjectsApi(levelId)
    if (response.code === 200) {
      // 只显示启用的项目
      configForm.projects = response.result.filter((project: any) => project.status === '启用')
      // 更新护理级别名称
      const selectedLevel = careLevels.value.find(level => level.id === levelId)
      if (selectedLevel) {
        configForm.careLevelName = selectedLevel.name
      }
    }
  } catch (error) {
    console.error('Error fetching associated projects:', error)
    ElMessage.error('获取关联项目失败')
  }
}

// 保存配置
const saveConfig = async () => {
  if (!configForm.levelId) {
    ElMessage.warning('请选择护理级别')
    return
  }
  if (!configForm.startDate) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!configForm.endDate) {
    ElMessage.warning('请选择到期时间')
    return
  }
  if (new Date(configForm.endDate) <= new Date(configForm.startDate)) {
    ElMessage.warning('到期时间必须晚于开始时间')
    return
  }

  try {
    const configData: CustomerCareConfigDto = {
      id: configForm.id,
      customerId: configForm.customerId,
      customerName: configForm.customerName,
      levelId: configForm.levelId,
      careLevelName: configForm.careLevelName,
      startDate: configForm.startDate,
      endDate: configForm.endDate
    }

    const response = await updateCustomerLevel(configData)
    if (response.code === 200) {
      ElMessage.success('保存成功')
      configDialogVisible.value = false
      fetchData() // 刷新列表
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    console.error('Error saving config:', error)
    ElMessage.error('保存失败')
  }
}

// 打开配置数量对话框
const openQuantityDialog = async (row: Customer) => {
  if (!row.levelId) {
    ElMessage.warning('请先配置护理级别')
    return
  }

  quantityForm.customerId = row.customerId
  quantityForm.customerName = row.customerName
  quantityForm.levelId = row.levelId
  quantityForm.careLevelName = row.careLevelName || ''
  quantityForm.startDate = row.startDate || ''
  quantityForm.endDate = row.endDate || ''
  quantityForm.projects = []

  // 获取关联项目
  try {
    const response = await listAssociatedProjectsApi(row.levelId)
    if (response.code === 200) {
      // 只显示启用的项目，并添加quantity字段
      quantityForm.projects = response.result
        .filter((project: any) => project.status === '启用')
        .map((project: any) => ({
          ...project,
          quantity: 0 // 初始化数量为0
        }))
    }
  } catch (error) {
    console.error('Error fetching associated projects:', error)
    ElMessage.error('获取关联项目失败')
  }

  quantityDialogVisible.value = true
}

// 处理数量变更
const handleQuantityChange = (row: any) => {
  // 可以在这里添加数量变更的验证逻辑
  console.log('Quantity changed for project:', row.name, 'New quantity:', row.quantity)
}

// 保存项目数量配置
const saveQuantities = async () => {
  if (!quantityForm.startDate) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!quantityForm.endDate) {
    ElMessage.warning('请选择到期时间')
    return
  }
  if (new Date(quantityForm.endDate) <= new Date(quantityForm.startDate)) {
    ElMessage.warning('到期时间必须晚于开始时间')
    return
  }

  // 过滤出有配置数量的项目
  const projectsToSave = quantityForm.projects.filter(project => project.quantity > 0)
  
  if (projectsToSave.length === 0) {
    ElMessage.warning('请至少配置一个项目的数量')
    return
  }

  try {
    // 批量保存项目配置
    const savePromises = projectsToSave.map(project => {
      if (!quantityForm.levelId) {
        throw new Error('护理级别ID不能为空')
      }
      const configData: ClientProjectDetail = {
        customerId: quantityForm.customerId,
        projectId: project.id,
        levelId: quantityForm.levelId,
        quantity: project.quantity,
        startDate: quantityForm.startDate,
        endDate: quantityForm.endDate
      }
      return addProjectToDetail(configData)
    })

    const results = await Promise.all(savePromises)
    const hasError = results.some((result: ApiResponse<any>) => result.code !== 200)

    if (!hasError) {
      ElMessage.success('保存成功')
      quantityDialogVisible.value = false
      fetchData() // 刷新列表
    } else {
      ElMessage.error('部分项目保存失败')
    }
  } catch (error) {
    console.error('Error saving quantities:', error)
    ElMessage.error('保存失败')
  }
}

function openRemoveLevelDialog(row: any) {
  currentRow.value = row
  removeLevelDialogVisible.value = true
}

async function confirmRemoveLevel() {
  if (!currentRow.value?.customerId) {
    ElMessage.error('客户ID缺失，无法移除护理级别')
    return
  }
  try {
    const response = await deleteLevel(currentRow.value.customerId)
    if (response.code === 200) {
      ElMessage.success('移除成功')
      removeLevelDialogVisible.value = false
      fetchData()
    } else {
      ElMessage.error(response.msg || '移除失败')
    }
  } catch (error) {
    console.error('Error removing care level:', error)
    ElMessage.error('移除失败')
  }
}

const handleRenew = (row) => {
  renewForm.value.projectName = row.projectName
  renewForm.value.currentQuantity = row.clientProjectDetail.quantity
  renewForm.value.addQuantity = ''
  renewForm.value.newEndDate = ''
  renewDialogVisible.value = true
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.carecustomer-container {
  padding: 20px;
  width: 100%;
}
.search-card {
  margin-bottom: 20px;
}
.table-card {
  margin-bottom: 20px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
.warning-text {
  color: #f56c6c;
  margin: 10px 0;
}
.customer-info {
  margin-top: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}
.customer-info p {
  margin: 4px 0;
}
</style>
