<template>
  <view class="diet-config-main">
    <view class="page-header">
      <view class="page-title">膳食配置</view>
      <view class="customer-name">{{ customerName }}</view>
    </view>
    
    <!-- 膳食周期信息 -->
    <view class="diet-cycle-card beautify-card">
      <view class="card-title">膳食周期</view>
      <view v-if="loading" class="loading-tips">加载中...</view>
      <view v-else-if="!dietCycle" class="empty-tips">暂无膳食周期信息</view>
      <view v-else class="cycle-info">
        <view class="info-row">
          <text class="label">当前周期：</text>
          <text class="value">{{ dietCycle.cycleName || '未分配' }}</text>
        </view>
      </view>
    </view>

    <!-- 特殊需求配置 -->
    <view class="special-need-card beautify-card">
      <view class="card-title">特殊需求</view>
      <view class="form-section">
        <textarea 
          class="need-textarea" 
          v-model="specialNeed" 
          placeholder="请输入客户的特殊膳食需求，如过敏、忌口、偏好等"
          :maxlength="500"
        />
        <view class="char-count">{{ specialNeed.length }}/500</view>
      </view>
      <view class="action-buttons">
        <button class="save-btn" @click="saveSpecialNeed" :disabled="saving">
          {{ saving ? '保存中...' : '保存特殊需求' }}
        </button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      customerId: '',
      customerName: '',
      dietCycle: null,
      specialNeed: '',
      loading: false,
      saving: false
    }
  },
  onLoad(options) {
    this.customerId = options.id
    this.customerName = options.name ? decodeURIComponent(options.name) : ''
    this.fetchDietCycle()
    this.fetchSpecialNeed()
  },
  methods: {
    async fetchDietCycle() {
      this.loading = true
      try {
        console.log('获取膳食周期信息，客户:', this.customerName)
        
        const token = uni.getStorageSync('token')
        if (!token) {
          console.error('Token不存在，请重新登录')
          uni.showToast({ title: '请重新登录', icon: 'none' })
          return
        }
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:2000/foodservice/caregiver-query-customers',
            method: 'GET',
            data: { 
              page: 1,
              size: 100,
              customerName: this.customerName
            },
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        console.log('客户信息接口完整返回:', res.data)
        
        if (res.data && res.data.code === 200 && res.data.result && Array.isArray(res.data.result.list)) {
          console.log('客户列表数据:', res.data.result.list)
          
          // 查找当前客户的信息
          const customerInfo = res.data.result.list.find((item) => {
            const customer = item.customer || {}
            console.log('检查客户:', customer.name, 'vs', this.customerName, 'ID:', customer.id, 'vs', this.customerId)
            return customer.id == this.customerId || customer.name === this.customerName
          })
          
          console.log('找到的客户信息:', customerInfo)
          
          if (customerInfo) {
            const customer = customerInfo.customer || {}
            console.log('客户详细信息:', customer)
            console.log('客户信息顶层字段:', customerInfo)
            console.log('客户信息所有字段:', Object.keys(customerInfo))
            console.log('客户对象所有字段:', Object.keys(customer))
            
            // 获取周期ID
            const cycleId = customer.cycleId || customerInfo.cycleId
            console.log('客户分配的周期ID:', cycleId)
            
            if (cycleId && (customer.cycleName || customerInfo.cycleName)) {
              // 有周期ID和周期名称，直接使用客户信息中的周期数据
              const cycleName = customer.cycleName || customerInfo.cycleName || '未知周期'
              const cycleType = customer.cycleType || customerInfo.cycleType || ''
              
              this.dietCycle = {
                cycleName: cycleType ? `${cycleName}(${cycleType})` : cycleName,
                startDate: '', // 暂时不显示起止时间
                endDate: ''
              }
              console.log('从客户信息中获取的周期:', this.dietCycle)
            } else {
              // 没有分配周期
              this.dietCycle = {
                cycleName: '未分配周期',
                startDate: '',
                endDate: ''
              }
            }
            
            // 特殊需求从顶层字段读取
            this.specialNeed = customerInfo.remark || customer.remark || ''
            console.log('设置的特殊需求:', this.specialNeed)
            
          } else {
            console.log('未找到匹配的客户信息')
            this.dietCycle = null
            this.specialNeed = ''
          }
        } else if (res.data && res.data.code === 401) {
          console.error('Token失效，请重新登录')
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/login' })
          }, 1500)
        } else {
          console.log('客户信息接口返回:', res.data)
          this.dietCycle = null
        }
        
      } catch (error) {
        console.error('获取膳食周期失败:', error)
        this.dietCycle = null
      } finally {
        this.loading = false
      }
    },
    
    async fetchCycleDetail(cycleId) {
      try {
        console.log('查询周期详情，周期ID:', cycleId)
        
        const token = uni.getStorageSync('token')
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: `http://localhost:2000/foodservice/cycle/list-cycles`,
            method: 'GET',
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        console.log('周期列表接口返回:', res.data)
        
        if (res.data && res.data.code === 200 && res.data.result) {
          // 从周期列表中查找指定ID的周期
          const cycles = res.data.result
          const targetCycle = cycles.find(cycle => cycle.id == cycleId)
          
          if (targetCycle) {
            this.dietCycle = {
              cycleName: this.dietCycle.cycleName, // 保持原有的周期名称
              startDate: targetCycle.startDate || '',
              endDate: targetCycle.endDate || ''
            }
            console.log('设置的周期信息:', this.dietCycle)
          } else {
            console.log('未找到指定的周期信息')
            // 保持原有的周期名称，起止时间留空
          }
        } else {
          console.log('周期列表查询失败:', res.data)
          // 保持原有的周期名称，起止时间留空
        }
        
      } catch (error) {
        console.error('查询周期详情失败:', error)
        // 保持原有的周期名称，起止时间留空
      }
    },
    
    async fetchSpecialNeed() {
      try {
        console.log('获取特殊需求信息，客户:', this.customerName)
        
        const token = uni.getStorageSync('token')
        if (!token) {
          console.error('Token不存在，请重新登录')
          return
        }
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:2000/foodservice/caregiver-query-customers',
            method: 'GET',
            data: { 
              page: 1,
              size: 100,
              customerName: this.customerName
            },
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        console.log('特殊需求接口完整返回:', res.data)
        
        if (res.data && res.data.code === 200 && res.data.result && Array.isArray(res.data.result.list)) {
          // 查找当前客户的信息
          const customerInfo = res.data.result.list.find((item) => {
            const customer = item.customer || {}
            return customer.id == this.customerId || customer.name === this.customerName
          })
          
          console.log('特殊需求客户信息:', customerInfo)
          
          if (customerInfo) {
            const customer = customerInfo.customer || {}
            console.log('特殊需求详细信息:', {
              customerRemark: customer.remark,
              infoRemark: customerInfo.remark
            })
            // 特殊需求从顶层字段读取
            this.specialNeed = customerInfo.remark || customer.remark || ''
            console.log('设置的特殊需求:', this.specialNeed)
          } else {
            console.log('未找到匹配的客户信息')
            this.specialNeed = ''
          }
        } else if (res.data && res.data.code === 401) {
          console.error('Token失效，请重新登录')
          return
        } else {
          console.log('特殊需求接口返回:', res.data)
          this.specialNeed = ''
        }
        
      } catch (error) {
        console.error('获取特殊需求失败:', error)
        this.specialNeed = ''
      }
    },
    
    async saveSpecialNeed() {
      if (!this.specialNeed.trim()) {
        uni.showToast({ title: '请输入特殊需求', icon: 'none' })
        return
      }
      
      this.saving = true
      try {
        console.log('保存特殊需求:', this.specialNeed)
        
        const token = uni.getStorageSync('token')
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:2000/foodservice/update-remark',
            method: 'GET',
            data: {
              customerId: this.customerId,
              remark: this.specialNeed.trim()
            },
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        
        if (res.data && res.data.code === 200) {
          uni.showToast({ title: '特殊需求保存成功', icon: 'success' })
        } else {
          console.log('保存特殊需求接口返回:', res.data)
          uni.showToast({ title: res.data?.msg || '保存失败', icon: 'none' })
        }
        
      } catch (error) {
        console.error('保存特殊需求失败:', error)
        uni.showToast({ title: '网络错误', icon: 'none' })
      } finally {
        this.saving = false
      }
    },
    
    formatDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    }
  }
}
</script>

