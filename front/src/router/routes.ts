// 导入分文件的路由配置
import { adminRoutes } from './route/admin';
import { userRoutes } from './route/user';
import { personnelRoutes } from './route/personnel';
import { commonRoutes } from './route/common';
import { frontRoutes } from './route/front';
import { dailyRoutes } from './route/daily';
import { freeUserRoutes } from './route/free';

// 合并所有路由配置
export const constantRoute = [
    ...adminRoutes,
    ...userRoutes,
    ...personnelRoutes,
    ...commonRoutes,
    ...frontRoutes,
    ...dailyRoutes,
    ...freeUserRoutes
];