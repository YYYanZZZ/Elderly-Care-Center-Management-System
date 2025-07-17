<template>
  <div class="bed-list">
    <transition-group name="fade-zoom" tag="div" class="bed-list-inner">
      <el-card
        v-for="bed in props.beds.slice(0, 4)"
        :key="bed.id"
        class="bed-card"
        shadow="hover"
        :style="{
          width: (props.bedCardWidth || 140) + 'px',
          minHeight: (props.bedCardHeight || 180) + 'px'
        }"
      >
        <el-image :src="bed.img || defaultImg" fit="cover" class="bed-img"
          :style="{
            width: (props.bedImgSize || 72) + 'px',
            height: (props.bedImgSize || 72) + 'px'
          }"
        >
          <template #error>
            <div class="img-error">
              <el-icon><Picture /></el-icon>
              <span>无图</span>
            </div>
          </template>
        </el-image>
        <div class="bed-name">{{ bed.name }}</div>
        <el-tag :type="getTagType(bed.status)" size="large" class="bed-tag">{{ getStatusText(bed.status) }}</el-tag>
      </el-card>
    </transition-group>
    <div class="back-btn-wrap">
      <el-button class="back-btn" @click="$emit('back')" type="info" plain round>返回房间</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
import { Picture } from '@element-plus/icons-vue'

interface BedStatusInfo { text: string; type: string }
const bedStatusMap: { [key: number]: BedStatusInfo } = {
  0: { text: '空闲', type: 'success' },
  1: { text: '占用', type: 'danger' },
  2: { text: '外出', type: 'warning' },
  3: { text: '维修', type: 'info' }
}

const props = defineProps<{
  beds: any[],
  bedCardWidth?: number,
  bedCardHeight?: number,
  bedImgSize?: number
}>()
const defaultImg = '/img/bed.png'
const getTagType = (status: number): 'success' | 'danger' | 'warning' | 'info' => bedStatusMap[status]?.type as any || 'info'
const getStatusText = (status: number) => bedStatusMap[status]?.text || '未知'
</script>
<style scoped>
.bed-list {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.bed-list-inner {
  display: flex;
  gap: 36px;
  margin-bottom: 18px;
  flex-wrap: wrap;
  justify-content: center;
}
.bed-card {
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 8px;
  cursor: pointer;
  text-align: center;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 12px 0 rgba(64,158,255,0.08);
}
.bed-card:hover {
  transform: scale(1.07);
  box-shadow: 0 8px 32px 0 rgba(64,158,255,0.18);
}
.bed-img {
  border-radius: 12px;
  box-shadow: 0 1px 8px 0 rgba(64,158,255,0.10);
  margin: 8px auto 8px auto;
}
.bed-name {
  font-size: 18px;
  font-weight: 700;
  margin: 8px 0 4px 0;
  color: #409EFF;
}
.bed-tag {
  margin-top: 6px;
  font-size: 15px;
  font-weight: 600;
}
.img-error {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #bbb;
  font-size: 14px;
}
.back-btn-wrap {
  display: flex;
  justify-content: center;
}
.fade-zoom-enter-active, .fade-zoom-leave-active {
  transition: all 0.4s cubic-bezier(.55,0,.1,1);
}
.fade-zoom-enter-from, .fade-zoom-leave-to {
  opacity: 0;
  transform: scale(0.8);
}
</style>