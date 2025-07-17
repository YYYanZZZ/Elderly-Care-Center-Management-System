<template>
  <view class="application-main">
    <view class="page-header">
      <view class="page-title">申请列表</view>
    </view>
    
    <!-- 申请类型切换 -->
    <view class="tab-container">
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'outing' }"
        @click="switchTab('outing')"
      >
        外出申请
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'checkout' }"
        @click="switchTab('checkout')"
      >
        退住申请
      </view>
    </view>
    
    <!-- 外出申请列表 -->
    <view v-if="activeTab === 'outing'" class="application-list">
      <!-- 搜索区域 -->
      <view class="search-section">
        <input 
          class="search-input" 
          v-model="outingSearchQuery" 
          placeholder="请输入客户姓名" 
          @confirm="handleOutingSearch"
        />
        <button class="search-btn" @click="handleOutingSearch">搜索</button>
        <button class="reset-btn" @click="handleOutingReset">重置</button>
      </view>
      
      <view v-if="outingLoading" class="loading-tips">加载中...</view>
      <view v-else-if="outingList.length === 0" class="empty-tips">暂无外出申请记录</view>
      <view v-else class="list-content">
        <view 
          v-for="item in outingList" 
          :key="item.goOutApply ? item.goOutApply.id : item.id" 
          class="application-card"
        >
          <view class="card-header">
            <text class="customer-name">{{ item.customerName || item.customer?.name || '未知客户' }}</text>
            <text class="status" :class="getStatusClass(item.goOutApply?.approveStatus || item.approveStatus)">
              {{ getStatusText(item.goOutApply?.approveStatus || item.approveStatus) }}
            </text>
          </view>
          <view class="card-content">
            <view class="info-row">
              <text class="label">外出事由：</text>
              <text class="value">{{ (item.goOutApply?.reason || item.reason) || '无' }}</text>
            </view>
            <view class="info-row">
              <text class="label">外出时间：</text>
              <text class="value">{{ formatDateTime(item.goOutApply?.goOutTime || item.goOutTime) }}</text>
            </view>
            <view class="info-row">
              <text class="label">预计回院：</text>
              <text class="value">{{ formatDateTime(item.goOutApply?.expectedReturnTime || item.expectedReturnTime) }}</text>
            </view>
            <view class="info-row">
              <text class="label">实际回院：</text>
              <text class="value">{{ formatDateTime(item.goOutApply?.comebackTime || item.comebackTime) || '未回院' }}</text>
            </view>
            <view class="info-row">
              <text class="label">确认状态：</text>
              <text class="value" :class="getConfirmClass(item.goOutApply?.isConfirmed || item.isConfirmed)">
                {{ (item.goOutApply?.isConfirmed || item.isConfirmed) === '确认' ? '已确认' : '未确认' }}
              </text>
            </view>
            <view class="info-row">
              <text class="label">审核人：</text>
              <text class="value">{{ item.goOutApply?.approveUserId || item.approveUserId || '未审核' }}</text>
            </view>
          </view>
          <view class="card-actions">
            <button 
              v-if="(item.goOutApply?.approveStatus || item.approveStatus) === '不通过'"
              class="resubmit-btn" 
              @click="resubmitApplication(item)"
            >
              再次提交
            </button>
          </view>
        </view>
      </view>
      
      <!-- 分页 -->
      <view v-if="outingTotal > 0" class="pagination">
        <text class="pagination-info">共 {{ outingTotal }} 条记录</text>
        <view class="pagination-controls">
          <button 
            class="page-btn" 
            :disabled="outingPage <= 1"
            @click="handleOutingPageChange(outingPage - 1)"
          >
            上一页
          </button>
          <text class="page-info">{{ outingPage }} / {{ Math.ceil(outingTotal / outingSize) }}</text>
          <button 
            class="page-btn" 
            :disabled="outingPage >= Math.ceil(outingTotal / outingSize)"
            @click="handleOutingPageChange(outingPage + 1)"
          >
            下一页
          </button>
        </view>
      </view>
    </view>
    
    <!-- 退住申请列表 -->
    <view v-if="activeTab === 'checkout'" class="application-list">
      <!-- 搜索区域 -->
      <view class="search-section">
        <input 
          class="search-input" 
          v-model="checkoutSearchQuery" 
          placeholder="请输入客户姓名" 
          @confirm="handleCheckoutSearch"
        />
        <button class="search-btn" @click="handleCheckoutSearch">搜索</button>
        <button class="reset-btn" @click="handleCheckoutReset">重置</button>
      </view>
      
      <view v-if="checkoutLoading" class="loading-tips">加载中...</view>
      <view v-else-if="checkoutList.length === 0" class="empty-tips">暂无退住申请记录</view>
      <view v-else class="list-content">
        <view 
          v-for="item in checkoutList" 
          :key="item.checkOutApply ? item.checkOutApply.id : item.id" 
          class="application-card"
        >
          <view class="card-header">
            <text class="customer-name">{{ item.customerName || item.customer?.name || '未知客户' }}</text>
            <text class="status" :class="getStatusClass(item.checkOutApply?.approveStatus || item.approveStatus)">
              {{ getStatusText(item.checkOutApply?.approveStatus || item.approveStatus) }}
            </text>
          </view>
          <view class="card-content">
            <view class="info-row">
              <text class="label">退住原因：</text>
              <text class="value">{{ (item.checkOutApply?.reason || item.reason) || '无' }}</text>
            </view>
            <view class="info-row">
              <text class="label">退住时间：</text>
              <text class="value">{{ formatDateTime(item.checkOutApply?.checkOutTime || item.checkOutTime) }}</text>
            </view>
            <view class="info-row">
              <text class="label">申请时间：</text>
              <text class="value">{{ formatDateTime(item.checkOutApply?.applyTime || item.applyTime) }}</text>
            </view>
            <view class="info-row">
              <text class="label">审核人：</text>
              <text class="value">{{ item.checkOutApply?.approveUserId || item.approveUserId || '未审核' }}</text>
            </view>
          </view>
          <view class="card-actions">
            <button 
              v-if="(item.checkOutApply?.approveStatus || item.approveStatus) === '不通过'"
              class="resubmit-btn" 
              @click="resubmitCheckoutApplication(item)"
            >
              再次提交
            </button>
          </view>
        </view>
      </view>
      
      <!-- 分页 -->
      <view v-if="checkoutTotal > 0" class="pagination">
        <text class="pagination-info">共 {{ checkoutTotal }} 条记录</text>
        <view class="pagination-controls">
          <button 
            class="page-btn" 
            :disabled="checkoutPage <= 1"
            @click="handleCheckoutPageChange(checkoutPage - 1)"
          >
            上一页
          </button>
          <text class="page-info">{{ checkoutPage }} / {{ Math.ceil(checkoutTotal / checkoutSize) }}</text>
          <button 
            class="page-btn" 
            :disabled="checkoutPage >= Math.ceil(checkoutTotal / checkoutSize)"
            @click="handleCheckoutPageChange(checkoutPage + 1)"
          >
            下一页
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'outing',
      
      // 外出申请相关
      outingSearchQuery: '',
      outingList: [],
      outingTotal: 0,
      outingPage: 1,
      outingSize: 10,
      outingLoading: false,
      
      // 退住申请相关
      checkoutSearchQuery: '',
      checkoutList: [],
      checkoutTotal: 0,
      checkoutPage: 1,
      checkoutSize: 10,
      checkoutLoading: false
    }
  },
  onLoad() {
    this.loadOutingList()
  },
  methods: {
    switchTab(tab) {
      this.activeTab = tab
      if (tab === 'outing' && this.outingList.length === 0) {
        this.loadOutingList()
      } else if (tab === 'checkout' && this.checkoutList.length === 0) {
        this.loadCheckoutList()
      }
    },
    
    // 外出申请相关方法
    async loadOutingList() {
      this.outingLoading = true
      try {
        const token = uni.getStorageSync('token')
        const requestData = {
          pageNum: this.outingPage,
          pageSize: this.outingSize,
          signal: 1
        }
        
        // 只有在有搜索内容时才传递customerName参数
        if (this.outingSearchQuery && this.outingSearchQuery.trim() !== '') {
          requestData.customerName = this.outingSearchQuery.trim()
        }
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:7000/customerservice/go-out-list',
            method: 'GET',
            data: requestData,
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        if (res.data && res.data.code === 200 && res.data.result) {
          const result = res.data.result
          
          if (Array.isArray(result)) {
            this.outingList = result
            this.outingTotal = result.length
          } else if (result.list && Array.isArray(result.list)) {
            this.outingList = result.list
            this.outingTotal = result.total || result.list.length
          } else {
            this.outingList = Array.isArray(result) ? result : []
            this.outingTotal = result.total || 0
          }
        } else {
          this.outingList = []
          this.outingTotal = 0
        }
      } catch (error) {
        console.error('获取外出申请列表失败:', error)
        this.outingList = []
        this.outingTotal = 0
      } finally {
        this.outingLoading = false
      }
    },
    
    handleOutingSearch() {
      this.outingPage = 1
      this.loadOutingList()
    },
    
    handleOutingReset() {
      this.outingSearchQuery = ''
      this.outingPage = 1
      this.loadOutingList()
    },
    
    handleOutingPageChange(page) {
      this.outingPage = page
      this.loadOutingList()
    },
    
    // 退住申请相关方法
    async loadCheckoutList() {
      this.checkoutLoading = true
      try {
        const token = uni.getStorageSync('token')
        const requestData = {
          pageNum: this.checkoutPage,
          pageSize: this.checkoutSize,
          signal: 1
        }
        
        // 只有在有搜索内容时才传递customerName参数
        if (this.checkoutSearchQuery && this.checkoutSearchQuery.trim() !== '') {
          requestData.customerName = this.checkoutSearchQuery.trim()
        }
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:7000/customerservice/check-out-list',
            method: 'GET',
            data: requestData,
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        if (res.data && res.data.code === 200 && res.data.result) {
          const result = res.data.result
          
          if (Array.isArray(result)) {
            this.checkoutList = result
            this.checkoutTotal = result.length
          } else if (result.list && Array.isArray(result.list)) {
            this.checkoutList = result.list
            this.checkoutTotal = result.total || result.list.length
          } else {
            this.checkoutList = Array.isArray(result) ? result : []
            this.checkoutTotal = result.total || 0
          }
        } else {
          this.checkoutList = []
          this.checkoutTotal = 0
        }
      } catch (error) {
        console.error('获取退住申请列表失败:', error)
        this.checkoutList = []
        this.checkoutTotal = 0
      } finally {
        this.checkoutLoading = false
      }
    },
    
    handleCheckoutSearch() {
      this.checkoutPage = 1
      this.loadCheckoutList()
    },
    
    handleCheckoutReset() {
      this.checkoutSearchQuery = ''
      this.checkoutPage = 1
      this.loadCheckoutList()
    },
    
    handleCheckoutPageChange(page) {
      this.checkoutPage = page
      this.loadCheckoutList()
    },
    
    // 通用方法
    getStatusClass(status) {
      switch (status) {
        case '待审核': return 'status-pending'
        case '通过': return 'status-approved'
        case '不通过': return 'status-rejected'
        default: return 'status-pending'
      }
    },
    
    getStatusText(status) {
      switch (status) {
        case '待审核': return '待审核'
        case '通过': return '已通过'
        case '不通过': return '已拒绝'
        default: return '待审核'
      }
    },
    
    getConfirmClass(isConfirmed) {
      return isConfirmed === '确认' ? 'confirmed' : 'unconfirmed'
    },
    
    formatDateTime(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
    },
    
    resubmitApplication(item) {
      const customerId = item.goOutApply?.customerId || item.customerId
      const customerName = item.customerName || item.customer?.name || '未知客户'
      uni.navigateTo({
        url: `/pages/customer/outingApply?id=${customerId}&name=${encodeURIComponent(customerName)}&resubmit=true`
      })
    },
    
    resubmitCheckoutApplication(item) {
      const customerId = item.checkOutApply?.customerId || item.customerId
      const customerName = item.customerName || item.customer?.name || '未知客户'
      uni.navigateTo({
        url: `/pages/customer/checkoutApply?id=${customerId}&name=${encodeURIComponent(customerName)}&resubmit=true`
      })
    }
  }
}
</script>

