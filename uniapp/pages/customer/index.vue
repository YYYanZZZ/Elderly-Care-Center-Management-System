<template>
  <view class="page-content">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <input
        v-model="searchName"
        class="search-input"
        placeholder="请输入客户姓名"
        confirm-type="search"
        @confirm="handleSearch"
      />
      <button class="search-btn" @click="handleSearch">查询</button>
      <button class="reset-btn" @click="handleReset">重置</button>
    </view>

    <!-- 客户列表 -->
    <scroll-view scroll-y class="customer-list">
      <view v-if="customerList.length === 0" class="empty-tips">暂无客户信息</view>
      <view v-for="item in customerList" :key="item.id" class="customer-item beautify-card">
        <view class="card-content">
          <view class="left-content">
            <view class="main-info">
              <text class="name">{{ item.name }}</text>
              <view class="customer-gender-status">
                <text class="customer-gender" :class="item.gender === '男' || item.gender === 1 || item.gender === '1' ? 'male' : (item.gender === '女' || item.gender === 2 || item.gender === '2' ? 'female' : 'unknown')">
                  {{
                    item.gender === '男' || item.gender === 1 || item.gender === '1'
                      ? '男'
                      : item.gender === '女' || item.gender === 2 || item.gender === '2'
                      ? '女'
                      : '未知'
                  }}
                </text>
                <text class="customer-status">{{ item.status || '未知' }}</text>
                <text class="customer-age">{{ item.age ? item.age + '岁' : '--' }}</text>
              </view>
            </view>
            <view class="info-row">
              <text class="label">手机号：</text>
              <text class="value">{{ item.phone || '无' }}</text>
            </view>
            <view class="info-row family-row">
              <view class="label-wrapper">
                <text class="label">家属联</text>
                <text class="label">系方式：</text>
              </view>
              <view class="value-wrapper">
                <text class="value phone">{{ item.familyPhone || '无' }}</text>
              </view>
            </view>
            <view class="info-row">
              <text class="label">楼号：</text>
              <text class="value">{{ item.building || '无' }}</text>
            </view>
            <view class="info-row">
              <text class="label">房间名：</text>
              <text class="value">{{ item.roomName || '无' }}</text>
            </view>
            <view class="info-row">
              <text class="label">床号：</text>
              <text class="value">{{ item.bedNo || '无' }}</text>
            </view>
          </view>
          
          <view class="right-content">
            <view class="all-btn-group">
              <button class="project-btn" @click="goDetail(item)">护理项目详情</button>
              <button class="project-btn" @click="goToRecord(item)">服务护理记录</button>
              <view class="project-btn"
                :class="{ disabled: item.status === '外出' }"
                :style="item.status === '外出' ? 'pointer-events: none; opacity: 0.5;' : ''"
                @click.stop.prevent="item.status !== '外出' && goToOutingApply(item)"
              >外出申请</view>
              <button class="project-btn" @click="goToCheckoutApply(item)">退住申请</button>
              <button class="project-btn" @click="goToDietConfig(item)">膳食配置</button>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>

    
  </view>
</template>

<script>
import { ref, onMounted } from 'vue'
import dayjs from 'dayjs'

export default {
  data() {
    return {
      searchName: '',
      customerList: [],
      page: 1,
      size: 10,
      total: 0,
    }
  },
  onLoad() {
    this.searchName = ''
    this.handleSearch()
  },
  setup() {
    const showRecordDialog = ref(false)
    const recordList = ref([])
    const recordLoading = ref(false)
    const currentCustomerId = ref(null)

    async function fetchNurseRecords(customerId) {
      recordLoading.value = true
      recordList.value = []
      try {
        const token = uni.getStorageSync('token')
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: `http://localhost:9000/careservice/record-list`,
            method: 'GET',
            data: { customerId },
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        if (res.data && res.data.code === 200) {
          recordList.value = res.data.result || []
        } else {
          recordList.value = []
        }
      } catch (e) {
        recordList.value = []
      } finally {
        recordLoading.value = false
      }
    }

    function openRecordDialog(customerId) {
      currentCustomerId.value = customerId
      showRecordDialog.value = true
      fetchNurseRecords(customerId)
    }
    function closeRecordDialog() {
      showRecordDialog.value = false
      recordList.value = []
      currentCustomerId.value = null
    }

    return {
      showRecordDialog,
      recordList,
      recordLoading,
      currentCustomerId,
      fetchNurseRecords,
      openRecordDialog,
      closeRecordDialog
    }
  },
  methods: {
    async handleSearch() {
      const token = uni.getStorageSync('token')
      const res = await new Promise((resolve, reject) => {
        uni.request({
          url: 'http://localhost:7000/customerservice/customers-by-caregiverId',
          method: 'GET',
          data: {
            page: this.page,
            size: this.size,
            name: this.searchName,
            signal: 1
          },
          header: { token },
          success: resolve,
          fail: reject
        })
      })
      const data = res.data
      const newList = (data.result.list || []).map(item => ({
        id: item.customer.id,
        name: item.customer.name,
        phone: item.customer.phone,
        familyPhone: item.customer.familyContact,
        gender: item.customer.gender,
		age: item.customer.age,               // ✅ 加上年龄
		status: item.customer.status,         // ✅ 加上状态
        building: item.buildingName,
        roomName: item.roomName,
        bedNo: item.bedNumber
      }))
      this.total = data.result.total
      this.customerList = newList
    },
    handleReset() {
      this.searchName = ''
      this.page = 1
      this.handleSearch()
    },
    goDetail(item) {
      uni.navigateTo({
        url: `/pages/customer/detail?id=${item.id}&status=${encodeURIComponent(item.status)}`
      })
    },
    goToRecord(item) {
      uni.navigateTo({
        url: `/pages/customer/record?id=${item.id}&name=${encodeURIComponent(item.name)}`
      })
    },
    goToOutingApply(item) {
      uni.navigateTo({
        url: `/pages/customer/outingApply?id=${item.id}&name=${encodeURIComponent(item.name)}`
      })
    },
    goToCheckoutApply(item) {
      uni.navigateTo({
        url: `/pages/customer/checkoutApply?id=${item.id}&name=${encodeURIComponent(item.name)}`
      })
    },
    goToDietConfig(item) {
      uni.navigateTo({
        url: `/pages/customer/dietConfig?id=${item.id}&name=${encodeURIComponent(item.name)}`
      })
    },
    getCustomerStatusTag(status) { /* ... */ return '' },
  }
}
</script>

