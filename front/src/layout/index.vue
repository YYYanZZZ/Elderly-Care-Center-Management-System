<template>
  <div class="common-layout">
    <el-container>
      <!-- 左侧菜单 -->
      <el-aside :width="isCollapse ? '64px' : '260px'" class="aside">
        <!-- Logo区域 -->
        <div class="logo-container">
          <el-row>
            <el-col :span="24">
              <div class="title">颐养中心</div>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24">
              <!-- <img class="logo" src="@/assets/logo.png" alt="logo" /> -->
            </el-col>
          </el-row>
        </div>

        <!-- 菜单区域 -->
        <el-menu class="menu" :default-active="route.path" router :collapse="isCollapse" background-color="#304156"
          text-color="#bfcbd9" active-text-color="#409EFF">
          <el-sub-menu index="1">
            <template #title>
              <el-icon>
                <House />
              </el-icon>
              <span>床位管理</span>
            </template>
            <el-menu-item index="/adminindex/bed-manage">床位示意图</el-menu-item>
            <el-menu-item index="/adminindex/bed-change">床位管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="2">
            <template #title>
              <el-icon>
                <User />
              </el-icon>
              <span>客户管理</span>
            </template>
            <el-menu-item index="/adminindex/check-in">入住登记</el-menu-item>
            <el-menu-item index="/adminindex/go-out">外出管理</el-menu-item>
            <el-menu-item index="/adminindex/check-out">退住管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/nursing">
            <template #title>
              <el-icon>
                <FirstAidKit />
              </el-icon>
              <span>护理管理</span>
            </template>
            <el-menu-item index="/adminindex/care-level">护理级别管理</el-menu-item>
            <el-menu-item index="/adminindex/care-project">护理项目管理</el-menu-item>
            <el-menu-item index="/adminindex/care-setting">客户护理设置</el-menu-item>
            <el-menu-item index="/adminindex/record-manage">护理记录管理</el-menu-item>
          </el-sub-menu>


          <el-sub-menu index="/health">
            <template #title>
              <el-icon>
                <Monitor />
              </el-icon>
              <span>健康管家</span>
            </template>
            <el-menu-item index="/adminindex/manager">服务对象管理</el-menu-item>
            <el-menu-item index="/adminindex/careattenntion">服务关注</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="/food">
            <template #title>
              <el-icon>
                <Food />
              </el-icon>
              <span>膳食管理</span>
            </template>
            <el-menu-item index="/adminindex/foodschedule">膳食日历</el-menu-item>
            <el-menu-item index="/adminindex/foodmanage">膳食配置</el-menu-item>
            <el-menu-item index="/adminindex/food">菜品管理</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/adminindex/users">
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>用户管理</span>
          </el-menu-item>

          <el-sub-menu >
            <template #title>
              <el-icon>
                <CameraFilled />
              </el-icon>
              <span>综合展示</span>
            </template>
            <el-menu-item index="/adminindex/park">园区展示</el-menu-item>
            <el-menu-item index="/adminindex/care">护理展示</el-menu-item>
            <el-menu-item index="/adminindex/foodshow">菜品展示</el-menu-item>
          </el-sub-menu>

        </el-menu>
      </el-aside>

      <!-- 右侧内容区 -->
      <el-container class="main-content-container">
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-left">
            <el-icon class="toggle-icon" @click="toggleSidebar">
              <component :is="isCollapse ? 'Expand' : 'Fold'" />
            </el-icon>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/adminindex' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ currentRoute }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown>
              <span class="user-info">
                <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
                <span class="username">{{ userStore.getRealname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="showUserInfo">个人信息</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主要内容区 -->
        <el-main class="main">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/modules/userstore'
import {
  House,
  User,
  FirstAidKit,
  Monitor,
  UserFilled,
  Food,
  CameraFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 初始化用户状态
onMounted(async () => {
  await userStore.initState()
})

// 直接从 localStorage 初始化侧边栏状态，如果不存在则默认为 false (展开)
const isCollapse = ref(localStorage.getItem('sidebarCollapse') === 'true')

// 监听 isCollapse 变化并保存到 localStorage
watch(isCollapse, (newValue) => {
  localStorage.setItem('sidebarCollapse', String(newValue))
})

// 计算当前路由名称
const currentRoute = computed(() => {
  return route.meta.title || route.name
})

// 切换侧边栏
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 退出登录
const handleLogout = async () => {
  await userStore.logout()
  router.push('/')
}

// 查看个人信息
const showUserInfo = () => {
  router.push('/adminindex/userinfo2')
}
</script>

<style scoped>
.common-layout {
  height: 100vh;
  width: 100vw;
  min-width: 0;
  min-height: 0;
  display: flex;
  overflow: hidden;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
  flex-shrink: 0;
  height: 100vh;
}

.main-content-container {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
  height: 100vh;
}

.logo-container {
  padding: 20px 0;
  text-align: center;
  border-bottom: 1px solid #1f2d3d;
}

.title {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 15px;
}

.logo {
  width: 50px;
  height: 50px;
  border-radius: 50%;
}

.menu {
  border-right: none;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  min-width: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.toggle-icon {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #606266;
}

.main {
  background-color: #f0f2f5;
  padding: 20px;
  flex-grow: 1;
  overflow-y: auto;
  min-width: 0;
  min-height: 0;
  box-sizing: border-box;
}

/* 路由切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>