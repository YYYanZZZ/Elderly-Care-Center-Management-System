<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue'
import { useUserStore } from '@/store/modules/userstore'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Edit } from '@element-plus/icons-vue'
import type { UserInfo } from '@/types/user'
import type { FormInstance, FormRules } from 'element-plus'
import { updateUserApi } from '@/api/user'
import type { UpdateUserReq } from '@/interface/user'

const userStore = useUserStore()
const userInfo = ref<UserInfo>({
  username: '',
  realName: '',
  phone: '',
  email: '',
  role: '',
  roleId: 0
})

// 编辑相关
const isEditing = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = ref({
  username: '',
  phone: '',
  newPassword: '',
  confirmPassword: ''
})

// 手机号验证函数
const validatePhone = (_rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请输入手机号'));
    return;
  }
  
  // 只验证位数：11位
  if (value.length !== 11) {
    callback(new Error('手机号必须是11位'));
    return;
  }
  
  callback();
};

// 表单验证规则
const editFormRules: FormRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名长度不能少于3位', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  newPassword: [
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    {
      validator: (_rule: any, value: any, callback: any) => {
        if (editForm.value.newPassword && value !== editForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
})

// 获取用户信息
const getUserInfo = async () => {
  try {
    const response = await userStore.fetchUserInfo()
    if (response) {
      userInfo.value = response
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  }
}

// 角色名称计算属性
const roleName = computed(() => {
  if (userInfo.value.roleId === 1) return '系统管理员'
  if (userInfo.value.roleId === 2) return '健康管家'
  if (userInfo.value.roleId === 3) return '人事经理'
  if (userInfo.value.roleId === 4) return '客户接待员'
  if (userInfo.value.roleId === 5) return '日常主管'
  return userInfo.value.role || ''
})

// 获取角色标签颜色
const getRoleTagType = (roleId: number): string => {
  switch (roleId) {
    case 1:
      return 'danger' // 系统管理员 - 红色
    case 2:
      return 'success' // 健康管家 - 绿色
    case 3:
      return 'warning' // 人事经理 - 黄色
    case 4:
      return 'info' // 客户接待员 - 蓝色
    case 5:
      return 'primary' // 日常主管 - 主色
    default:
      return 'info'
  }
}

// 开始编辑
const startEdit = () => {
  isEditing.value = true
  editForm.value = {
    username: userInfo.value.username,
    phone: userInfo.value.phone,
    newPassword: '',
    confirmPassword: ''
  }
}

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false
  editForm.value = {
    username: '',
    phone: '',
    newPassword: '',
    confirmPassword: ''
  }
}

// 提交编辑
const submitEdit = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
                // 构建更新用户请求体
        const userToUpdate: UpdateUserReq = {
          id: userInfo.value.id as number,
          username: editForm.value.username,
          realName: userInfo.value.realName || '',
          phone: editForm.value.phone,
          roleId: userInfo.value.roleId as number,
          email: userInfo.value.email || ''
        }

        // 如果要修改密码，添加密码字段
        if (editForm.value.newPassword) {
          // 添加密码字段到请求体
          ;(userToUpdate as any).password = editForm.value.newPassword
        }

        // 调用更新用户API
        const res = await updateUserApi(userToUpdate)
        
        if (res.code === 200) {
          ElMessage.success('个人信息更新成功')
          isEditing.value = false
          
          // 更新本地用户信息
          userInfo.value.username = editForm.value.username
          userInfo.value.phone = editForm.value.phone
          
          // 清空密码字段
          editForm.value.newPassword = ''
          editForm.value.confirmPassword = ''
        } else {
          ElMessage.error(res.msg || '更新失败')
        }
        
      } catch (error) {
        console.error('更新用户信息异常:', error)
        ElMessage.error('更新失败，请重试')
      }
    }
  })
}

onMounted(() => {
  getUserInfo()
})
</script>