<style>
.application-main {
  padding: 36px 12px 0 12px;
  background: linear-gradient(135deg, #e0eafc 0%, #f9f6f2 100%);
  min-height: 100vh;
}
.page-header {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 18px;
}
.page-title {
  font-size: 26px;
  font-weight: 800;
  color: #2c405a;
  letter-spacing: 2px;
  text-shadow: 0 2px 8px #e0eafc;
  text-align: center;
}
.tab-container {
  display: flex;
  background: #fff;
  border-radius: 16px;
  padding: 6px;
  margin-bottom: 28px;
  box-shadow: 0 4px 16px #e0eafc;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 14px 0;
  border-radius: 12px;
  font-size: 17px;
  font-weight: 700;
  color: #7b8ba3;
  transition: all 0.3s;
  cursor: pointer;
}
.tab-item.active {
  background: linear-gradient(90deg, #007aff 0%, #4fc3f7 100%);
  color: #fff;
  box-shadow: 0 2px 8px #b3d8ff;
}
.search-section {
  display: flex;
  gap: 10px;
  margin-bottom: 18px;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px #e0eafc;
  padding: 10px 12px;
}
.search-input {
  flex: 1;
  padding: 12px 16px;
  border: 1.5px solid #b3d8ff;
  border-radius: 10px;
  font-size: 15px;
  background: #f7fafd;
  transition: border 0.2s, box-shadow 0.2s;
}
.search-input:focus {
  border: 1.5px solid #007aff;
  box-shadow: 0 2px 12px #b3d8ff;
}
.search-btn {
  background: linear-gradient(90deg, #007aff 0%, #4fc3f7 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  padding: 0 18px;
  font-size: 15px;
  font-weight: 700;
  height: 38px;
  box-shadow: 0 2px 8px #b3d8ff;
  transition: background 0.3s;
}
.reset-btn {
  background: #e0eafc;
  color: #007aff;
  border: none;
  border-radius: 10px;
  padding: 0 14px;
  font-size: 15px;
  font-weight: 600;
  height: 38px;
  box-shadow: 0 1px 4px #b3d8ff;
  transition: background 0.3s;
}
.search-btn:active {
  background: #007aff;
}
.reset-btn:active {
  background: #b3d8ff;
}
.application-list {
  margin-bottom: 24px;
}
.loading-tips, .empty-tips {
  color: #b0b0b0;
  text-align: center;
  padding: 48px 0;
  font-size: 16px;
  letter-spacing: 1px;
}
.list-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.application-card {
  background: #fff;
  border-radius: 20px;
  padding: 24px 20px 18px 20px;
  box-shadow: 0 8px 32px rgba(0, 122, 255, 0.08), 0 2px 8px #e0eafc;
  transition: box-shadow 0.3s;
}
.application-card:hover {
  box-shadow: 0 12px 40px rgba(0, 122, 255, 0.13), 0 4px 16px #b3d8ff;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.customer-name {
  font-size: 19px;
  font-weight: 800;
  color: #2c405a;
}
.status {
  padding: 4px 16px;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 1px;
}
.status-pending {
  background: #fff3cd;
  color: #856404;
}
.status-approved {
  background: #d4edda;
  color: #155724;
}
.status-rejected {
  background: #f8d7da;
  color: #721c24;
}
.card-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 2px;
}
.info-row {
  display: flex;
  align-items: center;
  font-size: 15px;
  margin-bottom: 2px;
}
.label {
  color: #4682b4;
  min-width: 80px;
  font-weight: 700;
  font-size: 15px;
}
.value {
  color: #2c405a;
  flex: 1;
  margin-left: 10px;
  font-size: 15px;
}
.confirmed {
  color: #155724;
  font-weight: 700;
}
.unconfirmed {
  color: #856404;
  font-weight: 700;
}
.card-actions {
  margin-top: 14px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}
.resubmit-btn {
  background: linear-gradient(90deg, #ffb347 0%, #ff7b7b 100%);
  color: #fff;
  border: none;
  padding: 8px 22px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 700;
  box-shadow: 0 2px 8px #ffd6d6;
  transition: background 0.3s;
}
.resubmit-btn:active {
  background: #ff7b7b;
}
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 28px;
  padding: 18px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 4px 16px #e0eafc;
}
.pagination-info {
  color: #666;
  font-size: 15px;
}
.pagination-controls {
  display: flex;
  align-items: center;
  gap: 14px;
}
.page-btn {
  padding: 8px 18px;
  border: 1.5px solid #b3d8ff;
  background: #f7fafd;
  border-radius: 8px;
  font-size: 15px;
  color: #007aff;
  font-weight: 600;
  transition: background 0.2s, color 0.2s;
}
.page-btn:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}
.page-info {
  font-size: 15px;
  color: #666;
  min-width: 60px;
  text-align: center;
}
</style> 