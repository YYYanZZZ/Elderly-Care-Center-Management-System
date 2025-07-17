// 用户路由配置
export const userRoutes = [
    {
        path: '/userindex',
        component: () => import('@/layout/userindex.vue'),
        name: 'layout2',
        redirect: '/userindex/userhome',
        children: [
            {
                path: 'userhome',
                name: 'UserHome2',
                component: () => import('@/views/UserViews/userhome/index.vue'),
                meta: {
                    title: '首页'
                }
            },
            {
                path: 'userinfo',
                name: '管家信息',
                component: () => import('@/views/userinfo/index.vue')
            },
            {
                path: 'dailycare',
                name: '日常护理',
                component: () => import('@/views/UserViews/dayCare/index.vue'),
            },
            {
                path: 'carearecord',
                name: '服务对象护理记录',
                component: () => import('@/views/UserViews/recordList/index.vue'),
            },
            {
                path: 'outing',
                name: '外出申请',
                component: () => import('@/views/UserViews/outing/index.vue')
            },
            {
                path: 'checkout',
                name: '退住申请',
                component: () => import('@/views/UserViews/checkout/index.vue')
            },
            {
                path: 'food',
                name: '膳食管理',
                component: () => import('@/views/UserViews/food/index.vue')
            }
        ]
    }
]; 