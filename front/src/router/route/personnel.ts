// 人事路由配置
export const personnelRoutes = [
    {
        path: '/personelindex',
        component: () => import('@/layout/people.vue'),
        name: 'layout3',
        redirect: '/personelindex/userhome',
        children: [
            {
                path: 'userhome',
                name: 'UserHome',
                component: () => import('@/views/PersonalViews/adminhome/index.vue'),
            },
            {
                path: 'users',
                name: '人事管理',
                component: () => import('@/views/PersonalViews/users/index.vue')
            },
            {
                path: 'userinfo',
                name: 'UserInfo',
                component: () => import('@/views/userinfo/index.vue'),
            },
            {
                 path: 'absent',
                name: 'absent',
                component: () => import('@/views/PersonalViews/attendance/attendance.vue'),
            }
        ]
    }
]; 