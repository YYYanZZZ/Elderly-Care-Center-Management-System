<template>
  <div class="carelevel-container">
    <!-- 查询与操作栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="护理级别名称">
          <el-input v-model="searchForm.name" placeholder="请输入护理级别名称" clearable />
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
          <el-button type="success" @click="openAddDialog">新增护理级别</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 护理级别列表 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%; table-layout: fixed;">
        <el-table-column prop="levelName" label="护理级别名称" />
        <el-table-column prop="status" label="状态" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'info'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditDialog(row)">修改状态</el-button>
            <el-button type="warning" size="small" @click="openConfigDialog(row)">护理项目配置</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.page" :page-size="pagination.size" :total="pagination.total"
        @current-change="handleCurrentChange" />
    </el-card>

    <!-- 新增护理级别弹窗 -->
    <el-dialog title="新增护理级别" v-model="addDialogVisible" width="400px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="级别名称">
          <el-input v-model="addForm.levelName" placeholder="请输入级别名称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addForm.status" placeholder="请选择状态">
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onAdd">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改护理级别弹窗 -->
    <el-dialog title="修改护理级别状态" v-model="editDialogVisible" width="400px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="级别名称">
          <el-input v-model="editForm.levelName" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态">
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 护理项目配置弹窗 -->
    <el-dialog title="护理项目配置" v-model="configDialogVisible" width="700px">
      <el-row gutter="20">
        <el-col :span="11">
          <div class="config-title">已关联护理项目</div>
          <el-table :data="relatedProjects" height="300" border>
            <el-table-column prop="name" label="项目名称" />
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button type="danger" size="small" @click="onRemoveProject(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
        <el-col :span="2" class="config-center">
          <el-icon>
            <ArrowRight />
          </el-icon>
        </el-col>
        <el-col :span="11">
          <div class="config-title">可添加护理项目</div>
          <el-table :data="availableProjects" height="300" border @selection-change="onSelectProjects">
            <el-table-column type="selection" width="40" />
            <el-table-column prop="name" label="项目名称" />
          </el-table>
          <el-button type="primary" size="small" style="margin-top: 10px;" @click="onAddProjects">添加到当前级别</el-button>
        </el-col>
      </el-row>
      <template #footer>
        <el-button @click="configDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import { listCareLevelApi, updateCareLevelApi, addCareLevelApi, listAssociatedProjectsApi, listAvailableProjectsApi, addAvailableProjectsApi, removeProjectFromLevelApi } from '@/api/carelevel'

const searchForm = reactive({ name: '', status: '' })
const tableData = ref<any[]>([])
const addDialogVisible = ref(false)
const addForm = reactive({ levelName: '', status: '启用' })
const editDialogVisible = ref(false)
const editForm = reactive({ levelName: '', status: '启用' })
const configDialogVisible = ref(false)
const relatedProjects = ref<any[]>([])
const availableProjects = ref<any[]>([])
const selectedProjects = ref<any[]>([])
const pagination = reactive({ page: 1 as number, size: 10 as number, total: 0 })
const currentLevelId = ref<number | null>(null)
const loading = ref(false)

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: Number(pagination.page),
      size: Number(pagination.size),
      status: searchForm.status,
      levelName: searchForm.name
    }
    const res = await listCareLevelApi(params)
    const data = res.data || res // 兼容axios和mock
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

// 分页切换
const handleCurrentChange = (val: number) => {
  pagination.page = val
  fetchData()
}

const openAddDialog = () => { addDialogVisible.value = true }
const onAdd = async () => {
  if (!addForm.levelName || !addForm.status) return
  const res = await addCareLevelApi({ levelName: addForm.levelName, status: addForm.status })
  const data = res.data || res
  if (data.code === 200) {
    addDialogVisible.value = false
    addForm.levelName = ''
    addForm.status = '启用'
    fetchData()
  }
}
const openEditDialog = (row: any) => {
  editForm.levelName = row.levelName
  editForm.status = row.status
  editDialogVisible.value = true
}
const onEdit = async () => {
  if (!editForm.levelName || !editForm.status) return
  const row = tableData.value.find(item => item.levelName === editForm.levelName)
  if (!row) return
  const res = await updateCareLevelApi({ id: row.id, status: editForm.status })
  const data = res.data || res
  if (data.code === 200) {
    editDialogVisible.value = false
    searchForm.status = ''
    pagination.page = 1
    fetchData()
  }
}
const openConfigDialog = async (row: any) => {
  currentLevelId.value = Number(row.id)
  // 查询已关联护理项目
  const [associatedRes, availableRes] = await Promise.all([
    listAssociatedProjectsApi(currentLevelId.value),
    listAvailableProjectsApi(currentLevelId.value, 1)
  ])
  const associatedData = associatedRes.data || associatedRes
  if (associatedData.code === 200 && Array.isArray(associatedData.result)) {
    relatedProjects.value = associatedData.result
  } else if (Array.isArray(associatedData)) {
    relatedProjects.value = associatedData
  } else {
    relatedProjects.value = []
  }
  const availableData = availableRes.data || availableRes
  if (availableData.code === 200 && Array.isArray(availableData.result)) {
    availableProjects.value = availableData.result
  } else if (Array.isArray(availableData)) {
    availableProjects.value = availableData
  } else {
    availableProjects.value = []
  }
  configDialogVisible.value = true
}
const onRemoveProject = async (project: any) => {
  if (!currentLevelId.value) return
  await removeProjectFromLevelApi(currentLevelId.value, project.id)
  // 重新加载数据
  const [associatedRes, availableRes] = await Promise.all([
    listAssociatedProjectsApi(currentLevelId.value),
    listAvailableProjectsApi(currentLevelId.value, 1)
  ])
  const associatedData = associatedRes.data || associatedRes
  if (associatedData.code === 200 && Array.isArray(associatedData.result)) {
    relatedProjects.value = associatedData.result
  } else if (Array.isArray(associatedData)) {
    relatedProjects.value = associatedData
  } else {
    relatedProjects.value = []
  }
  const availableData = availableRes.data || availableRes
  if (availableData.code === 200 && Array.isArray(availableData.result)) {
    availableProjects.value = availableData.result
  } else if (Array.isArray(availableData)) {
    availableProjects.value = availableData
  } else {
    availableProjects.value = []
  }
}
const onSelectProjects = (rows: any[]) => { selectedProjects.value = rows }
const onAddProjects = async () => {
  if (!currentLevelId.value || selectedProjects.value.length === 0) return
  for (const project of selectedProjects.value) {
    await addAvailableProjectsApi(currentLevelId.value, project.id)
  }
  // 重新加载数据
  const [associatedRes, availableRes] = await Promise.all([
    listAssociatedProjectsApi(currentLevelId.value),
    listAvailableProjectsApi(currentLevelId.value)
  ])
  const associatedData = associatedRes.data || associatedRes
  if (associatedData.code === 200 && Array.isArray(associatedData.result)) {
    relatedProjects.value = associatedData.result
  } else if (Array.isArray(associatedData)) {
    relatedProjects.value = associatedData
  } else {
    relatedProjects.value = []
  }
  const availableData = availableRes.data || availableRes
  if (availableData.code === 200 && Array.isArray(availableData.result)) {
    availableProjects.value = availableData.result
  } else if (Array.isArray(availableData)) {
    availableProjects.value = availableData
  } else {
    availableProjects.value = []
  }
  selectedProjects.value = []
}

fetchData()
</script>

<style scoped>
.carelevel-container {
 padding: 20px;
  width: 100%;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.config-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.config-center {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
</style>
