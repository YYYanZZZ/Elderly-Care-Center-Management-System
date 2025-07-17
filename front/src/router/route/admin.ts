// 管理员路由配置
export const adminRoutes = [
    {
        path: '/adminindex',
        component: () => import('@/layout/index.vue'),
        name: 'layout',
        redirect: '/adminindex/adminhome',
        children: [
            {
                path: 'adminhome',
                name: '主页',
                component: () => import('@/views/AdminViews/adminhome/index.vue')
            },
            {
                path: 'userinfo2',
                name: '个人信息',
                component: () => import('@/views/userinfo/index.vue')
            },
            {
                path: "check-in",
                name: "入住登记",
                component: () => import('@/views/AdminViews/checkin/index.vue')
            },
            {
                path: "check-out",
                name: "退房管理",
                component: () => import('@/views/AdminViews/checkout/checkout.vue')
            },
            {
                path: "go-out",
                name: "外出登记",
                component: () => import('@/views/AdminViews/outing/index.vue')
            },
            {
                path: "bed-manage",
                name: "床位示意图",
                component: () => import('@/views/AdminViews/bedmanage/index.vue')
            },
            {
                path: "bed-change",
                name: "床位管理",
                component: () => import('@/views/AdminViews/bedchange/index.vue')
            },
            {
                path: "care-level",
                name: "护理级别管理",
                component: () => import('@/views/AdminViews/carelevel/index.vue')
            },
            {
                path: "care-project",
                name: "护理项目管理",
                component: () => import('@/views/AdminViews/careproject/index.vue')
            },
            {
                path: "care-setting",
                name: "客户护理设置",
                component: () => import('@/views/AdminViews/carecustomer/index.vue')
            },
            {
                path: "record-manage",
                name: "客户记录管理",
                component: () => import('@/views/AdminViews/recordmanage/index.vue')
            },
            {
                path: "manager",
                name: "服务对象管理",
                component: () => import('@/views/AdminViews/manager/index.vue')
            },
            {
                path: "careattenntion",
                name: "服务关注",
                component: () => import('@/views/AdminViews/careAttention/index.vue')
            },
            {
                path: "park",
                name: "园区综合展示",
                component: () => import('@/views/park/index.vue')
            },
            {
                path: "foodschedule",
                name: "膳食日历",
                component: () => import('@/views/AdminViews/foodschedule/index.vue')
            },
            {
                path: "foodmanage",
                name: "膳食配置",
                component: () => import('@/views/AdminViews/foodconfig/index.vue')
            },
            {
                path: "food",
                name: "菜品管理",
                component: () => import('@/views/AdminViews/FoodManage/index.vue')
            },
            {
                path: 'users',
                name: '用户管理',
                component: () => import('@/views/AdminViews/users/index.vue')
            },
                  {
                path: "foodshow",
                name: "餐食展示",
                component: () => import('@/views/FrontViews/showFood/index.vue')
            },
               {
                path: "care",
                name: "护理综合展示",
                component: () => import('@/views/FrontViews/careshow/index.vue')
            },
        ]
    }
]; 