<script setup lang="ts">
import { User } from '@element-plus/icons-vue';
</script>

<template>
  <div class="guest-home">
    <el-row :gutter="20" justify="center">
      <el-col :span="24" style="display: flex; justify-content: center;">
        <el-card class="welcome-card">
          <div class="welcome-header">
            <el-icon style="font-size: 48px; color: #4CAF50;">
              <User />
            </el-icon>
            <h1 class="welcome-title">散客管家主页</h1>
            <p class="welcome-desc">系统内部人员专用 · 管理所有无护工客户</p>
          </div>
          <div class="welcome-content">
            <p>
              欢迎进入散客管家！<br>
              这里是系统内部人员管理所有未分配护工客户的专属页面。<br>
              您可以在此查看、维护和分配散客的相关信息。
            </p>
            <el-divider />
            <p style="color: #888;">如需操作，请通过左侧菜单进入相关功能模块。</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.guest-home {
  padding: 40px 0;
  background-color: #f7f9fd;
  min-height: calc(100vh - 60px);
  display: flex;
  align-items: center;
  justify-content: center;
}
.welcome-card {
  max-width: 500px;
  margin: 0 auto;
  border-radius: 16px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.10);
  background: #fff;
  text-align: center;
  padding: 40px 30px;
}
.welcome-header {
  margin-bottom: 24px;
}
.welcome-title {
  font-size: 32px;
  font-weight: 800;
  color: #2c3e50;
  margin: 16px 0 8px 0;
}
.welcome-desc {
  color: #4CAF50;
  font-size: 18px;
  margin-bottom: 0;
}
.welcome-content {
  font-size: 16px;
  color: #333;
  margin-top: 16px;
}
</style>