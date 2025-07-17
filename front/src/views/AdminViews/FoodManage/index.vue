<template>
  <div class="foodmanage-container">
    <!-- 查询与操作栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="菜品名称">
          <el-input v-model="searchForm.foodName" placeholder="请输入菜品名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button type="default" @click="handleReset">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增菜品</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 菜品信息列表 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="foodName" label="菜品名称" min-width="200" />
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑菜品弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑菜品' : '新增菜品'" 
      width="400px" 
      destroy-on-close
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="菜品名称" prop="foodName">
          <el-input v-model="formData.foodName" placeholder="请输入菜品名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'

// 菜品表格数据
const loading = ref(false)
const tableData = ref<any[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 搜索表单
const searchForm = reactive({
  foodName: ''
})

// 弹窗控制
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

// 表单数据
const formData = reactive({
  id: '',
  foodName: ''
})

// 表单验证规则
const formRules: FormRules = {
  foodName: [
    { required: true, message: '请输入菜品名称', trigger: 'blur' }
  ]
}

// 获取菜品列表
const getTableData = async () => {
  loading.value = true
  try {
    const res = await request.get('/foodservice/dishes', {
      params: {
        page: pagination.current,
        size: pagination.size,
        foodName: searchForm.foodName || undefined
      }
    })
    if (res.code === 200) {
      tableData.value = res.result.list || []
      pagination.total = res.result.total || 0
      pagination.current = res.result.current || 1
    }
  } catch (error) {
    ElMessage.error('获取菜品信息失败')
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗
const openAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 打开编辑弹窗
const openEditDialog = (row: any) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: '',
    foodName: ''
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const url = isEdit.value ? '/foodservice/updatedish' : '/foodservice/adddish'
        let res
        if (isEdit.value) {
          res = await request.post(url, null, {
            params: { 
              foodName: formData.foodName,
              id: formData.id
            }
          })
        } else {
          res = await request.post(url, null, {
            params: { foodName: formData.foodName }
          })
        }
        
        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          getTableData()
        } else {
          ElMessage.error(res.message || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

// 删除菜品
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个菜品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await request.delete(`/foodservice/deletefood`,{
        params: {
            id: row.id,
        }
    })
    if (res.code === 200) {
      ElMessage.success('删除成功')
      getTableData()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 搜索事件
const handleSearch = () => {
  pagination.current = 1
  getTableData()
}

// 重置事件
const handleReset = () => {
  searchForm.foodName = ''
  pagination.current = 1
  getTableData()
}

// 分页
const handlePageChange = (val: number) => {
  pagination.current = val
  getTableData()
}

onMounted(() => {
  getTableData()
})
</script>

<style scoped>
.foodmanage-container {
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
