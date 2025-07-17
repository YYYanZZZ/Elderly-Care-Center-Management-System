<template>
    <div class="user-management-container">
        <h1>用户管理</h1>

        <!-- Search Section -->
        <el-form :inline="true" @submit.prevent="handleSearch" class="search-form">
            <el-form-item label="用户名">
                <el-input v-model="searchParams.username" placeholder="输入用户名"></el-input>
            </el-form-item>
            <el-form-item label="手机号">
                <el-input v-model="searchParams.phone" placeholder="输入手机号"></el-input>
            </el-form-item>
            <el-form-item label="真实姓名">
                <el-input v-model="searchParams.realname" placeholder="输入真实姓名"></el-input>
            </el-form-item>
            <el-form-item label="角色">
                <el-select v-model="searchParams.roleid" placeholder="选择角色" style="width: 120px;" clearable>
                    <el-option label="系统管理员" :value="1" />
                    <el-option label="健康管家" :value="2" />
                    <el-option label="人事经理" :value="3" />
                    <el-option label="客户接待员" :value="4" />
                    <el-option label="日常主管" :value="5" />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="handleSearch">查询</el-button>
                <el-button @click="handleReset">重置</el-button>
            </el-form-item>
        </el-form>

        <!-- 用户列表 -->
        <el-card class="box-card">
            <template #header>
                <div class="card-header">
                    <span>系统用户列表</span>
                    <el-button type="primary" @click="handleAddUser">添加用户</el-button>
                </div>
            </template>

            <el-table :data="userList" v-loading="loading" style="width: 100%">
                <el-table-column prop="username" label="用户名"></el-table-column>
                <el-table-column prop="realName" label="真实姓名"></el-table-column>
                <el-table-column prop="phone" label="手机号码"></el-table-column>
                <el-table-column label="角色类型">
                    <template #default="scope">
                        <span v-if="scope.row.roleId === 1">系统管理员</span>
                        <span v-else-if="scope.row.roleId === 2">健康管家</span>
                        <span v-else-if="scope.row.roleId === 3">人事经理</span>
                        <span v-else-if="scope.row.roleId === 4">客户接待员</span>
                        <span v-else-if="scope.row.roleId === 5">日常主管</span>
                        <span v-else>{{ scope.row.roleId }}</span>
                    </template>
                </el-table-column>
                <el-table-column label="创建时间">
                    <template #default="scope">
                        {{ formatDateTime(scope.row.createTime) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="180">
                    <template #default="scope">
                        <el-button 
                            v-if="scope.row.roleId !== 1&&scope.row.roleId !== 3" 
                            type="primary" 
                            link 
                            size="small" 
                            @click="handleEditUser(scope.row)"
                        >
                            编辑
                        </el-button>
                        <el-button v-if="scope.row.roleId !== 1&&scope.row.roleId !== 3" type="danger" link size="small" @click="handleDeleteUser(scope.row)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页 -->
            <el-pagination style="margin-top: 16px; text-align: left;" background layout="prev, pager, next, jumper, total"
                :current-page="pagination.currentPage" :page-size="pagination.pageSize" :total="pagination.total"
                @current-change="handleCurrentChange" />
        </el-card>

        <!-- 添加/编辑用户对话框 -->
        <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
            <el-form :model="currentUser" :rules="userFormRules" ref="userFormRef" label-width="100px">
                <el-form-item label="用户名" prop="username">
                    <el-input v-model="currentUser.username"></el-input>
                </el-form-item>
                <el-form-item label="密码" prop="password" v-if="!isEdit">
                    <el-input type="password" v-model="currentUser.password"></el-input>
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                    <el-input v-model="currentUser.realName"></el-input>
                </el-form-item>
                 <el-form-item label="手机号码" prop="phone">
                    <el-input v-model="currentUser.phone"></el-input>
                </el-form-item>
                <el-form-item label="角色" prop="roleId" >
                    <el-select v-model="currentUser.roleId" placeholder="请选择角色" style="width: 240px;">
                        <!-- 角色选项将在这里渲染 -->
                        <el-option label="健康管家" :value="2"></el-option>
                        <!-- <el-option label="人事经理" :value="3"></el-option> -->
                        <el-option label="客户接待员" :value="4"></el-option>
                        <el-option label="日常主管" :value="5"></el-option>
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="dialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitUserForm">确定</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import { listUserApi, addUserApi, updateUserApi, deleteUserApi } from '@/api/user';
import type { User, AddUserReq, UpdateUserReq, DeleteUserReq, ListUserParams } from '@/interface/user';
import { ElMessage, ElDialog } from 'element-plus';
import 'element-plus/es/components/message/style/index';
import 'element-plus/es/components/dialog/style/index';
import { ElMessageBox, type FormInstance, type FormRules } from 'element-plus';

// 辅助函数：格式化日期时间
const formatDateTime = (dateTimeString: string | null | undefined): string => {
  if (!dateTimeString) {
    return '';
  }
  try {
    const date = new Date(dateTimeString);
    if (isNaN(date.getTime())) { // 检查是否是无效日期
      return dateTimeString; // 如果解析失败，返回原始字符串或空字符串
    }
    const year = date.getFullYear();
    const month = ('0' + (date.getMonth() + 1)).slice(-2); // 月份从0开始，需要+1并补零
    const day = ('0' + date.getDate()).slice(-2); // 日期补零
    const hours = ('0' + date.getHours()).slice(-2); // 小时补零
    const minutes = ('0' + date.getMinutes()).slice(-2); // 分钟补零

    return `${year}-${month}-${day} ${hours}:${minutes}`;
  } catch (error) {
    console.error('日期格式化错误:', error);
    return dateTimeString || ''; // 发生错误时，返回原始字符串或空字符串
  }
};

const userList = ref<User[]>([]);
const loading = ref(false);
const dialogVisible = ref(false);
const dialogTitle = ref('添加用户');
const isEdit = ref(false);
const currentUser = ref<Partial<User>>({}); // 用于添加或编辑的用户数据
const userFormRef = ref<FormInstance>();

// 分页数据
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0,
});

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

