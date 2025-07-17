<template>
  <div class="careshow-page">
    <!-- 顶部Banner -->
    <div class="banner">
      <img class="logo" src="https://img.icons8.com/color/96/000000/medical-doctor.png" alt="logo" />
      <div class="banner-text">
        <h1>护理服务项目</h1>
        <p>科学分级 · 精准护理 · 关爱每一位长者</p>
      </div>
    </div>

    <!-- 护理等级展示区 -->
    <section class="level-section">
      <h2 class="section-title">护理等级</h2>
      <el-row :gutter="24">
        <el-col :span="6" v-for="level in sortedCareLevels" :key="level.id">
          <el-card class="level-card" shadow="hover" @click="openLevelDetail(level)">
            <div class="level-title">
              <el-tag type="primary" size="large">{{ level.levelName }}</el-tag>
            </div>
            <div class="level-meta">
              <span class="meta-item">
                <i class="el-icon-time"></i>
                <span>{{ formatDate(level.createTime) }}</span>
              </span>
              <span class="meta-item">
                <el-tag :type="level.status === '启用' ? 'success' : 'info'" size="small">
                  {{ level.status || '未知' }}
                </el-tag>
              </span>
              <span class="meta-item">
  <i class="el-icon-document"></i>
              </span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <!-- 护理项目展示区 -->
    <section class="project-section">
      <h2 class="section-title">护理项目</h2>
      <el-row :gutter="24">
        <el-col :span="8" v-for="project in careProjects" :key="project.id">
          <el-card class="project-card" shadow="hover">
            <div class="project-header">
              <span class="project-title">{{ project.name }}</span>
            </div>
            <div class="project-desc">价格：<span style="color:#e67e22;font-weight:bold;">￥{{ project.price }}</span> / {{ project.executionCycle }}</div>
            <div class="project-extra">
              <el-tag type="primary" size="small">每周期执行：{{ project.executionTimes }}次</el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <!-- 护理级别详情对话框 -->
    <el-dialog
      v-model="levelDetailVisible"
      title="护理级别详情"
      width="70%"
      :before-close="handleCloseLevelDetail"
    >
      <div class="level-detail-content">
        <div v-if="dialogContentReady">
          <div class="level-info">
            <h3>{{ currentLevel.levelName || '未知级别' }}</h3>
            <el-input
  v-model="currentLevel.description"
  type="textarea"
  rows="3"
  placeholder="请输入该护理级别的描述"
  class="level-description"
/>
            <div class="level-meta">
              <span>创建时间：{{ formatDate(currentLevel.createTime) }}</span>
              <span class="ml-4">项目数量：{{ processedProjects.length }}</span>
              <span class="ml-4">状态：
                <el-tag :type="currentLevel.status === '启用' ? 'success' : 'info'">
                  {{ currentLevel.status || '未知' }}
                </el-tag>
              </span>
            </div>
          </div>

          <div class="related-projects">
            <h4 class="mt-6">该级别包含的护理项目</h4>
            <el-table
              v-loading="loadingLevelDetail"
              :data="processedProjects"
              stripe
              border
              style="width: 100%"
            >
              <el-table-column prop="name" label="项目名称" />
              <el-table-column prop="price" label="价格">
                <template #default="scope">
                  <span style="color:#e67e22;font-weight:bold;">￥{{ scope.row.price }}</span> / {{ scope.row.executionCycle }}
                </template>
              </el-table-column>
              <el-table-column prop="executionTimes" label="执行频次">
                <template #default="scope">
                  每周期执行 {{ scope.row.executionTimes }} 次
                </template>
              </el-table-column>
              
            </el-table>

            <div v-if="!loadingLevelDetail && processedProjects.length === 0" class="no-data-message">
              <el-empty description="暂无项目信息"></el-empty>
            </div>

            <div v-if="levelDetailError" class="error-message">
              <el-alert
                title="加载失败"
                type="error"
                :description="levelDetailError"
                show-icon
                :closable="true"
                @close="levelDetailError = ''"
              />
            </div>
          </div>
        </div>
        <div v-else>
          <el-skeleton animated :count="5" :rows="5" />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="levelDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 底部标语 -->
    <footer class="footer">
      <span class="footer-icon">🩺</span>
      <span>专业护理 · 科学服务 · 颐养中心守护您的健康</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const careLevels = ref([])
const careProjects = ref([])
const currentLevel = ref<any>({})
const relatedProjects = ref([])
const levelDetailVisible = ref(false)
const loadingLevelDetail = ref(false)
const dialogContentReady = ref(false)
const levelDetailError = ref('')
const getProjectCountByLevel = (levelId: number) => {
  return careProjects.value.filter(p => p.levelId === levelId).length
}

const formatDate = (dateStr: string) => {
  const d = new Date(dateStr)
  return isNaN(d.getTime()) ? dateStr : `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`
}

const fetchCareLevels = async () => {
  try {
    const res = await request.get('/careservice/list-level')
    const levels = res?.result?.list || []

    // 为每个 level 预设静态描述
    const levelDescriptions: Record<string, string> = {
      '一级护理': '适用于健康状况良好，仅需基本照护的长者。',
      '二级护理': '适用于需要日常护理与监护的长者。',
      '三级护理': '适用于卧床或患有慢性病需重点照护的长者。',
      '四级护理': '适用于重症患者，提供全天候医疗照护。'
    }

    careLevels.value = levels.map(lv => ({
      ...lv,
      description: levelDescriptions[lv.levelName] || '暂无描述'
    }))
  } catch (e) {
    careLevels.value = []
  }
}

