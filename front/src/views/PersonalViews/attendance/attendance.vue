<template>
  <div class="attendance-page">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <div class="stat-card" :style="{ background: stat.bg }">
          <div class="stat-icon"><el-icon :size="32"><component :is="stat.icon" /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 日历热力图（简化版） -->
    <div class="calendar-heatmap-block">
      <div class="calendar-title">本月打卡活跃度</div>
      <div class="calendar-heatmap">
        <div v-for="(day, idx) in calendarData" :key="idx" class="calendar-day" :style="{ background: getHeatColor(day.count) }">
          <span v-if="day.count > 0">{{ day.count }}</span>
        </div>
      </div>
    </div>

    <!-- 打卡时间轴 -->
    <el-card class="timeline-card">
      <template #header>
        <div class="timeline-title">
          <el-icon><Clock /></el-icon>
          打卡时间轴（最近20条）
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(record, idx) in timelineRecords"
          :key="idx"
          :timestamp="record.time"
          :color="record.status === '正常' ? '#67C23A' : (record.status === '迟到' ? '#E6A23C' : '#F56C6C')"
        >
          <div class="timeline-content">
            <span class="timeline-user">{{ record.user }}</span>
            <span class="timeline-type" :class="record.type">{{ record.type }}</span>
            <span class="timeline-status" :class="record.status">{{ record.status }}</span>
            <span class="timeline-desc">{{ record.desc }}</span>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 打卡明细表 -->
    <el-card class="detail-card">
      <template #header>
        <div class="detail-title">
          <el-icon><List /></el-icon>
          打卡明细
        </div>
      </template>
      <el-table :data="tableData" border stripe size="small">
        <el-table-column prop="user" label="姓名" min-width="80" />
        <el-table-column prop="date" label="日期" min-width="100" />
        <el-table-column prop="time" label="时间" min-width="80" />
        <el-table-column prop="type" label="类型" min-width="80" />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="desc" label="备注" min-width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Clock, List, UserFilled, CircleCheck, WarningFilled, CloseBold } from '@element-plus/icons-vue'

// 假用户数据
const users = [
  { id: 1, name: '蝰蛇' },
  { id: 2, name: '威龙' },
  { id: 3, name: '乌鲁鲁' },
  { id: 4, name: '王大锤' },
  { id: 5, name: '散客管家' }
]

// 假打卡类型
const types = ['上班', '下班', '外出', '加班']
const statusList = ['正常', '迟到', '早退', '缺卡']
const descList = ['-', 'GPS异常', '人脸识别失败', '补卡', '手动打卡']

// 生成假打卡数据
function randomRecord() {
  const user = users[Math.floor(Math.random() * users.length)]
  const type = types[Math.floor(Math.random() * types.length)]
  const status = statusList[Math.floor(Math.random() * statusList.length)]
  const desc = descList[Math.floor(Math.random() * descList.length)]
  const date = randomDateThisMonth()
  const time = `${String(Math.floor(Math.random() * 3 + 8)).padStart(2, '0')}:${String(Math.floor(Math.random() * 60)).padStart(2, '0')}`
  return {
    user: user.name,
    date,
    time,
    type,
    status,
    desc
  }
}

function randomDateThisMonth() {
  const now = new Date()
  const day = Math.floor(Math.random() * 28) + 1
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}

// 顶部统计卡片数据
const stats = [
  { label: '本月打卡', value: 120, icon: CircleCheck, bg: 'linear-gradient(135deg,#43e97b 0%,#38f9d7 100%)' },
  { label: '迟到', value: 8, icon: WarningFilled, bg: 'linear-gradient(135deg,#f7971e 0%,#ffd200 100%)' },
  { label: '早退', value: 5, icon: WarningFilled, bg: 'linear-gradient(135deg,#f857a6 0%,#ff5858 100%)' },
  { label: '缺卡', value: 3, icon: CloseBold, bg: 'linear-gradient(135deg,#4e54c8 0%,#8f94fb 100%)' }
]

// 日历热力图数据（本月1-31号）
const calendarData = Array.from({ length: 31 }, (_, i) => ({
  day: i + 1,
  count: Math.floor(Math.random() * 6) // 0-5次
}))

function getHeatColor(count: number) {
  if (count === 0) return '#f0f0f0'
  if (count === 1) return '#b2f7ef'
  if (count === 2) return '#5ffbf1'
  if (count === 3) return '#3ec6e0'
  if (count === 4) return '#38a3a5'
  return '#22577a'
}

// 时间轴数据
const timelineRecords = Array.from({ length: 20 }, () => {
  const rec = randomRecord()
  return {
    ...rec,
    time: `${rec.date} ${rec.time}`
  }
})

// 明细表数据
const tableData = Array.from({ length: 40 }, () => randomRecord())

function getStatusTagType(status: string) {
  if (status === '正常') return 'success'
  if (status === '迟到') return 'warning'
  if (status === '早退') return 'info'
  return 'danger'
}
</script>

<style scoped>
.attendance-page {
  padding: 24px;
  background: #f6f8fa;
}
.stats-row {
  margin-bottom: 24px;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 18px 24px;
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 4px 16px rgba(60,60,60,0.08);
  transition: transform 0.2s;
  cursor: pointer;
  margin-bottom: 8px;
}
.stat-card:hover {
  transform: translateY(-4px) scale(1.03);
  box-shadow: 0 8px 24px rgba(60,60,60,0.16);
}
.stat-icon {
  margin-right: 18px;
  font-size: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}
.stat-value {
  font-size: 2.2rem;
  font-weight: 800;
  line-height: 1.1;
}
.stat-label {
  font-size: 1rem;
  opacity: 0.85;
  margin-top: 2px;
}

.calendar-heatmap-block {
  margin: 32px 0 24px 0;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 8px rgba(60,60,60,0.06);
  padding: 18px 24px 10px 24px;
}
.calendar-title {
  font-weight: 700;
  font-size: 1.1rem;
  margin-bottom: 12px;
  color: #22577a;
}
.calendar-heatmap {
  display: grid;
  grid-template-columns: repeat(31, 1fr);
  gap: 2px;
  height: 32px;
}
.calendar-day {
  width: 100%;
  height: 100%;
  min-width: 18px;
  min-height: 18px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #fff;
  font-weight: 700;
  transition: background 0.2s;
}

.timeline-card {
  margin-bottom: 28px;
  border-radius: 14px;
  box-shadow: 0 2px 8px rgba(60,60,60,0.06);
}
.timeline-title {
  font-weight: 700;
  font-size: 1.1rem;
  color: #22577a;
  display: flex;
  align-items: center;
  gap: 8px;
}
.timeline-content {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
}
.timeline-user {
  font-weight: 700;
  color: #22577a;
}
.timeline-type {
  padding: 2px 8px;
  border-radius: 8px;
  background: #e0f7fa;
  color: #0097a7;
  font-size: 13px;
}
.timeline-status.正常 {
  color: #67C23A;
  font-weight: 700;
}
.timeline-status.迟到 {
  color: #E6A23C;
  font-weight: 700;
}
.timeline-status.早退 {
  color: #409EFF;
  font-weight: 700;
}
.timeline-status.缺卡 {
  color: #F56C6C;
  font-weight: 700;
}
.timeline-desc {
  font-size: 13px;
  color: #888;
}

.detail-card {
  border-radius: 14px;
  box-shadow: 0 2px 8px rgba(60,60,60,0.06);
  margin-bottom: 32px;
}
.detail-title {
  font-weight: 700;
  font-size: 1.1rem;
  color: #22577a;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style> 