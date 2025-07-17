<template>
  <view class="detail-page">
    <view class="customer-status-row">
      <text class="label">客户状态：</text>
      <text class="value">{{ customerStatus }}</text>
    </view>
    <view class="project-list-title">护理项目列表</view>
    <view v-if="loadingProject" class="project-loading">加载中...</view>
    <view v-else-if="projectList.length === 0" class="project-empty">暂无护理项目</view>
    <view v-else class="project-card-list">
      <view v-for="item in projectList" :key="item.id" class="project-card">
        <view class="project-main">
          <text class="project-name">{{ item.projectName }}</text>
        </view>
        <view class="project-info-row">
          <text class="label">剩余次数：</text>
          <text class="value quantity">{{ item.quantity }}</text>
        </view>
        <view class="project-info-row">
          <text class="label">执行周期：</text>
          <text class="value">{{ item.executionCycle }}</text>
        </view>
        <view class="project-info-row">
          <text class="label">周期内执行次数：</text>
          <text class="value">{{ item.executionTimes }}</text>
        </view>
        <view class="project-info-row">
          <text class="label">到期日期：</text>
          <text class="value">{{ formatDate(item.endDate) }}</text>
        </view>
        <view class="project-btn-group">
          <button class="project-btn" :disabled="!canCare(item)" @click="handleCare(item)">护理</button>
          <view v-if="!canCare(item)" class="care-tip">{{ careReason(item) }}</view>
        </view>
      </view>
    </view>

    <!-- 护理弹窗 -->
    <view v-if="showCareDialog" class="care-mask">
      <view class="care-dialog">
        <view class="care-title">添加护理记录</view>
        <view class="care-form">
          <view class="form-row">
            <text class="form-label">护理项目</text>
            <input class="form-input" v-model="careForm.projectName" disabled />
          </view>
    
          <!-- 开始日期 -->
          <view class="form-row">
            <text class="form-label">开始日期</text>
            <picker mode="date" :value="careForm.startDate" @change="onStartDateChange">
              <view class="picker-input">{{ careForm.startDate || '选择开始日期' }}</view>
            </picker>
          </view>
    
          <!-- 开始时间 -->
          <view class="form-row">
            <text class="form-label">开始时间</text>
            <picker mode="time" :value="careForm.startTimePart" @change="onStartTimePartChange">
              <view class="picker-input">{{ careForm.startTimePart || '选择开始时间' }}</view>
            </picker>
            <button class="now-btn" @click="setNow('start')">此刻</button>
          </view>
    
          <!-- 结束日期 -->
          <view class="form-row">
            <text class="form-label">结束日期</text>
            <picker mode="date" :value="careForm.endDate" @change="onEndDateChange">
              <view class="picker-input">{{ careForm.endDate || '选择结束日期' }}</view>
            </picker>
          </view>
    
          <!-- 结束时间 -->
          <view class="form-row">
            <text class="form-label">结束时间</text>
            <picker mode="time" :value="careForm.endTimePart" @change="onEndTimePartChange">
              <view class="picker-input">{{ careForm.endTimePart || '选择结束时间' }}</view>
            </picker>
            <button class="now-btn" @click="setNow('end')">此刻</button>
          </view>
    
          <!-- 护理时长 -->
          <view class="form-row">
            <text class="form-label">护理时长</text>
            <input class="form-input" v-model="careForm.duration" disabled />
            <text class="form-tip">自动计算</text>
          </view>
    
          <view class="form-row">
            <text class="form-label">护理数量</text>
            <input class="form-input" type="number" v-model.number="careForm.careCount" :min="1" :max="selectedProject?.quantity || 1" />
            <text class="form-tip">剩余可护理次数：{{ selectedProject?.quantity || 0 }}</text>
          </view>
          <view class="form-row">
            <text class="form-label">备注</text>
            <textarea class="form-input" v-model="careForm.remark" maxlength="200" placeholder="请输入护理备注信息"></textarea>
          </view>
        </view>
        <view class="care-btns">
          <button class="cancel-btn" @click="closeCareDialog">取消</button>
          <button class="confirm-btn" @click="submitCare">提交</button>
        </view>
      </view>
    </view>


  </view>
</template>

