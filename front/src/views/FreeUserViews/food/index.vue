<template>
  <div class="app-container">
    <!-- 客户信息列表 -->
    <el-card class="table-wrapper">
      <template #header>
        <div class="card-header">
          <span>膳食管理</span>
          <div style="display: inline-flex; align-items: center; margin-left: 20px;">
            <el-input v-model="searchName" placeholder="请输入客户姓名" style="width: 200px;" clearable @keyup.enter="handleSearch" />
            <el-button type="primary" style="margin-left: 8px;" @click="handleSearch">搜索</el-button>
            <el-button style="margin-left: 4px;" @click="handleReset">重置</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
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
  
            {{ row.currentCycleName ? `${row.currentCycleName}(${row.currentCycyeType})` : '未分配' }}
          </template>
        </el-table-column>
        <el-table-column label="特殊需求" min-width="100" prop="remark">
          <template #default="{ row }">
            {{ row.remark || '无' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openSpecialNeed(row)">提交需求</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange" @current-change="handlePageChange" />
      </div>
    </el-card>

    <!-- 提交特殊需求弹窗 -->
    <el-dialog v-model="specialNeedDialogVisible" title="提交特殊需求" width="500px" destroy-on-close>
      <el-form :model="specialNeedForm" label-width="100px">
        <el-form-item label="客户姓名">
          <el-input v-model="specialNeedForm.customerName" disabled />
        </el-form-item>
        <el-form-item label="特殊需求" required>
          <el-input 
            v-model="specialNeedForm.remark" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入客户的特殊膳食需求，如过敏、忌口、偏好等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="specialNeedDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSpecialNeed" :loading="submitting">提交</el-button>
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

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 搜索
const searchName = ref('')

// 特殊需求弹窗
const specialNeedDialogVisible = ref(false)
const submitting = ref(false)
const specialNeedForm = reactive({
  customerId: '',
  customerName: '',
  remark: ''
})

// 获取客户列表（健康管家视角）
const getTableData = async () => {
  loading.value = true
  try {
    const res = await request.get('/foodservice/caregiver-query-customers', {
      params: {
        page: pagination.current,
        size: pagination.size,
        customerName: searchName.value || undefined
      }
    })
    // 适配新结构
    if (res.code === 200 && res.result && Array.isArray(res.result.list)) {
      tableData.value = res.result.list.map((item: any) => {
        const c = item.customer || {}
        return {
          customerId: c.id,
          customerName: c.name,
          phone: c.phone,
          age: c.age,
          status: c.status,
          caregiverId: c.caregiverId,
          managerName: c.caregiverName,
          isCare: c.isCare,
          bedId: c.bedId,
          selectedCycleId: c.cycleId || item.cycleId || '',
          currentCycleName: c.cycleName || item.cycleName || '',
          currentCycyeType: c.cycleType || item.cycleType || '',
          remark: c.remark || item.remark || ''
        }
       
      })
      pagination.total = res.result.total || 0
      pagination.current = res.result.current || 1
      pagination.size = res.result.size || 10
    } else {
      ElMessage.error(res.msg || '获取客户信息失败')
    }
  } catch (error) {
    ElMessage.error('获取客户信息失败')
  } finally {
    loading.value = false
  }
}

// 打开提交特殊需求弹窗
const openSpecialNeed = (row: any) => {
  specialNeedForm.customerId = row.customerId
  console.log(row.customerId)
  specialNeedForm.customerName = row.customerName
  specialNeedForm.remark = row.remark || ''
  specialNeedDialogVisible.value = true
}

// 提交特殊需求
const submitSpecialNeed = async () => {
  if (!specialNeedForm.remark.trim()) {
    ElMessage.warning('请输入特殊需求')
    return
  }
  
  submitting.value = true
  try {
    const res = await request.get('/foodservice/update-remark', {
      params: {
        
      
      customerId: specialNeedForm.customerId,
      remark: specialNeedForm.remark.trim()
      }
    })
  
    if (res.code === 200) {
      ElMessage.success('特殊需求提交成功')
      specialNeedDialogVisible.value = false
      getTableData()
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (error) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

// 搜索事件
const handleSearch = () => {
  pagination.current = 1
  getTableData()
}

// 重置事件
const handleReset = () => {
  searchName.value = ''
  pagination.current = 1
  getTableData()
}

// 分页
const handleSizeChange = (val: number) => {
  pagination.size = val
  pagination.current = 1
  getTableData()
}

const handlePageChange = (val: number) => {
  pagination.current = val
  getTableData()
}

onMounted(async () => {
  await getTableData()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
   width: 100%;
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
</style>
