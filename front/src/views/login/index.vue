<template>
    <div :class="{containner:true, 'sign-up-model':vari}">
      <div class="inner-left-containner">
         <div class="login-content">
                  <h1>东软颐养中心</h1>
                  <p class="subtitle">健康管理 · 智慧养老</p>
                  <el-button type="primary" class="role-btn" @click="onClick(2)">我是健康管家</el-button>
         </div>
         <img src="@/assets/adminlogin.png" class="image">
      </div>
      <div class="inner-right-containner">
         <div class="register-content">
            <h1>东软颐养中心</h1>
            <p class="subtitle">健康管理 · 智慧养老</p>
            <el-button type="primary" class="role-btn" @click="onClick(1)">我是管理人员</el-button>
         </div>
         <img src="@/assets/register.png" class="image">
      </div>
      <div class="inner-sign-up-containner">
         <AdminLoginForm :class="{'sign-up-model':vari}" :role="1"></AdminLoginForm>
         <UserLoginForm :class="{'sign-up-model':!vari}" :role="2"></UserLoginForm>
      </div>
    </div>
</template>
       
<script setup lang="ts">
import { ref } from 'vue'
import AdminLoginForm from '@/components/AdminLoginForm.vue'
import UserLoginForm from '@/components/UserLoginForm.vue'

const vari = ref<boolean>(false)
const role = ref<number>(1)

const onClick = (selectedRole: number) => {
    role.value = selectedRole
    vari.value = !vari.value
    console.log(role.value)
}
</script>
       
<style scoped>
.containner {
    width: 100vw;
    height: 100vh;
    background-color: #fafafa;
    overflow: hidden;
    position: absolute;
    display: flex;
    flex-direction: row;
}

.containner::before {
    content: "";
    width: 2000px;
    height: 2000px;
    background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
    z-index: 2;
    position: absolute;
    border-radius: 50%;
    transform: translateY(-50%);
    right: 48%;
    top: -10%;
    transition: 1.8s ease-in-out;
    box-shadow: 0 0 30px rgba(200, 230, 201, 0.3);
}

.inner-left-containner,
.inner-right-containner {
    width: 0;
    flex: 1;
    z-index: 2;
    display: flex;
    flex-direction: column;
    justify-content: space-around;
    align-items: flex-end;
    padding: 3rem 10% 2rem 10%;
}

.inner-right-containner {
    pointer-events: none;
}

.login-content,
.register-content {
    text-align: right;
    color: #2E7D32;
}

h1 {
    font-size: 2.5rem;
    margin-bottom: 1rem;
    color: #1B5E20;
    font-weight: 500;
    letter-spacing: 1px;
}

.subtitle {
    font-size: 1.2rem;
    color: #388E3C;
    margin-bottom: 2rem;
    font-weight: 300;
}

.role-btn {
    padding: 12px 30px;
    font-size: 1.1rem;
    border-radius: 6px;
    transition: all 0.3s ease;
    background: #4CAF50;
    border: none;
    color: #fff;
    font-weight: 400;
    letter-spacing: 1px;
}

.role-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(76, 175, 80, 0.3);
    background: #43A047;
}

.image {
    width: 100%;
    max-width: 400px;
    transition: all 0.5s ease;
    filter: drop-shadow(0 5px 15px rgba(0,0,0,0.08));
}

.containner .inner-right-containner .register-content,
.containner .inner-right-containner .image {
    transform: translateX(1000px);
    transition: 1s ease-in-out;
    transition-delay: 0.3s;
}

.containner.sign-up-model::before {
    transform: translate(100%,-50%);
    transition: 1s ease-in-out;
    right: 52%;
}

.containner.sign-up-model .inner-right-containner .image,
.containner.sign-up-model .inner-right-containner .register-content {
    transform: translateX(0px);
    transition: 1s ease-in-out;
    transition-delay: 0.3s;
}

.containner.sign-up-model .inner-left-containner .login-content, 
.containner.sign-up-model .inner-left-containner .image {
    transform: translateX(-1000px);
    transition: 1s ease-in-out;
    transition-delay: 0.3s;
}

.containner .inner-left-containner .login-content,
.containner .inner-left-containner .image {
    transition: 1s ease-in-out;
    transform: translateX(0px);
    transition-delay: 0.3s;
}

.inner-sign-up-containner {
    width: 50%;
    height: 50%;
    position: absolute;
    right: 0;
    top: 20%;
    transition: 1s ease-in-out;
    transition-delay: 0.3s;
    display: grid;
    grid-template-columns: 1fr;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 8px 24px rgba(0,0,0,0.06);
}

.containner.sign-up-model .inner-sign-up-containner {
    width: 50%;
    height: 50%;
    top: 20%;
    right: 50%;
    transition: 1s ease-in-out;
    transition-delay: 0.3s;
}

.containner.sign-up-model .inner-right-containner {
    pointer-events: all;
}

.containner.sign-up-model .inner-left-containner {
    pointer-events: none;
}

@media screen and (max-width: 992px) {
    .containner {
        flex-direction: column;
    }
    
    .containner::before {
        width: 1500px;
        height: 1500px;
        position: absolute;
        bottom: initial;
        left: initial;
        top: initial;
        right: initial;
        transform: translate(-30%,-80%);
    }
    
    .inner-left-containner,
    .inner-right-containner {
        height: 0;
        flex: 1;
        width: 100%;
        flex-direction: row;
        align-items: flex-start;
    }
    
    .image {
        width: 40%;
    }
    
    .containner .inner-sign-up-containner {
        width: 70%;
        height: 50%;
        left: 15%;
        right: 15%;
        top: 40%;
    }
    
    .containner.sign-up-model .inner-left-containner .login-content,
    .containner.sign-up-model .inner-left-containner .image {
        transform: translateY(-1000px);
        transition: 1s ease-in-out;
    }
    
    .containner.sign-up-model::before {
        width: 1500px;
        height: 1500px;
        position: absolute;
        bottom: initial;
        left: initial;
        top: initial;
        right: initial;
        transform: translate(-30%,45%);
    }
    
    .containner.sign-up-model .inner-sign-up-containner {
        width: 70%;
        height: 50%;
        left: 15%;
        right: 15%;
        top: 10%;
    }
}

@media screen and (max-width: 570px) {
    .containner {
        background: #E8F5E9;
    }
    
    .containner .inner-sign-up-containner {
        background-color: #fff;
        border-radius: 8px;
        box-shadow: 0 8px 24px rgba(0,0,0,0.08);
    }
    
    .containner::before {
        display: none;
    }
    
    h1 {
        font-size: 2rem;
        color: #1B5E20;
    }
    
    .subtitle {
        font-size: 1rem;
        color: #388E3C;
    }
    
    .role-btn {
        padding: 10px 25px;
        font-size: 1rem;
        background: #4CAF50;
        color: #fff;
    }
    
    .role-btn:hover {
        background: #43A047;
    }
}
</style>