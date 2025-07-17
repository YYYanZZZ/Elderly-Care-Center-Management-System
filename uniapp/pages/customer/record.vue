<template>
  <view class="record-page">
    <view class="header">
      <text class="title">{{ customerName }}的护理记录</text>
    </view>
    <view v-if="loading" class="record-loading">加载中...</view>
    <view v-else-if="recordList.length === 0" class="record-empty">暂无护理记录</view>
    <scroll-view v-else scroll-y class="record-list">
      <view v-for="item in recordList" :key="item.id" class="record-card">
        <view class="row main-row">
          <text class="project-name">{{ item.projectName }}</text>
          <button class="remove-btn" :disabled="item.isDeleted === 1" @click="openRemoveDialog(item)">
            {{ item.isDeleted === 1 ? '已移除' : '移除' }}
          </button>
        </view>
        <view class="row"><text class="label">护理人员：</text><text class="value">{{ item.caregiverName }}</text></view>
        <view class="row time-row">
          <text class="label">护理时间：</text>
          <view class="time-block">
            <text class="time-start">{{ formatDate(item.careStartTime) }}</text>
            <view class="time-line"></view>
            <text class="time-end">{{ formatDate(item.careEndTime) }}</text>
          </view>
        </view>
        <view class="row"><text class="label">护理时长：</text><text class="value">{{ item.recordTime }}</text></view>
        <view class="row"><text class="label">护理数量：</text><text class="value">{{ item.quantity }}</text></view>
        <view class="row"><text class="label">备注：</text><text class="value">{{ item.mark || '无' }}</text></view>
      </view>
    </scroll-view>
    <!-- 移除确认弹窗 -->
    <view v-if="showRemoveDialog" class="remove-mask" @click.self="closeRemoveDialog">
      <view class="remove-dialog">
        <view class="remove-title">确认移除</view>
        <view class="remove-content">确定要移除该护理记录吗？移除后记录将被隐藏。</view>
        <view class="remove-btns">
          <button class="cancel-btn" @click="closeRemoveDialog">取消</button>
          <button class="confirm-btn" @click="confirmRemove">确定移除</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      recordList: [],
      loading: false,
      customerName: '',
      customerId: '',
      showRemoveDialog: false,
      selectedRecord: null
    }
  },
  methods: {
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth()+1).toString().padStart(2,'0')}-${date.getDate().toString().padStart(2,'0')} ${date.getHours().toString().padStart(2,'0')}:${date.getMinutes().toString().padStart(2,'0')}`
    },
    loadRecords() {
      this.loading = true
      this.recordList = []
      const token = uni.getStorageSync('token')
      uni.request({
        url: 'http://localhost:9000/careservice/record-list',
        method: 'GET',
        data: {
          customerId: this.customerId,
          caregiver: 1,
          page: 1,
          size: 20
        },
        header: { token },
        success: res => {
          if (res.data && res.data.code === 200) {
            this.recordList = (res.data.result.records || [])
          } else {
            this.recordList = []
            uni.showToast({ title: '获取失败', icon: 'none' })
          }
        },
        fail: () => {
          this.recordList = []
          uni.showToast({ title: '网络错误', icon: 'none' })
        },
        complete: () => {
          this.loading = false
        }
      })
    },
    openRemoveDialog(item) {
      if (item.isDeleted === 1) {
        uni.showToast({ title: '该记录已被移除', icon: 'none' })
        return
      }
      this.selectedRecord = item
      this.showRemoveDialog = true
    },
    closeRemoveDialog() {
      this.showRemoveDialog = false
      this.selectedRecord = null
    },
    confirmRemove() {
      if (!this.selectedRecord) return
      const id = this.selectedRecord.id
      uni.request({
        url: `http://localhost:9000/careservice/delete-record?id=${id}`,
        method: 'POST',
        success: res => {
          if (res.data && res.data.code === 200) {
            uni.showToast({ title: '记录已移除', icon: 'success' })
            this.closeRemoveDialog()
            this.loadRecords()
          } else {
            uni.showToast({ title: res.data.message || '移除失败', icon: 'none' })
          }
        },
        fail: () => {
          uni.showToast({ title: '网络错误', icon: 'none' })
        }
      })
    }
  },
  onLoad(options) {
    this.customerId = options.id
    this.customerName = decodeURIComponent(options.name || '')
    this.loadRecords()
  }
}
</script>

<style>
.record-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0eafc 0%, #cfdef3 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-bottom: 30px;
}
.header {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 32px 0 18px 0;
  padding: 0 18px;
}
.title {
  font-size: 20px;
  font-weight: 700;
  color: #1976d2;
  letter-spacing: 1px;
  text-align: center;
  flex: 1;
}
.record-loading, .record-empty {
  color: #aaa;
  text-align: center;
  padding: 32px 0 0 0;
  font-size: 16px;
}
.record-list {
  width: 92%;
  max-height: 70vh;
  margin-top: 10px;
}
.record-card {
  background: linear-gradient(120deg, #fafdff 60%, #e0eafc 100%);
  border-radius: 14px;
  box-shadow: 0 4px 18px rgba(0, 122, 255, 0.10);
  padding: 18px 16px 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 7px;
  margin-bottom: 16px;
  position: relative;
}
.main-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2px;
}
.project-name {
  font-size: 17px;
  font-weight: bold;
  color: #1976d2;
  letter-spacing: 1px;
}
.remove-btn {
  background: linear-gradient(90deg, #ffb6b9 0%, #f56c6c 100%);
  color: #fff;
  border: none;
  border-radius: 7px;
  font-size: 13px;
  font-weight: 600;
  padding: 0 18px;
  height: 30px;
  min-width: 70px;
  box-shadow: 0 2px 8px #f8bbd0;
  margin-left: 10px;
  transition: background 0.3s;
}
.remove-btn:active {
  background: #f56c6c;
}
.remove-btn[disabled] {
  background: #eee;
  color: #aaa;
}
.row {
  display: flex;
  align-items: center;
  font-size: 15px;
}
.label {
  color: #4682b4;
  min-width: 70px;
  font-weight: 600;
}
.value {
  color: #222;
  font-weight: 500;
  margin-left: 6px;
  flex: 1;
  text-align: left;
}
.time-row {
  align-items: flex-start;
}
.time-block {
  display: flex;
  flex-direction: column;
  margin-left: 6px;
  flex: 1;
}
.time-start, .time-end {
  color: #1976d2;
  font-weight: 600;
  font-size: 15px;
  line-height: 1.5;
}
.time-line {
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, #b2bec3 0%, #dfe6e9 100%);
  margin: 2px 0 2px 0;
}
/* 移除弹窗 */
.remove-mask {
  position: fixed;
  left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.18);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}
.remove-dialog {
  width: 80vw;
  max-width: 340px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0, 122, 255, 0.13);
  padding: 28px 18px 18px 18px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}
.remove-title {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
  margin-bottom: 16px;
  text-align: center;
}
.remove-content {
  color: #333;
  font-size: 15px;
  margin-bottom: 22px;
  text-align: center;
}
.remove-btns {
  display: flex;
  justify-content: space-between;
  gap: 18px;
}
.cancel-btn, .confirm-btn {
  flex: 1;
  height: 36px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  border: none;
}
.cancel-btn {
  background: #eee;
  color: #888;
}
.confirm-btn {
  background: linear-gradient(90deg, #ffb6b9 0%, #f56c6c 100%);
  color: #fff;
}
.confirm-btn:active {
  background: #f56c6c;
}
</style> 