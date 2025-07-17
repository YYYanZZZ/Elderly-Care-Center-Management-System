import type { IResponse } from '@/interface/base';

export interface Customer {
    id?: number; // 后端是 Integer，前端用 number
    name: string; // 后端是 String
    icCard?: string; // 后端是 String
    gender?: string; // 后端是 String
    age?: number; // 后端是 Integer
    phone?: string; // 后端是 String
    familyContact?: string; // 后端是 String
    bedId?: number; // 后端是 Integer
    caregiverId?: number; // 后端是 Integer
    isCare?:string; // 后端是 String
    status?: string; // 后端是 String
    bloodType?: string; // 后端是 String
    createTime?: string; // 后端是 Date
    token?: string; // 后端类中有这个字段，通常在登录成功后返回
}
export interface ListCustomerParams {
    page?: number; // 后端 Integer, 前端 number
    size?: number; // 后端 Integer, 前端 number
    name?: string; // 后端 String
    phone?: string; // 后端 String
    gender?: string; // 后端 String
    isCare?: string; // 后端 String，修改为 String
    signal?:number;
}
export type ListCustomerResponse = IResponse<PaginatedCustomer>; // 返回分页结构
export interface PaginatedCustomer {
    total?: number; // 总条数
    current?: number; // 当前页码
    pages?: number; // 总页数
    size?: number; // 每页大小
    list?: Customer[]; // 用户列表 (与后端一致)
}
export interface Building {
    id: number;
    name: string;
    type: string;
    status: string | null;
    children: any[] | null;
    roomNumber: string | null;
    roomType: string | null;
    capacity: number | null;
    floorNumber: number | null;
}

export interface BuildingResponse {
    code: number;
    msg: string;
    result: Building[];
}

export interface GoOutApply {
  id: number;
  customerId: number;
  caregiverId: number;
  reason: string | null;
  goOutTime: string; // ISO 8601 格式
  expectedReturnTime: string; // ISO 8601 格式
  applyTime: string; // ISO 8601 格式
  approveStatus: string | null;
  approveUserId: number | null;
  approveTime: string | null; // ISO 8601 格式
  remark: string | null;
  comebackTime: string | null; // ISO 8601 格式
}

export interface OutingListItem {
  goOutApply: GoOutApply;
  customerName: string;
}

export interface ListOutingAppliesParams {
  customerId?: number;
  approveStatus?: string;
  customerName?: string;
  pageNum?: number;
  pageSize?: number;
}

export interface PaginatedOutingApplies {
  total: number;
  current: number;
  pages: number;
  size: number;
  list: OutingListItem[];
}

export type ListOutingAppliesResponse = IResponse<PaginatedOutingApplies>;

export interface ApproveOutingParams {
  id: number;
  approveStatus: string; // '通过' 或 '不通过'
  approveUserId: number; // 审批人ID
  remark?: string | null;
  approveTime: string; // ISO 8601 格式
}

export interface ApproveOutingResponse {
  code: number;
  msg: string;
  result: any; // 或者更具体的类型，根据后端实际返回
}

export interface Bed {
  id: number;
  name: string;
  status: number; // 0空闲 1占用 2外出 3维修
  img?: string;
  [key: string]: any;
}