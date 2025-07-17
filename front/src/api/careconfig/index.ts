import service from '@/utils/request'

// API响应接口
export interface ApiResponse<T> {
  code: number
  msg: string
  result: T
}

// 分页响应类型 - 用于额外项目列表
interface AdditionalPageResult<T> {
  list: T[]
  total: number
  current: number
  pages: number
  size: number
}

// 分页响应类型 - 用于客户列表
interface CustomerPageResult<T> {
  records: T[]
  total: number
  current: number
  pages: number
  size: number
}

// 客户信息类型
export interface Customer {
  id: number | null
  customerId: number
  customerName: string
  levelId: number | null
  careLevelName: string | null
  startDate: string | null
  endDate: string | null
}

// 查询参数类型
interface ListCustomerParams {
  page: number
  size: number
  name?: string
  signal?:number
}

// API 方法
export function listCustomer(params: ListCustomerParams): Promise<ApiResponse<CustomerPageResult<Customer>>> {
  return service.get('/careservice/list-customer', { params })
}

// 获取护理级别关联的项目详情
export const listAssociatedProjectsApi = (levelId: number): Promise<CareProjectResponse> => {
  return service.get('/careservice/associated-projects', { params: { levelId } })
}

// 获取护理级别列表
export const listCareLevelApi = (params: CareLevelListParams): Promise<CareLevelResponse> => {
  return service.get('/careservice/list-level', { params })
}
export interface CareLevelResponse {
  code: number;
  msg: string;
  result: any;
}
export interface CareLevelListParams {
  page?: number;
  size?: number;
  status?: string;
  levelName?: string;
  signal?:number;
}
export interface CareProjectResponse {
  code: number;
  msg: string;
  result: CareProject[];
}
export interface CareProject {
  id: number;
  name: string;
  price?: number;
  executionCycle?: string;
  executionTimes?: string;
  status?: string;
}

// 客户护理配置DTO
export interface CustomerCareConfigDto {
  id?: number
  customerId: number
  customerName: string
  levelId: number
  careLevelName: string
  startDate: string
  endDate: string
}

// 更新客户护理级别配置
export function updateCustomerLevel(data: CustomerCareConfigDto): Promise<ApiResponse<any>> {
  return service.post('/careservice/update-customer-level', data)
}
//获取可配置的项目
export const listAvailableProjectsApi = (levelId: number): Promise<CareProjectResponse> => {
  return service.get('/careservice/available-projects', { params: { levelId } })
}

// 添加额外项目DTO
export interface ClientAdditionProject {
  customerId: number
  projectId: number
  quantity: number
  startDate: string
  endDate: string
}

// 添加额外项目
export function addAdditionalProject(data: ClientAdditionProject): Promise<ApiResponse<any>> {
  return service.post('/careservice/add-additional', data)
}

// 额外项目列表参数
export interface ListAdditionalParams {
  customerId: number
  page?: number
  size?: number
}

// 额外项目列表项
export interface AdditionalProject {
  id: number
  customerId: number
  projectId: number
  projectName: string
  projectPrice: number
  quantity: number
  status: string
  createTime: string
}

// 获取额外项目列表
export function listAdditionalProject(params: ListAdditionalParams): Promise<ApiResponse<AdditionalPageResult<AdditionalProject>>> {
  return service.get('/careservice/add-list', { params })
}

// 删除额外项目
export function deleteAdditionalProject(id: number): Promise<ApiResponse<any>> {
  return service.post('/careservice/add-delete', null, { params: { Id: id } })
}

// 项目详情配置接口
export interface ClientProjectDetail {
  customerId: number
  projectId: number
  levelId: number
  quantity: number
  startDate: string
  endDate: string
}

// 添加项目详情配置
export function addProjectToDetail(data: ClientProjectDetail): Promise<ApiResponse<any>> {
  return service.post('/careservice/addprojecttodetail', data)
}

// 移除护理级别
export function deleteLevel(customerId: number): Promise<ApiResponse<any>> {
  return service.get('/careservice/delete-level', { params: { customerId } })
}


