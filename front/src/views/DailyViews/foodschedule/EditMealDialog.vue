<template>
  <el-dialog v-model="visible" title="编辑餐次" width="700px" @close="onReturn">
    <div class="dialog-header">
      <span>
        {{ cycle?.cycleName }}<template v-if="cycle?.cycleType">（{{ cycle.cycleType }}）</template>
      </span>
      <span class="dialog-date">{{ formatDate(cycle?.startDate) }}--{{ formatDate(cycle?.endDate) }}</span>
      <span class="dialog-week">周内日期：{{ weekDayName(dayDetail?.weekDay) }}</span>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="早餐" name="breakfast" />
      <el-tab-pane label="午餐" name="lunch" />
      <el-tab-pane label="晚餐" name="dinner" />
    </el-tabs>
    <el-table :data="dishes" border size="small" style="margin-bottom: 8px;">
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="foodName" label="菜品名称" min-width="120" />
      <el-table-column prop="remark" label="备注" min-width="120" />
      <el-table-column label="操作" width="80">
        <template #default="scope">
          <el-button type="danger" size="small" @click="removeDish(scope.row.detailId)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-button type="primary" size="small" @click="showAddDishDialog = true" style="margin-bottom: 12px;">添加菜品</el-button>
    <el-dialog v-model="showAddDishDialog" title="添加菜品" width="400px">
      <el-form @submit.prevent>
        <el-form-item label="菜品名称">
          <el-select v-model="newDishId" placeholder="请选择菜品" filterable>
            <el-option
              v-for="item in availableFoods"
              :key="item.id"
              :label="item.foodName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="newDishRemark" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDishDialog = false">取消</el-button>
        <el-button type="primary" @click="addDish">添加</el-button>
      </template>
    </el-dialog>
    <template #footer>
      <el-button type="primary" @click="onReturn">返回</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: Boolean,
  dayDetail: Object,
  cycle: Object,
  foodList: Array
})
const emit = defineEmits(['update:modelValue', 'refresh'])

const visible = computed({
  get: () => props.modelValue,
  set: v => emit('update:modelValue', v)
})

const activeTab = ref('breakfast')

const dishes = ref<any[]>([])
const showAddDishDialog = ref(false)
const availableFoods = ref<any[]>([])
const newDishId = ref<number | undefined>(undefined)
const newDishRemark = ref('')

function tabToCategory(tab: string) {
  if (tab === 'breakfast') return '早餐'
  if (tab === 'lunch') return '午餐'
  if (tab === 'dinner') return '晚餐'
  return ''
}

async function fetchDishes() {
  const cycleId = props.cycle?.id
  const weekDay = props.dayDetail?.weekDay
  const category = tabToCategory(activeTab.value)
  console.log('fetchDishes params:', { cycleId, weekDay, category, dayDetail: props.dayDetail, cycle: props.cycle })
  if (!cycleId || !weekDay || !category) {
    dishes.value = []
    return
  }
  try {
    const res = await request.get('/foodservice/cycle-foods', {
      params: { cycleId, weekDay, category }
    }) as any
    if (res.code === 200 && Array.isArray(res.result)) {
      dishes.value = res.result
    } else {
      dishes.value = []
    }
  } catch (e) {
    dishes.value = []
  }
}

watch([activeTab, () => props.dayDetail, () => props.cycle], (...args) => {
  console.log('EditMealDialog watch triggered', args)
  fetchDishes()
}, { immediate: true })

function weekDayName(str: string) {
  return str
}

function onReturn() {
  emit('update:modelValue', false)
}

async function removeDish(detailId: number) {
  if (!detailId) {
    ElMessage.error('菜品ID缺失，无法删除')
    return
  }
  try {
    await request.post('/foodservice/delete-cycle-diet-detail', null, {
      params: { detailId }
    })
    ElMessage.success('删除成功')
    fetchDishes()
    emit('refresh')
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

watch(showAddDishDialog, (val) => {
  if (val) fetchAvailableFoods()
})

async function fetchAvailableFoods() {
  const cycleId = props.cycle?.id
  const weekDay = props.dayDetail?.weekDay
  const category = tabToCategory(activeTab.value)
  if (!cycleId || !weekDay || !category) {
    availableFoods.value = []
    return
  }
  try {
    const res = await request.get('/foodservice/cycle-foods-available', {
      params: { cycleId, weekDay, category }
    }) as any
    if (res.code === 200 && Array.isArray(res.result)) {
      availableFoods.value = res.result
    } else {
      availableFoods.value = []
    }
  } catch (e) {
    availableFoods.value = []
  }
}

async function addDish() {
  if (!newDishId.value) return
  const cycleId = props.cycle?.id
  const weekDay = props.dayDetail?.weekDay
  const category = tabToCategory(activeTab.value)
  const remark = newDishRemark.value
  try {
    const res = await request.post('/foodservice/add-cycle-diet-detail', null, {
      params: { cycleId, foodId: newDishId.value, weekDay, category, remark }
    }) as any
    if (res.code === 200) {
      ElMessage.success('添加成功')
      showAddDishDialog.value = false
      newDishId.value = undefined
      newDishRemark.value = ''
      fetchDishes() // 刷新当前餐次
      emit('refresh') // 通知父页面刷新
    } else {
      ElMessage.error('添加失败')
    }
  } catch (e) {
    ElMessage.error('添加失败')
  }
}

function formatDate(dateStr: string | undefined) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return dateStr
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}
</script>

<style scoped>
.dialog-header {
  display: flex;
  align-items: center;
  font-size: 15px;
  margin-bottom: 10px;
  gap: 18px;
}
.dialog-date, .dialog-user, .dialog-week { 
  color: #888;
  font-size: 14px;
}
</style> 