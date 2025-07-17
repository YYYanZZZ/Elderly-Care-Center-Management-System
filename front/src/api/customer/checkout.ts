import request from '@/utils/request';

// 定义查询退住申请列表的请求参数接口
export interface ListCheckOutAppliesParams {
  customerId?: number;
  approveStatus?: string;
  customerName?: string;
  pageNum: number;
  pageSize: number;
}

// 定义退住申请项接口
export interface CheckOutApplyItem {
  checkOutApply: {
    id: number;
    customerId: number;
    caregiverId: number;
    outType: string;
    reason: string;
    applyTime: string;
    approveStatus: string;
    approveUserId: string;
    approveTime: string;
    remark: string;
    isBack: string;
    isConfirmed: string;
  };
  customerName: string;
}

// 定义查询退住申请列表的响应数据接口
export interface ListCheckOutAppliesResponse {
  code: number;
  msg: string;
  result: {
    total: number;
    current: number;
    pages: number;
    size: number;
    list: CheckOutApplyItem[];
  };
}

// 查询退住申请列表API
export function listCheckOutAppliesApi(
  params: ListCheckOutAppliesParams
): Promise<ListCheckOutAppliesResponse> {
  return request({
    url: '/customerservice/check-out-list',
    method: 'get',
    params,
  });
}

export interface ApproveCheckOutApplyParams {
  id: number;
  approveStatus: string;
  approveUserId: string;
  remark?: string;
}

export interface ApproveCheckOutApplyResponse {
  code: number;
  msg: string;
  result?: any;
}

export function approveCheckOutApplyApi(params: ApproveCheckOutApplyParams): Promise<ApproveCheckOutApplyResponse> {
  return request({
    url: '/customerservice/check-out-approve',
    method: 'post',
    params: params,
  });
} 