// 用户表单验证规则
const userFormRules: FormRules = reactive({
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    // 编辑时不强制要求密码
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
    phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { validator: validatePhone, trigger: 'blur' }
    ],
    roleId: [{ required: true, message: '请选择角色', trigger: 'change', type: 'number' }],
});

// 搜索参数
const searchParams: ListUserParams = reactive({
    username: '',
    phone: '',
    realname: '',
    roleid: undefined as number | undefined,
    page: 1,
    size: 10,
});

// 获取用户列表
const fetchUserList = async () => {
    loading.value = true;
    try {
        // Construct the parameters for the API call, including search and pagination
        const params: ListUserParams = {
            ...searchParams,
            page: pagination.currentPage,
            size: pagination.pageSize,
        };
        const response = await listUserApi(params);
        if (response.code === 200 && response.result) {
            userList.value = response.result.list || [];
            pagination.total = response.result.total || 0;
        } else {
            ElMessage.error(response.msg || '获取用户列表失败');
        }
    } catch (error) {
        console.error('获取用户列表异常:', error);
        ElMessage.error('获取用户列表异常');
    } finally {
        loading.value = false;
    }
};

// 处理添加用户按钮点击
const handleAddUser = () => {
    isEdit.value = false;
    // Initialize new user data with default values
    currentUser.value = {
        username: '',
        password: '',
        realName: '',
        phone: '',
        roleId: null as any, // Initialize as null for El-Select placeholder
    };
    dialogTitle.value = '添加用户';
    dialogVisible.value = true;
    // Reset form validation state
    if (userFormRef.value) {
        userFormRef.value.resetFields();
    }
};

// 处理编辑用户按钮点击
const handleEditUser = (user: User) => {
    // 检查是否为系统管理员，如果是则不允许编辑
    if (user.roleId === 1) {
        ElMessage.error('系统管理员用户不能被编辑');
        return;
    }
    
    isEdit.value = true;
    // Copy user data, exclude password as it's not edited via this form by default
    const { password, ...restUser } = user;
    // 确保复制所有字段，包括 id
    currentUser.value = { ...restUser, roleId: restUser.roleId ?? null as any, id: user.id };
    dialogTitle.value = '编辑用户';
    dialogVisible.value = true;
     // Reset form validation state
    if (userFormRef.value) {
        userFormRef.value.resetFields();
    }
};

