<template>
  <view class="profile-container">
    <!-- 顶部头像区域 -->
    <view class="avatar-section">
      <view class="avatar-wrapper" @click="chooseAvatar">
        <image 
          :src="userInfo.avatar || '/static/default-avatar.png'" 
          class="avatar" 
          mode="aspectFill"
        />
        <view class="avatar-edit-icon">📷</view>
      </view>
      <text class="user-name">{{ userInfo.realName || userInfo.username }}</text>
      <text class="user-role">{{ getRoleText(userInfo.roleId) }}</text>
    </view>

    <!-- 信息列表 -->
    <view class="info-list">
      <!-- 基本信息卡片 -->
      <view class="info-card">
        <view class="card-item" @click="startEdit">
          <view class="item-left">
            <text class="item-icon">👤</text>
            <text class="item-label">用户名</text>
          </view>
          <view class="item-right">
            <text class="item-value">{{ userInfo.username }}</text>
            <text class="arrow">></text>
          </view>
        </view>
        
        <view class="card-item" @click="startEdit">
          <view class="item-left">
            <text class="item-icon">📝</text>
            <text class="item-label">真实姓名</text>
          </view>
          <view class="item-right">
            <text class="item-value">{{ userInfo.realName || '未设置' }}</text>
            <text class="arrow">></text>
          </view>
        </view>
        
        <view class="card-item" @click="startEdit">
          <view class="item-left">
            <text class="item-icon">📱</text>
            <text class="item-label">手机号码</text>
          </view>
          <view class="item-right">
            <text class="item-value">{{ userInfo.phone || '未设置' }}</text>
            <text class="arrow">></text>
          </view>
        </view>
      </view>

      <!-- 密码修改卡片 -->
      <view class="info-card">
        <view class="card-item" @click="showPasswordDialog = true">
          <view class="item-left">
            <text class="item-icon">🔒</text>
            <text class="item-label">修改密码</text>
          </view>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>
      </view>

      <!-- 其他功能卡片 -->
      <view class="info-card">
        <view class="card-item" @click="showAbout">
          <view class="item-left">
            <text class="item-icon">ℹ️</text>
            <text class="item-label">关于我们</text>
          </view>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>
        
        <view class="card-item" @click="showHelp">
          <view class="item-left">
            <text class="item-icon">❓</text>
            <text class="item-label">帮助与反馈</text>
          </view>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>
        
        <view class="card-item logout-item" @click="showLogoutConfirm">
          <view class="item-left">
            <text class="item-icon">🚪</text>
            <text class="item-label">退出登录</text>
          </view>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>
      </view>
    </view>

    <!-- 编辑信息弹窗 -->
    <view v-if="showEditDialog" class="edit-mask" @click="closeEditDialog">
      <view class="edit-dialog" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">编辑信息</text>
          <text class="close-btn" @click="closeEditDialog">✕</text>
        </view>
        
        <view class="dialog-content">
          <view class="form-item">
            <text class="form-label">用户名</text>
            <input 
              class="form-input" 
              v-model="editForm.username" 
              placeholder="请输入用户名"
              maxlength="20"
            />
            <text class="error-message" v-if="formErrors.username">{{ formErrors.username }}</text>
          </view>
          
          <view class="form-item">
            <text class="form-label">真实姓名</text>
            <input 
              class="form-input" 
              v-model="editForm.realName" 
              placeholder="请输入真实姓名"
              maxlength="20"
            />
          </view>
          
          <view class="form-item">
            <text class="form-label">手机号码</text>
            <input 
              class="form-input" 
              v-model="editForm.phone" 
              placeholder="请输入手机号码"
              maxlength="11"
              type="number"
            />
            <text class="error-message" v-if="formErrors.phone">{{ formErrors.phone }}</text>
          </view>
        </view>
        
        <view class="dialog-footer">
          <button class="cancel-btn" @click="closeEditDialog">取消</button>
          <button class="confirm-btn" @click="submitEdit">确定</button>
        </view>
      </view>
    </view>

    <!-- 密码修改弹窗 -->
    <view v-if="showPasswordDialog" class="edit-mask" @click="closePasswordDialog">
      <view class="edit-dialog" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">修改密码</text>
          <text class="close-btn" @click="closePasswordDialog">✕</text>
        </view>
        
        <view class="dialog-content">
          <view class="form-item">
            <text class="form-label">当前密码</text>
            <input 
              class="form-input" 
              v-model="passwordForm.oldPassword" 
              placeholder="请输入当前密码"
              password
            />
            <text class="error-message" v-if="passwordErrors.oldPassword">{{ passwordErrors.oldPassword }}</text>
          </view>
          
          <view class="form-item">
            <text class="form-label">新密码</text>
            <input 
              class="form-input" 
              v-model="passwordForm.newPassword" 
              placeholder="请输入新密码（至少6位）"
              password
            />
            <text class="error-message" v-if="passwordErrors.newPassword">{{ passwordErrors.newPassword }}</text>
          </view>
          
          <view class="form-item">
            <text class="form-label">确认密码</text>
            <input 
              class="form-input" 
              v-model="passwordForm.confirmPassword" 
              placeholder="请再次输入新密码"
              password
            />
            <text class="error-message" v-if="passwordErrors.confirmPassword">{{ passwordErrors.confirmPassword }}</text>
          </view>
        </view>
        
        <view class="dialog-footer">
          <button class="cancel-btn" @click="closePasswordDialog">取消</button>
          <button class="confirm-btn" @click="submitPassword">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: {
        id: null,
        username: '',
        realName: '',
        phone: '',
        avatar: '',
        roleId: 2
      },
      showEditDialog: false,
      showPasswordDialog: false,
      editForm: {
        username: '',
        realName: '',
        phone: ''
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      formErrors: {
        username: '',
        phone: ''
      },
      passwordErrors: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }
  },
  onLoad() {
    // 确保 userInfo 已初始化为对象
    if (!this.userInfo) {
      this.userInfo = { avatar: '' };
    }
    this.getUserInfo();
    // 读取本地头像
    const localAvatar = uni.getStorageSync('user_avatar');
    if (localAvatar) {
      this.userInfo.avatar = localAvatar;
    }
  },
  methods: {
    // 获取用户信息
    getUserInfo() {
      const token = uni.getStorageSync('token')
      uni.request({
        url: 'http://localhost:8000/userservice/userinfo',
        method: 'GET',
        header: { token },
        success: (res) => {
          console.log('获取用户信息响应:', res)
          if (res.statusCode === 200 && res.data.code === 200) {
            // 合并 userInfo，避免整体覆盖 avatar 字段
            Object.assign(this.userInfo, res.data.result || res.data.data || {});
            // 如果服务器没返回头像，尝试用本地缓存
            if (!this.userInfo.avatar) {
              const localAvatar = uni.getStorageSync('user_avatar');
              if (localAvatar) {
                this.userInfo.avatar = localAvatar;
              }
            }
          } else {
            console.log('获取用户信息失败:', res.data)
            uni.showToast({
              title: res.data.message || res.data.msg || '获取用户信息失败',
              icon: 'none'
            });
          }
        },
        fail: (err) => {
          console.error('获取用户信息网络错误:', err)
          uni.showToast({
            title: '网络错误，获取用户信息失败',
            icon: 'none'
          });
        }
      });
    },
    
    // 获取角色文本
    getRoleText(roleId) {
      switch (roleId) {
        case 1: return '系统管理员';
        case 2: return '健康管家';
        case 3: return '人事经理';
        case 4: return '客户接待员';
        case 5: return '日常主管';
        default: return '健康管家';
      }
    },
    
    // 选择头像（本地存储base64）
    chooseAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0];
          // 转base64存储，保证重启后依然可用
          uni.getFileSystemManager().readFile({
            filePath: tempFilePath,
            encoding: 'base64',
            success: (fileRes) => {
              const base64 = 'data:image/png;base64,' + fileRes.data;
              this.userInfo.avatar = base64;
              uni.setStorageSync('user_avatar', base64);
              uni.showToast({ title: '头像已更换', icon: 'success' });
            },
            fail: (err) => {
              uni.showToast({ title: '头像处理失败', icon: 'none' });
            }
          });
        },
        fail: (err) => {
          console.log('选择头像失败:', err);
        }
      });
    },
    
    // 表单验证
    validateForm() {
      let isValid = true;
      const errors = {
        username: '',
        phone: ''
      };
      
      if (!this.editForm.username) {
        errors.username = '请输入用户名';
        isValid = false;
      } else if (this.editForm.username.length < 3) {
        errors.username = '用户名长度不能少于3位';
        isValid = false;
      }
      
      if (!this.editForm.phone) {
        errors.phone = '请输入手机号';
        isValid = false;
      } else if (this.editForm.phone.length !== 11) {
        errors.phone = '手机号必须是11位';
        isValid = false;
      }
      
      this.formErrors = errors;
      return isValid;
    },
    
    // 密码验证
    validatePassword() {
      let isValid = true;
      const errors = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      
      if (!this.passwordForm.oldPassword) {
        errors.oldPassword = '请输入当前密码';
        isValid = false;
      }
      
      if (!this.passwordForm.newPassword) {
        errors.newPassword = '请输入新密码';
        isValid = false;
      } else if (this.passwordForm.newPassword.length < 6) {
        errors.newPassword = '密码长度不能少于6位';
        isValid = false;
      }
      
      if (!this.passwordForm.confirmPassword) {
        errors.confirmPassword = '请确认新密码';
        isValid = false;
      } else if (this.passwordForm.confirmPassword !== this.passwordForm.newPassword) {
        errors.confirmPassword = '两次输入的密码不一致';
        isValid = false;
      }
      
      this.passwordErrors = errors;
      return isValid;
    },
    
    // 开始编辑
    startEdit() {
      this.editForm = {
        username: this.userInfo.username,
        realName: this.userInfo.realName || '',
        phone: this.userInfo.phone || ''
      };
      this.formErrors = {
        username: '',
        phone: ''
      };
      this.showEditDialog = true;
    },
    
    // 关闭编辑弹窗
    closeEditDialog() {
      this.showEditDialog = false;
    },
    
    // 关闭密码弹窗
    closePasswordDialog() {
      this.showPasswordDialog = false;
    },
    
    // 提交编辑
    submitEdit() {
      if (!this.validateForm()) return;
      this.userInfo.username = this.editForm.username;
      this.userInfo.realName = this.editForm.realName;
      this.userInfo.phone = this.editForm.phone;
      this.closeEditDialog();
      uni.showToast({ title: '信息已更新', icon: 'success' });
    },
    
    // 提交密码修改（仅前端演示）
    submitPassword() {
      if (!this.validatePassword()) return;
      this.closePasswordDialog();
      uni.showToast({ title: '密码修改成功（仅本地演示）', icon: 'success' });
    },
    
    // 显示关于我们
    showAbout() {
      uni.showModal({
        title: '关于我们',
        content: '颐养中心健康管家小程序\n版本：1.0.0\n为您的健康生活保驾护航',
        showCancel: false
      });
    },
    
    // 显示帮助
    showHelp() {
      uni.showModal({
        title: '帮助与反馈',
        content: '如有问题或建议，请联系客服：\n电话：400-123-4567\n邮箱：support@yiyang.com',
        showCancel: false
      });
    },
    
    // 显示退出登录确认
    showLogoutConfirm() {
      uni.showModal({
        title: '退出登录',
        content: '确定要退出登录吗？',
        confirmText: '退出',
        confirmColor: '#e74c3c',
        success: (res) => {
          if (res.confirm) {
            this.handleLogout();
          }
        }
      });
    },
    
    // 处理退出登录
    handleLogout() {
      // 清除本地存储
      uni.removeStorageSync('token');
      uni.removeStorageSync('user_avatar');
      
      // 显示退出成功提示
      uni.showToast({
        title: '已退出登录',
        icon: 'success',
        duration: 1500
      });
      
      // 延迟跳转到登录页
      setTimeout(() => {
        uni.reLaunch({
          url: '/pages/login/login'
        });
      }, 1500);
    }
  }
}
</script>

