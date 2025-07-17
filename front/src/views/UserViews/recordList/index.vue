<template>
    <div class="record-main">
      <!-- 客户搜索栏 -->
      <el-card class="search-card beautify-card">
        <el-form :inline="true" @submit.prevent>
          <el-form-item label="客户名称">
            <el-input v-model="searchName" placeholder="请输入客户名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
      </el-card>
  
      <!-- 客户列表 -->
      <el-card v-if="!showRecordList" class="customer-list-card beautify-card"
        style="height: 370px; display: flex; flex-direction: column;">
        <div class="card-title">
          <el-icon>
            <User />
          </el-icon>
          <span>客户信息列表</span>
        </div>
        <el-table :data="customerList" style="flex: 1 1 auto; width: 100%; border-radius: 10px;" height="100%" border
          stripe highlight-current-row
          :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
          :cell-style="{ border: 'none', fontSize: '14px' }">
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="phone" label="手机号"  />
          <el-table-column prop="familyPhone" label="家属联系方式"  />
          <el-table-column prop="gender" label="性别"  />
          <el-table-column prop="building" label="楼号"  />
          <el-table-column prop="roomName" label="房间名"  />
          <el-table-column prop="bedNo" label="床号"  />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="showRecords(row)">查看护理记录</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination v-if="total > size" style="margin: 16px 0 0 0; text-align: right;" background
          layout="prev, pager, next, jumper" :total="total" :page-size="size" :current-page="page"
          @current-change="handlePageChange" />
      </el-card>
  
      <!-- 护理记录列表 -->
      <el-card v-if="showRecordList" class="record-list-card beautify-card"
        style="height: 370px; display: flex; flex-direction: column;">
        <div class="card-title">
          <el-button type="text" icon="el-icon-arrow-left" @click="backToCustomerList"
            style="color: #409EFF; font-size: 15px;">返回客户列表</el-button>
          <el-icon style="margin-left: 10px;">
            <Document />
          </el-icon>
          <span style="margin-left: 6px;">{{ selectedCustomer?.name }} 的护理记录</span>
        </div>
        <el-table
          :data="recordList"
          style="min-width: 900px; width: 100%; border-radius: 10px;"
          height="100%"
          border
          stripe
          highlight-current-row
          :header-cell-style="{ background: '#f6f8fa', color: '#222', fontWeight: 600, fontSize: '15px', border: 'none' }"
          :cell-style="{ border: 'none', fontSize: '14px' }"
        >
          <el-table-column prop="projectName" label="护理项目" />
          <el-table-column prop="caregiverName" label="护理人员" />
          <el-table-column prop="careStartTime" label="开始时间">
            <template #default="{ row }">
              {{ formatDate(row.careStartTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="careEndTime" label="结束时间">
            <template #default="{ row }">
              {{ formatDate(row.careEndTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="recordTime" label="护理时长" />
          <el-table-column prop="quantity" label="护理数量" />
          <el-table-column prop="mark" label="备注" show-overflow-tooltip />
          <el-table-column
            label="操作"
            width="120"
            fixed="right"
          >
            <template #default="{ row }">
              <el-button 
                type="danger" 
                size="small" 
                @click="handleRemoveRecord(row)"
                :disabled="row.isDeleted === 1"
              >
                {{ row.isDeleted === 1 ? '已移除' : '移除' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-container">
          <el-pagination v-if="recordTotal > recordSize" background
            layout="prev, pager, next, jumper" :total="recordTotal" :page-size="recordSize" :current-page="recordPage"
            @current-change="handleRecordPageChange" />
        </div>
      </el-card>
  
      <!-- 移除确认弹窗 -->
      <el-dialog v-model="showRemoveDialog" title="确认移除" width="400px" class="beautify-dialog">
        <div class="dialog-content">
          <el-icon style="color: #F56C6C; font-size: 24px; margin-right: 8px;"><Warning /></el-icon>
          <span>确定要移除该护理记录吗？移除后记录将被隐藏。</span>
        </div>
        <template #footer>
          <el-button @click="showRemoveDialog = false">取消</el-button>
          <el-button type="danger" @click="confirmRemove">确定移除</el-button>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { User, Document, Warning } from '@element-plus/icons-vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import request from '@/utils/request'
  
  // 客户列表相关
  const searchName = ref('')
  const customerList = ref<any[]>([])
  const total = ref(0)
  const page = ref(1)
  const size = ref(10)
  const selectedCustomer = ref<any>(null)
  const showRecordList = ref(false)
  
  // 护理记录列表相关
  const recordList = ref<any[]>([])
  const recordTotal = ref(0)
  const recordPage = ref(1)
  const recordSize = ref(10)
  const showRemoveDialog = ref(false)
  const selectedRecord = ref<any>(null)
  
  // 格式化日期
  function formatDate(dateStr: string) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    }).replace(/\//g, '-')
  }
  
  // 搜索客户列表
  async function handleSearch() {
    try {
      const res = await request.get('/customerservice/customers-by-caregiverId', {
        params: {
          page: page.value,
          size: size.value,
          name: searchName.value || undefined,
          signal:1
        }
      })
      
      if (res.code === 200 && res.result) {
        total.value = res.result.total
        customerList.value = (res.result.list || []).map((item: any) => ({
          id: item.customer.id,
          name: item.customer.name,
          phone: item.customer.phone,
          familyPhone: item.customer.familyContact,
          gender: item.customer.gender,
          building: item.buildingName,
          roomName: item.roomName,
          bedNo: item.bedNumber,
        }))
      } else {
        customerList.value = []
      }
    } catch (e) {
      console.error('获取客户列表失败:', e)
      customerList.value = []
    }
  }
  
  // 分页切换
  function handlePageChange(val: number) {
    page.value = val
    handleSearch()
  }
  
  // 显示护理记录
  async function showRecords(row: any) {
    selectedCustomer.value = row
    showRecordList.value = true
    recordPage.value = 1
    await loadRecords()
  }
  
  // 加载护理记录
  async function loadRecords() {
    try {
      const res = await request.get('/careservice/record-list', {
        params: {
          customerId: selectedCustomer.value.id,
          page: recordPage.value,
          size: recordSize.value,
          caregiver: 1  // 必须传1
        }
      })
      
      if (res.code === 200 && res.result) {
        recordTotal.value = res.result.total
        recordList.value = (res.result.records || []).map((item: any) => ({
          id: item.id,
          caregiverId: item.caregiverId,
          caregiverName: item.caregiverName,
          recordTime: item.recordTime,
          careStartTime: item.careStartTime,
          careEndTime: item.careEndTime,
          detailId: item.detailId,
          quantity: item.quantity,
          customerId: item.customerId,
          customerName: item.customerName,
          projectName: item.projectName,
          mark: item.mark || ''
        }))
      } else {
        recordList.value = []
      }
    } catch (e) {
      console.error('获取护理记录失败:', e)
      recordList.value = []
    }
  }
  
  // 记录分页切换
  function handleRecordPageChange(val: number) {
    recordPage.value = val
    loadRecords()
  }
  
  // 返回客户列表
  function backToCustomerList() {
    showRecordList.value = false
    selectedCustomer.value = null
  }
  
  // 移除记录
  function handleRemoveRecord(record: any) {
    if (record.isDeleted === 1) {
      ElMessage.warning('该记录已被移除')
      return
    }
    selectedRecord.value = record
    showRemoveDialog.value = true
  }
  
  // 确认移除
  async function confirmRemove() {
    if (!selectedRecord.value) return
    
    try {
      const res = await request.post(`/careservice/delete-record?id=${selectedRecord.value.id}`)
      
      if (res.code === 200) {
        ElMessage.success('记录已移除')
        showRemoveDialog.value = false
        await loadRecords() // 刷新记录列表
      } else {
        ElMessage.error(res.message || '移除失败')
      }
    } catch (e) {
      console.error('移除记录失败:', e)
      ElMessage.error('操作失败，请重试')
    }
  }
  
  onMounted(() => {
    handleSearch()
  })
  </script>
  
  <style scoped>
  .record-main {
    width: 100%;
    margin: 0 auto;
    padding: 30px 0;
    background: #f7fafd;
  }
  
  .beautify-card {
    border-radius: 12px;
    box-shadow: 0 4px 18px rgba(0, 0, 0, 0.07);
    border: none;
    margin-bottom: 28px;
    transition: box-shadow 0.3s;
  }
  
  .beautify-card:hover {
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.13);
  }
  
  .card-title {
    font-size: 20px;
    font-weight: 700;
    color: #2c3e50;
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 18px;
    padding: 8px 0 0 8px;
  }
  
  .el-table th {
    background: #f6f8fa !important;
  }
  
  .el-table .el-table__row:hover td {
    background: #eaf6ff !important;
  }
  
  .el-table .el-button {
    font-size: 13px;
    padding: 4px 14px;
    border-radius: 6px;
  }
  
  .el-dialog.beautify-dialog .el-dialog__header {
    background: #f6f8fa;
    border-radius: 12px 12px 0 0;
    font-size: 18px;
    font-weight: 600;
  }
  
  .el-dialog.beautify-dialog .el-dialog__body {
    background: #fafdff;
    border-radius: 0 0 12px 12px;
  }
  
  .dialog-content {
    display: flex;
    align-items: center;
    padding: 20px 0;
  }
  
  :deep(.el-dialog__body) {
    padding: 20px 30px;
  }
  
  :deep(.el-form-item__label) {
    font-weight: 500;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-start;
  }
  </style>
  