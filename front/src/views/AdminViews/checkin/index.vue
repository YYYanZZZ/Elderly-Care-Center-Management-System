<template>
  <div class="checkin-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="客户姓名">
          <el-input v-model="searchForm.name" placeholder="请输入客户姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="是否护理">
          <el-select v-model="searchForm.isCare" placeholder="请选择" clearable style="width: 120px;">
            <el-option label="自理" :value="0" />
            <el-option label="需护理" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮区域 -->
    <div class="operation-container">
      <el-button type="primary" @click="handleAddCheckin">新增入住</el-button>
    </div>

    <!-- 表格区域 -->
    <el-card class="table-card">
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="客户姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column prop="familyContact" label="家属电话" width="120" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column prop="bloodType" label="血型" width="80" />
        <el-table-column label="是否护理" width="100">
          <template #default="{ row }">
            {{ row.isCare === '是' ? '护理' : '自理' }}
          </template>
        </el-table-column>
        <el-table-column prop="buildingName" label="楼栋" width="80" />
        <el-table-column prop="roomName" label="房间号" width="80" />
        <el-table-column prop="bedName" label="床位号" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusTagType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入住时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.checkInTime) }}
          </template>
        </el-table-column>
        <el-table-column label="合同到期时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.contractTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              @click="handleEdit(row)"
            >
              修改
            </el-button>
            <el-button
              type="danger"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination style="margin-top: 16px; text-align: right;" background layout="prev, pager, next, jumper, total"
        :current-page="pagination.currentPage" :page-size="pagination.pageSize" :total="pagination.total"
        @current-change="handleCurrentChange" />
    </el-card>

    <!-- 新增入住对话框 -->
    <el-dialog
      title="新增入住登记"
      v-model="dialogVisible"
      width="600px"
      :before-close="handleCloseDialog"
    >
      <el-form
        ref="checkinFormRef"
        :model="checkinForm"
        :rules="checkinFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名" prop="name">
          <el-input v-model="checkinForm.name" placeholder="请输入客户姓名" />
        </el-form-item>
        <el-form-item label="出生日期" prop="dateOfBirth">
          <el-date-picker
            v-model="checkinForm.dateOfBirth"
            type="date"
            placeholder="选择出生日期"
            style="width: 100%"
            :default-value="new Date(1970, 1, 1)"
            @change="calculateAge"
          />
          <span v-if="checkinForm.age !== undefined && checkinForm.age !== null"> {{ checkinForm.age }} 岁</span>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="checkinForm.gender" placeholder="请选择性别">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
         <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="checkinForm.idCard" placeholder="请输入身份证号" />
          </el-form-item>
        <el-form-item label="血型" prop="bloodType">
          <el-select v-model="checkinForm.bloodType" placeholder="请选择血型">
            <el-option label="A型" value="A型" />
            <el-option label="B型" value="B型" />
            <el-option label="O型" value="O型" />
            <el-option label="AB型" value="AB型" />
            <el-option label="A+型" value="A+型" />
            <el-option label="A-型" value="A-型" />
            <el-option label="B+型" value="B+型" />
            <el-option label="B-型" value="B-型" />
            <el-option label="O+型" value="O+型" />
            <el-option label="O-型" value="O-型" />
            <el-option label="AB+型" value="AB+型" />
            <el-option label="AB-型" value="AB-型" />
          </el-select>
        </el-form-item>
        <el-form-item label="家属联系方式" prop="familyContact">
          <el-input v-model="checkinForm.familyContact" placeholder="请输入家属联系方式" />
        </el-form-item>
         <el-form-item label="联系电话" prop="phone">
            <el-input v-model="checkinForm.phone" placeholder="请输入联系电话" />
          </el-form-item>
        <el-form-item label="楼栋" prop="buildingId">
          <el-select 
            v-model="checkinForm.buildingId" 
            placeholder="请选择楼栋" 
            @change="handleBuildingChange"
            clearable
          >
            <el-option
              v-for="building in buildings"
              :key="building.id"
              :label="building.name"
              :value="building.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层" prop="floorId">
          <el-select 
            v-model="checkinForm.floorId" 
            placeholder="请选择楼层" 
            @change="handleFloorChange"
            :disabled="!checkinForm.buildingId"
            clearable
          >
            <el-option
              v-for="floor in floors"
              :key="floor.id"
              :label="`${floor.name}层`"
              :value="floor.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomId">
          <el-select 
            v-model="checkinForm.roomId" 
            placeholder="请选择房间号" 
            :disabled="!checkinForm.floorId"
            @change="handleRoomChange"
            clearable
          >
            <el-option
              v-for="room in rooms"
              :key="room.id"
              :label="room.name ?? '未命名房间'"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="床位号" prop="bedId">
          <el-select 
            v-model="checkinForm.bedId" 
            placeholder="请选择床位号" 
            :disabled="!checkinForm.roomId"
            @change="handleBedChange"
            clearable
          >
            <el-option
              v-for="bed in beds"
              :key="bed.id"
              :label="bed.name ?? '未命名床位'"
              :value="bed.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入住时间" prop="checkInTime">
          <el-date-picker
            v-model="checkinForm.checkInTime"
            type="datetime"
            placeholder="选择入住时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="合同到期时间" prop="contractTime">
          <el-date-picker
            v-model="checkinForm.contractTime"
            type="datetime"
            placeholder="选择合同到期时间"
            style="width: 100%"
          />
        </el-form-item>
        <!-- 可以根据需要添加更多字段，例如是否护理等 -->
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseDialog">取消</el-button>
          <el-button type="primary" @click="submitCheckinForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改合同到期时间对话框 -->
    <el-dialog
      title="修改客户信息"
      v-model="editDialogVisible"
      width="500px"
      :before-close="handleCloseEditDialog"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editFormRules"
        label-width="120px"
      >
        <el-form-item label="客户姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入客户姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="家属电话" prop="familyContact">
          <el-input v-model="editForm.familyContact" placeholder="请输入家属电话" />
        </el-form-item>
        <el-form-item label="血型" prop="bloodType">
          <el-select v-model="editForm.bloodType" placeholder="请选择血型">
            <el-option label="A型" value="A型" />
            <el-option label="B型" value="B型" />
            <el-option label="O型" value="O型" />
            <el-option label="AB型" value="AB型" />
            <el-option label="A+型" value="A+型" />
            <el-option label="A-型" value="A-型" />
            <el-option label="B+型" value="B+型" />
            <el-option label="B-型" value="B-型" />
            <el-option label="O+型" value="O+型" />
            <el-option label="O-型" value="O-型" />
            <el-option label="AB+型" value="AB+型" />
            <el-option label="AB-型" value="AB-型" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前合同到期时间">
          <span>{{ formatDateTime(editForm.oldContractTime) }}</span>
        </el-form-item>
        <el-form-item label="新合同到期时间" prop="newContractTime">
          <el-date-picker
            v-model="editForm.newContractTime"
            type="datetime"
            placeholder="选择新的合同到期时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseEditDialog">取消</el-button>
          <el-button type="primary" @click="submitEditForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElDialog, ElDatePicker, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { listCustomerApi, getBuildingsApi, getFloorsApi, getRoomsApi, getBedsApi, addCheckinApi, updateBedApi, updateCustomerContractApi, deleteCustomerApi } from '@/api/customer/checkin'
