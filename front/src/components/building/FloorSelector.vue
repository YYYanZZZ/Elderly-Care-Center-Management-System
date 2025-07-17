<template>
  <div class="floor-list">
    <transition-group name="fade-zoom" tag="div" class="floor-list-inner">
      <el-card
        v-for="floor in floors"
        :key="floor.id"
        class="floor-card"
        @click="$emit('select', floor)"
        shadow="always"
      >
        <el-image 
          :src="floor.img || defaultImg" 
          fit="cover" 
          class="floor-img"
          :preview-src-list="floor.img ? [floor.img] : []"
        />
        <div class="floor-info">
        <div class="floor-name">{{ floor.name }}</div>
          <div class="floor-desc" v-if="floor.description">{{ floor.description }}</div>
        </div>
      </el-card>
    </transition-group>
    <div class="back-btn-wrap">
      <el-button class="back-btn" @click="$emit('back')" type="primary" plain round>
        <el-icon><Back /></el-icon>
        返回楼栋
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Back } from '@element-plus/icons-vue'
defineProps<{ floors: any[] }>()
const defaultImg = '/img/floor.png'
</script>

<style scoped>
.floor-list {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  min-height: 80vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #f5f7fa;
  box-sizing: border-box;
  padding: 32px 16px 0 16px;
}

.floor-list-inner {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 32px;
  justify-items: center;
  margin-bottom: 24px;
}

.floor-card {
  width: 200px;
  min-height: 260px;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 4px 16px 0 rgba(103,194,58,0.12);
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: transform 0.22s, box-shadow 0.22s;
  cursor: pointer;
  background: #fff;
  border: none;
}
.floor-card:hover {
  transform: scale(1.04);
  box-shadow: 0 12px 32px 0 rgba(103,194,58,0.18);
}
.floor-img {
  width: 100%;
  height: 140px;
  object-fit: cover;
  border-radius: 12px 12px 0 0;
  box-shadow: 0 2px 8px 0 rgba(103,194,58,0.10);
  margin-bottom: 0;
}
.floor-info {
  width: 100%;
  padding: 18px 12px 10px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.floor-name {
  font-size: 20px;
  font-weight: 700;
  color: #67C23A;
  margin-bottom: 8px;
  text-align: center;
  letter-spacing: 1px;
  word-break: break-all;
  line-height: 1.2;
}
.floor-desc {
  font-size: 14px;
  color: #606266;
  text-align: center;
  line-height: 1.5;
  margin-top: 2px;
}
.back-btn-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.back-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 10px 20px;
  font-size: 15px;
}
.fade-zoom-enter-active, .fade-zoom-leave-active {
  transition: all 0.4s cubic-bezier(.55,0,.1,1);
}
.fade-zoom-enter-from, .fade-zoom-leave-to {
  opacity: 0;
  transform: scale(0.8);
}
@media screen and (max-width: 900px) {
  .floor-list {
    max-width: 100vw;
    padding: 16px 2vw 0 2vw;
  }
  .floor-card {
    width: 90vw;
    min-height: 180px;
  }
  .floor-img {
    height: 90px;
  }
}
</style>