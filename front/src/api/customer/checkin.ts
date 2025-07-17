import service from "@/utils/request"
// 获取入住列表
import type { ListCustomerResponse, ListCustomerParams, BuildingResponse, ListOutingAppliesParams, ListOutingAppliesResponse, ApproveOutingParams, ApproveOutingResponse } from "@/interface/customer"

// 添加入住信息的请求参数接口
export interface AddCheckinParams {
  name: string;
  idCard: string;
  gender: string;
  age: number;
  phone: string;
  familyContact: string;
  bloodType: string;
  bedId: number;
  checkInTime: string;      // ISO字符串
  contractEndTime: string;  // ISO字符串
}

// 添加入住信息的响应接口
export interface AddCheckinResponse {
  code: number;
  msg: string;
  result: {
    name: string;
    idCard: string;
    gender: string;
    age: number;
    phone: string;
    familyContact: string;
    bloodType: string;
    bedId: number;
    checkInTime: string;
    contractEndTime: string;
  }
}

// 更新床位状态的响应接口
export interface UpdateBedResponse {
  code: number;
  msg: string;
  result: number;
}

// 更新客户合同到期时间的请求参数接口
export interface UpdateCustomerContractParams {
  customerId: number;
  contractEndTime: string;
}

// 更新客户合同到期时间的响应接口
export interface UpdateCustomerContractResponse {
  code: number;
  msg: string;
  result: string;
}

// 删除客户信息的响应接口
export interface DeleteCustomerResponse {
  code: number;
  msg: string;
  result: any; // 或者更具体的类型，根据后端实际返回
}

export const listCustomerApi = (params: ListCustomerParams): Promise<ListCustomerResponse> => {
  console.log(params)
  console.log("客户分表")
   return service.get('/customerservice/customers', { params: params })
}

// 获取楼栋列表
export const getBuildingsApi = (): Promise<BuildingResponse> => {
  return service.get('/bedservice/TreeNode/buildings')
}

// 获取楼层列表
export const getFloorsApi = (buildingId: number): Promise<BuildingResponse> => {
  return service.get(`/bedservice/TreeNode/floors/${buildingId}`)
}

// 获取房间列表
export const getRoomsApi = (floorId: number): Promise<BuildingResponse> => {
  return service.get(`/bedservice/TreeNode/rooms/${floorId}`)
}

// 获取床位列表
export const getBedsApi = (roomId: number): Promise<BuildingResponse> => {
  return service.get(`/bedservice/TreeNode/beds/${roomId}`)
}

// 获取房间所有床位
export const getBedsByRoomId = (roomId: number): Promise<BuildingResponse> => {
  return service.get(`/bedservice/TreeNode/beds-/${roomId}`)
}

// 添加入住信息
export const addCheckinApi = (data: AddCheckinParams): Promise<AddCheckinResponse> => {
  return service.post('/customerservice/insert', data)
}

// 更新床位状态
export const updateBedApi = (bedId: number): Promise<UpdateBedResponse> => {
  return service.post('/customerservice/updateBed', null, {
    params: { bedId }
  })
}

// 更新客户合同到期时间
export const updateCustomerContractApi = (
  customerId: number,
  contractEndTime: string,
  bloodType: string,
  familyContact: string,
  phone: string,
  name: string
): Promise<UpdateCustomerContractResponse> => {
  return service.put('/customerservice/update', null, {
    params: {
      customerId,
      contractEndTime,
      bloodType,
      familyContact,
      phone,
      name
    }
  })
}

// 删除客户信息
export const deleteCustomerApi = (bedId: number, customerId: number): Promise<DeleteCustomerResponse> => {
  return service.delete('/customerservice/delete', {
    params: {
      bedId: bedId,
      customerId: customerId
    }
  })
}

// // 更新入住信息
// export function updateCheckinApi(data: any) {
//   return request({
//     url: '/checkinservice/checkin/update',
//     method: 'put',
//     data
//   })
// }

// // 删除入住信息
// export function deleteCheckinApi(id: string) {
//   return request({
//     url: `/checkinservice/checkin/delete/${id}`,
//     method: 'delete'
//   })
// }

// 获取外出申请列表
export const listOutingAppliesApi = (params: ListOutingAppliesParams): Promise<ListOutingAppliesResponse> => {
  return service.get('/customerservice/go-out-list', { params: params })
}

// 审核外出申请
export const approveOutingApi = (data: ApproveOutingParams): Promise<ApproveOutingResponse> => {
  return service.post('/go-out-approve', data)
}

