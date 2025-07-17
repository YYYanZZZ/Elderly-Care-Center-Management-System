import service from "@/utils/request"

export const getBedNumsApi = () => service.get('/bedservice/bednums');
export const getBedAvaiNumsApi = () => service.get('/bedservice/bedavailablenums');
export const getBedOutNumsApi = () => service.get('/bedservice/bedoutnums');
export const getBedMendNumsApi = () => service.get('/bedservice/bedmendnums');
export const getBedPepNumsApi = () => service.get('/bedservice/bedpepnums');
export interface UpdateBedResponse {
    code: number;
    msg: string;
    result: number;
  }
  export const bedChangeApi = (params: { bedId: number; newBedId: number; customerId: number }): Promise<UpdateBedResponse> => {
    return service.post('/bedservice/bedchange', null, { params });
  };
  export const bedChangeLaterApi = (params: { bedId: number; newBedId: number; customerId: number }): Promise<UpdateBedResponse> => {
    return service.post('/bedservice/bedchange-later', null, { params });
  };