<template>
  <div class="user-info-container">
    <div class="user-info-header">
      <h2>个人信息</h2>
      <p class="subtitle">管理您的账户信息和设置</p>
    </div>

    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><User /></el-icon>
            <span class="header-title">基本信息</span>
          </div>
          <el-button 
            v-if="!isEditing" 
            type="primary" 
            @click="startEdit"
            :icon="Edit"
          >
            编辑信息
          </el-button>
          <div v-else class="edit-actions">
            <el-button @click="cancelEdit">取消</el-button>
            <el-button type="primary" @click="submitEdit">保存</el-button>
          </div>
        </div>
      </template>

      <div v-if="!isEditing" class="info-display">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">
            <span class="info-value">{{ userInfo.username }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="真实姓名">
            <span class="info-value">{{ userInfo.realName }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="手机号码">
            <span class="info-value">{{ userInfo.phone }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            <span class="info-value">{{ userInfo.email || '未设置' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="getRoleTagType(userInfo.roleId)" size="large">
              {{ roleName }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            <span class="info-value">{{ userInfo.createTime || '未知' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-else class="info-edit">
        <el-form 
          ref="editFormRef"
          :model="editForm"
          :rules="editFormRules"
          label-width="100px"
          class="edit-form"
        >
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="editForm.username" 
              placeholder="请输入用户名"
              maxlength="20"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="手机号码" prop="phone">
            <el-input 
              v-model="editForm.phone" 
              placeholder="请输入手机号码"
              maxlength="11"
            />
          </el-form-item>
          
          <el-divider content-position="left">修改密码（可选）</el-divider>
          
          <el-form-item label="新密码" prop="newPassword">
            <el-input 
              v-model="editForm.newPassword" 
              type="password" 
              placeholder="请输入新密码（至少6位）"
              show-password
            />
          </el-form-item>
          
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input 
              v-model="editForm.confirmPassword" 
              type="password" 
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.user-info-container {
  padding: 30px;
 
  min-height: 100vh;
}

.user-info-header {
  text-align: center;
  margin-bottom: 30px;
  color: black;
  
  h2 {
    font-size: 32px;
    font-weight: 700;
    margin: 0 0 10px 0;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  }
  
  .subtitle {
    font-size: 16px;
    opacity: 0.9;
    margin: 0;
  }
}

.info-card {
  max-width: 800px;
  margin: 0 auto;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  
  :deep(.el-card__header) {
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    border-bottom: 1px solid #e4e7ed;
    padding: 20px 24px;
  }
  
  :deep(.el-card__body) {
    padding: 30px;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .header-icon {
      font-size: 24px;
      color: #409eff;
    }
    
    .header-title {
      font-size: 20px;
      font-weight: 600;
      color: #303133;
    }
  }
  
  .edit-actions {
    display: flex;
    gap: 12px;
  }
}

.info-display {
  .info-value {
    font-weight: 500;
    color: #606266;
  }
  
  :deep(.el-descriptions__label) {
    font-weight: 600;
    color: #303133;
    background-color: #fafafa;
  }
  
  :deep(.el-descriptions__content) {
    padding: 16px 20px;
  }
}

.info-edit {
  .edit-form {
    max-width: 500px;
    
    :deep(.el-form-item__label) {
      font-weight: 500;
      color: #303133;
    }
    
    :deep(.el-input__wrapper) {
      border-radius: 8px;
    }
  }
  
  :deep(.el-divider__text) {
    font-weight: 600;
    color: #409eff;
    background-color: #fff;
  }
}

// 角色标签样式
:deep(.el-tag) {
  border-radius: 20px;
  padding: 8px 16px;
  font-weight: 500;
}

// 响应式设计
@media (max-width: 768px) {
  .user-info-container {
    padding: 20px 15px;
  }
  
  .user-info-header h2 {
    font-size: 24px;
  }
  
  .info-card {
    margin: 0;
  }
  
  .card-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}
</style>