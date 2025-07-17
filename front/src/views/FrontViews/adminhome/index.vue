<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { House, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/userstore'
import { ElMessage } from 'element-plus'
import type { UserInfo } from '@/types/user'
import { listCustomerApi } from '@/api/customer/checkin'
import type { ListCustomerParams } from '@/interface/customer'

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

onMounted(() => {
  getUserInfo()
  fetchRecentCheckins() // 在组件挂载时调用获取最近入住数据
})

</script>
  
<template>
  <div class="admin-home">
    <el-row :gutter="20">
      <el-col :span="24">
        <h1 class="page-title">
          <el-icon><House /></el-icon>
          管理员首页
          <span class="welcome-text">欢迎您，{{ userInfo.realName }}</span>
        </h1>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="recent-checkins">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><User /></el-icon>
                消息概览
              </span>
            
            </div>
          </template>
          <el-table :data="recentCheckins" style="width: 100%">
            <el-table-column prop="name" label="姓名" />
            <el-table-column prop="room" label="房间号" />
            <el-table-column label="入住时间">
                <template #default="{ row }">
                    {{ formatDateTime(row.checkinTime) }}
                </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.status === '在住' ? 'success' : 'warning'">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 最新动态部分已移除 -->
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
</style>