<style>
.diet-config-main {
  padding: 32px 18px 0 18px;
  background: #f7fafd;
  min-height: 100vh;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #007aff;
  margin-bottom: 12px;
}

.customer-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  background: linear-gradient(135deg, #4fc3f7 0%, #007aff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.beautify-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.07);
  margin-bottom: 22px;
  padding: 20px 18px 16px 18px;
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

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #007aff;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 15px;
}

.label {
  color: #4682b4;
  min-width: 100px;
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

.loading-tips, .empty-tips {
  color: #aaa;
  text-align: center;
  padding: 24px 0;
  font-size: 16px;
}

.cycle-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-section {
  margin-bottom: 16px;
}

.need-textarea {
  width: 100%;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 12px;
  font-size: 15px;
  background: #fafdff;
  min-height: 120px;
  line-height: 1.5;
  box-sizing: border-box;
}

.char-count {
  text-align: right;
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.save-btn {
  background: linear-gradient(135deg, #4fc3f7 0%, #007aff 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  padding: 12px 32px;
  box-shadow: 0 2px 8px rgba(0, 122, 255, 0.2);
  transition: all 0.3s;
}

.save-btn:active {
  background: #007aff;
  transform: translateY(1px);
  box-shadow: 0 1px 3px rgba(0, 122, 255, 0.3);
}

.save-btn:disabled {
  background: #ccc;
  color: #666;
  box-shadow: none;
}
</style> 