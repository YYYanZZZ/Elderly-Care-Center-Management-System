<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { House, Bell, Clock, User, Calendar } from '@element-plus/icons-vue'
import { ElMessage, ElTag } from 'element-plus'
import request from '@/utils/request'

interface Task {
    customerName: string
    projectName: string
    executionCycle: string
    executionTimes: string
    lastCareTime: string | null
    needCare: boolean
    careStatus: string
    customerId: number
    projectId: number
    detailId: number
}

const tasks = ref<Task[]>([])

// 获取工作提醒
const getTasks = async () => {
    try {
        const response = await request.get('/careservice/tasks')
        if (response.code === 200) {
            tasks.value = response.result
        } else {
            ElMessage.error('获取工作提醒失败')
        }
    } catch (error) {
        console.error('获取工作提醒失败:', error)
        ElMessage.error('获取工作提醒失败')
    }
}

// 格式化时间
const formatTime = (timeStr: string | null) => {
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

// 获取状态标签类型
const getStatusType = (needCare: boolean) => {
    return needCare ? 'warning' : 'success'
}

onMounted(() => {
    getTasks()
})
</script>

<template>
    <div class="admin-home">
        <el-row :gutter="20">
            <el-col :span="24">
                <h1 class="page-title">
                    <el-icon>
                        <House />
                    </el-icon>
                    用户首页
                </h1>
            </el-col>
        </el-row>

        <el-row justify="center" style="margin-top: 24px;">
            <el-col :span="24" style="display: flex; justify-content: center;">
                <el-card class="work-reminder">
                    <template #header>
                        <div class="work-reminder-header">
                            <el-icon><Bell /></el-icon>
                            <span>工作提醒</span>
                            <el-tag type="warning" size="small" class="task-count">
                                {{ tasks.filter(task => task.needCare).length }} 项待处理
                            </el-tag>
                        </div>
                    </template>
                    
                    <div class="task-list">
                        <div v-if="tasks.length === 0" class="empty-state">
                            <el-icon size="48" color="#909399"><Bell /></el-icon>
                            <p>暂无工作提醒</p>
                        </div>
                        
                        <div v-else class="task-items">
                            <div 
                                v-for="task in tasks" 
                                :key="task.detailId" 
                                class="task-item"
                                :class="{ 'urgent': task.needCare }"
                            >
                                <div class="task-header">
                                    <div class="customer-info">
                                        <el-icon><User /></el-icon>
                                        <span class="customer-name">{{ task.customerName }}</span>
                                    </div>
                                    <el-tag 
                                        :type="getStatusType(task.needCare)" 
                                        size="small"
                                        class="status-tag"
                                    >
                                        {{ task.needCare ? '需要护理' : '已完成' }}
                                    </el-tag>
                                </div>
                                
                                <div class="task-content">
                                    <div class="project-info">
                                        <h4 class="project-name">{{ task.projectName }}</h4>
                                        <div class="project-details">
                                            <div class="detail-item">
                                                <el-icon><Clock /></el-icon>
                                                <span>{{ task.executionCycle }} {{ task.executionTimes }}次</span>
                                            </div>
                                            <div class="detail-item">
                                                <el-icon><Calendar /></el-icon>
                                                <span>上次护理: {{ formatTime(task.lastCareTime) }}</span>
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <div class="care-status">
                                        <p class="status-text">{{ task.careStatus }}</p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<style scoped>
.admin-home {
    padding: 20px;
    background-color: #ffffff;
    min-height: calc(100vh - 60px);
    color: #333;
    border-top: 1px solid #f0f0f0;
    border-left: 1px solid #f0f0f0;
    box-shadow: 2px 2px 8px rgba(0, 0, 0, 0.03);
}

.page-title {
    margin-bottom: 30px;
    font-size: 34px;
    font-weight: 800;
    color: #2c3e50;
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 15px;
    border-bottom: 3px solid #e0e6ed;
    text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.08);
}

.work-reminder {
    width: 800px;
    margin: 0 auto;
    border-radius: 16px;
    box-shadow: 0 4px 18px rgba(0, 0, 0, 0.10);
    background: #fff;
    transition: box-shadow 0.3s;
}

.work-reminder:hover {
    box-shadow: 0 8px 28px rgba(0, 0, 0, 0.18);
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

.task-count {
    margin-left: auto;
    font-weight: 600;
}

.task-list {
    padding: 0;
}

.empty-state {
    text-align: center;
    padding: 60px 20px;
    color: #909399;
}

.empty-state p {
    margin-top: 16px;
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

.task-item:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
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

.customer-name {
    font-size: 18px;
    font-weight: 600;
    color: #2c3e50;
}

.status-tag {
    font-weight: 600;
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

/* 滚动条样式 */
.task-items::-webkit-scrollbar {
    width: 6px;
}

.task-items::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.task-items::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
}

.task-items::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .work-reminder {
        width: 100%;
        margin: 0 10px;
    }
    
    .task-content {
        flex-direction: column;
        gap: 12px;
    }
    
    .care-status {
        max-width: 100%;
    }
}
</style>