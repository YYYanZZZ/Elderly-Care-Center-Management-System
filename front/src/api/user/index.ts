import type { IResponse } from "@/interface/base"
import type {
    LoginReq,
    User,
    LoginResponse,
    AddUserReq,
    AddUserResponse,
    ListUserParams,
    ListUserResponse,
    ValidateTokenParams,
    ValidateTokenResponse,
    PaginatedUsers,
    Role,
    UpdateUserReq,
    UpdateUserResponse,
    DeleteUserReq
} from "@/interface/user"

import service from "@/utils/request"

export const loginApi = (data: LoginReq): Promise<LoginResponse> => {
    const params = new URLSearchParams();
    params.append('loginName', data.loginName);
    params.append('password', data.password);
    params.append('role', data.role.toString());
    
    return service.post('/userservice/login', params, {
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    })
}

export const addUserApi = (data: AddUserReq): Promise<AddUserResponse> => {
    return service.post('/userservice/adduser', data)
}

export const listUserApi = (params: ListUserParams): Promise<ListUserResponse> => {
   console.log(params)
   console.log("用户分表")
    return service.get('/userservice/users', { params: params })
}

export const validateTokenApi = (params: ValidateTokenParams): Promise<ValidateTokenResponse> => {
    return service.get('/userservice/validateToken', { params: params })
}

export const getUserInfoApi = (): Promise<IResponse<User>> => {
    console.log("_---------------")
    return service.get('/userservice/userinfo')
}
export const updateUserApi = (data: UpdateUserReq): Promise<UpdateUserResponse> => {
    console.log("修改用户信息")
    return service.post('/userservice/updateuser', data)
    
}
export const deleteUserApi = (data: DeleteUserReq): Promise<UpdateUserResponse> => {
    return service.post(`/userservice/delete`, data);
}

export const listRolesApi = (): Promise<IResponse<Role[]>> => {
    return service.get('/userservice/roles');
}
