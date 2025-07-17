import { createRouter, createWebHistory } from "vue-router";
import  { constantRoute } from "./routes";
import { useUserStore } from "@/store/modules/userstore";

let router = createRouter({
    history: createWebHistory(),
    routes: constantRoute,
    scrollBehavior() {
        return {
            top: 0,
            left: 0
        }
    }
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
    const userStore = useUserStore();
    const loggedIn = userStore.getLoginStatus; // 从 store 获取登录状态

    // 检查目标路由是否需要登录 (排除登录页和 404 页)
    const publicPages = ['/', '/404'];
    const authRequired = !publicPages.includes(to.path);

    if (authRequired && !loggedIn) {
        // 如果需要登录但未登录，则重定向到登录页
        next('/');
    } else {
        // 如果不需要登录或已登录，则正常跳转
        next();
    }
});

export default router;
