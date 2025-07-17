<template>
  <div class="foodconfig-container">
    <!-- 查询与操作栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="客户姓名">
          <el-input v-model="searchForm.name" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button type="default" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 客户信息列表 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border 
        style="width: 100%"
      >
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
        <el-table-column prop="currentCycleName" label="当前膳食周期" min-width="120">
          <template #default="{ row }">
           {{ row.currentCycleName ? `${row.currentCycleName}(${row.currentCycleType})` : '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="特殊需求" min-width="100" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditCycle(row)">修改</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <el-pagination
        style="margin-top: 16px; text-align: right;"
        background
        layout="prev, pager, next, jumper, total"
        :current-page="pagination.current"
        :page-size="pagination.size"
        :total="pagination.total"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 修改膳食周期弹窗 -->
    <el-dialog v-model="editDialogVisible" title="修改膳食周期" width="400px" destroy-on-close>
      <el-form>
        <el-form-item label="膳食周期">
          <el-select v-model="editCycleId" placeholder="请选择周期">
            <el-option v-for="cycle in cycles" :key="cycle.id" :label="cycle.cycleName+'('+cycle.cycleType+')'" :value="cycle.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCycle">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

// 客户表格数据
const loading = ref(false)
const tableData = ref<any[]>([])

// 膳食周期列表
const cycles = ref<any[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 搜索表单
const searchForm = reactive({
  name: ''
})

// 修改周期弹窗
const editDialogVisible = ref(false)
const editRow = ref<any>(null)
const editCycleId = ref<number | string>('')

// 获取膳食周期列表
const getCycles = async () => {
  try {
    const res = await request.get('/foodservice/cycle-list')
    if (res.code === 200 && Array.isArray(res.result)) {
      cycles.value = res.result
    }
  } catch (error) {
    ElMessage.error('获取膳食周期失败')
  }
}

// 获取客户列表（新接口，带搜索）
const getTableData = async () => {
  loading.value = true
  try {
    const res = await request.get('/foodservice/manager-query-customers-with-cycle', {
      params: {
        page: pagination.current,
        size: pagination.size,
        customerName: searchForm.name || undefined
      }
    })
    if (res.code === 200 && Array.isArray(res.result)) {
      tableData.value = res.result.map((item: any) => ({
        id: item.id,
        customerName: item.name,
        phone: item.phone,
        age: item.age,
        status: item.status,
        caregiverId: item.caregiverId,
        managerName: item.caregiverName,
        isCare: item.isCare,
        bedId: item.bedId,
        selectedCycleId: item.cycleId || '',
        currentCycleName: item.cycleName || '',
        currentCycleType: item.cycleType || '',
        // 兼容特殊需求字段
        remark: item.remark|| ''
      }))
      pagination.total = res.result.length // 如有分页字段可替换
    }
  } catch (error) {
    ElMessage.error('获取客户信息失败')
  } finally {
    loading.value = false
  }
}

// 打开修改周期弹窗
const openEditCycle = (row: any) => {
  editRow.value = row
  // 只有当周期名称不为空时才设置当前周期ID，否则设置为空
  editCycleId.value = row.currentCycleName ? (row.selectedCycleId || '') : ''
  editDialogVisible.value = true
}

// 保存周期
const saveCycle = async () => {
  if (!editRow.value) return
  try {
    const res = await request.post('/foodservice/assign-cycle', null, {
      params: { customerId: editRow.value.id, cycleId: editCycleId.value }
    })
    if (res.code === 200) {
      ElMessage.success('膳食周期配置成功')
      editDialogVisible.value = false
      getTableData()
    } else {
      ElMessage.error(res.message || '配置失败')
    }
  } catch (error) {
    ElMessage.error('配置失败')
  }
}

// 搜索事件
const handleSearch = () => {
  pagination.current = 1
  getTableData()
}

// 重置事件
const handleReset = () => {
  searchForm.name = ''
  pagination.current = 1
  getTableData()
}

// 分页
const handlePageChange = (val: number) => {
  pagination.current = val
  getTableData()
}

onMounted(async () => {
  await getCycles()
  await getTableData()
})
</script>

<style scoped>
.foodconfig-container {
  padding: 24px;
  width: 100%;
  margin: 0 auto;
}
.search-card {
  margin-bottom: 20px;
}
.table-card {
  margin-bottom: 20px;
}
</style>
