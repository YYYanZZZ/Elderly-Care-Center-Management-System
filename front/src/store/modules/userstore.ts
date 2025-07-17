import { defineStore } from "pinia";
import type { User, LoginReq, AddUserReq, ListUserParams } from "@/interface/user";
import { loginApi, addUserApi, listUserApi, validateTokenApi, getUserInfoApi } from "@/api/user";
import type { UserInfo } from "@/types/user";
import { useRouter } from "vue-router";

export const useUserStore = defineStore("user", {
    // 状态
    state: () => ({
        userInfo: null as User | null,
        token: localStorage.getItem("token") || "",
        isLogin: localStorage.getItem("isLogin") === "true",
        username: "",
        realname: "",
        createTime: "",
        roleId: 0,
        privateTele: null as string | null
    }),

    // getters
    getters: {
        // 获取用户信息
        getUserInfo: (state) => state.userInfo,
        // 获取登录状态
        getLoginStatus: (state) => state.isLogin,
        // 获取用户角色
        getUserRole: (state) => state.roleId,
        // 获取用户名
        getUsername: (state) => state.username || (state.userInfo?.username ?? ''),
        getRealname: (state) => state.realname || (state.userInfo?.realname ?? '')
    },

    // actions
    actions: {
        // 登录
        async login(loginData: LoginReq) {
            try {
                const res = await loginApi(loginData);
                if (res.code === 200) {
                    this.userInfo = res.result;
                    this.token = res.result.token || "";
                    this.isLogin = true;
                    localStorage.setItem("token", this.token);
                    localStorage.setItem("isLogin", "true");
                    console.log('Login successful, calling fetchUserInfo');
                    // await this.fetchUserInfo();
                    return true;
                }
                return false;
            } catch (error) {
                console.error("Login failed:", error);
                return false;
            }
        },

        // 从后端获取用户信息并更新 store
        async fetchUserInfo(): Promise<UserInfo | null> {
            console.log('fetchUserInfo started');
            console.log('Current token in fetchUserInfo:', this.token);
            try {
                console.log('Calling getUserInfoApi...');
                const res = await getUserInfoApi();
                console.log('getUserInfoApi response:', res);
                if (res.code === 200 && res.result) {
                    this.userInfo = res.result;
                    this.username = res.result.username;
                    this.createTime = res.result.createTime || '';
                    this.roleId = res.result.roleId;
                    this.realname = res.result.realName || '';
                    this.privateTele = res.result.phone || null;
            
                    console.log('User info fetched successfully:', this.userInfo);
                    return {
                        id: res.result.id,
                        username: res.result.username,
                        realName: res.result.realName,
                        phone: res.result.phone,
                        roleId: res.result.roleId,
                        createTime: res.result.createTime,
                        token: this.token
                    };
                }
                console.warn('Fetch user info failed: non-200 code or null result', res);
                this.logout();
                return null;
            } catch (error) {
                console.error("Fetch user info failed:", error);
                this.logout();
                return null;
            }
        },

        // 设置用户信息的方法
        setToken(token: string) {
            this.token = token;
            localStorage.setItem("token", token);
        },

        setUserName(username: string) {
            this.username = username;
        },
        setRealName(realName: string) {
            this.realname = realName;
        },


        setCreateTime(createTime: string) {
            this.createTime = createTime;
        },

        setRole(roleId: number) {
            this.roleId = roleId;
        },



        setpriviteTele(phone: string | null) {
            this.privateTele = phone;
        },

        // 登出
        logout() {
            console.log('Logging out');
            this.userInfo = null;
            this.token = "";
            this.isLogin = false;
            this.username = "";
            this.createTime = "";
            this.roleId = 0;
            this.privateTele = null;
            localStorage.removeItem("token");
            localStorage.removeItem("isLogin");
        },

        // 初始化状态 - 应用启动时调用
        async initState() {
            console.log('initState started');
            const storedToken = localStorage.getItem("token");
            const storedIsLogin = localStorage.getItem("isLogin") === "true";

            if (storedToken && storedIsLogin) {
                this.token = storedToken;
                this.isLogin = true;
                console.log('initState found token, calling fetchUserInfo');
                await this.fetchUserInfo();
            } else {
                console.log('initState no token or not logged in, logging out');
                this.logout();
            }
             console.log('initState finished');
        }
    }
});