import service from '@/utils/request'

export interface CareProjectListParams {
  page?: number;
  size?: number;
  status?: string;
  projectName?: string;
}

export const listCareProjectApi = (params: CareProjectListParams) => {
  return service.get('/careservice/list-project', { params })
}

export interface UpdateProjectDto {
  id: number;
  name: string;
  price: number;
  executionCycle: string;
  executionTimes: string;
  status: string;
}

export const updateCareProjectApi = (data: UpdateProjectDto) => {
  return service.post('/careservice/updateproject', data)
}

export const deleteCareProjectApi = (id: number) => {
  return service.post('/careservice/deleteproject', null, { params: { id } })
}

export const addCareProjectApi = (data: UpdateProjectDto) => {
  return service.post('/careservice/addproject', data)
} 