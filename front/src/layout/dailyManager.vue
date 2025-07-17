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
          <el-menu
            class="menu"
            :default-active="route.path"
            router
            :collapse="isCollapse"
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF">
            
       
            <el-sub-menu index="3">
              <template #title>
                <el-icon><FirstAidKit /></el-icon>
                <span>护理管理</span>
              </template>
              <el-menu-item index="/dailyindex/care-level">护理级别配置</el-menu-item>
            <el-menu-item index="/dailyindex/care-project">护理专项管理</el-menu-item>
            <el-menu-item index="/dailyindex/care-setting">客户护理配置</el-menu-item>
            <el-menu-item index="/dailyindex/record-manage">护理记录管理</el-menu-item>
            </el-sub-menu>
           <el-menu-item index="/dailyindex/careattenntion">
              <template #title>
                <el-icon><Monitor /></el-icon>
                <span>服务关注</span>
              </template>
            </el-menu-item>
          <el-sub-menu index="/food">
            <template #title>
              <el-icon>
                <Food />
              </el-icon>
              <span>膳食管理</span>
            </template>
            <el-menu-item index="/dailyindex/foodschedule">膳食日历</el-menu-item>
            <el-menu-item index="/dailyindex/foodmanage">膳食配置</el-menu-item>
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
                <el-breadcrumb-item :to="{ path: '/dailyindex/userhome' }">首页</el-breadcrumb-item>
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
  Food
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
    router.push('/dailyindex/userinfo')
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
    background-color: #2b3649;
  }
  
  .title {
    font-size: 22px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 10px;
    letter-spacing: 1px;
  }
  
  .logo {
    width: 50px;
    height: 50px;
    border-radius: 50%;
  }
  
  .menu {
    border-right: none;
    padding-top: 10px;
  }
  
  .menu :deep(.el-menu-item),
  .menu :deep(.el-sub-menu__title) {
    height: 50px;
    line-height: 50px;
    font-size: 14px;
  }
  
  .menu :deep(.el-menu-item.is-active) {
    background-color: #263445 !important;
  }
  
  .menu :deep(.el-sub-menu__title:hover),
  .menu :deep(.el-menu-item:hover) {
    background-color: #263445 !important;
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
    box-shadow: 0 1px 4px rgba(0,21,41,.08);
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
    padding: 5px 10px;
    border-radius: 4px;
    transition: all 0.3s;
  }
  
  .user-info:hover {
    background-color: #f5f7fa;
  }
  
  .username {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }
  
  .main {
    background-color: #f5f7fa;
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