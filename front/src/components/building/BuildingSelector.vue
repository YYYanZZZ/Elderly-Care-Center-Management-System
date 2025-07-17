<template>
  <div class="building-list">
    <transition-group name="fade-zoom" tag="div" class="building-list-inner">
      <el-card
        v-for="building in buildings"
        :key="building.id"
        class="building-card"
        @click="$emit('select', building)"
        shadow="always"
      >
        <el-image 
          :src="building.img || defaultImg" 
          fit="cover" 
          class="building-img"
          :preview-src-list="building.img ? [building.img] : [defaultImg]"
        />
        <el-descriptions
          class="building-info-table"
          :column="2"
          border
          size="small"
          style="margin: 12px 0 0 0; width: 90%;"
        >
          <el-descriptions-item label="楼号">{{ building.name }}</el-descriptions-item>
          <el-descriptions-item label="楼层数">{{ building.capacity || '-' }}</el-descriptions-item>
        </el-descriptions>
        
      </el-card>
    </transition-group>
  </div>
</template>

<script setup lang="ts">
defineProps<{ buildings: any[] }>()
const defaultImg = '/img/building-default.png'
</script>

<style scoped>
.building-list {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  min-height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #f5f7fa;
  box-sizing: border-box;
  padding: 32px 16px 0 16px;
}

.building-list-inner {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 48px;
  justify-items: center;
  margin-bottom: 24px;
}

.building-card {
  width: 320px;
  min-height: 260px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 8px 32px 0 rgba(64,158,255,0.18);
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: transform 0.25s, box-shadow 0.25s;
  cursor: pointer;
  background: #fff;
}
.building-card:hover {
  transform: scale(1.04);
  box-shadow: 0 16px 48px 0 rgba(64,158,255,0.25);
}
.building-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 18px;
  box-shadow: 0 2px 16px 0 rgba(64,158,255,0.10);
}
.building-info {
  width: 100%;
  padding: 16px 24px 16px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.building-name {
  font-size: 28px;
  font-weight: 800;
  color: #409EFF;
  margin-bottom: 12px;
  letter-spacing: 2px;
  word-break: break-all;
  line-height: 1.2;
  width: 100%;
  text-align: left;
  padding-left: 12px;
}
.building-desc {
  font-size: 16px;
  color: #606266;
  text-align: center;
  line-height: 1.5;
  margin-top: 4px;
}
.fade-zoom-enter-active, .fade-zoom-leave-active {
  transition: all 0.4s cubic-bezier(.55,0,.1,1);
}
.fade-zoom-enter-from, .fade-zoom-leave-to {
  opacity: 0;
  transform: scale(0.8);
}
@media screen and (max-width: 900px) {
  .building-card {
    width: 90vw;
    min-height: 320px;
  }
  .building-img {
    height: 140px;
  }
}

.room-card {
  width: 100%;
  max-width: 440px;
  min-width: 320px;
  cursor: pointer;
  border-radius: 18px;
  transition: all 0.3s ease;
  background: #fff;
  border: none;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 16px;
}

.room-img-container {
  width: 100%;
  height: 140px;
  overflow: hidden;
  position: relative;
  margin-bottom: 8px;
}

.room-info-table {
  width: 100% !important;
  margin-bottom: 4px;
}

.room-name {
  margin-bottom: 0;
  margin-top: 4px;
  font-size: 18px;
  font-weight: 600;
  color: #E6A23C;
  text-align: center;
}
</style>