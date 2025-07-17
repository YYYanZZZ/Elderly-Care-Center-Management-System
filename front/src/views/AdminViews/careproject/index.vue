<template>
  <div class="careproject-container">
    <!-- 查询与操作栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.name" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" style="width: 120px;" clearable>
            <el-option label="全部" value="" />
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button type="default" @click="onReset">重置</el-button>
          <el-button type="success" @click="openAddDialog">新增护理项目</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 护理项目列表 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'info'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executionCycle" label="执行周期" width="120" />
        <el-table-column prop="executionTimes" label="执行次数" width="100" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 16px; text-align: right;"
        background
        layout="prev, pager, next, jumper, total"
        :current-page="pagination.page"
        :page-size="pagination.size"
        :total="pagination.total"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <!-- 新增/编辑护理项目弹窗 -->
    <el-dialog :title="editDialogVisible ? '编辑护理项目' : '新增护理项目'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="项目名称">
          <el-input v-model="form.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="form.price" placeholder="请输入价格" type="number" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行周期">
          <el-select v-model="form.executionCycle" placeholder="请选择执行周期">
            <el-option label="每周" value="每周" />
            <el-option label="每天" value="每天" />
            <el-option label="每小时" value="每小时" />
            <el-option label="每月" value="每月" />
            <el-option label="每两小时" value="每两小时" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行次数">
          <el-input v-model="form.executionTimes" placeholder="请输入执行次数" type="number" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { listCareProjectApi, updateCareProjectApi, deleteCareProjectApi, addCareProjectApi } from '@/api/careproject'

const loading = ref(false)
const searchForm = reactive({ name: '', status: '' })
const tableData = ref<any[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const editDialogVisible = ref(false)
const form = reactive({ id: undefined, name: '', price: '', status: '启用', executionCycle: '', executionTimes: '' })

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      status: searchForm.status,
      projectName: searchForm.name
    }
    const res = await listCareProjectApi(params)
    const data = res.data || res
    if (data.code === 200 && data.result && Array.isArray(data.result.list)) {
      tableData.value = data.result.list
      pagination.total = data.result.total || 0
    }
  } catch (error) {
    console.error('Error fetching data:', error)
  } finally {
    loading.value = false
  }
}

const onSearch = () => {
  pagination.page = 1
  fetchData()
}
const onReset = () => {
  searchForm.name = ''
  searchForm.status = ''
  pagination.page = 1
  fetchData()
}
const openAddDialog = () => {
  dialogVisible.value = true
  editDialogVisible.value = false
  Object.assign(form, { id: undefined, name: '', price: '', status: '启用', executionCycle: '', executionTimes: '' })
}
const openEditDialog = (row: any) => {
  dialogVisible.value = true
  editDialogVisible.value = true
  Object.assign(form, row)
}
const onSave = async () => {
  if (!form.name || !form.price || !form.status) return
  if (editDialogVisible.value && form.id !== undefined) {
    const payload = {
      id: form.id,
      name: form.name,
      price: Number(form.price),
      executionCycle: form.executionCycle,
      executionTimes: String(form.executionTimes),
      status: form.status
    }
    console.log('updateCareProjectApi payload', JSON.stringify(payload, null, 2))
    const res = await updateCareProjectApi(payload)
    const data = res.data || res
    if (data.code === 200) {
      dialogVisible.value = false
      fetchData()
    }
  } else {
    const payload = {
      name: form.name,
      price: Number(form.price),
      executionCycle: form.executionCycle,
      executionTimes: String(form.executionTimes),
      status: form.status
    }
    console.log('addCareProjectApi payload', JSON.stringify(payload, null, 2))
    const res = await addCareProjectApi(payload)
    const data = res.data || res
    if (data.code === 200) {
      dialogVisible.value = false
      fetchData()
    }
  }
}
const onDelete = async (row: any) => {
  if (!row.id) return
  await deleteCareProjectApi(row.id)
  fetchData()
}
const handleCurrentChange = (val: number) => {
  pagination.page = val
  fetchData()
}

fetchData()
</script>

<style scoped>
.careproject-container {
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
