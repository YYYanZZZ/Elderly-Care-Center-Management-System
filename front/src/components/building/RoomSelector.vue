<template>
  <div class="room-list">
    <transition-group name="fade-zoom" tag="div" class="room-list-inner">
      <el-card
        v-for="room in rooms"
        :key="room.id"
        class="room-card"
        @click="$emit('select', room)"
        shadow="hover"
      >
        <div class="room-img-container">
          <el-image 
            :src="room.img || defaultImg" 
            fit="cover" 
            class="room-img"
            :preview-src-list="room.img ? [room.img] : []"
          >
            <template #error>
              <div class="img-error">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </template>
          </el-image>
        </div>
        <el-descriptions
          class="room-info-table"
          :column="3"
          border
          size="small"
          style="margin: 10px 0 0 0; width: 100%;"
        >
          <el-descriptions-item label="房间名">{{ room.name }}</el-descriptions-item>
          <el-descriptions-item label="总床位数">{{ room.roomType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="剩余床位数">{{ room.available == null || room.available === '' ? 0 : room.available }}</el-descriptions-item>
        </el-descriptions>
        <div class="room-info">
          <div class="room-desc" v-if="room.description">{{ room.description }}</div>
          <div class="room-status" v-if="room.status">
            <el-tag :type="room.status === '空闲' ? 'success' : 'warning'" size="small">
              {{ room.status }}
            </el-tag>
          </div>
        </div>
      </el-card>
    </transition-group>
    <div class="back-btn-wrap">
      <el-button class="back-btn" @click="$emit('back')" type="primary" plain round>
        <el-icon><Back /></el-icon>
        返回楼层
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Picture, Back } from '@element-plus/icons-vue'
defineProps<{ rooms: any[] }>()
const defaultImg = '/img/room.png'
</script>

<style scoped>
.room-list {
  width: 100%;
  padding: 20px;
}

.room-list-inner {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 32px;
  justify-items: center;
  max-width: 1200px;
  margin: 0 auto 24px;
}

.room-card {
  width: 100%;
  max-width: 440px;
  min-width: 320px;
  min-height: 320px;
  cursor: pointer;
  border-radius: 18px;
  transition: all 0.3s ease;
  background: #fff;
  border: none;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.room-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(230, 162, 60, 0.15);
}

.room-img-container {
  width: 100%;
  height: 180px;
  overflow: hidden;
  position: relative;
}

.room-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.room-card:hover .room-img {
  transform: scale(1.05);
}

.room-info {
  padding: 12px;
}

.room-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 8px;
}

.room-status {
  display: flex;
  justify-content: flex-end;
}

.img-error {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
  gap: 8px;
}

.img-error .el-icon {
  font-size: 24px;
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
  padding: 12px 24px;
  font-size: 16px;
}

.fade-zoom-enter-active,
.fade-zoom-leave-active {
  transition: all 0.4s cubic-bezier(0.55, 0, 0.1, 1);
}

.fade-zoom-enter-from,
.fade-zoom-leave-to {
  opacity: 0;
  transform: scale(0.8);
}

.room-info-table {
  width: 100% !important;
  margin-bottom: 0;
}

.room-info-table .el-descriptions__cell {
  white-space: nowrap;
}

@media screen and (max-width: 768px) {
  .room-list-inner {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 16px;
  }
  
  .room-card {
    max-width: 160px;
  }
  
  .room-img-container {
    height: 90px;
  }
  
  .room-desc {
    font-size: 15px;
  }
}
</style>