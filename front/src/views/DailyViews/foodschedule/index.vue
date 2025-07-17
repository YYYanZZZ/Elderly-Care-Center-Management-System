<template>
  <div class="foodschedule-container">
    <!-- 左侧：膳食周期列表 -->
    <div class="cycle-list-panel">
      <div class="cycle-list-header">
        <span>膳食周期</span>
        <el-button type="primary" size="small" @click="showAddCycle = true">新增周期</el-button>
      </div>
      <el-scrollbar class="cycle-list-scroll">
        <el-menu :default-active="selectedCycleId !== null ? String(selectedCycleId) : undefined" class="cycle-list-menu" @select="handleSelectCycle">
          <el-menu-item v-for="cycle in cycles" :key="cycle.id" :index="String(cycle.id)">
            <span>{{ cycle.cycleName+'('+cycle.cycleType+')' }}</span>
 
  <el-icon class="delete-icon" @click.stop="deleteCycle(cycle.id)"><Delete /></el-icon>

          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </div>

    <!-- 右侧：周期详情 -->
    <div class="cycle-detail-panel">
      <div class="cycle-header-bar">
        <el-dropdown>
          <span class="cycle-title">
            {{ currentCycle?.cycleName }}<template v-if="currentCycle?.cycleType">（{{ currentCycle.cycleType }}）</template>
            <template v-else>请选择周期</template>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="cycle in cycles" :key="cycle.id" @click="handleSelectCycle(String(cycle.id))">
                {{ cycle.cycleName }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <span class="cycle-date">{{ formatDate(currentCycle?.startDate) }}--{{ formatDate(currentCycle?.endDate) }}</span>

      </div>

      <!-- 周期内容表格 -->
      <el-table :data="tableData" border stripe class="cycle-main-table">
        <el-table-column prop="weekDay" label="周期日期" width="90">
          <template #default="scope">{{ weekDayName(scope.row.weekDay) }}</template>
        </el-table-column>
        <el-table-column prop="breakfastList" label="早上">
          <template #default="scope">
            <template v-if="scope.row.breakfastList.length">
              <el-tag
                v-for="(dish, idx) in scope.row.breakfastList"
                :key="dish + idx"
                type="success"
                size="small"
                style="margin-right: 4px; margin-bottom: 2px;"
              >{{ dish }}</el-tag>
            </template>
            <el-tag v-else type="info" size="small">无</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lunchList" label="中午">
          <template #default="scope">
            <template v-if="scope.row.lunchList.length">
              <el-tag
                v-for="(dish, idx) in scope.row.lunchList"
                :key="dish + idx"
                type="warning"
                size="small"
                style="margin-right: 4px; margin-bottom: 2px;"
              >{{ dish }}</el-tag>
            </template>
            <el-tag v-else type="info" size="small">无</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dinnerList" label="晚上">
          <template #default="scope">
            <template v-if="scope.row.dinnerList.length">
              <el-tag
                v-for="(dish, idx) in scope.row.dinnerList"
                :key="dish + idx"
                type="primary"
                size="small"
                style="margin-right: 4px; margin-bottom: 2px;"
              >{{ dish }}</el-tag>
            </template>
            <el-tag v-else type="info" size="small">无</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" width="100" />
        <el-table-column label="操作" width="140">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增周期弹窗 -->
    <el-dialog v-model="showAddCycle" title="新增膳食周期" width="400px">
      <el-form :model="addCycleForm" label-width="80px">
        <el-form-item label="周期名称">
          <el-input v-model="addCycleForm.cycleName" />
        </el-form-item>
        <el-form-item label="类型">
          <el-input v-model="addCycleForm.cycleType" placeholder="如低油低盐" />
        </el-form-item>
        <el-form-item label="起始日期">
          <el-date-picker v-model="addCycleForm.startDate" type="date" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="addCycleForm.endDate" type="date" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddCycle = false">取消</el-button>
        <el-button type="primary" @click="addCycle">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <edit-meal-dialog v-model="editDialogVisible" :day-detail="editDayDetail" :cycle="currentCycle" @refresh="onEditDialogRefresh" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import EditMealDialog from './EditMealDialog.vue'
const weekOrder = ['周一','周二','周三','周四','周五','周六','周日']
function formatDate(dateStr: string | undefined, withTime = false) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return dateStr
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  if (withTime) {
    const h = String(d.getHours()).padStart(2, '0')
    const min = String(d.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${day} ${h}:${min}`
  }
  return `${y}-${m}-${day}`
}

interface Cycle {
  id: number
  cycleName: string
  cycleType: string
  startDate: string
  endDate: string
  status: string
  createTime: string
  updateTime: string
}

const cycles = ref<Cycle[]>([])
const selectedCycleId = ref<number | null>(null)
const showAddCycle = ref(false)
const addCycleForm = ref({ cycleName: '', cycleType: '', startDate: '', endDate: '' })
const editDialogVisible = ref(false)
const editDayDetail = ref<any>(null)
const currentCycleDetails = ref<any[]>([])

async function fetchCycles() {
  try {
    const res = await request.get('/foodservice/cycle-list')
    let list = res?.result || []
    if (res && res.code === 200 && Array.isArray(list)) {
      cycles.value = list
      if (cycles.value.length > 0) {
        selectedCycleId.value = cycles.value[0].id
        fetchCycleDetails(cycles.value[0].id)
      } else {
        selectedCycleId.value = null
        currentCycleDetails.value = []
      }
    } else {
      cycles.value = []
      selectedCycleId.value = null
      currentCycleDetails.value = []
    }
  } catch (e) {
    cycles.value = []
    selectedCycleId.value = null
    currentCycleDetails.value = []
    ElMessage.error('获取周期列表失败')
  }
}

async function fetchCycleDetails(cycleId: number) {
  try {
    const res = await request.get('/foodservice/cycle-detail', { params: { cycleId } })
    if (res&& res.code === 200 && res.result && typeof res.result === 'object') {
      const weekOrder = ['周一','周二','周三','周四','周五','周六','周日']
      const details = weekOrder.map(weekDay => {
        const dayData = res.result[weekDay] || {}
        const breakfastList = (dayData['早餐'] || []).map((d: any) => d.foodName)
        const lunchList = (dayData['午餐'] || []).map((d: any) => d.foodName)
        const dinnerList = (dayData['晚餐'] || []).map((d: any) => d.foodName)
        const remark = ['早餐','午餐','晚餐']
          .flatMap(meal => (dayData[meal] || []).map((d: any) => d.remark).filter(Boolean))
          .join('；')
        return { weekDay, breakfastList, lunchList, dinnerList, remark, raw: dayData }
      })
      currentCycleDetails.value = details
    } else {
      currentCycleDetails.value = []
    }
  } catch (e) {
    currentCycleDetails.value = []
    ElMessage.error('获取周期详情失败')
  }
}

onMounted(() => {
  fetchCycles()
})

const currentCycle = computed(() => cycles.value.find(c => c.id === selectedCycleId.value))


// const tableData = computed(() => currentCycleDetails.value)
const tableData = computed(() => {
  // 保证始终渲染7行，且优先显示 currentCycleDetails.value 里的数据
  return weekOrder.map(weekDay => {
    const found = (currentCycleDetails.value || []).find(item => item.weekDay === weekDay)
    return found || {
      weekDay,
      breakfastList: [],
      lunchList: [],
      dinnerList: [],
      remark: '',
      raw: {}
    }
  })
})

function handleSelectCycle(index: string) {
  const id = Number(index)
  selectedCycleId.value = id
  fetchCycleDetails(id)
}

async function addCycle() {
  if (!addCycleForm.value.cycleName) {
    ElMessage.warning('请输入周期名称')
    return
  }
  try {
    const res = await request.get('/foodservice/diet-cycle-add', {
      params: {
        cycleName: String(addCycleForm.value.cycleName),
        cycleType: String(addCycleForm.value.cycleType),
        startDate: formatDateTime(addCycleForm.value.startDate),
        endDate: formatDateTime(addCycleForm.value.endDate)
      }
    })
    if (res&& res.code === 200) {
      ElMessage.success('膳食周期创建成功')
      showAddCycle.value = false
      addCycleForm.value = { cycleName: '', cycleType: '', startDate: '', endDate: '' }
      fetchCycles()
    } else {
      ElMessage.error(res?.message || '创建失败')
    }
  } catch (e) {
    ElMessage.error('创建失败')
  }
}

function formatDateTime(date: any) {
  if (!date) return ''
  const d = new Date(date)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${day}T${h}:${min}:${s}`
}

async function deleteCycle(id: number) {
  try {
    await ElMessageBox.confirm('确定删除该周期？', '提示', { type: 'warning' })
    const res = await request.post('/foodservice/diet-cycle-delete', null, { params: { cycleId: id } })
    if (res && res.code === 200) {
      ElMessage.success('膳食周期删除成功')
      fetchCycles()
    } else {
      ElMessage.error(res?.message || '删除失败')
    }
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

// function weekDayName(num: number) {
//   return ['周一','周二','周三','周四','周五','周六','周日'][num-1] || ''
// }
function weekDayName(weekDay: string) {
  return weekDay
}

function openEditDialog(row: any) {
  // row.weekDay 可能是数字，需转成 "周一"
  const weekOrder = ['周一','周二','周三','周四','周五','周六','周日']
  let weekDayStr = row.weekDay
  if (typeof row.weekDay === 'number') {
    weekDayStr = weekOrder[row.weekDay - 1]
  }
  // dayDetail 结构补充 weekDay 字段
  editDayDetail.value = { ...row.raw, weekDay: weekDayStr }
  editDialogVisible.value = true
}

function onEditDialogRefresh() {
  if (currentCycle.value) {
    fetchCycleDetails(currentCycle.value.id)
  }
}

</script>

<style scoped>
.foodschedule-container {
  display: flex;
  height: 100vh;
  background: #f7f9fd;
}

.cycle-list-panel {
  width: 220px;
  background: #fff;
  border-radius: 12px;
  margin: 24px 18px 24px 24px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}

.cycle-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 16px 10px 16px;
  font-weight: 700;
  font-size: 18px;
}

.cycle-list-scroll {
  flex: 1;
  padding: 0 6px 10px 6px;
}

.cycle-list-menu {
  border: none;
  background: transparent;
}

.cycle-list-menu .el-menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  margin: 4px 0;
  border-radius: 8px;
  transition: all 0.3s;
}

.cycle-list-menu .el-menu-item:hover {
  background: #f0f9ff;
  color: #1890ff;
}

.cycle-list-menu .el-menu-item.is-active {
  background: #e6f7ff;
  color: #1890ff;
  border-right: 3px solid #1890ff;
}

.delete-icon {
  color: #e57373;
  margin-left: 8px;
  cursor: pointer;
  transition: color 0.3s;
}

.delete-icon:hover {
  color: #d32f2f;
}

.cycle-detail-panel {
  flex: 1;
  margin: 24px 24px 24px 0;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
  padding: 0 32px 32px 32px;
  display: flex;
  flex-direction: column;
}

.cycle-header-bar {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  font-size: 16px;
  font-weight: 600;
}

.cycle-title {
  font-size: 20px;
  font-weight: bold;
  margin-right: 18px;
  cursor: pointer;
}

.cycle-date {
  margin-right: 24px;
  color: #888;
}

.cycle-user {
  color: #888;
}

.cycle-main-table {
  margin-top: 8px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .cycle-list-panel {
    width: 200px;
  }
  
  .cycle-detail-panel {
    padding: 0 20px 20px 20px;
  }
}

@media (max-width: 768px) {
  .foodschedule-container {
    flex-direction: column;
  }
  
  .cycle-list-panel {
    width: 100%;
    margin: 12px;
    height: 200px;
  }
  
  .cycle-detail-panel {
    margin: 0 12px 12px 12px;
    padding: 0 16px 16px 16px;
  }
}
</style> 
