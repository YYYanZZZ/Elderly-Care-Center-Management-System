// 通用路由配置
export const commonRoutes = [
    {
        path: '/',
        name: 'Login',
        component: () => import('@/views/login/index.vue')
    },
    {
        path: '/404',
        name: 'NotFound',
        component: () => import('@/views/404/index.vue')
    },
    {
        path: '/:pathMatch(.*)*',
        redirect: '/404',
        name: 'Any'
    }
]; 