import type { ListCustomerParams, Building } from '@/interface/customer'
import type { AddCheckinParams as CheckinAddCheckinParams } from '@/api/customer/checkin'
import request from '@/utils/request'
// 搜索表单
const searchForm: ListCustomerParams = reactive({
  page: 1,
  size: 10,
  name: '',
  phone: '',
  isCare: undefined
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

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
    // const seconds = ('0' + date.getSeconds()).slice(-2); // 如果需要秒

    return `${year}-${month}-${day} ${hours}:${minutes}`;
  } catch (error) {
    console.error('日期格式化错误:', error);
    return dateTimeString || ''; // 发生错误时，返回原始字符串或空字符串
  }
};

// 辅助函数：格式化日期时间（用于后端发送）
const formatDateTimeForBackend = (date: Date): string => {
  const year = date.getFullYear();
  const month = ('0' + (date.getMonth() + 1)).slice(-2);
  const day = ('0' + date.getDate()).slice(-2);
  const hours = ('0' + date.getHours()).slice(-2);
  const minutes = ('0' + date.getMinutes()).slice(-2);
  const seconds = ('0' + date.getSeconds()).slice(-2);
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
};

// 新增入住对话框相关
const dialogVisible = ref(false)
const checkinFormRef = ref<FormInstance>()
const checkinForm = reactive<any>({
  name: '',
  dateOfBirth: undefined,
  age: undefined,
  gender: '',
  idCard: '',
  bloodType: '',
  familyContact: '',
  phone: '',
  buildingId: undefined,
  roomId: undefined,
  bedId: undefined,
  checkInTime: undefined,
  contractTime: undefined,
  isCare: undefined
})

