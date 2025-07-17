<template>
  <view class="container">
    <view class="card">
      <view class="logo-wrapper">
        <image src="/static/logo.png" class="logo" mode="aspectFit" />
      </view>
      <view class="main-title">欢迎回家，健康管家</view>
      <view class="sub-title">守护每一位长者的幸福时光</view>
      <input v-model="loginName" placeholder="用户名" class="input" />
      <view class="password-wrapper">
        <input
          v-model="password"
          :password="!showPassword"
          placeholder="密码"
          class="input password-input"
        />
        <uniIcons :type="showPassword ? 'eye' : 'eye-slash'" class="eye-icon" size="22" color="#b0b0b0" @click="togglePassword" />
      </view>
      <button @click="handleLogin" class="login-btn">登录</button>
      <transition name="fade">
        <text v-if="errorMsg" class="error">{{ errorMsg }}</text>
      </transition>
    </view>
  </view>
</template>

<script>
import { loginApi } from '@/utils/api.js';
import uniIcons from '@dcloudio/uni-ui/lib/uni-icons/uni-icons.vue';

export default {
  components: { uniIcons },
  data() {
    return {
      loginName: '',
      password: '',
      errorMsg: '',
      showPassword: false
    }
  },
  methods: {
    togglePassword() {
      this.showPassword = !this.showPassword;
    },
    async handleLogin() {
      this.errorMsg = '';
      if (!this.loginName || !this.password) {
        this.errorMsg = '请输入用户名和密码';
        return;
      }
      try {
        const [err, res] = await loginApi({
          loginName: this.loginName,
          password: this.password,
          role: 2
        });
        if (err) {
          this.errorMsg = '网络异常，请检查网络连接';
          return;
        }
        if (res && res.data) {
          if (res.data.code === 200) {
            uni.setStorageSync('token', res.data.result.token);
            uni.showToast({ title: '登录成功' });
            uni.switchTab({ url: '/pages/message/index' });
          } else if (res.data.code === 401 || res.data.code === 400) {
            this.errorMsg = '用户名或密码错误，请重新输入';
          } else {
            this.errorMsg = '登录失败，请稍后重试';
          }
        } else {
          this.errorMsg = '服务器无响应，请稍后重试';
        }
      } catch (e) {
        this.errorMsg = '请求异常，请稍后重试';
      }
    }
  }
}
</script>

<style>
.container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e0eafc 0%, #f9f6f2 100%);
  animation: bg-move 8s linear infinite alternate;
}
@keyframes bg-move {
  0% { background-position: 0 0; }
  100% { background-position: 100% 100%; }
}
.card {
  width: 370px;
  background: rgba(255,255,255,0.98);
  border-radius: 26px;
  box-shadow: 0 12px 48px rgba(0, 122, 255, 0.13), 0 2px 10px #b3d8ff;
  padding: 54px 36px 40px 36px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  transition: box-shadow 0.3s;
}
.card:hover {
  box-shadow: 0 18px 60px rgba(0, 122, 255, 0.18), 0 4px 16px #b3d8ff;
}
.logo-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #f4f8ff;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 18px;
  box-shadow: 0 4px 16px #e0eafc;
  transition: box-shadow 0.3s;
}
.logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}
.main-title {
  font-size: 25px;
  font-weight: 700;
  color: #2c405a;
  margin-bottom: 8px;
  letter-spacing: 2px;
  text-shadow: 0 2px 8px #e0eafc;
  text-align: center;
}
.sub-title {
  font-size: 16px;
  color: #7b8ba3;
  margin-bottom: 32px;
  text-align: center;
  letter-spacing: 1px;
}
.input {
  margin-bottom: 22px;
  width: 100%;
  border: none;
  border-radius: 12px;
  padding: 18px 16px;
  background: #f7fafd;
  font-size: 17px;
  box-shadow: 0 1px 8px #e0eafc;
  outline: none;
  transition: box-shadow 0.2s, background 0.2s;
}
.input:focus {
  border: 1.5px solid #007aff;
  background: #fff;
  box-shadow: 0 2px 16px #b3d8ff;
}
.login-btn {
  width: 100%;
  background: linear-gradient(90deg, #007aff 0%, #4fc3f7 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  padding: 18px;
  font-size: 20px;
  font-weight: bold;
  box-shadow: 0 2px 16px #b3d8ff;
  margin-top: 12px;
  letter-spacing: 2px;
  transition: background 0.3s, box-shadow 0.3s;
}
.login-btn:active {
  background: #007aff;
  box-shadow: 0 1px 6px #b3d8ff;
}
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.4s;
}
.fade-enter, .fade-leave-to {
  opacity: 0;
}
.error {
  color: #e74c3c;
  margin-top: 20px;
  display: block;
  text-align: center;
  font-size: 16px;
  background: rgba(255, 230, 230, 0.85);
  border-radius: 10px;
  padding: 10px 0;
  box-shadow: 0 2px 12px #f8d7da;
}
.password-wrapper {
  width: 100%;
  position: relative;
  margin-bottom: 22px;
}
.password-input {
  padding-right: 40px;
}
.eye-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  cursor: pointer;
  transition: color 0.2s;
}
.eye-icon:active {
  color: #007aff;
}
</style> 