// front/src/utils/request.ts
import axios from 'axios';
import { useUserStore } from '@/store/modules/userstore';
import { ElMessage } from 'element-plus';
import router from '@/router';

// 创建 axios 实例
const service = axios.create({
    baseURL: 'http://localhost',
    timeout: 15000, // 增加超时时间到15秒
    headers: {
        'Content-Type': 'application/json'
    }
});

// 请求拦截器
service.interceptors.request.use(
    config => {
        const userStore = useUserStore();
        const token = userStore.token;
        if (token && config.url && !config.url.includes('/login')) {
            config.headers['token'] = token;
        }
        if (!config.headers['Content-Type']) {
            config.headers['Content-Type'] = 'application/json';
        }
        
        // 打印详细的请求信息
        console.log('=== 请求详情 ===');
        console.log('请求URL:', service.getUri(config));
        console.log('请求方法:', config.method?.toUpperCase());
        console.log('请求参数:', config.params);
        console.log('请求头:', config.headers);
        console.log('请求体:', config.data);
        console.log('================');

        return config;
    },
    error => {
        console.error('请求配置错误:', error);
        return Promise.reject(error);
    }
);

// 响应拦截器
service.interceptors.response.use(
    response => {
        // 打印详细的响应信息
        console.log('=== 响应详情 ===');
        console.log('响应状态:', response.status);
        console.log('响应头:', response.headers);
        console.log('原始响应数据:', response.data);
        console.log('================');

        // 检查响应数据的格式
        if (!response.data) {
            console.error('响应数据为空');
            return Promise.reject(new Error('响应数据为空'));
        }

        // 检查响应数据的结构
        if (typeof response.data !== 'object') {
            console.error('响应数据格式错误:', response.data);
            return Promise.reject(new Error('响应数据格式错误'));
        }

        return response.data;
    },
    error => {
        const userStore = useUserStore();
        
        // 打印详细的错误信息
        console.error('=== 错误详情 ===');
        if (error.response) {
            console.error('错误状态码:', error.response.status);
            console.error('错误响应头:', error.response.headers);
            console.error('错误响应数据:', error.response.data);
        } else if (error.request) {
            console.error('请求已发送但没有收到响应');
            console.error('请求配置:', error.request);
        } else {
            console.error('请求配置错误:', error.message);
        }
        console.error('错误对象:', error);
        console.error('================');
        
        if (error.response) {
            switch (error.response.status) {
                case 401:
                    ElMessage.error('登录已过期，请重新登录');
                    userStore.logout();
                    break;
                case 403:
                    ElMessage.error('没有权限访问该资源');
                    break;
                case 404:
                    ElMessage.error('请求的资源不存在');
                    break;
                case 500:
                    ElMessage.error('服务器错误，请稍后重试');
                    break;
                default:
                    ElMessage.error(error.response.data?.message || '请求失败');
            }
        } else if (error.request) {
            ElMessage.error('网络错误，请检查您的网络连接');
        } else {
            ElMessage.error('请求配置错误');
        }
        return Promise.reject(error);
    }
);

export default service;