// 提交用户表单 (添加或编辑)
const submitUserForm = async () => {
    if (!userFormRef.value) return;

    await userFormRef.value.validate(async (valid) => {
        if (valid) {
            loading.value = true;
            try {
                 let res;

                 if (isEdit.value) {
                     // 构建更新用户请求体
                     const userToUpdate : UpdateUserReq = {
                         id: currentUser.value.id as number, // id 必须是 number
                         username: currentUser.value.username || '',
                         realName: currentUser.value.realName || '',
                         phone: currentUser.value.phone || '',
                         roleId: currentUser.value.roleId as number,
                         // 如果后端更新接口需要 password 或 email，需要在这里添加并更新 UpdateUserReq 接口
                         // password: currentUser.value.password, // 示例：如果需要更新密码
                         // email: currentUser.value.email || '',
                     };
                     // 调用编辑用户的 API
                     res = await updateUserApi(userToUpdate); // 修正调用名

                 } else {
                     // 构建添加用户请求体
                     const userToAdd: AddUserReq = {
                         username: currentUser.value.username || '',
                         password: currentUser.value.password || '',
                         realName: currentUser.value.realName || '',
                         phone: currentUser.value.phone || '',
                         email: currentUser.value.email || '', // 添加用户时 email 可能需要
                         roleId: currentUser.value.roleId as number,
                     };
                     // 调用添加用户 API
                     res = await addUserApi(userToAdd); // 修正调用名
                 }

                 // 统一处理 API 响应
                 if (res.code === 200) {
                     ElMessage.success(res.msg || (isEdit.value ? '更新成功' : '添加成功')); // 根据是否编辑显示不同消息
                     dialogVisible.value = false;
                     fetchUserList(); // 刷新列表
                 } else {
                     ElMessage.error(res.msg || (isEdit.value ? '更新失败' : '添加失败')); // 根据是否编辑显示不同消息
                 }

            } catch (error) {
                console.error('提交用户表单异常:', error);
                ElMessage.error('操作失败');
            } finally {
                 loading.value = false;
            }
        } else {
            console.log('表单验证失败');
        }
    });
};

// 处理删除用户按钮点击
const handleDeleteUser = (user: User) => {
    // 检查是否为系统管理员，如果是则不允许删除
    if (user.roleId === 1) {
        ElMessage.error('系统管理员用户不能被删除');
        return;
    }
    
    ElMessageBox.confirm(`确定删除用户 "${user.username}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
    }).then(async () => {
        loading.value = true;
        try {
            // 构建删除用户请求体
            const userToDelete : DeleteUserReq = {
                         id: user.id as number, // 使用传入的用户对象的id
                     };
            // Call the delete user API - 传递包含用户ID的对象
            const res = await deleteUserApi(userToDelete); // 修正调用名

             if (res.code === 200) {
                 ElMessage.success(res.msg || '删除成功');
                 fetchUserList(); // Refresh list
             } else {
                 ElMessage.error(res.msg || '删除失败');
             }

        } catch (error) {
             console.error('删除用户异常:', error);
             ElMessage.error('删除失败');
        } finally {
             loading.value = false;
        }
    }).catch(() => {
        ElMessage.info('已取消删除');
    });
};

// 处理分页当前页变化
const handleCurrentChange = (val: number) => {
    pagination.currentPage = val;
    fetchUserList();
};

const handleSearch = () => {
    searchParams.page = 1; // Reset to first page on search
    fetchUserList();
};

const handleReset = () => {
    searchParams.username = '';
    searchParams.phone = '';
    searchParams.realname = '';
    searchParams.roleid = undefined;
    searchParams.page = 1;
    fetchUserList();
};

// 组件挂载时获取用户列表
onMounted(() => {
    fetchUserList();
});

</script>

<style scoped>
.user-management-container {
    padding: 20px;
}

.box-card {
    margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-pagination {
    margin-top: 20px;
    justify-content: flex-start;
    text-align: left;
}

.dialog-footer button:first-child {
    margin-right: 10px;
}

.search-form {
    margin-bottom: 20px;
}
</style>
