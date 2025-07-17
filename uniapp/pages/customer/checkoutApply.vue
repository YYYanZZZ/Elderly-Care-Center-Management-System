<template>
  <view class="checkout-apply-main">
    <view class="apply-title">退住申请</view>
    <view class="apply-form">
      <view class="form-row">
        <text class="form-label">客户姓名</text>
        <text class="form-value">{{ customerName }}</text>
      </view>
      <view class="form-row">
        <text class="form-label">退住类型</text>
        <picker 
          mode="selector" 
          :range="checkoutTypes" 
          :value="typeIndex"
          @change="onTypeChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.type || '选择退住类型' }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">退住原因</text>
        <textarea 
          v-model="form.reason" 
          class="form-textarea" 
          placeholder="请输入退住原因"
          :maxlength="200"
        />
      </view>
      <view class="form-row">
        <text class="form-label">退住日期</text>
        <picker 
          mode="date" 
          :value="form.checkoutDate" 
          @change="onCheckoutDateChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.checkoutDate || '选择退住日期' }}</view>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">退住时间</text>
        <picker 
          mode="time" 
          :value="form.checkoutTime" 
          @change="onCheckoutTimeChange"
          class="form-input"
        >
          <view class="picker-text">{{ form.checkoutTime || '选择退住时间' }}</view>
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
      checkoutTypes: ['正常退住', '死亡退住', '保留床位'],
      typeIndex: 0,
      form: {
        id: null,
        customerId: null,
        customerName: '',
        type: '',
        reason: '',
        checkoutDate: now.format('YYYY-MM-DD'),
        checkoutTime: now.format('HH:mm'),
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
    onTypeChange(e) {
      const index = e.detail.value
      this.typeIndex = index
      this.form.type = this.checkoutTypes[index]
      console.log('退住类型变化:', this.form.type)
    },
    onCheckoutDateChange(e) {
      console.log('退住日期变化:', e.detail.value)
      this.form.checkoutDate = e.detail.value
    },
    onCheckoutTimeChange(e) {
      console.log('退住时间变化:', e.detail.value)
      this.form.checkoutTime = e.detail.value
    },
    async submitForm() {
      if (!this.form.type) {
        uni.showToast({ title: '请选择退住类型', icon: 'none' }); return
      }
      if (!this.form.reason) {
        uni.showToast({ title: '请输入退住原因', icon: 'none' }); return
      }
      if (!this.form.checkoutDate || !this.form.checkoutTime) {
        uni.showToast({ title: '请选择退住日期和时间', icon: 'none' }); return
      }
      
      const checkoutTimeFull = `${this.form.checkoutDate} ${this.form.checkoutTime}:00`
      
      const submitData = {
        id: null,
        customerId: this.form.customerId,
        caregiverId: null,
        outType: this.form.type,
        reason: this.form.reason,
        applyTime: dayjs().toISOString(),
        approveStatus: '待审核',
        approveUserId: null,
        approveTime: null,
        remark: ''
      }
      
      console.log('提交退住申请数据:', submitData)
      
      try {
        const token = uni.getStorageSync('token')
        if (!token) {
          uni.showToast({ title: '请先登录', icon: 'none' }); return
        }
        
        uni.showLoading({ title: '提交中...' })
        
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:7000/customerservice/check-out-apply',
            method: 'POST',
            data: submitData,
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
          uni.showToast({ title: '退住申请提交成功', icon: 'success' })
          setTimeout(() => {
            uni.navigateBack()
          }, 800)
        } else {
          const errorMsg = res.data?.msg || res.data?.message || '提交失败'
          uni.showToast({ title: errorMsg, icon: 'none' })
        }
      } catch (error) {
        uni.hideLoading()
        console.error('提交退住申请失败:', error)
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
.checkout-apply-main {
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
  align-items: flex-start;
  margin-bottom: 16px;
}
.form-label {
  width: 90px;
  color: #666;
  font-size: 16px;
  margin-top: 6px;
}
.form-value {
  flex: 1;
  color: #222;
  font-size: 16px;
  font-weight: 500;
  margin-top: 6px;
}
.form-input {
  flex: 1;
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 16px;
  background: #fafdff;
}
.form-textarea {
  flex: 1;
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 8px 10px;
  font-size: 16px;
  background: #fafdff;
  min-height: 80px;
  line-height: 1.5;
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