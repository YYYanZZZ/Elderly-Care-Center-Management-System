<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { House, User, PieChart } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/userstore'
import { ElMessage } from 'element-plus'
import type { UserInfo } from '@/types/user'
import { listCustomerApi } from '@/api/customer/checkin'
import type { ListCustomerParams } from '@/interface/customer'
import request from '@/utils/request'

const userStore = useUserStore()
const userInfo = ref<UserInfo>({
  username: '',
  realName: '',
  phone: '',
  email: '',
  role: '',
  roleId: 0
})

// 个人信息对话框
const dialogVisible = ref(false)

// 员工结构数据类型定义
interface StaffStructureItem {
  name: string
  value: number
  roleKey: string
}

// 员工结构数据
const staffStructureData = ref<StaffStructureItem[]>([])
const staffChartLoading = ref(false)

// 最近入职员工类型
type RecentUser = {
  id: number
  username: string
  realName: string
  phone: string
  roleId: number
  createTime: string
}

const recentUsers = ref<RecentUser[]>([])

const roleIdMap: Record<number, string> = {
  5: '日常主管',
  4: '客户接待员',
  3: '人事经理',
  2: '健康管家'
}

// 获取用户信息
const getUserInfo = async () => {
  try {
    const response = await userStore.fetchUserInfo()
    if (response) {
      userInfo.value = response
    } else {
      ElMessage.error('获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 获取员工结构数据
const fetchStaffStructure = async () => {
  staffChartLoading.value = true
  try {
    const response = await request.get('/userservice/count-by-roles')
    if (response.code === 200 && response.result) {
      // 转换数据格式为饼图所需格式
      const roleMapping = {
        'role_5': '日常主管',
        'role_4': '客户接待员', 
        'role_3': '人事经理',
        'role_2': '健康管家'
      }
      
      staffStructureData.value = Object.entries(response.result as Record<string, number>).map(([key, value]) => ({
        name: roleMapping[key as keyof typeof roleMapping] || key,
        value: value,
        roleKey: key
      }))
    } else {
      ElMessage.error(response.msg || '获取员工结构数据失败')
    }
  } catch (error) {
    console.error('获取员工结构数据失败:', error)
    ElMessage.error('获取员工结构数据失败')
  } finally {
    staffChartLoading.value = false
  }
}

// 辅助函数：格式化日期时间 (从 checkin/index.vue 复制)
const formatDateTime = (dateTimeString: string | null | undefined): string => {
  if (!dateTimeString) {
    return '';
  }
  try {
    const date = new Date(dateTimeString);
    if (isNaN(date.getTime())) { // 检查是否是无效日期
      return dateTimeString; // 如果解析失败，返回原始字符串或空字符串
    }
    const year = date.getFullYear();
    const month = ('0' + (date.getMonth() + 1)).slice(-2); // 月份从0开始，需要+1并补零
    const day = ('0' + date.getDate()).slice(-2); // 日期补零
    const hours = ('0' + date.getHours()).slice(-2); // 小时补零
    const minutes = ('0' + date.getMinutes()).slice(-2); // 分钟补零

    return `${year}-${month}-${day} ${hours}:${minutes}`;
  } catch (error) {
    console.error('日期格式化错误:', error);
    return dateTimeString || ''; // 发生错误时，返回原始字符串或空字符串
  }
};

// 最近入住数据
const recentCheckins = ref<any[]>([])

// 获取最近入住数据
const fetchRecentCheckins = async () => {
  try {
    const params: ListCustomerParams = {
      page: 1,
      size: 5, // 只获取最近5条数据
    }
    const res = await listCustomerApi(params)
    if (res.code === 200 && res.result && Array.isArray(res.result.list)) {
      recentCheckins.value = (res.result.list as any[]).map((item: any) => ({
        name: item.customer?.name, // 客户姓名
        room: item.roomName, // 房间号
        checkinTime: item.checkInTime, // 入住时间
        status: item.customer?.status, // 状态
      }))
    } else {
      ElMessage.error(res.msg || '获取最近入住数据失败')
    }
  } catch (error) {
    console.error('获取最近入住数据异常:', error)
    ElMessage.error('获取最近入住数据异常')
  }
}

// 获取角色颜色
const getRoleColor = (roleKey: string): string => {
  const colorMap: Record<string, string> = {
    'role_5': '#FF6B6B', // 日常主管 - 红色
    'role_4': '#4ECDC4', // 客户接待员 - 青色
    'role_3': '#45B7D1', // 人事经理 - 蓝色
    'role_2': '#96CEB4'  // 健康管家 - 绿色
  }
  return colorMap[roleKey] || '#95A5A6'
}

// 计算总员工数
const getTotalStaff = (): number => {
  return staffStructureData.value.reduce((total: number, item: StaffStructureItem) => total + item.value, 0)
}

// 计算百分比
const getPercentage = (value: number): string => {
  const total = getTotalStaff()
  if (total === 0) return '0'
  return ((value / total) * 100).toFixed(1)
}

const fetchRecentUsers = async () => {
  try {
    const res = await request.get('/userservice/recent-users')
    if (res.code === 200 && Array.isArray(res.result)) {
      recentUsers.value = res.result.slice(0, 5)
    } else {
      ElMessage.error(res.msg || '获取最近入职员工失败')
    }
  } catch (e) {
    ElMessage.error('获取最近入职员工失败')
  }
}

onMounted(() => {
  getUserInfo()
  fetchRecentCheckins() // 在组件挂载时调用获取最近入住数据
  fetchStaffStructure() // 获取员工结构数据
  fetchRecentUsers() // 获取最近入职员工
})

</script>
  
<template>
  <div class="admin-home">
    <el-row :gutter="20">
      <el-col :span="24">
        <h1 class="page-title">
          <el-icon><House /></el-icon>
          人事经理首页
          <span class="welcome-text">欢迎您，{{ userInfo.realName }}</span>
        </h1>
      </el-col>
    </el-row>

    <!-- 员工结构图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="staff-structure-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><PieChart /></el-icon>
                员工结构图
              </span>
            </div>
          </template>
          <div class="chart-container">
            <el-loading v-if="staffChartLoading" />
            <div v-else class="pie-chart">
              <div class="chart-legend">
                <div 
                  v-for="item in staffStructureData" 
                  :key="item.roleKey"
                  class="legend-item"
                >
                  <div class="legend-color" :style="{ backgroundColor: getRoleColor(item.roleKey) }"></div>
                  <span class="legend-text">{{ item.name }}</span>
                  <span class="legend-count">{{ item.value }}人</span>
                </div>
              </div>
              <div class="chart-summary">
                <div class="total-staff">
                  <span class="total-number">{{ getTotalStaff() }}</span>
                  <span class="total-label">总员工数</span>
                </div>
              </div>
            </div>
          </div>
          <!-- 最近入职员工 -->
          <div class="recent-users-block">
            <div class="recent-users-title">最近入职员工</div>
            <el-table :data="recentUsers" border stripe size="small" class="recent-users-table">
              <el-table-column prop="realName" label="姓名" min-width="60" />
              <el-table-column prop="phone" label="手机号" min-width="110" />
              <el-table-column label="角色" min-width="80">
                <template #default="scope">
                  {{ roleIdMap[scope.row.roleId] || scope.row.roleId }}
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="入职时间" min-width="120">
                <template #default="scope">
                  {{ formatDateTime(scope.row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="staff-stats-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><User /></el-icon>
                员工统计
              </span>
            </div>
          </template>
          <div class="stats-container">
            <div 
              v-for="item in staffStructureData" 
              :key="item.roleKey"
              class="stat-item"
            >
              <div class="stat-icon" :style="{ backgroundColor: getRoleColor(item.roleKey) }">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-title">{{ item.name }}</div>
                <div class="stat-number">{{ item.value }}人</div>
                <div class="stat-percentage">{{ getPercentage(item.value) }}%</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 个人信息对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="个人信息"
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">
          {{ userInfo.username }}
        </el-descriptions-item>
        <el-descriptions-item label="真实姓名">
          {{ userInfo.realName }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号码">
          {{ userInfo.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          {{ userInfo.email }}
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          {{ userInfo.role }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin-home {
  padding: 20px;
  background-color: #ffffff;
  min-height: calc(100vh - 60px);
  color: #333;
  border-top: 1px solid #f0f0f0; /* 添加顶部细边框 */
  border-left: 1px solid #f0f0f0; /* 添加左侧细边框 */
  box-shadow: 2px 2px 8px rgba(0, 0, 0, 0.03); /* 轻微的整体阴影 */
}

.page-title {
  margin-bottom: 30px;
  font-size: 34px; /* 进一步增大标题字体 */
  font-weight: 800;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 15px;
  padding-bottom: 15px;
  border-bottom: 3px solid #e0e6ed; /* 更柔和的底部线条 */
  text-shadow: 1px 1px 3px rgba(0,0,0,0.08); /* 更扩散的文字阴影 */
}

.welcome-text {
  font-size: 20px;
  font-weight: normal;
  color: #4682b4;
  margin-left: 30px;
  letter-spacing: 0.5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #d0dceb;
  margin-bottom: 15px;
  font-size: 20px;
  font-weight: 800; /* 标题字体更粗 */
  color: #303133;
}

.card-header span {
  display: flex;
  align-items: center;
  gap: 12px;
}

.recent-checkins, .activities {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15); /* 更明显的阴影 */
  transition: all 0.4s ease;
  background-color: #ffffff;
}

.recent-checkins:hover, .activities:hover {
  transform: translateY(-8px) scale(1.005);
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.22); /* 悬停阴影更深 */
}

:deep(.el-timeline-item__content) {
  color: #606266;
}

:deep(.el-timeline-item__timestamp) {
  color: #909399;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 覆盖 Element Plus 默认样式以获得更现代的外观 */
:deep(.el-card__header) {
  padding: 20px 25px;
  background-color: #f7f9fd; /* 更浅的卡片头部背景色 */
  border-bottom: none;
  border-top-left-radius: 12px;
  border-top-right-radius: 12px;
}

:deep(.el-card__body) {
  padding: 25px;
}

:deep(.el-table) {
  border-radius: 10px;
  overflow: hidden;
}

:deep(.el-table th.el-table__cell) {
  background-color: #eaf2f8; /* 更柔和的表头背景色 */
  color: #2c3e50;
  font-weight: 700;
}

:deep(.el-table tr:hover) {
  background-color: #f0f4f7; /* 表格行悬停效果 */
}

:deep(.el-tag) {
  font-weight: 600;
  padding: 0 12px;
  height: 30px;
  line-height: 30px;
  border-radius: 15px;
  font-size: 13px;
}

/* 员工结构图样式优化 */
.chart-row {
  margin-bottom: 30px;
}

.staff-structure-card, .staff-stats-card {
  height: auto;
  min-height: 220px;
  /* max-height: 400px; */
  /* overflow: auto; */
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  transition: all 0.4s ease;
}

.staff-structure-card:hover, .staff-stats-card:hover {
  transform: translateY(-8px) scale(1.005);
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.22);
}

.chart-container, .stats-container {
  min-height: 120px;
  /* max-height: 320px; */
}

.pie-chart {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 8px;
  min-height: 28px;
  border-radius: 8px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  transition: all 0.3s ease;
  font-size: 13px;
}

.legend-item:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.legend-text {
  flex: 1;
  font-weight: 600;
  color: #2c3e50;
  font-size: 13px;
}

.legend-count {
  font-weight: 700;
  color: #4682b4;
  font-size: 14px;
  min-width: 32px;
  text-align: right;
}

.chart-summary {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px;
  min-height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  text-align: center;
}

.total-staff {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.total-number {
  font-size: 24px;
  font-weight: 800;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.total-label {
  font-size: 12px;
  font-weight: 500;
  opacity: 0.9;
}

/* 员工统计样式优化 */
.stats-container {
  min-height: 120px;
  /* max-height: 320px; */
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 6px 0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  border-radius: 10px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
  min-height: 32px;
}

.stat-item:hover {
  transform: translateX(8px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  border-left-color: currentColor;
}

.stat-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.stat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-title {
  font-weight: 600;
  color: #2c3e50;
  font-size: 13px;
}

.stat-number {
  font-size: 18px;
  font-weight: 800;
  color: #4682b4;
}

.stat-percentage {
  font-size: 11px;
  color: #6c757d;
  font-weight: 500;
}

.recent-users-block {
  margin-top: 18px;
}
.recent-users-title {
  font-weight: 700;
  font-size: 15px;
  color: #2c3e50;
  margin-bottom: 8px;
}
.recent-users-table {
  width: 100%;
  font-size: 13px;
}
</style>