// 楼栋和房间数据
const buildings = ref<Building[]>([])
const floors = ref<Building[]>([])
const rooms = ref<Building[]>([])
const beds = ref<Building[]>([])

// 身份证号验证函数
const validateIdCard = (_rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请输入身份证号'));
    return;
  }
  
  // 只验证位数：15位或18位
  if (value.length !== 15 && value.length !== 18) {
    callback(new Error('身份证号必须是15位或18位'));
    return;
  }
  
  callback();
};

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

// 家属联系方式验证函数
const validateFamilyContact = (_rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请输入家属联系方式'));
    return;
  }
  
  // 只验证位数：手机号11位或固定电话10-12位
  if (value.length < 10 || value.length > 12) {
    callback(new Error('联系方式长度不正确'));
    return;
  }
  
  callback();
};

// 表单验证规则
const checkinFormRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  dateOfBirth: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { validator: validateIdCard, trigger: 'blur' }
  ],
  familyContact: [
    { required: true, message: '请输入家属联系方式', trigger: 'blur' },
    { validator: validateFamilyContact, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  buildingId: [{ required: true, message: '请选择楼栋', trigger: 'change' }],
  floorId: [{ required: true, message: '请选择楼层', trigger: 'change' }],
  roomId: [{ required: true, message: '请选择房间号', trigger: 'change' }],
  bedId: [{ required: true, message: '请选择床位号', trigger: 'change' }],
  checkInTime: [{ required: true, message: '请选择入住时间', trigger: 'change' }],
  contractTime: [
    { required: true, message: '请选择合同到期时间', trigger: 'change' },
    {
      validator: (_rule: any, value: any, callback: any) => {
        if (!checkinForm.checkInTime || !value) {
          callback();
          return;
        }
        const checkInDate = new Date(checkinForm.checkInTime);
        const contractDate = new Date(value);
        if (contractDate <= checkInDate) {
          callback(new Error('合同到期时间必须晚于入住时间'));
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
})

// 根据出生日期计算年龄
const calculateAge = () => {
  if (checkinForm.dateOfBirth) {
    const today = new Date();
    const birthDate = new Date(checkinForm.dateOfBirth);
    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
      age--;
    }
    checkinForm.age = age;
  } else {
    checkinForm.age = undefined;
  }
}

// 获取楼栋数据
const fetchBuildings = async () => {
  try {
    const res = await getBuildingsApi()
    if (res.code === 200 && res.result) {
      // 对楼栋数据进行排序
      buildings.value = res.result.sort((a, b) => {
        return a.name?.localeCompare(b.name || '') || 0
      })
      console.log('获取到的楼栋数据:', buildings.value)
    } else {
      ElMessage.error(res.msg || '获取楼栋数据失败')
    }
  } catch (error) {
    console.error('获取楼栋数据异常:', error)
    ElMessage.error('获取楼栋数据异常')
  }
}

// 获取楼层数据
const fetchFloors = async (buildingId: number) => {
  try {
    const res = await getFloorsApi(buildingId)
    if (res.code === 200 && res.result) {
      floors.value = res.result
      console.log('获取到的楼层数据:', floors.value)
    } else {
      ElMessage.error(res.msg || '获取楼层数据失败')
    }
  } catch (error) {
    console.error('获取楼层数据异常:', error)
    ElMessage.error('获取楼层数据异常')
  }
}

// 获取房间数据
const fetchRooms = async (floorId: number) => {
  try {
    const res = await getRoomsApi(floorId)
    if (res.code === 200 && res.result) {
      rooms.value = res.result
      console.log('获取到的房间数据:', rooms.value)
    } else {
      ElMessage.error(res.msg || '获取房间数据失败')
    }
  } catch (error) {
    console.error('获取房间数据异常:', error)
    ElMessage.error('获取房间数据异常')
  }
}

// 获取床位数据
const fetchBeds = async (roomId: number) => {
  try {
    console.log('开始获取床位数据，房间ID:', roomId)
    const res = await getBedsApi(roomId)
    console.log('床位API响应:', res)
    
    if (res.code === 200 && res.result) {
      // 只显示空闲的床位
      beds.value = res.result.filter(bed => {
        console.log('床位数据:', bed)
        return bed.type === 'BED' && (Number(bed.status) === 0 || bed.status === null)
      })
      console.log('过滤后的床位数据:', beds.value)
      
      if (beds.value.length === 0) {
        ElMessage.warning('该房间没有可用床位')
      }
    } else {
      ElMessage.error(res.msg || '获取床位数据失败')
    }
  } catch (error) {
    console.error('获取床位数据异常:', error)
    ElMessage.error('获取床位数据异常')
  }
}

// 楼栋选择变化处理
const handleBuildingChange = async (buildingId: number) => {
  // 清空楼层、房间和床位选择
  floors.value = []
  rooms.value = []
  beds.value = []
  checkinForm.roomId = undefined
  checkinForm.bedId = undefined
  
  // 获取选中的楼栋信息
  const selectedBuilding = buildings.value.find(b => b.id === buildingId)
  if (selectedBuilding) {
    console.log('选中的楼栋:', selectedBuilding.name)
    // 获取楼层数据
    await fetchFloors(buildingId)
  }
}

// 楼层选择变化处理
const handleFloorChange = async (floorId: number) => {
  // 清空房间和床位选择
  rooms.value = []
  beds.value = []
  checkinForm.roomId = undefined
  checkinForm.bedId = undefined
  
  // 获取选中的楼层信息
  const selectedFloor = floors.value.find(f => f.id === floorId)
  if (selectedFloor) {
    console.log('选中的楼层:', selectedFloor.name)
    // 获取房间数据
    await fetchRooms(floorId)
  }
}

// 房间选择变化处理
const handleRoomChange = async (roomId: number) => {
  console.log('房间选择变化，房间ID:', roomId)
  // 清空床位选择
  beds.value = []
  checkinForm.bedId = undefined
  
  // 获取选中的房间信息
  const selectedRoom = rooms.value.find(r => r.id === roomId)
  if (selectedRoom) {
    console.log('选中的房间:', selectedRoom)
    // 获取床位数据
    await fetchBeds(roomId)
  }
}

// 床位选择变化处理
const handleBedChange = (bedId: number) => {
  console.log('床位选择变化，床位ID:', bedId)
  // 获取选中的床位信息
  const selectedBed = beds.value.find(b => b.id === bedId)
  if (selectedBed) {
    console.log('选中的床位:', selectedBed)
  }
}

// 处理新增入住按钮点击
const handleAddCheckin = () => {
  dialogVisible.value = true;
  // 重置表单数据和验证状态
  Object.assign(checkinForm, {
    name: '',
    dateOfBirth: undefined,
    age: undefined,
    gender: '',
    idCard: '',
    bloodType: '',
    familyContact: '',
    phone: '',
    buildingId: undefined,
    floorId: undefined,
    roomId: undefined,
    bedId: undefined,
    checkInTime: undefined,
    contractTime: undefined,
    isCare: undefined
  });
  if (checkinFormRef.value) {
    checkinFormRef.value.resetFields();
  }
  // 获取楼栋数据
  fetchBuildings();
}

// 提交入住登记表单
const submitCheckinForm = async () => {
  if (!checkinFormRef.value) return;

  await checkinFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // 构建提交的数据
        const dataToSubmit: CheckinAddCheckinParams = {
          name: checkinForm.name,
          idCard: checkinForm.idCard,
          gender: checkinForm.gender,
          age: checkinForm.age || 0,
          phone: checkinForm.phone,
          familyContact: checkinForm.familyContact,
          bloodType: checkinForm.bloodType,
          bedId: checkinForm.bedId,
          checkInTime: checkinForm.checkInTime ? new Date(checkinForm.checkInTime).toISOString() : '',
          contractEndTime: checkinForm.contractTime ? new Date(checkinForm.contractTime).toISOString() : ''
        };

        console.log('提交的数据:', dataToSubmit);

        // 第一步：添加入住信息
        const addRes = await addCheckinApi(dataToSubmit);
        if (addRes.code === 200) {
          // 第二步：更新床位状态
          const updateRes = await updateBedApi(checkinForm.bedId);
          if (updateRes.code === 200) {
            ElMessage.success('入住登记成功');
            dialogVisible.value = false;
            fetchData(); // 刷新入住列表
          } else {
            ElMessage.error(updateRes.msg || '更新床位状态失败');
            // 如果更新床位状态失败，需要回滚第一步的添加操作
            const rollbackRes = await request.get("/customerservice/roll-back", {
      params: {
          id:addRes.data.id
      }
    });
            if (rollbackRes.code !== 200) {
              ElMessage.error('回滚入住信息失败');
            }
          }
        } else {
          ElMessage.error(addRes.msg || '入住登记失败');
        }
      } catch (error: any) {
        console.error('入住登记异常:', error);
        if (error.code === 'ECONNABORTED') {
          ElMessage.error('请求超时，请检查网络连接或稍后重试');
        } else if (error.response) {
          // 服务器响应了错误状态码
          ElMessage.error(`服务器错误: ${error.response.status} - ${error.response.data?.message || '未知错误'}`);
        } else if (error.request) {
          // 请求已发送但没有收到响应
          ElMessage.error('服务器无响应，请检查后端服务是否正常运行');
        } else {
          // 其他错误
          ElMessage.error(`发生错误: ${error.message || '未知错误'}`);
        }
      } finally {
        loading.value = false;
      }
    } else {
      console.log('表单验证失败');
      ElMessage.warning('请检查表单填写是否正确');
    }
  });
}

