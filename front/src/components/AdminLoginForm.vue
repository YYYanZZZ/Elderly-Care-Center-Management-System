<template>
    <el-form class="login-form" ref="loginRef" :model="loginReq" :rules="LoginRules">
        <div class="form-header">
            <h1 class="login-title">管理员登录</h1>
            <p class="login-subtitle">欢迎回来，请登录您的账号</p>
        </div>
        
        <!-- 角色选择器 -->
        <el-form-item prop="role">
            <el-select 
                v-model="loginReq.role" 
                placeholder="请选择角色" 
                size="large"
                class="custom-input"
                style="width: 100%;">
                <el-option label="系统管理员" :value="1" />
                <el-option label="人事经理" :value="3" />
                <el-option label="客户接待员" :value="4" />
                <el-option label="日常主管" :value="5" />
            </el-select>
        </el-form-item>
        
        <el-form-item prop="loginName">
            <el-input 
                placeholder="请输入账号" 
                :prefix-icon="User" 
                v-model="loginReq.loginName" 
                size="large"
                class="custom-input">
            </el-input>
        </el-form-item>
        <el-form-item prop="password">
            <el-input 
                placeholder="请输入密码" 
                show-password 
                :prefix-icon="Lock" 
                v-model="loginReq.password" 
                size="large"
                class="custom-input">
            </el-input>
        </el-form-item>
        <el-form-item>
            <el-button type="primary" class="login-button" @click="submit(loginRef)">
                登录
            </el-button>
        </el-form-item>
    </el-form>
</template>

<script setup lang="ts">
import { User, Lock } from '@element-plus/icons-vue';
import type { LoginReq } from '@/interface/user';
import { reactive, ref } from 'vue';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/store/modules/userstore';

const userStore = useUserStore();
const router = useRouter();

const loginReq: LoginReq = reactive({
    loginName: '',
    password: '',
    role: 1, // 默认选择系统管理员
});

const loginRef = ref<FormInstance>();

const LoginRules: FormRules = reactive({
    role: [{ required: true, message: "请选择角色", trigger: "change" }],
    loginName: [{ required: true, message: "账号不能为空", trigger: "blur" }],
    password: [{ required: true, message: "密码不能为空", trigger: "blur" }],
});

// 根据角色ID获取跳转路径
const getRedirectPath = (role: number): string => {
    console.log(role);
    switch (role) {
        case 1: // 系统管理员
            return "/adminindex";
        case 3: // 人事经理
            return "/personelindex/userhome";
        case 4: // 客户接待员
            return "/frontindex/adminhome";
        case 5: // 日常主管
            return "/dailyindex/adminhome";
    }
};

const submit = async (formEl: FormInstance | undefined) => {
    if (!formEl) return;

    formEl.validate(async (valid) => {
        if (valid) {
            console.log('表单验证通过，准备登录');
            try {
                const success = await userStore.login(loginReq);
                if (success) {
                    ElMessage.success("登录成功");
                    // 根据角色跳转到不同页面
                    const redirectPath = getRedirectPath(loginReq.role);
                    console.log("redirectPath:", redirectPath);
                    router.push(redirectPath);
                } else {
                    ElMessage.error("登录失败，请检查账号密码");
                }

            } catch (error: any) {
                console.error('登录请求异常:', error);
                ElMessage.error(`登录请求异常: ${error.message || '未知错误'}`);
            }
        } else {
            console.log('表单验证失败');
        }
    });
};
</script>

<style scoped>
.login-form {
    grid-column: 1;
    grid-row: 1;
    opacity: 1;
    transition: 1s ease-in-out;
    transition-delay: 0.4s;
    padding: 2rem 3rem;
    pointer-events: all;
    z-index: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
    width: 100%;
    max-width: 420px;
}

.form-header {
    text-align: center;
    margin-bottom: 2rem;
    width: 100%;
}

.login-title {
    color: #1B5E20;
    margin-bottom: 0.5rem;
    font-size: 28px;
    font-weight: 600;
    letter-spacing: 0.5px;
}

.login-subtitle {
    color: #666;
    font-size: 14px;
    margin: 0;
}

.custom-input {
    width: 100%;
}

.custom-input :deep(.el-input__wrapper) {
    padding: 0 15px;
    height: 50px;
    border-radius: 8px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
    transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.2);
}

.custom-input :deep(.el-input__inner) {
    font-size: 15px;
}

.custom-input :deep(.el-input__prefix-inner) {
    font-size: 18px;
    color: #4CAF50;
}

/* 角色选择器样式 */
.custom-input :deep(.el-select .el-input__wrapper) {
    padding: 0 15px;
    height: 50px;
    border-radius: 8px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
    transition: all 0.3s ease;
}

.custom-input :deep(.el-select .el-input__wrapper:hover) {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.custom-input :deep(.el-select .el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.2);
}

.login-button {
    width: 100%;
    height: 50px;
    font-size: 16px;
    font-weight: 500;
    letter-spacing: 1px;
    border-radius: 8px;
    background: linear-gradient(135deg, #4CAF50 0%, #43A047 100%);
    border: none;
    transition: all 0.3s ease;
    margin-top: 1rem;
}

.login-button:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
    background: linear-gradient(135deg, #43A047 0%, #388E3C 100%);
}

.login-button:active {
    transform: translateY(0);
}

.login-form.sign-up-model {
    opacity: 0;
    transition: 1s ease-in-out;
    transition-delay: 0.4s;
    pointer-events: none;
    z-index: 0;
}

:deep(.el-form-item) {
    width: 100%;
    margin-bottom: 1.5rem;
}

:deep(.el-form-item__error) {
    padding-left: 4px;
    font-size: 13px;
}
</style>