<script>
import dayjs from 'dayjs'
export default {
  data() {
    return {
      projectList: [],
      loadingProject: false,
      showCareDialog: false,
      selectedProject: null,
      careForm: {
        projectName: '',
        startDate: '',
        startTimePart: '',
        endDate: '',
        endTimePart: '',
        startTime: '',
        endTime: '',
        duration: '',
        careCount: 1,
        remark: ''
      },
      customerId: '',
      startTimestamp: null,
      endTimestamp: null,
      customerInfo: null,
      customerStatus: '未知',
      outingDialogVisible: false,
      outingForm: {
        reason: '',
        outingTime: '',
        expectedReturnTime: '',
      }
    }
  },
  onLoad(options) {
    const id = options.id
    this.customerId = id
    if (options.status) {
      this.customerStatus = decodeURIComponent(options.status)
    }
    this.fetchProjectList(id)
  },
  methods: {
    async fetchCustomerInfo(id) {
      const token = uni.getStorageSync('token')
      const res = await new Promise((resolve, reject) => {
        uni.request({
          url: `http://localhost:7000/customerservice/customer-detail`,
          method: 'GET',
          data: { id },
          header: { token },
          success: resolve,
          fail: reject
        })
      })
      if (res.data && res.data.code === 200) {
        this.customerInfo = res.data.result
      } else {
        this.customerInfo = null
      }
    },
    async fetchProjectList(customerId) {
      this.loadingProject = true
      this.projectList = []
      try {
        const token = uni.getStorageSync('token')
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: `http://localhost:9000/careservice/query-ones-project`,
            method: 'GET',
            data: { customerId },
            header: { token },
            success: resolve,
            fail: reject
          })
        })
        const data = res.data
        const arr = Array.isArray(data.result) ? data.result : (data.result && data.result.list) ? data.result.list : []
        this.projectList = arr.map(item => ({
          id: item.clientProjectDetail?.id || item.id,
          projectName: item.projectName,
          executionCycle: item.executionCycle,
          executionTimes: item.executionTimes,
          quantity: item.clientProjectDetail?.quantity || 0,
          endDate: item.clientProjectDetail?.endDate || '',
          status: item.status
        }))
      } catch (e) {
        this.projectList = []
      } finally {
        this.loadingProject = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    formatPickerDatetime(ts) {
      const date = new Date(ts)
      if (isNaN(date)) return ''
      const y = date.getFullYear()
      const m = (date.getMonth() + 1).toString().padStart(2, '0')
      const d = date.getDate().toString().padStart(2, '0')
      const h = date.getHours().toString().padStart(2, '0')
      const min = date.getMinutes().toString().padStart(2, '0')
      return `${y}-${m}-${d} ${h}:${min}`
    },
    onStartDateChange(e) {
      this.careForm.startDate = e.detail.value
      this.updateStartTime()
    },
    onStartTimePartChange(e) {
      this.careForm.startTimePart = e.detail.value
      this.updateStartTime()
    },
    onEndDateChange(e) {
      this.careForm.endDate = e.detail.value
      this.updateEndTime()
    },
    onEndTimePartChange(e) {
      this.careForm.endTimePart = e.detail.value
      this.updateEndTime()
    },
    updateStartTime() {
      if (this.careForm.startDate && this.careForm.startTimePart) {
        this.careForm.startTime = `${this.careForm.startDate} ${this.careForm.startTimePart}`
        this.calculateDuration()
      }
    },
    updateEndTime() {
      if (this.careForm.endDate && this.careForm.endTimePart) {
        this.careForm.endTime = `${this.careForm.endDate} ${this.careForm.endTimePart}`
        this.calculateDuration()
      }
    },
    calculateDuration() {
      if (this.careForm.startTime && this.careForm.endTime) {
        const startDate = new Date(this.careForm.startTime)
        const endDate = new Date(this.careForm.endTime)
        
        if (endDate < startDate) {
          uni.showToast({ title: '结束时间不能早于开始时间', icon: 'none' })
          this.careForm.endTime = ''
          this.careForm.duration = ''
          return
        }
        
        const diffHours = (endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60)
        this.careForm.duration = diffHours.toFixed(1) + '小时'
      } else {
        this.careForm.duration = ''
      }
    },
    setNow(type) {
      const now = new Date()
      const y = now.getFullYear()
      const m = (now.getMonth() + 1).toString().padStart(2, '0')
      const d = now.getDate().toString().padStart(2, '0')
      const dateStr = `${y}-${m}-${d}`
      const h = now.getHours().toString().padStart(2, '0')
      const min = now.getMinutes().toString().padStart(2, '0')
      const timeStr = `${h}:${min}`
      if (type === 'start') {
        this.careForm.startDate = dateStr
        this.careForm.startTimePart = timeStr
        this.careForm.startTime = `${dateStr} ${timeStr}`
      } else {
        this.careForm.endDate = dateStr
        this.careForm.endTimePart = timeStr
        this.careForm.endTime = `${dateStr} ${timeStr}`
      }
    },
    canCare(item) {
      if (this.customerStatus !== '在住') return false
      const now = new Date()
      const endDate = new Date(item.endDate)
      if (item.quantity <= 0) return false
      if (endDate < now) return false
      return true
    },
    careReason(item) {
      if (this.customerStatus !== '在住') {
        return `该客户状态为"${this.customerStatus}", 无法护理`
      }
      const now = new Date()
      const endDate = new Date(item.endDate)
      if (item.quantity <= 0) return '已欠费，无法护理'
      if (endDate < now) return '已过期，无法护理'
      return ''
    },
    handleCare(item) {
      if (!this.canCare(item)) {
        uni.showToast({
          title: this.careReason(item),
          icon: 'none'
        })
        return
      }
      this.openCareDialog(item)
    },
    openCareDialog(item) {
      this.selectedProject = item
      const now = new Date()
      const y = now.getFullYear()
      const m = (now.getMonth() + 1).toString().padStart(2, '0')
      const d = now.getDate().toString().padStart(2, '0')
      const dateStr = `${y}-${m}-${d}`
      const h = now.getHours().toString().padStart(2, '0')
      const min = now.getMinutes().toString().padStart(2, '0')
      const timeStr = `${h}:${min}`
      this.careForm = {
        projectName: item.projectName,
        startDate: dateStr,
        startTimePart: timeStr,
        endDate: dateStr,
        endTimePart: timeStr,
        startTime: `${dateStr} ${timeStr}`,
        endTime: `${dateStr} ${timeStr}`,
        duration: '0.0小时',
        careCount: 1,
        remark: ''
      }
      this.showCareDialog = true
    },
    closeCareDialog() {
      this.showCareDialog = false
      this.selectedProject = null
    },
    async submitCare() {
      if (!this.careForm.startDate || !this.careForm.startTimePart || !this.careForm.endDate || !this.careForm.endTimePart) {
        uni.showToast({ title: '请选择完整的开始和结束日期时间', icon: 'none' })
        return
      }
      
      // 格式化时间为 ISO 格式，匹配PC端
      const startDateTime = `${this.careForm.startDate}T${this.careForm.startTimePart}:00`
      const endDateTime = `${this.careForm.endDate}T${this.careForm.endTimePart}:00`
      
      if (!this.careForm.careCount || this.careForm.careCount <= 0) {
        uni.showToast({ title: '护理数量必须大于0', icon: 'none' })
        return
      }
      if (this.careForm.careCount > (this.selectedProject?.quantity || 0)) {
        uni.showToast({ title: '护理数量不能超过剩余次数', icon: 'none' })
        return
      }
      
      const requestData = {
        detailId: this.selectedProject.id,
        customerId: this.customerId,
        careStartTime: startDateTime,
        careEndTime: endDateTime,
        recordTime: this.careForm.duration,
        quantity: this.careForm.careCount,
        mark: this.careForm.remark || ''
      }
      
      console.log('提交护理记录参数:', requestData)
      const token = uni.getStorageSync('token')
      
      try {
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://localhost:9000/careservice/add-nurse-record',
            method: 'POST',
            header: {
              token,
              'Content-Type': 'application/json'
            },
            data: requestData,
            success: resolve,
            fail: reject
          })
        })
        
        console.log('护理记录提交响应:', res)
        
        if (res.data && res.data.code === 200) {
          uni.showToast({ title: '护理记录添加成功', icon: 'success' })
          this.closeCareDialog()
          this.fetchProjectList(this.customerId)
        } else {
          console.log('护理记录提交失败，后端返回:', res.data)
          uni.showToast({ title: res.data.message || '提交失败', icon: 'none' })
        }
      } catch (error) {
        console.error('护理记录提交失败:', error)
        uni.showToast({ title: '网络错误', icon: 'none' })
      }
    },
    
  }
}
</script>

