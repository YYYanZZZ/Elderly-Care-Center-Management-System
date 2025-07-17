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
        <el-table-column prop="checkOutApply.outType" label="退住类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getCheckoutTypeTag(row.checkOutApply.outType)">{{ row.checkOutApply.outType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.reason" label="退住理由" width="150" />
        <el-table-column prop="checkOutApply.applyTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.checkOutApply.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.approveStatus" label="审核情况" width="120">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusTag(row.checkOutApply.approveStatus)">{{ row.checkOutApply.approveStatus ||
              '待审核' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.isConfirmed" label="确认状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.checkOutApply.isConfirmed === '确认' ? 'success' : 'info'">
              {{ row.checkOutApply.isConfirmed === '确认' ? '已确认' : '未确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.approveTime" label="审批时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.checkOutApply.approveTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.approveUserId" label="审批人" width="100" />
        <el-table-column prop="status" label="客户状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">{{ row.status || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.isBack" label="回院状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getIsBackTag(row.checkOutApply.isBack)">{{ getIsBackText(row.checkOutApply.isBack) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutApply.remark" label="备注" min-width="150" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleAudit(row)"
              :disabled="row.checkOutApply.approveStatus !== null && row.checkOutApply.approveStatus !== '待审核'">
              审核
            </el-button>
            <el-button v-if="row.checkOutApply.approveStatus === '通过' && row.checkOutApply.isConfirmed !== '确认'"
              type="success" link @click="handleConfirmCheckout(row)">
              确认退住
            </el-button>
            <el-button
              v-if="row.checkOutApply.outType === '保留床位' && row.checkOutApply.approveStatus === '通过' && row.status !== '在住' && (row.checkOutApply.isBack === null || row.checkOutApply.isBack === '否')"
              type="warning" link @click="handleReturnToHospital(row)">
              回院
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
    <el-dialog title="审核退住申请" v-model="auditDialogVisible" width="500px" :before-close="handleCloseAuditDialog">
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditFormRules" label-width="120px">
        <el-form-item label="客户姓名">
          <span>{{ auditForm.customerName }}</span>
        </el-form-item>
        <el-form-item label="退住类型">
          <span>{{ auditForm.checkoutType }}</span>
        </el-form-item>
        <el-form-item label="退住理由">
          <span>{{ auditForm.reason }}</span>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElDialog } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { listCheckOutAppliesApi, approveCheckOutApplyApi } from '@/api/customer/checkout'
import type { ListCheckOutAppliesParams, CheckOutApplyItem } from '@/api/customer/checkout'
import { useUserStore } from '@/store/modules/userstore'
import request from '@/utils/request'

// 定义 ElTag 的类型
type ElTagType = 'success' | 'primary' | 'warning' | 'info' | 'danger';

// 搜索表单
const searchForm = reactive<ListCheckOutAppliesParams>({
  customerName: '',
  pageNum: 1,
  pageSize: 10
})

// 表格数据
const tableData = ref<CheckOutApplyItem[]>([])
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
  checkoutType: '',
  reason: '',
  applyTime: '',
  auditStatus: '',
  approver: '',
  notes: ''
})

// 表单验证规则
const auditFormRules = reactive<FormRules>({
  auditStatus: [{ required: true, message: '请选择审核情况', trigger: 'change' }],
  approver: [{ required: true, message: '请输入审批人', trigger: 'blur' }],
})

// 辅助函数：格式化日期时间
const formatDateTime = (dateTimeString: string | null | undefined): string => {
  if (!dateTimeString) {
    return '';
  }
  try {
    const date = new Date(dateTimeString);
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
    return dateTimeString || '';
  }
};

// 根据退住类型返回 ElTag 的主题
const getCheckoutTypeTag = (type: string): ElTagType => {
  switch (type) {
    case '正常退住':
      return 'success';
    case '死亡退住':
      return 'danger';
    case '保留床位':
      return 'info';
    case '未知':
      return 'warning';
    default:
      return 'info';
  }
};

// 根据审核情况返回 ElTag 的主题
const getAuditStatusTag = (status: string | null): ElTagType => {
  if (!status) return 'warning';
  switch (status) {
    case '待审核':
      return 'warning'; // 黄色
    case '同意':
    case '通过':
      return 'success'; // 绿色
    case '不同意':
    case '不通过':
      return 'danger'; // 红色
    default:
      return 'info';
  }
};

// 根据客户状态返回 ElTag 的主题
const getStatusTag = (status: string | null | undefined): ElTagType => {
  if (!status) return 'info';
  switch (status) {
    case '在住':
      return 'success'; // 绿色
    case '退住':
      return 'danger'; // 红色
    case '保留床位':
      return 'warning'; // 黄色
    default:
      return 'info';
  }
};

// 根据回院状态返回 ElTag 的主题
const getIsBackTag = (isBack: string | null | undefined): ElTagType => {
  if (isBack === null || isBack === undefined) {
    return 'info'; // 灰色，表示未设置
  }
  switch (isBack) {
    case '是':
      return 'success'; // 绿色，表示已回院
    case '否':
      return 'warning'; // 黄色，表示未回院
    default:
      return 'info';
  }
};

// 获取回院状态文本
const getIsBackText = (isBack: string | null | undefined): string => {
  if (isBack === null || isBack === undefined) {
    return '未设置';
  }
  switch (isBack) {
    case '是':
      return '已回院';
    case '否':
      return '未回院';
    default:
      return '未知';
  }
};

// 获取表格数据的方法
const fetchData = async () => {
  loading.value = true;
  try {
    const params: ListCheckOutAppliesParams = {
      customerName: searchForm.customerName,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
    };
    console.log('请求参数:', params);
    const response = await listCheckOutAppliesApi(params);
    console.log('API响应:', response);
    if (response.code === 200 && response.result) {
      tableData.value = response.result.list || [];
      pagination.total = response.result.total || 0;
    } else {
      ElMessage.error(response.msg || '获取退住申请列表失败');
    }
  } catch (error: any) {
    console.error('获取退住申请列表失败:', error);
    if (error.response) {
      // 服务器响应了错误状态码
      console.error('错误响应:', error.response.data);
      ElMessage.error(error.response.data?.msg || '服务器响应错误');
    } else if (error.request) {
      // 请求已发送但没有收到响应
      console.error('未收到响应:', error.request);
      ElMessage.error('服务器未响应，请检查网络连接');
    } else {
      // 请求配置出错
      console.error('请求错误:', error.message);
      ElMessage.error('请求配置错误: ' + error.message);
    }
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
  pagination.currentPage = 1;
  fetchData();
};

// 页码改变
const handleCurrentChange = (val: number) => {
  pagination.currentPage = val;
  fetchData();
};

// 处理审核按钮点击
const handleAudit = (row: CheckOutApplyItem) => {
  const userStore = useUserStore()
  auditForm.id = row.checkOutApply.id;
  auditForm.customerName = row.customerName;
  auditForm.checkoutType = row.checkOutApply.outType;
  auditForm.reason = row.checkOutApply.reason;
  auditForm.applyTime = row.checkOutApply.applyTime;
  auditForm.auditStatus = row.checkOutApply.approveStatus || '';
  auditForm.approver = userStore.userInfo?.realName || '';
  auditForm.notes = row.checkOutApply.remark || '';
  auditDialogVisible.value = true;
};

// 处理关闭审核对话框
const handleCloseAuditDialog = () => {
  auditDialogVisible.value = false;
  if (auditFormRef.value) {
    auditFormRef.value.resetFields();
  }
};

// 提交审核表单
const submitAuditForm = async () => {
  if (!auditFormRef.value) return;

  await auditFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const params = {
          id: auditForm.id,
          approveStatus: auditForm.auditStatus,
          approveUserId: auditForm.approver,
          remark: auditForm.notes,
        };
        const res = await approveCheckOutApplyApi(params);
        if (res.code === 200) {
          ElMessage.success(res.msg || '审核成功');
          auditDialogVisible.value = false;
          fetchData();
        } else {
          ElMessage.error(res.msg || '审核失败');
        }
      } catch (error: any) {
        ElMessage.error(error?.msg || '审核请求失败');
      }
    } else {
      console.log('表单验证失败');
      ElMessage.warning('请检查表单填写是否正确');
    }
  });
};

