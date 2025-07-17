import request from '@/utils/request';

// 定义外出申请审核的请求参数接口
export interface ApproveGoOutApplyParams {
  id: number;
  approveStatus: string;
  approveUserId: string;
  remark?: string;
}

// 定义外出申请审核的响应数据接口
export interface ApproveGoOutApplyResponse {
  code: number;
  msg: string;
  result: string;
}

// 外出申请审核API
export function approveGoOutApplyApi(params: ApproveGoOutApplyParams) {
  return request<ApproveGoOutApplyResponse>({
    url:'/customerservice/go-out-approve',
    method: 'post',
    params: params, // 使用params因为后端是@RequestParam
  });
} 