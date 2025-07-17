<template>
  <view class="admin-home">
    <view class="work-reminder">
      <view class="work-reminder-header">
        <text class="icon-bell">🔔</text>
        <text>工作提醒</text>
        <view class="task-count">{{ tasks.filter(item => item.needCare).length }} 项待处理</view>
      </view>
      <view class="task-list">
        <view v-if="tasks.length === 0" class="empty-state">
          <text class="empty-icon">🔔</text>
          <text class="empty-text">暂无工作提醒</text>
        </view>
        <scroll-view v-else scroll-y class="task-items">
          <view v-for="task in tasks" :key="task.detailId" :class="['task-item', task.needCare ? 'urgent' : '']">
            <view class="task-header">
              <view class="customer-info">
                <text class="icon-user">👤</text>
                <text class="customer-name">{{ task.customerName }}</text>
              </view>
              <view class="status-tag" :class="task.needCare ? 'tag-warning' : 'tag-success'">
                {{ task.needCare ? '需要护理' : '已完成' }}
              </view>
            </view>
            <view class="task-content">
              <view class="project-info">
                <text class="project-name">{{ task.projectName }}</text>
                <view class="project-details">
                  <view class="detail-item">
                    <text class="icon-clock">⏰</text>
                    <text>{{ task.executionCycle }} {{ task.executionTimes }}次</text>
                  </view>
                  <view class="detail-item">
                    <text class="icon-calendar">📅</text>
                    <text>上次护理: {{ formatTime(task.lastCareTime) }}</text>
                  </view>
                </view>
              </view>
              <view class="care-status">
                <text class="status-text">{{ task.careStatus }}</text>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      tasks: []
    }
  },
  onLoad() {
    this.getTasks()
  },
  methods: {
    async getTasks() {
      const token = uni.getStorageSync('token')
      uni.request({
        url: 'http://localhost:9000/careservice/tasks',
        method: 'GET',
        header: { token },
        success: res => {
          if (res.data && res.data.code === 200) {
            this.tasks = res.data.result || []
          } else {
            this.tasks = []
            uni.showToast({ title: '获取工作提醒失败', icon: 'none' })
          }
        },
        fail: () => {
          this.tasks = []
          uni.showToast({ title: '网络错误', icon: 'none' })
        }
      })
    },
    formatTime(timeStr) {
      if (!timeStr) return '暂无记录'
      const date = new Date(timeStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  }
}
</script>

<style>
.admin-home {
  padding: 20px;
  background-color: #ffffff;
  min-height: 100vh;
  color: #333;
  border-top: 1px solid #f0f0f0;
  border-left: 1px solid #f0f0f0;
  box-shadow: 2px 2px 8px rgba(0, 0, 0, 0.03);
}
.page-title {
  margin-bottom: 30px;
  font-size: 28px;
  font-weight: 800;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 15px;
  padding-bottom: 15px;
  border-bottom: 3px solid #e0e6ed;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.08);
}
.icon-house {
  font-size: 22px;
  margin-right: 6px;
}
.work-reminder {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  border-radius: 16px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.10);
  background: #fff;
  transition: box-shadow 0.3s;
}
.work-reminder-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
  color: #222;
  background: linear-gradient(135deg, #f7f9fd 0%, #e8f4fd 100%);
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
  padding: 20px 24px;
}
.icon-bell {
  font-size: 22px;
  margin-right: 6px;
}
.task-count {
  margin-left: auto;
  font-weight: 600;
  font-size: 15px;
  color: #e6a23c;
  background: #fff7e6;
  border-radius: 8px;
  padding: 2px 14px;
}
.task-list {
  padding: 0;
}
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}
.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}
.empty-text {
  font-size: 16px;
}
.task-items {
  max-height: 600px;
  overflow-y: auto;
}
.task-item {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  margin-bottom: 16px;
  padding: 20px;
  background: #fff;
  transition: all 0.3s ease;
  position: relative;
}
.task-item.urgent {
  border-left: 4px solid #e6a23c;
  background: linear-gradient(135deg, #fdf6ec 0%, #fff 100%);
}
.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.customer-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.icon-user {
  font-size: 18px;
  margin-right: 2px;
}
.customer-name {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}
.status-tag {
  font-weight: 600;
  font-size: 14px;
  border-radius: 8px;
  padding: 2px 12px;
}
.tag-warning {
  background: #fff7e6;
  color: #e6a23c;
}
.tag-success {
  background: #e6ffed;
  color: #67c23a;
}
.task-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}
.project-info {
  flex: 1;
}
.project-name {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
  margin: 0 0 12px 0;
}
.project-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}
.icon-clock {
  font-size: 15px;
  margin-right: 2px;
}
.icon-calendar {
  font-size: 15px;
  margin-right: 2px;
}
.care-status {
  flex-shrink: 0;
  max-width: 200px;
}
.status-text {
  margin: 0;
  font-size: 14px;
  color: #e6a23c;
  font-weight: 500;
  line-height: 1.4;
}
</style>