// 确认退住API (占位，您自己实现)
const confirmCheckoutApi = async (params: { id: number }) => {
  // 调用后端确认退住接口
  return await request.get('/customerservice/check-out-confirm', {
    params: {
      id: params.id,
    }
  })
}

// 处理确认退住
const handleConfirmCheckout = async (row: CheckOutApplyItem) => {
  try {
    const userStore = useUserStore()
    const approveUserId = userStore.userInfo?.realName || ''
    const res = await confirmCheckoutApi({
      id: row.checkOutApply.id,
    })
    if (res.code === 200) {
      ElMessage.success(res.msg || '确认退住成功')
      fetchData()
    } else {
      ElMessage.error(res.msg || '确认退住失败')
    }
  } catch (e) {
    ElMessage.error('确认退住失败')
  }
}

const returnToHospitalApi = async (params: { id: number, approveUserId: string, remark?: string }) => {
  // 调用后端回院接口
  return await request.get('/customerservice/check-out-return', {
    params: {
      id: params.id,
    }
  })
}

// 处理回院
const handleReturnToHospital = async (row: CheckOutApplyItem) => {
  try {
    const userStore = useUserStore()
    const approveUserId = userStore.userInfo?.realName || ''
    const res = await returnToHospitalApi({
      id: row.checkOutApply.id,
      approveUserId: approveUserId,
      remark: row.checkOutApply.remark || ''
    })
    if (res.code === 200) {
      ElMessage.success(res.msg || '回院成功')
      // 刷新表格数据
      await fetchData()
    } else {
      ElMessage.error(res.msg || '回院失败')
    }
  } catch (e) {
    ElMessage.error('回院失败')
  }
}

// 初始化
onMounted(() => {
  fetchData();
});
</script>

<style scoped lang="scss">
.outing-management-container {
  padding: 20px;
  width: 100%;
  background-color: #f0f2f5;
  /* 略带灰色的背景，与el-card有层次感 */
  min-height: calc(100vh - 60px); // 假设顶部导航高度为60px

  .search-card,
  .table-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }

  .search-form {
    display: flex;
    align-items: center;
    gap: 20px;
    /* 搜索项之间的间距 */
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