<style>
.page-content {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0eafc 0%, #cfdef3 100%);
  padding: 0 0 30px 0;
}
.search-bar {
  display: flex;
  align-items: center;
  padding: 24px 18px 10px 18px;
  background: transparent;
  gap: 10px;
}
.search-input {
  flex: 1;
  height: 36px;
  border-radius: 8px;
  border: 1px solid #b3d8ff;
  padding: 0 12px;
  font-size: 15px;
  background: #fff;
  margin-right: 6px;
}
.search-btn, .reset-btn {
  background: linear-gradient(90deg, #4fc3f7 0%, #007aff 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0 18px;
  font-size: 15px;
  font-weight: 500;
  height: 36px;
  margin-left: 2px;
  box-shadow: 0 2px 8px #b3d8ff;
  transition: background 0.3s;
}
.search-btn:active, .reset-btn:active {
  background: #007aff;
}
.customer-list {
  padding: 0 14px;
  margin-top: 8px;
}
.beautify-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.07);
  margin-bottom: 22px;
  padding: 18px 18px 12px 18px;
  border: none;
  transition: box-shadow 0.3s;
  position: relative;
}
.beautify-card:after {
  content: '';
  display: block;
  position: absolute;
  left: 18px;
  right: 18px;
  bottom: 0;
  height: 1px;
  background: linear-gradient(90deg, #e0eafc 0%, #b3d8ff 100%);
  opacity: 0.3;
}
.card-content {
  display: flex;
  gap: 16px;
}
.left-content {
  flex: 1;
  min-width: 0;
}
.main-info {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}
.name {
  font-size: 18px;
  font-weight: bold;
  color: #222;
  letter-spacing: 1px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.customer-gender-status {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 8px;
}
.customer-gender {
  color: #4682b4;
  font-weight: 600;
}
.customer-status {
  color: #e6a23c;
  font-size: 14px;
  margin-left: 6px;
  font-weight: 600;
}
.customer-age {
  color: #888;
  font-size: 14px;
  margin-left: 6px;
}
.right-content {
  width: 130px;
  display: flex;
  align-items: center;
}
.all-btn-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  align-items: flex-start;
}
.project-btn {
  height: 32px;
  min-width: 80px;
  background: linear-gradient(135deg, #4fc3f7 0%, #007aff 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  box-shadow: 0 2px 6px rgba(0, 122, 255, 0.10);
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin: 0;
  box-sizing: border-box;
}
.project-btn:active {
  background: #007aff;
  transform: translateY(1px);
  box-shadow: 0 1px 3px rgba(0, 122, 255, 0.13);
}
.project-btn.disabled {
  background: #e0eafc;
  color: #b0b0b0;
  cursor: not-allowed;
  box-shadow: none;
}
.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 15px;
}
.label {
  color: #4682b4;
  min-width: 80px;
  font-weight: 600;
  text-align: left;
}
.value {
  color: #222;
  font-weight: 500;
  margin-left: 8px;
  flex: 1;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.value.phone {
  max-width: 180px;
}
.family-row {
  align-items: center;
  min-height: 40px;
}
.label-wrapper {
  display: flex;
  flex-direction: column;
  min-width: 80px;
  line-height: 1.2;
}
.value-wrapper {
  display: flex;
  align-items: center;
  height: 100%;
}
.empty-tips {
  color: #aaa;
  text-align: center;
  padding: 32px 0 0 0;
  font-size: 16px;
}
.record-dialog-mask {
  position: fixed;
  left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.18);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}
.record-dialog {
  width: 90vw;
  max-width: 420px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0, 122, 255, 0.13);
  padding: 22px 18px 18px 18px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}
.record-dialog-title {
  font-size: 20px;
  font-weight: 700;
  color: #007aff;
  margin-bottom: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.close-btn {
  font-size: 22px;
  color: #bbb;
  font-weight: 700;
  cursor: pointer;
  margin-left: 10px;
}
.record-loading, .record-empty {
  color: #aaa;
  text-align: center;
  padding: 32px 0 0 0;
  font-size: 16px;
}
.record-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 60vh;
  overflow-y: auto;
}
.record-card {
  background: linear-gradient(120deg, #fafdff 60%, #e0eafc 100%);
  border-radius: 10px;
  box-shadow: 0 2px 8px #e3f2fd;
  padding: 14px 12px 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.record-row {
  display: flex;
  align-items: center;
  font-size: 15px;
}
.record-row .label {
  color: #4682b4;
  min-width: 70px;
  font-weight: 600;
}
.record-row .value {
  color: #222;
  font-weight: 500;
  margin-left: 6px;
  flex: 1;
  text-align: left;
}
.diet-btn {
  background: linear-gradient(90deg, #ffd86a 0%, #ffb347 100%);
  color: #fff;
}
.diet-btn:active {
  background: #ffb347;
}
</style>