<style>
.detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0eafc 0%, #cfdef3 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 40px;
}
.customer-status-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.customer-status-row .label {
  color: #4682b4;
  min-width: 80px;
  font-weight: 600;
  font-size: 16px;
}
.customer-status-row .value {
  color: #e6a23c;
  font-size: 16px;
  font-weight: 600;
  margin-left: 8px;
}
.project-list-title {
  font-size: 22px;
  font-weight: 800;
  color: #007aff;
  margin-bottom: 24px;
  letter-spacing: 1px;
  text-shadow: 0 2px 8px #e3f2fd;
}
.project-loading, .project-empty {
  color: #aaa;
  text-align: center;
  padding: 24px 0;
  font-size: 16px;
}
.project-card-list {
  width: 92%;
  display: flex;
  flex-direction: column;
  gap: 22px;
}
.project-card {
  background: linear-gradient(120deg, #fafdff 60%, #e0eafc 100%);
  border-radius: 16px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.07);
  padding: 22px 20px 16px 20px;
  border: 1.5px solid #e3f2fd;
  display: flex;
  flex-direction: column;
  gap: 10px;
  transition: box-shadow 0.3s;
}
.project-card:hover {
  box-shadow: 0 8px 32px rgba(0, 122, 255, 0.13);
}
.project-main {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  margin-bottom: 8px;
}
.project-name {
  font-size: 18px;
  font-weight: bold;
  color: #1976d2;
  letter-spacing: 1px;
}
.project-info-row {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #333;
  margin-bottom: 2px;
}
.label {
  color: #4682b4;
  min-width: 100px;
  font-weight: 600;
}
.value {
  color: #222;
  font-weight: 500;
  margin-left: 8px;
  flex: 1;
  text-align: left;
}
.value.quantity {
  color: #d81b60;
  font-size: 17px;
  font-weight: 900;
}
.project-btn-group {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  margin-top: 10px;
  margin-right: 10px;
}
.project-btn {
  width: 120px;
  height: 36px;
  background: linear-gradient(90deg, #4fc3f7 0%, #007aff 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  box-shadow: 0 2px 8px #b3d8ff;
  transition: background 0.3s;
  margin-left: 0;
}
.project-btn:active {
  background: #007aff;
}
.project-btn[disabled] {
  background: #eee;
  color: #aaa;
}
.care-tip {
  color: #f56c6c;
  font-size: 13px;
  margin-top: 4px;
}
/* 护理弹窗样式 */
.care-mask {
  position: fixed;
  left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.18);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}