const fetchCareProjects = async () => {
  const res = await request.get('/careservice/list-project')
  careProjects.value = res?.result?.list || []
}

const processedProjects = computed(() => {
  if (!relatedProjects.value.length) return []
  const sample = relatedProjects.value[0]
  const isNested = sample.project && typeof sample.project === 'object'
  return relatedProjects.value.map(item => {
    const project = isNested ? item.project : item
    return {
      id: project.id,
      name: project.name,
      price: parseFloat(project.price) || 0,
      executionCycle: project.executionCycle,
      executionTimes: parseInt(project.executionTimes) || 0
    }
  })
})

const openLevelDetail = async (level: any) => {
  currentLevel.value = { ...level }
  levelDetailError.value = ''
  levelDetailVisible.value = true
  dialogContentReady.value = false
  loadingLevelDetail.value = true
  try {
    const res = await request.get('/careservice/associated-projects', { params: { levelId: level.id } })
    relatedProjects.value = res.result || []
  } catch (e: any) {
    levelDetailError.value = e.message || '加载失败'
    relatedProjects.value = []
  } finally {
    await nextTick()
    dialogContentReady.value = true
    loadingLevelDetail.value = false
  }
}

const handleCloseLevelDetail = () => {
  levelDetailVisible.value = false
  dialogContentReady.value = false
}

const viewProjectDetail = (project: any) => {
  ElMessage.info(`查看项目: ${project.name}`)
}

const extractLevelNumber = (levelName: string) => {
  const chineseNumbers = ['一','二','三','四','五','六','七','八','九','十']
  const matchChinese = levelName.match(/[一二三四五六七八九十]/)
  const matchArabic = levelName.match(/\d+/)
  if (matchChinese) return chineseNumbers.indexOf(matchChinese[0]) + 1
  if (matchArabic) return parseInt(matchArabic[0])
  return 0
}

const sortedCareLevels = computed(() => {
  return [...careLevels.value].sort((a, b) => extractLevelNumber(a.levelName) - extractLevelNumber(b.levelName))
})

onMounted(() => {
  fetchCareLevels()
  fetchCareProjects()
})
</script>



<style scoped>
.careshow-page {
  background: linear-gradient(135deg, #f8fafc 0%, #e0e7ef 100%);
  min-height: 100vh;
  padding: 0 0 48px 0;
}
.banner {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(90deg, #e0f7fa 0%, #fffde4 100%);
  border-radius: 0 0 32px 32px;
  padding: 32px 0 18px 0;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.04);
}
.logo {
  width: 64px;
  height: 64px;
  margin-right: 24px;
}
.banner-text h1 {
  font-size: 2.2rem;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 6px;
  letter-spacing: 2px;
}
.banner-text p {
  font-size: 1.1rem;
  color: #888;
  letter-spacing: 1px;
}
.section-title {
  font-size: 1.5rem;
  font-weight: bold;
  margin-bottom: 18px;
  color: #333;
  letter-spacing: 2px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.level-section, .project-section {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.06);
  padding: 32px 24px 24px 24px;
  margin-bottom: 36px;
}
.level-card, .project-card {
  border-radius: 12px;
  margin-bottom: 18px;
  box-shadow: 0 1px 8px rgba(0,0,0,0.04);
  transition: box-shadow 0.2s;
  cursor: pointer;
}
.level-card:hover, .project-card:hover {
  box-shadow: 0 4px 24px rgba(64,158,255,0.15);
  transform: translateY(-2px) scale(1.03);
}
.level-title {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 10px;
  color: #409eff;
}
.level-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  color: #666;
  font-size: 0.9rem;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.level-desc {
  font-size: 1rem;
  color: #555;
  margin-bottom: 8px;
}
.level-extra {
  margin-top: 6px;
  display: flex;
  gap: 6px;
}
.project-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.project-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #222;
}
.project-desc {
  font-size: 0.98rem;
  color: #666;
  margin-bottom: 8px;
}
.project-extra {
  margin-top: 6px;
}
.footer {
  margin-top: 36px;
  text-align: center;
  color: #409eff;
  font-size: 1.1rem;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.footer-icon {
  font-size: 1.2rem;
}

/* 详情对话框样式 */
.level-detail-content {
  padding: 20px;
}
.level-info {
  border-bottom: 1px solid #eee;
  padding-bottom: 20px;
}
.level-info h3 {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}
.level-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}
.level-meta {
  color: #888;
  font-size: 0.9rem;
  display: flex;
  gap: 16px;
}
.ml-4 {
  margin-left: 16px;
}
.related-projects {
  margin-top: 20px;
}
.related-projects h4 {
  font-size: 1.2rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
}
.mt-6 {
  margin-top: 24px;
}
.loading-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #999;
}
.error-message {
  margin-top: 16px;
}
.debug-info {
  margin-top: 16px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
  font-size: 0.9rem;
  max-height: 300px;
  overflow-y: auto;
}

/* 新增表格容器样式 */
.table-container {
  min-height: 200px;
  width: 100%;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.no-data-message {
  margin-top: 20px;
}

.dialog-loading {
  padding: 20px;
}

@media (max-width: 900px) {
  .level-card, .project-card { margin-bottom: 12px; }
}
@media (max-width: 600px) {
  .careshow-page { padding: 8px; }
  .level-section, .project-section { padding: 12px 4px; }
  .section-title { font-size: 1.1rem; }
  .banner-text h1 { font-size: 1.2rem; }
  .logo { width: 40px; height: 40px; }
}
</style>