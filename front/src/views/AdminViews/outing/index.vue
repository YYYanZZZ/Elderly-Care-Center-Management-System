<template>
  <div class="outing-management-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="searchForm.customerName" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card">
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="customerName" label="客户姓名" width="120" />
        <el-table-column prop="goOutApply.goOutTime" label="外出时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.goOutTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.expectedReturnTime" label="预计返回时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.expectedReturnTime) }}
          </template>
        </el-table-column>
        <el-table-column 
          v-if="tableData.some(row => row.goOutApply.approveStatus === '通过')"
          prop="goOutApply.comebackTime" 
          label="实际返回时间" 
          width="160"
        >
          <template #default="{ row }">
            <template v-if="row.goOutApply.approveStatus === '通过'">
              {{ row.goOutApply.comebackTime ? formatDateTime(row.goOutApply.comebackTime) : '未返回' }}
            </template>
            <template v-else>
              -
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.reason" label="外出原因" width="150" />
        <el-table-column prop="goOutApply.applyTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.approveStatus" label="审核情况" width="120">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusTag(row.goOutApply.approveStatus)">{{ row.goOutApply.approveStatus || '待审核' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.isConfirmed" label="确认状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.goOutApply.isConfirmed === '确认' ? 'success' : 'info'">
              {{ row.goOutApply.isConfirmed === '确认' ? '已确认' : '未确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.approveTime" label="审批时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.goOutApply.approveTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="goOutApply.approveUserId" label="审批人" width="100" />
        <el-table-column prop="goOutApply.remark" label="备注" min-width="150" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              @click="handleAudit(row)"
              :disabled="row.goOutApply.approveStatus === '通过' || row.goOutApply.approveStatus === '不通过'"
            >
              审核
            </el-button>
            <el-button
              v-if="row.goOutApply.approveStatus === '通过' && row.goOutApply.isConfirmed !== '确认' && !row.goOutApply.comebackTime"
              type="success"
              link
              @click="handleConfirmOuting(row)"
            >
              确认外出
            </el-button>
            <el-button
              v-if="row.goOutApply.approveStatus === '通过' && row.goOutApply.isConfirmed === '确认' && !row.goOutApply.comebackTime"
              type="warning"
              link
              @click="handleConfirmReturn(row)"
            >
              确认返回
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.currentPage" :page-size="pagination.pageSize" :total="pagination.total"
        @current-change="handleCurrentChange" />
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog
      title="审核外出申请"
      v-model="auditDialogVisible"
      width="500px"
      :before-close="handleCloseAuditDialog"
    >
      <el-form
        ref="auditFormRef"
        :model="auditForm"
        :rules="auditFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名">
          <span>{{ auditForm.customerName }}</span>
        </el-form-item>
        <el-form-item label="外出原因">
          <span>{{ auditForm.outingReason }}</span>
        </el-form-item>
        <el-form-item label="申请时间">
          <span>{{ formatDateTime(auditForm.applyTime) }}</span>
        </el-form-item>
        <el-form-item label="审核情况" prop="auditStatus">
          <el-select v-model="auditForm.auditStatus" placeholder="请选择审核情况" style="width: 100%;">
            <el-option label="通过" value="通过" />
            <el-option label="不通过" value="不通过" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批人" prop="approver">
          <el-input v-model="auditForm.approver" disabled />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="auditForm.notes" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseAuditDialog">取消</el-button>
          <el-button type="primary" @click="submitAuditForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 确认返回对话框 -->
    <el-dialog
      title="确认返回时间"
      v-model="returnDialogVisible"
      width="400px"
      :before-close="handleCloseReturnDialog"
    >
      <el-form
        ref="returnFormRef"
        :model="returnForm"
        :rules="returnFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名">
          <span>{{ returnForm.customerName }}</span>
        </el-form-item>
        <el-form-item label="回院时间" prop="comebackTime">
          <el-date-picker
            v-model="returnForm.comebackTime"
            type="datetime"
            placeholder="选择回院时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseReturnDialog">取消</el-button>
          <el-button type="primary" @click="submitReturnForm">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { listOutingAppliesApi } from '@/api/customer/checkin'; // 导入 API
import { approveGoOutApplyApi } from '@/api/customer/outing'; // 导入审核API
import type { OutingListItem, ListOutingAppliesParams } from '@/interface/customer'; // 导入类型
import type { ApproveGoOutApplyParams } from '@/api/customer/outing'; // 导入审核参数类型
import { useUserStore } from '@/store/modules/userstore'
import request from '@/utils/request'
import dayjs from 'dayjs'

// 定义 ElTag 的类型
type ElTagType = 'success' | 'primary' | 'warning' | 'info' | 'danger';

// 搜索表单
const searchForm = reactive<ListOutingAppliesParams>({
  customerName: ''
})

// 表格数据
const tableData = ref<OutingListItem[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 审核对话框相关
const auditDialogVisible = ref(false)
const auditFormRef = ref<FormInstance>()
const auditForm = reactive<any>({
  id: undefined,
  customerName: '',
  outingReason: '',
  applyTime: '',
  auditStatus: '',
  approver: '',
  notes: ''
})

// 确认返回对话框相关
const returnDialogVisible = ref(false)
const returnFormRef = ref<FormInstance>()
const returnForm = reactive<any>({
  id: undefined,
  customerName: '',
  comebackTime: ''
})

// 表单验证规则
const auditFormRules = reactive<FormRules>({
  auditStatus: [{ required: true, message: '请选择审核情况', trigger: 'change' }],
  approver: [{ required: true, message: '请输入审批人', trigger: 'blur' }],
})

const returnFormRules = reactive<FormRules>({
  comebackTime: [{ required: true, message: '请选择回院时间', trigger: 'change' }]
})

// 辅助函数：格式化日期时间
const formatDateTime = (dateTimeString: string | null | undefined): string => {
  if (!dateTimeString) {
    return '';
  }
  try {
    // 处理ISO格式的时间字符串
    const date = new Date(dateTimeString.replace('T', ' '));
    if (isNaN(date.getTime())) {
      return dateTimeString;
    }
    const year = date.getFullYear();
    const month = ('0' + (date.getMonth() + 1)).slice(-2);
    const day = ('0' + date.getDate()).slice(-2);
    const hours = ('0' + date.getHours()).slice(-2);
    const minutes = ('0' + date.getMinutes()).slice(-2);
    return `${year}-${month}-${day} ${hours}:${minutes}`;
  } catch (error) {
    console.error('日期格式化错误:', error);
    return dateTimeString;
  }
};

// 根据审核情况返回 ElTag 的主题
const getAuditStatusTag = (status: string | null | undefined): ElTagType => {
  if (status === null || status === undefined) {
    return 'info'; // 或者其他默认值
  }
  switch (status) {
    case '待审核':
      return 'warning';
    case '通过':
      return 'success';
    case '不通过':
      return 'danger';
    default:
      return 'info';
  }
};

// 模拟获取表格数据的方法 (请您后续替换为实际API调用)
const fetchData = async () => {
  loading.value = true;
  try {
    const params: ListOutingAppliesParams = {
      customerName: searchForm.customerName,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
    };
    const response = await listOutingAppliesApi(params);
    if (response.code === 200 && response.result) {
      console.log('获取到的外出申请列表数据:', response.result.list);
      tableData.value = response.result.list || [];
      pagination.total = response.result.total || 0;
    } else {
      ElMessage.error(response.msg || '获取外出申请列表失败');
    }
  } catch (error) {
    console.error('获取外出申请列表失败:', error);
    ElMessage.error('获取外出申请列表失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.customerName = '';
  handleSearch();
};

// 页码改变
const handleCurrentChange = (val: number) => {
  pagination.currentPage = val;
  fetchData();
};

// 处理审核按钮点击
const handleAudit = (row: OutingListItem) => {
  auditForm.id = row.goOutApply.id;
  auditForm.customerName = row.customerName;
  auditForm.outingReason = row.goOutApply.reason;
  auditForm.applyTime = row.goOutApply.applyTime;
  auditForm.auditStatus = row.goOutApply.approveStatus || ''; // 初始值
  // 自动赋值为当前用户真实姓名
  const userStore = useUserStore()
  auditForm.approver = userStore.userInfo?.realName || '';
  auditForm.notes = row.goOutApply.remark || '';
  auditDialogVisible.value = true;
};

// 关闭审核对话框
const handleCloseAuditDialog = () => {
  auditDialogVisible.value = false;
  auditFormRef.value?.resetFields(); // 重置表单验证状态
  // 清空表单数据
  auditForm.id = undefined;
  auditForm.customerName = '';
  auditForm.outingReason = '';
  auditForm.applyTime = '';
  auditForm.auditStatus = '';
  auditForm.approver = '';
  auditForm.notes = '';
};

// 提交审核表单
const submitAuditForm = async () => {
  if (!auditFormRef.value) return;
  try {
    await auditFormRef.value.validate();

    // 假设审批人ID为当前登录用户ID，这里暂时用一个示例值
    const approveUserId = auditForm.approver; // 或者从用户状态中获取

    const params: ApproveGoOutApplyParams = {
      id: auditForm.id,
      approveStatus: auditForm.auditStatus,
      approveUserId: approveUserId,
      remark: auditForm.notes,
    };

    const response = await approveGoOutApplyApi(params);

    if (response.code === 200) {
      ElMessage.success(response.msg || '审批成功！');
      handleCloseAuditDialog();
      fetchData(); // 刷新列表
    } else {
      ElMessage.error(response.msg || '审批失败，请稍后再试！');
    }
  } catch (error) {
    if (typeof error === 'string') {
      ElMessage.error(error);
    } else if (error instanceof Error) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error('审批过程中发生错误');
    }
    console.error('审批失败:', error);
  }
};

// 占位：确认外出API
const confirmOutingApi = async (params: { id: number, approveUserId: string, remark?: string }) => {
  // 调用后端/go-out-confirm接口
  return await request.get('/customerservice/go-out-confirm', {
    params: {
      id: params.id,
      approveUserId: params.approveUserId,
      remark: params.remark || ''
    }
  })
}

const handleConfirmOuting = async (row: OutingListItem) => {
  try {
    const userStore = useUserStore()
    const approveUserId = userStore.userInfo?.realName || ''
    const res = await confirmOutingApi({ id: row.goOutApply.id, approveUserId, remark: row.goOutApply.remark })
    if (res.code === 200) {
      ElMessage.success(res.msg || '确认外出成功')
      fetchData()
    } else {
      ElMessage.error(res.msg || '确认外出失败')
    }
  } catch (e) {
    ElMessage.error('确认外出失败')
  }
}

// 处理确认返回按钮点击
const handleConfirmReturn = (row: OutingListItem) => {
  returnForm.id = row.goOutApply.id;
  returnForm.customerName = row.customerName;
  returnForm.comebackTime = '';
  returnDialogVisible.value = true;
};

// 关闭确认返回对话框
const handleCloseReturnDialog = () => {
  returnDialogVisible.value = false;
  returnFormRef.value?.resetFields(); // 重置表单验证状态
  // 清空表单数据
  returnForm.id = undefined;
  returnForm.customerName = '';
  returnForm.comebackTime = '';
};

// 提交确认返回表单
const submitReturnForm = async () => {
  if (!returnFormRef.value) return;
  try {
    await returnFormRef.value.validate();

    const submitData = {
      id: returnForm.id,
      comebackTime: dayjs(returnForm.comebackTime).toISOString()
    };

    const response = await request.post('/customerservice/go-out-apply', submitData);

    if (response.code === 200) {
      ElMessage.success(response.msg || '确认返回成功！');
      handleCloseReturnDialog();
      fetchData(); // 刷新列表
    } else {
      ElMessage.error(response.msg || '确认返回失败，请稍后再试！');
    }
  } catch (error) {
    if (typeof error === 'string') {
      ElMessage.error(error);
    } else if (error instanceof Error) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error('确认返回过程中发生错误');
    }
    console.error('确认返回失败:', error);
  }
};

// 生命周期钩子
onMounted(() => {
  fetchData();
});
</script>

<style scoped lang="scss">
.outing-management-container {
  padding: 20px;
  width: 100%;
  background-color: #f0f2f5; /* 略带灰色的背景，与el-card有层次感 */
  min-height: calc(100vh - 60px); // 假设顶部导航高度为60px

  .search-card, .table-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }

  .search-form {
    display: flex;
    align-items: center;
    gap: 20px; /* 搜索项之间的间距 */
  }

  .table-card {
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }

  /* 自定义 ElTag 样式，与现有 UI 风格统一 */
  :deep(.el-tag) {
    font-weight: 600;
    padding: 0 10px;
    height: 28px;
    line-height: 28px;
    border-radius: 14px;
    font-size: 13px;
  }
}
</style> 