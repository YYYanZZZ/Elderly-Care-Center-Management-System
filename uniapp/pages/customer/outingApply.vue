<template>
  <view class="outing-apply-main">
    <view class="apply-title">外出申请</view>
    <view class="apply-form">
      <view class="form-row">
        <text class="form-label">客户姓名</text>
        <text class="form-value">{{ customerName }}</text>
      </view>
      <view class="form-row">
        <text class="form-label">外出事由</text>
        <input v-model="form.reason" class="form-input" placeholder="请输入外出事由" />
      </view>
      <view class="form-row">
        <text class="form-label">外出日期</text>
        <picker 
          mode="date" 
          :value="form.outingDate" 
          @change="onOutingDateChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.outingDate || '选择外出日期' }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">外出时间</text>
        <picker 
          mode="time" 
          :value="form.outingTime" 
          @change="onOutingTimeChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.outingTime || '选择外出时间' }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">预计回院日期</text>
        <picker 
          mode="date" 
          :value="form.expectedReturnDate" 
          @change="onReturnDateChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.expectedReturnDate || '选择预计回院日期' }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">预计回院时间</text>
        <picker 
          mode="time" 
          :value="form.expectedReturnTime" 
          @change="onReturnTimeChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.expectedReturnTime || '选择预计回院时间' }}</view>
        </picker>
      </view>
    </view>
    <view class="form-actions">
      <button class="submit-btn" @click="submitForm">提交申请</button>
      <button class="cancel-btn" @click="goBack">取消</button>
    </view>
  </view>
</template>

<script>
import dayjs from 'dayjs'

export default {
  data() {
    const now = dayjs();
    return {
      customerName: '',
      form: {
        id: null,
        customerId: null,
        customerName: '',
        reason: '',
        outingDate: now.format('YYYY-MM-DD'),
        outingTime: now.format('HH:mm'),
        expectedReturnDate: now.format('YYYY-MM-DD'),
        expectedReturnTime: now.add(2, 'hour').format('HH:mm'),
        status: '待审核'
      }
    }
  },
  onLoad(options) {
    this.form.customerId = options.id ? Number(options.id) : null
    this.customerName = options.name ? decodeURIComponent(options.name) : ''
    this.form.customerName = this.customerName
  },
  methods: {
    onOutingDateChange(e) {
      console.log('外出日期变化:', e.detail.value)
      this.form.outingDate = e.detail.value
    },
    onOutingTimeChange(e) {
      console.log('外出时间变化:', e.detail.value)
      this.form.outingTime = e.detail.value
    },
    onReturnDateChange(e) {
      console.log('回院日期变化:', e.detail.value)
      this.form.expectedReturnDate = e.detail.value
    },
    onReturnTimeChange(e) {
      console.log('回院时间变化:', e.detail.value)
      this.form.expectedReturnTime = e.detail.value
    },
    async submitForm() {
      if (!this.form.reason) {
        uni.showToast({ title: '请输入外出事由', icon: 'none' }); return
      }
      if (!this.form.outingDate || !this.form.outingTime) {
        uni.showToast({ title: '请选择外出日期和时间', icon: 'none' }); return
      }
      if (!this.form.expectedReturnDate || !this.form.expectedReturnTime) {
        uni.showToast({ title: '请选择预计回院日期和时间', icon: 'none' }); return
      }
      
      const outingTimeFull = `${this.form.outingDate} ${this.form.outingTime}:00`
      const expectedReturnTimeFull = `${this.form.expectedReturnDate} ${this.form.expectedReturnTime}:00`
      
      if (dayjs(expectedReturnTimeFull).isBefore(dayjs(outingTimeFull))) {
        uni.showToast({ title: '预计回院时间不能早于外出时间', icon: 'none' }); return
      }
      
      const submitData = {
        customerId: this.form.customerId,
        customerName: this.form.customerName,
        reason: this.form.reason,
        outingTime: outingTimeFull,
        expectedReturnTime: expectedReturnTimeFull,
        status: '待审核'
      }
      
      console.log('提交外出申请数据:', submitData)
      
      try {
        const token = uni.getStorageSync('token')
        if (!token) {
          uni.showToast({ title: '请先登录', icon: 'none' }); return
        }
        
        uni.showLoading({ title: '提交中...' })
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:7000/customerservice/go-out-apply',
            method: 'POST',
            data: {
              id: null,
              customerId: submitData.customerId,
              caregiverId: null,
              reason: submitData.reason,
              goOutTime: dayjs(submitData.outingTime).toISOString(),
              expectedReturnTime: dayjs(submitData.expectedReturnTime).toISOString(),
              applyTime: dayjs().toISOString(),
              approveStatus: '待审核',
              approveUserId: null,
              approveTime: null,
              remark: '',
              comebackTime: null
            },
            header: { 
              'Content-Type': 'application/json',
              token 
            },
            success: resolve,
            fail: reject
          })
        })
        
        uni.hideLoading()
        
        console.log('API响应:', res)
        
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          uni.showToast({ title: '外出申请提交成功', icon: 'success' })
          setTimeout(() => {
            uni.navigateBack()
          }, 800)
        } else {
          const errorMsg = res.data?.msg || res.data?.message || '提交失败'
          uni.showToast({ title: errorMsg, icon: 'none' })
        }
      } catch (error) {
        uni.hideLoading()
        console.error('提交外出申请失败:', error)
        uni.showToast({ title: '网络错误，请重试', icon: 'none' })
      }
    },
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style>
.outing-apply-main {
  padding: 32px 18px 0 18px;
  background: #f7fafd;
  min-height: 100vh;
}
.apply-title {
  font-size: 22px;
  font-weight: 700;
  color: #007aff;
  margin-bottom: 24px;
  text-align: center;
}
.apply-form {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px #e0e0e0;
  padding: 18px 12px 12px 12px;
  margin-bottom: 24px;
}
.form-row {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.form-label {
  width: 90px;
  color: #666;
  font-size: 16px;
}
.form-value {
  flex: 1;
  color: #222;
  font-size: 16px;
  font-weight: 500;
}
.form-input {
  flex: 1;
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 16px;
  background: #fafdff;
}
.picker-text {
  color: #333;
  font-size: 16px;
  line-height: 1.5;
}
.form-actions {
  display: flex;
  justify-content: center;
  gap: 18px;
  margin-top: 18px;
}
.submit-btn {
  background: #007aff;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 8px 32px;
  font-size: 16px;
}
.cancel-btn {
  background: #eee;
  color: #333;
  border: none;
  border-radius: 6px;
  padding: 8px 32px;
  font-size: 16px;
}
</style> 