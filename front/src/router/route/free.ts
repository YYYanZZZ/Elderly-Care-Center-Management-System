// 用户路由配置
export const freeUserRoutes = [
    {
        path: '/freeuserindex',
        component: () => import('@/layout/freeCustomer.vue'),
        name: 'layoutn',
        redirect: '/freeuserindex/userhome',
        children: [
            {
                path: 'userhome',
                name: 'UserHomeN',
                component: () => import('@/views/FreeUserViews/userhome/index.vue'),
                meta: {
                    title: '散客管家首页'
                }
            },
            {
                path: 'userinfo',
                name: '散客管家信息',
                component: () => import('@/views/userinfo/index.vue')
            },
            {
                path: 'outing',
                name: '散客管家-外出申请',
                component: () => import('@/views/FreeUserViews/outing/index.vue')
            },
            {
                path: 'checkout',
                name: '散客管家-退住申请',
                component: () => import('@/views/FreeUserViews/checkout/index.vue')
            },
            {
                path: 'food',
                name: '散客管家-膳食管理',
                component: () => import('@/views/FreeUserViews/food/index.vue')
            }
        ]
    }
]; 