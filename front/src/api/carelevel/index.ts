import service from '@/utils/request'
import type { CareProjectListParams } from '@/api/careproject'
import type { AxiosResponse } from 'axios'
import { number } from 'echarts';

export interface CareLevelListParams {
  page?: number;
  size?: number;
  status?: string;
  levelName?: string;
}

export interface CareProject {
  id: number;
  name: string;
  price?: number;
  executionCycle?: string;
  executionTimes?: string;
  status?: string;
}

export interface CareLevelResponse {
  code: number;
  msg: string;
  result: T;
}

export interface CareProjectResponse {
  code: number;
  msg: string;
  result: CareProject[];
}

// 获取护理级别关联的项目ID列表
export const listAssociatedProjectIdsApi = (levelId: number): Promise<{ code: number; msg: string; result: number[] }> => {
  return service.get('/careservice/level-projects', { params: { levelId } })
}

// 获取护理级别关联的项目详情
export const listAssociatedProjectsApi = (levelId: number): Promise<CareProjectResponse> => {
  return service.get('/careservice/associated-projects', { params: { levelId } })
}

// 获取护理级别列表
export const listCareLevelApi = (params: CareLevelListParams): Promise<CareLevelResponse> => {
  return service.get('/careservice/list-level', { params })
}

export const updateCareLevelApi = (params: { id: number; status: string }) => {
  return service.post('/careservice/updatelevel', null, { params })
}

export const addCareLevelApi = (params: { levelName: string; status: string }) => {
  return service.post('/careservice/addlevel', null, { params })
}

export const listAvailableProjectsApi = (levelId: number, signal?:number ): Promise<CareProjectResponse> => {
  return service.get('/careservice/available-projects', { params: { levelId ,signal} })
}

export const addAvailableProjectsApi = (levelId: number, projectId: number) => {
  return service.post('/careservice/add-projects', null, { params: { levelId, projectId } })
}

export const removeProjectFromLevelApi = (levelId: number, projectId: number) => {
  return service.post('/careservice/remove-projects', null, { params: { levelId, projectId } })
} 