<style>
.profile-container {
  min-height: 100vh;
  background-color: #f7f7f7;
}

/* 头像区域 */
.avatar-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60rpx 40rpx 40rpx;
  text-align: center;
  color: white;
}

.avatar-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 30rpx;
}

.avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  border: 6rpx solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
}

.avatar-edit-icon {
  position: absolute;
  bottom: 10rpx;
  right: 10rpx;
  width: 50rpx;
  height: 50rpx;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: white;
}

.user-name {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 10rpx;
  display: block;
}

.user-role {
  font-size: 28rpx;
  opacity: 0.9;
  display: block;
}

/* 信息列表 */
.info-list {
  padding: 20rpx;
}

.info-card {
  background: white;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.card-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx 40rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.card-item:last-child {
  border-bottom: none;
}

.item-left {
  display: flex;
  align-items: center;
}

.item-icon {
  font-size: 32rpx;
  margin-right: 20rpx;
}

.item-label {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}

.item-right {
  display: flex;
  align-items: center;
}

.item-value {
  font-size: 28rpx;
  color: #666;
  margin-right: 20rpx;
}

.arrow {
  font-size: 24rpx;
  color: #ccc;
}

/* 弹窗样式 */
.edit-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.edit-dialog {
  width: 600rpx;
  background: white;
  border-radius: 20rpx;
  overflow: hidden;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx 40rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.dialog-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  font-size: 32rpx;
  color: #999;
  padding: 10rpx;
}

.dialog-content {
  padding: 40rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 15rpx;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 20rpx;
  border: 2rpx solid #eee;
  border-radius: 10rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: #667eea;
}

.error-message {
  color: #ff4757;
  font-size: 24rpx;
  margin-top: 10rpx;
  display: block;
}

.dialog-footer {
  display: flex;
  border-top: 1rpx solid #f5f5f5;
}

.cancel-btn, .confirm-btn {
  flex: 1;
  height: 100rpx;
  border: none;
  font-size: 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cancel-btn {
  background: #f8f9fa;
  color: #666;
  border-right: 1rpx solid #f5f5f5;
}

.confirm-btn {
  background: #667eea;
  color: white;
}

.confirm-btn:active {
  background: #5a6fd8;
}
</style>