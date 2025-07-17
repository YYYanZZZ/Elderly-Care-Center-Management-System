// front/src/interface/user.ts

// 导入基础接口，我们在之前的步骤中已经修改它与后端对应 (code, msg, result)
import type { IResponse } from './base';

// 1. 后端返回的 User 对象接口
// 根据后端 com.neuedu.po.user.User 类定义
export interface User {
    id?: number; // 后端是 Integer，前端用 number
    username: string; // 后端是 String
    password?: string; // 密码通常不在响应中返回，但在某些场景（如添加）可能需要发送
    realName?: string; // 后端是 String
    phone?: string; // 后端是 String
    role?: string; // 角色名称
    roleId: number; // 后端是 Integer
    createTime?: string; // 后端是 LocalDateTime，通常作为字符串传输
    token?: string; // 后端类中有这个字段，通常在登录成功后返回
    // 这里添加其他后端可能返回的字段
}

// 2. 登录请求的参数接口
// 根据后端 /login 接口的 @RequestParam 定义 (loginName, password, role)
export interface LoginReq {
    loginName: string; // 对应后端 loginName
    password: string;
    role: number; // 对应后端 role, 后端是 Integer
}

// 登录成功响应的数据结构，LoginReq 的 result 字段是 User 对象
export type LoginResponse = IResponse<User>;


// 3. 添加用户请求的 Body 接口
// 根据后端 /adduser 接口的 @RequestBody User 定义
// 注意：添加用户时可能不需要所有字段，例如 id 和 createTime 是后端生成的
export interface AddUserReq {
    username: string;
    password: string;
    realName?: string;
    phone?: string;
    email?: string;
    roleId: number;
    // 添加用户时可能需要的其他字段
}

// 添加用户成功响应的数据结构，假设后端返回 CommonResult<Void> 或 CommonResult<String>
// 我们可以定义一个通用的成功响应类型
export type AddUserResponse = IResponse<any>; // 或者 IResponse<string> 如果后端返回字符串

export interface UpdateUserReq {
    id: number;
    username: string;
    realName?: string; // 后端是 String
    phone: string;
    email?: string; // 确保 UpdateUserReq 也包含 email
    roleId: number;
}

export interface DeleteUserReq{
    id: number;
}

// 添加用户成功响应的数据结构，假设后端返回 CommonResult<Void> 或 CommonResult<String>
// 我们可以定义一个通用的成功响应类型
export type UpdateUserResponse = IResponse<any>;


// 4. 获取用户列表请求的参数接口
// 根据后端 /users 接口的 @RequestParam 定义 (page, size, username, phone, realname, roleid)
export interface ListUserParams {
    page?: number; // 后端 Integer, 前端 number
    size?: number; // 后端 Integer, 前端 number
    username?: string; // 后端 String
    phone?: string; // 后端 String
    realname?: string; // 后端 String
    roleid?: number; // 后端 Integer
}

// 获取用户列表响应的数据结构，假设后端返回 CommonResult<List<User>>
// 你可能需要根据后端分页结构定义一个更具体的类型，例如：
export interface PaginatedUsers {
    total?: number; // 总条数
    list?: User[]; // 用户列表
    // 其他分页信息，如 pageNum, pageSize 等
}

export type ListUserResponse = IResponse<PaginatedUsers>; // 假设返回分页结构


// 5. 验证 Token 请求的参数接口
// 根据后端 /validateToken 接口的 @RequestParam token 定义
export interface ValidateTokenParams {
    token: string;
}

// 验证 Token 响应的数据结构
// 假设后端返回 CommonResult<Boolean> 或 CommonResult<User>
export type ValidateTokenResponse = IResponse<boolean | User>; // 或者只是一种类型，取决于后端

// 注意：上面的接口定义是基于你提供的后端代码进行的推断。
// 请根据实际的后端接口文档或测试结果进行调整和完善。
// 特别是关于响应数据结构 (result 字段的具体类型)，确保与后端一致。