// 处理对话框关闭前的回调
const handleCloseDialog = () => {
  dialogVisible.value = false;
  // 可以在这里添加重置表单或其他清理逻辑
}

// 获取表格数据
const fetchData = async () => {
  loading.value = true
  try {
    const params: ListCustomerParams = {
      ...searchForm,
      page: pagination.currentPage,
      size: pagination.pageSize,
      isCare: searchForm.isCare === 0 ? '否' : (searchForm.isCare === 1 ? '是' : undefined) // 转换 isCare 值
    }
    const res = await listCustomerApi(params)
    if (res.code === 200 && res.result && Array.isArray(res.result.list)) {
      console.log('API response result:', res.result);
      console.log('API response list:', res.result.list);

      // 转换数据结构以匹配表格
      tableData.value = (res.result.list as any[]).map((item: any) => ({
        ...item, // 保留顶层可能有的字段
        ...item.customer, // 将 customer 对象中的字段平铺到顶层
        // 明确映射需要的字段，防止同名字段覆盖问题，并处理可能的null值
        id: item.customer?.id,
        name: item.customer?.name,
        idCard: item.customer?.idCard,
        gender: item.customer?.gender,
        age: item.customer?.age, // 表格仍然显示后端返回的年龄
        phone: item.customer?.phone,
        familyContact: item.customer?.familyContact,
        bloodType: item.customer?.bloodType,
        caregiverId: item.customer?.caregiverId,
        isCare: item.customer?.isCare, // 注意这里的类型，接口是number，后端返回是string？根据后端实际返回为准
        status: item.customer?.status, // 使用 customer 对象里的状态
        createTime: item.customer?.createTime, // 使用 customer 对象里的创建时间
        updateTime: item.customer?.updateTime, // 使用 customer 对象里的更新时间

        // 使用顶层的字段（如果customer里没有或者顶层是正确数据源）
        checkInTime: item.checkInTime, // 使用顶层的入住时间
        contractTime: item.contractEndTime, // 使用顶层的合同到期时间

        // 特殊处理 bedName 和 roomName, buildingName
        bedName: item.bedNumber, // 将 bedNumber 映射到 bedName
        roomName: item.roomName, // 使用顶层的 roomName
        buildingName: item.buildingName // 使用顶层的 buildingName

      }));

      pagination.total = res.result.total || 0
    } else {
      // 处理 res.result 或 res.result.list 不存在或不是数组的情况
      tableData.value = [];
      pagination.total = 0;
      ElMessage.error(res.msg || '获取数据失败或数据格式不正确')
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchData()
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = '',
  searchForm.phone = '',
  searchForm.isCare = undefined
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (val: number) => {
  pagination.pageSize = val
  fetchData()
}

// 页码改变
const handleCurrentChange = (val: number) => {
  pagination.currentPage = val
  fetchData()
}

// 修改对话框相关
const editDialogVisible = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = reactive({
  id: undefined as number | undefined,
  name: '',
  phone: '',
  familyContact: '',
  bloodType: '',
  oldContractTime: '',
  newContractTime: undefined as Date | undefined
})

// 修改表单验证规则
const editFormRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  familyContact: [
    { required: true, message: '请输入家属电话', trigger: 'blur' },
    { validator: validateFamilyContact, trigger: 'blur' }
  ],
  bloodType: [{ required: true, message: '请选择血型', trigger: 'change' }],
  newContractTime: [
    { required: true, message: '请选择新的合同到期时间', trigger: 'change' },
    {
      validator: (_rule: any, value: any, callback: any) => {
        if (!value) {
          callback();
          return;
        }
        const newDate = new Date(value);
        const oldDate = new Date(editForm.oldContractTime);
        if (newDate <= oldDate) {
          callback(new Error('新的合同到期时间必须晚于当前合同到期时间'));
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
})

// 处理修改按钮点击
const handleEdit = (row: any) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.phone = row.phone
  editForm.familyContact = row.familyContact
  editForm.bloodType = row.bloodType
  editForm.oldContractTime = row.contractTime
  editForm.newContractTime = undefined
  editDialogVisible.value = true
}

// 处理关闭修改对话框
const handleCloseEditDialog = () => {
  editDialogVisible.value = false
  if (editFormRef.value) {
    editFormRef.value.resetFields()
  }
}

// 提交修改表单
const submitEditForm = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 调用修改API
        console.log('修改客户信息:', {
          customerId: editForm.id,
          name: editForm.name,
          phone: editForm.phone,
          familyContact: editForm.familyContact,
          bloodType: editForm.bloodType,
          contractEndTime: editForm.newContractTime
        })

        if (editForm.id && editForm.newContractTime) {
          const formattedContractEndTime = formatDateTimeForBackend(editForm.newContractTime);
          
          // 调用新的更新API
          const res = await updateCustomerContractApi(
            editForm.id,
            formattedContractEndTime,
            editForm.bloodType,
            editForm.familyContact,
            editForm.phone,
            editForm.name
          );
          
          if (res.code === 200) {
            ElMessage.success('客户信息更新成功')
            editDialogVisible.value = false
            fetchData() // 刷新列表
          } else {
            ElMessage.error(res.msg || '客户信息更新失败')
          }
        } else {
          ElMessage.error('客户ID或新合同到期时间缺失')
        }

      } catch (error: any) {
        console.error('修改失败:', error)
        ElMessage.error('修改失败')
      }
    } else {
      console.log('表单验证失败')
      ElMessage.warning('请检查表单填写是否正确')
    }
  })
}

