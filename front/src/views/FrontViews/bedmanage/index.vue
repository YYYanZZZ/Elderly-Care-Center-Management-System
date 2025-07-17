<template>
  <div class="bed-manage-container">
    <!-- 统计区域 -->
    <el-card class="stat-card">
      <div class="stat-list">
        <div class="stat-item">
          <div class="stat-title">总床位数</div>
          <div class="stat-value total">{{ totalBeds }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-title">空闲床位</div>
          <div class="stat-value free">{{ freeBeds }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-title">外出床位</div>
          <div class="stat-value outing">{{ outingBeds }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-title">维修床位</div>
          <div class="stat-value mend">{{ mendBeds }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-title">有人床位</div>
          <div class="stat-value occupied">{{ occupiedBeds }}</div>
        </div>
      </div>
    </el-card>

    <!-- 楼栋-楼层-房间-床位动态切换 -->
    <div>
      <BuildingSelector v-if="!selectedBuilding" :buildings="buildings" @select="onSelectBuilding" />
      <FloorSelector v-else-if="!selectedFloor" :floors="floors" @select="onSelectFloor"
        @back="selectedBuilding = null" />
      <RoomSelector v-else-if="!selectedRoom" :rooms="rooms" @select="onSelectRoom" @back="selectedFloor = null" />
      <BedViewer v-else :beds="beds" @back="selectedRoom = null" :bedCardWidth="200" :bedCardHeight="300"
        :bedImgSize="200" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import BuildingSelector from '@/components/building/BuildingSelector.vue'
import FloorSelector from '@/components/building/FloorSelector.vue'
import RoomSelector from '@/components/building/RoomSelector.vue'
import BedViewer from '@/components/building/BedViewer.vue'
import { getBuildingsApi, getFloorsApi, getRoomsApi, getBedsByRoomId } from '@/api/customer/checkin'
import { getBedNumsApi, getBedAvaiNumsApi, getBedOutNumsApi, getBedMendNumsApi, getBedPepNumsApi } from '@/api/bed/bed'
// 统计数据
const totalBeds = ref(0)
const freeBeds = ref(0)
const outingBeds = ref(0)
const mendBeds = ref(0)
const occupiedBeds = ref(0)

const buildings = ref<any[]>([])
const floors = ref<any[]>([])
const rooms = ref<any[]>([])
const beds = ref<any[]>([])
const selectedBuilding = ref<any>(null)
const selectedFloor = ref<any>(null)
const selectedRoom = ref<any>(null)


const loadBedStats = async () => {
  const [total, free, out, mend, pep] = await Promise.all([
    getBedNumsApi(),
    getBedAvaiNumsApi(),
    getBedOutNumsApi(),
    getBedMendNumsApi(),
    getBedPepNumsApi()
  ])
  totalBeds.value = total.result || 0
  freeBeds.value = free.result || 0
  outingBeds.value = out.result || 0
  mendBeds.value = mend.result || 0
  occupiedBeds.value = pep.result || 0
}
onMounted(() => {
  loadBedStats()
})

// 初始化加载楼栋
const loadBuildings = async () => {
  const res = await getBuildingsApi()
  if (res.code === 200 && res.result) {
    buildings.value = res.result
  } else {
    buildings.value = []
  }
}
loadBuildings()

const onSelectBuilding = async (building: any) => {
  selectedBuilding.value = building
  selectedFloor.value = null
  selectedRoom.value = null
  floors.value = []
  rooms.value = []
  beds.value = []
  // 加载楼层
  const res = await getFloorsApi(building.id)
  if (res.code === 200 && res.result) {
    floors.value = res.result
  } else {
    floors.value = []
  }
}
const onSelectFloor = async (floor: any) => {
  selectedFloor.value = floor
  selectedRoom.value = null
  rooms.value = []
  beds.value = []
  // 加载房间
  const res = await getRoomsApi(floor.id)
  if (res.code === 200 && res.result) {
    rooms.value = res.result
  } else {
    rooms.value = []
  }
}
const onSelectRoom = async (room: any) => {
  selectedRoom.value = room
  // 获取所有床位
  const res = await getBedsByRoomId(room.id)
  if (res.code === 200 && res.result) {
    beds.value = res.result
  } else {
    beds.value = []
  }
}
</script>

<style scoped lang="scss">
.bed-manage-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;

  .stat-card {
    margin-bottom: 20px;

    .stat-list {
      display: flex;
      gap: 40px;

      .stat-item {
        .stat-title {
          font-size: 14px;
          color: #888;
        }

        .stat-value {
          font-size: 28px;
          font-weight: bold;

          &.total {
            color: #409EFF;
          }

          &.free {
            color: #67C23A;
          }

          &.outing {
            color: #E6A23C;
          }

          &.occupied {
            color: #F56C6C;
          }
        }
      }
    }
  }

  .floor-select {
    margin-bottom: 20px;
  }

  .room-list {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;

    .room-card {
      width: 320px;
      min-height: 120px;

      .room-title {
        font-size: 18px;
        font-weight: 600;
        margin-bottom: 12px;
      }

      .bed-list {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;

        .bed-item {
          width: 60px;
          height: 40px;
          display: flex;
          align-items: center;
          justify-content: center;
          border-radius: 8px;
          font-size: 15px;
          background: #f5f7fa;
          border: 1.5px solid #dcdfe6;
          cursor: pointer;

          &.bed-free {
            background: #f0f9eb;
            border-color: #b7eb8f;
            color: #67C23A;
          }

          &.bed-outing {
            background: #fdf6ec;
            border-color: #f3d19e;
            color: #E6A23C;
          }

          &.bed-occupied {
            background: #fef0f0;
            border-color: #fab6b6;
            color: #F56C6C;
          }

          &.bed-unknown {
            background: #f4f4f5;
            border-color: #e4e7ed;
            color: #909399;
          }
        }
      }
    }
  }
}
</style>