export const frontRoutes = [
    {
        path: '/frontindex',
        component: () => import('@/layout/front.vue'),
        name: 'layout4',
        redirect: '/frontindex/adminhome',
        children: [
            {
                path: "check-in",
                name: "客户入住登记",
                component: () => import('@/views/FrontViews/checkin/index.vue')
            },
            {
                path: "check-out",
                name: "客户退房管理",
                component: () => import('@/views/FrontViews/checkout/checkout.vue')
            },
            {
                path: "go-out",
                name: "客户外出登记",
                component: () => import('@/views/FrontViews/outing/index.vue')
            },
            {
                path:"showbed",
                name:"床位信息展示",
                component:()=>import('@/views/FrontViews/bedmanage/index.vue')
            },
            {
                path:"changebed",
                name:"床位信息修改",
                component:()=>import('@/views/FrontViews/bedchange/index.vue')
            },
            {
                path:"carecustomer",
                name:"服务对象设置",
                component:()=>import('@/views/FrontViews/manager/index.vue')
            },
            {
                path:"adminhome",
                name:"客户接待员主页",
                component:()=>import('@/views/FrontViews/adminhome/index.vue')
            }, 
            {
                path: 'userinfo',
                name: '个人信息展示',
                component: () => import('@/views/userinfo/index.vue')
            },  
            {
                path: "park",
                name: "园区展示",
                component: () => import('@/views/park/index.vue')
            },
            {
                path: "food",
                name: "餐饮展示",
                component: () => import('@/views/FrontViews/showFood/index.vue')
            },
               {
                path: "care",
                name: "护理展示",
                component: () => import('@/views/FrontViews/careshow/index.vue')
            },
            
        ]


    }
]