// 处理删除按钮点击
const handleDelete = (row: any) => {
  console.log('删除客户信息:', row)
  ElMessageBox.confirm(
    `确定要删除客户 " ${row.name} " 的入住记录吗？`, 
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => {
      try {
        if (row.bedId && row.id) {
          const res = await deleteCustomerApi(row.bedId, row.id);
          if (res.code === 200) {
            ElMessage.success('删除成功');
            fetchData(); // 刷新列表
          } else {
            ElMessage.error(res.msg || '删除失败');
          }
        } else {
          ElMessage.error('缺少床位ID或客户ID，无法删除');
        }
      } catch (error) {
        console.error('删除异常:', error);
        ElMessage.error('删除异常');
      }
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
}

// 辅助函数：根据用户状态返回 ElTag 颜色
const getStatusTagType = (status: string): 'success' | 'primary' | 'warning' | 'info' | 'danger' => {
  switch (status) {
    case '在住':
      return 'success';
    case '预登记':
      return 'warning';
    case '外出':
      return 'primary';
    case '暂时退住':
      return 'info';
    case '死亡退住':
      return 'danger';
    case '已退房':
      return 'info';
    case '已注销':
      return 'danger';
    case '住院':
      return 'primary';
    default:
      return 'info';
  }
};

// 初始化
onMounted(() => {
  fetchData()
  fetchBuildings() // 添加获取楼栋数据
})
</script>

<style scoped lang="scss">
.checkin-container {
  padding: 20px;
  width: 100%;

  .search-card {
    margin-bottom: 20px;
  }

  .operation-container {
    margin-bottom: 20px;
  }

  .table-card {
    :deep(.el-button--link) {
      padding: 4px 8px;
      font-size: 14px;
      
      &.el-button--primary {
        color: var(--el-color-primary);
        
        &:hover {
          color: var(--el-color-primary-light-3);
        }
      }
      
      &.el-button--danger {
        color: var(--el-color-danger);
        
        &:hover {
          color: var(--el-color-danger-light-3);
        }
      }
    }
  }
}
</style>