.care-dialog {
  width: 86vw;
  max-width: 400px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0, 122, 255, 0.13);
  padding: 28px 18px 18px 18px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}
.care-title {
  font-size: 18px;
  font-weight: 700;
  color: #1976d2;
  margin-bottom: 16px;
  text-align: center;
}
.care-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.form-row {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
}
.form-label {
  min-width: 80px;
  color: #4682b4;
  font-weight: 600;
  font-size: 15px;
}
.form-input, .picker-input {
  flex: 1;
  border: 1px solid #e3f2fd;
  border-radius: 7px;
  padding: 6px 10px;
  font-size: 15px;
  background: #fafdff;
  color: #222;
}
.picker-input {
  min-height: 36px;
  line-height: 36px;
}
.now-btn {
  margin-left: 8px;
  background: #e3f2fd;
  color: #1976d2;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  padding: 0 12px;
  height: 32px;
}
.form-tip {
  color: #d81b60;
  font-size: 13px;
  margin-left: 8px;
}
.care-btns {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  margin-top: 18px;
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
  background: linear-gradient(90deg, #4fc3f7 0%, #007aff 100%);
  color: #fff;
}
.confirm-btn:active {
  background: #007aff;
}
.dialog-mask {
  position: fixed;
  left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.25);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}
.dialog-box {
  background: #fff;
  border-radius: 10px;
  padding: 24px 18px 18px 18px;
  min-width: 280px;
  min-height: 180px;
}
.dialog-title {
  font-size: 17px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #007aff;
}
.dialog-form {
  margin-bottom: 18px;
}
.form-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.form-label {
  width: 80px;
  color: #666;
  font-size: 15px;
}
.form-input {
  flex: 1;
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 4px 10px;
  font-size: 15px;
}
.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
.cancel-btn, .save-btn {
  background: #007aff;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 4px 18px;
  font-size: 15px;
}
.cancel-btn {
  background: #eee;
  color: #333;
}
</style> 