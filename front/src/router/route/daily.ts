export const dailyRoutes = [
    {
        path: '/dailyindex',
        component: () => import('@/layout/dailyManager.vue'),
        name: 'layout5',
        redirect: '/dailyindex/adminhome',
        children: [
            {
                path:"adminhome",
                name:"日常主管主页",
                component:()=>import('@/views/DailyViews/adminhome/index.vue')
            }, 
            {
                path: 'userinfo',
                name: '个人展示',
                component: () => import('@/views/userinfo/index.vue')
            }, 
             {
                path: "care-level",
                name: "护理级别配置",
                component: () => import('@/views/DailyViews/carelevel/index.vue')
            },
            {
                path: "care-project",
                name: "护理专项管理",
                component: () => import('@/views/DailyViews/careproject/index.vue')
            },
            {
                path: "care-setting",
                name: "客户护理配置",
                component: () => import('@/views/DailyViews/carecustomer/index.vue')
            },
            {
                path: "record-manage",
                name: "护理记录管理",
                component: () => import('@/views/DailyViews/recordmanage/index.vue')
            },
            {
                path: "careattenntion",
                name: "客户服务关注",
                component: () => import('@/views/DailyViews/careAttention/index.vue')
            },
            {
                path: "foodschedule",
                name: "综合膳食日历",
                component: () => import('@/views/DailyViews/foodschedule/index.vue')
            },
            {
                path: "foodmanage",
                name: "客户膳食配置",
                component: () => import('@/views/DailyViews/foodconfig/index.vue')
            },
            
        ]


    }
]