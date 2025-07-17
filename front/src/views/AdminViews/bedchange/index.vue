<template>
  <div class="bedchange-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="searchForm.name" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="客户姓名"  />
        <el-table-column prop="buildingName" label="楼栋"  />
        <el-table-column prop="floorName" label="楼层"  />
        <el-table-column prop="roomName" label="房间号"  />
        <el-table-column prop="bedName" label="床位号" />
        <el-table-column prop="status" label="状态" >
          <template #default="{ row }">
            <el-tag 
              :type="getStatusTagType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作"  fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              @click="openEditDialog(row)"
            >
              修改床位
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.currentPage" :page-size="pagination.pageSize" :total="pagination.total"
        @current-change="handleCurrentChange" />
    </el-card>

    <!-- 修改床位弹窗 -->
    <el-dialog 
      title="修改床位" 
      v-model="editDialogVisible" 
      width="500px"
      :before-close="handleCloseDialog"
    >
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="客户姓名">
          <el-input v-model="editForm.name" disabled />
        </el-form-item>
        <el-form-item label="当前楼栋">
          <el-input :value="editForm.buildingName" disabled />
        </el-form-item>
        <el-form-item label="当前楼层">
          <el-input :value="editForm.floorName" disabled />
        </el-form-item>
        <el-form-item label="当前房间">
          <el-input :value="editForm.roomName" disabled />
        </el-form-item>
        <el-form-item label="当前床位">
          <el-input :value="editForm.bedName" disabled />
        </el-form-item>
        <el-form-item label="新楼栋">
          <el-select v-model="editForm.buildingId" @change="handleBuildingChange">
            <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新楼层">
          <el-select v-model="editForm.floorId" @change="handleFloorChange" :disabled="!editForm.buildingId">
            <el-option v-for="f in floors" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新房间">
          <el-select v-model="editForm.roomId" @change="handleRoomChange" :disabled="!editForm.floorId">
            <el-option v-for="r in rooms" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新床位">
          <el-select v-model="editForm.newBedId" :disabled="!editForm.roomId">
            <el-option v-for="bed in beds" :key="bed.id" :label="bed.name" :value="bed.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseDialog">取消</el-button>
          <el-button type="primary" @click="submitEditForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { getBuildingsApi, getFloorsApi, getRoomsApi, getBedsApi, listCustomerApi } from '@/api/customer/checkin'
import { bedChangeApi, bedChangeLaterApi } from '@/api/bed/bed'

const loading = ref(false)
const searchForm = reactive({ name: '' })
const tableData = ref<any[]>([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const editDialogVisible = ref(false)
const editForm = reactive<any>({
  id: undefined,
  name: '',
  buildingId: undefined,
  buildingName: '',
  floorId: undefined,
  floorName: '',
  roomId: undefined,
  roomName: '',
  bedId: undefined,
  bedName: ''
})

const buildings = ref<any[]>([])
const floors = ref<any[]>([])
const rooms = ref<any[]>([])
const beds = ref<any[]>([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listCustomerApi({ 
      name: searchForm.name, 
      signal: 1,
      page: pagination.currentPage,
      size: pagination.pageSize
    })
    if (res.code === 200 && res.result && Array.isArray(res.result.list)) {
      console.log('原始数据', res.result.list)
      tableData.value = res.result.list.map((item: any) => ({
        ...item,
        ...item.customer,
        bedName: item.bedNumber,
        roomName: item.roomName,
        buildingName: item.buildingName,
        floorName: item.floorName,
        buildingId: item.buildingId,
        floorId: item.floorId,
        roomId: item.roomId,
        bedId: item.customer.bedId
      }))
      pagination.total = res.result.total || 0
    }
  } catch (error) {
    console.error('Error fetching data:', error)
  } finally {
    loading.value = false
  }
}

const onReset = () => {
  searchForm.name = ''
  pagination.currentPage = 1
  fetchData()
}

const openEditDialog = (row: any) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.buildingId = row.buildingId
  editForm.buildingName = row.buildingName
  editForm.floorId = row.floorId
  editForm.floorName = row.floorName
  editForm.roomId = row.roomId
  editForm.roomName = row.roomName
  editForm.bedId = row.bedId         // 原床位ID
  editForm.bedName = row.bedName
  editForm.newBedId = undefined      // 新床位ID，初始为空
  editDialogVisible.value = true
  fetchBuildings().then(() => {
    if (editForm.buildingId) handleBuildingChange(editForm.buildingId)
    if (editForm.floorId) handleFloorChange(editForm.floorId)
    if (editForm.roomId) handleRoomChange(editForm.roomId)
  })
}

const handleCloseDialog = () => {
  editDialogVisible.value = false
}

const fetchBuildings = async () => {
  const res = await getBuildingsApi()
  if (res.code === 200 && res.result) buildings.value = res.result
}
const handleBuildingChange = async (buildingId: number) => {
  const res = await getFloorsApi(buildingId)
  if (res.code === 200 && res.result) floors.value = res.result
}
const handleFloorChange = async (floorId: number) => {
  const res = await getRoomsApi(floorId)
  if (res.code === 200 && res.result) rooms.value = res.result
}
const handleRoomChange = async (roomId: number) => {
  const res = await getBedsApi(roomId)
  if (res.code === 200 && res.result) beds.value = res.result
}

const submitEditForm = async () => {
  console.log('submitEditForm called', JSON.parse(JSON.stringify(editForm)))
  if (!editForm.bedId || !editForm.id) {
    console.warn('缺少原床位ID或客户ID', editForm.bedId, editForm.id)
    return
  }
  if (!editForm.newBedId) {
    console.warn('新床位ID未选择', editForm.newBedId)
    return
  }
  // 先发第一个请求
  const res1 = await bedChangeApi({
    bedId: editForm.bedId,
    newBedId: editForm.newBedId,
    customerId: editForm.id
  })
  console.log('bedChangeApi result', res1)
  if (res1.code === 200) {
    // 第一个成功后发第二个
    const res2 = await bedChangeLaterApi({
      bedId: editForm.bedId,
      newBedId: editForm.newBedId,
      customerId: editForm.id
    })
    console.log('bedChangeLaterApi result', res2)
    if (res2.code === 200) {
      editDialogVisible.value = false
      fetchData()
    }
  }
}

// 分页大小改变
const handleSizeChange = (val: number) => {
  pagination.pageSize = val
  pagination.currentPage = 1
  fetchData()
}

// 页码改变
const handleCurrentChange = (val: number) => {
  pagination.currentPage = val
  fetchData()
}

// 辅助函数：根据用户状态返回 ElTag 颜色
const getStatusTagType = (status: string): 'success' | 'primary' | 'warning' | 'info' | 'danger' => {
  switch (status) {
    case '在住':
      return 'success';
    case '预登记':
      return 'warning';
    case '外出':
      return 'primary';
    case '暂时退住':
      return 'info';
    case '死亡退住':
      return 'danger';
    case '已退房':
      return 'info';
    case '已注销':
      return 'danger';
    case '住院':
      return 'primary';
    default:
      return 'info';
  }
};

fetchData()
</script>

<style scoped lang="scss">
.bedchange-container {
  padding: 20px;
  width: 100%;

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }

    :deep(.el-button--link) {
      padding: 4px 8px;
      font-size: 14px;
      
      &.el-button--primary {
        color: var(--el-color-primary);
        
        &:hover {
          color: var(--el-color-primary-light-3);
        }
      }
      
      &.el-button--danger {
        color: var(--el-color-danger);
        
        &:hover {
          color: var(--el-color-danger-light-3);
        }
      }
    }
  }
}
</style>