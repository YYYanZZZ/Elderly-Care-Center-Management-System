import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './store'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

// Element Plus Icons
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

console.log('Starting app initialization...')

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 使用插件
app.use(ElementPlus, {
    locale: zhCn,
})
app.use(router)
app.use(pinia)

// 初始化 user store 状态
pinia.use(({ store }) => {
    if (store.$id === 'user') {
        store.initState();
    }
});

// 添加全局错误处理
app.config.errorHandler = (err, vm, info) => {
    console.error('Vue Error:', err)
    console.error('Error Info:', info)
}

// 添加全局警告处理
app.config.warnHandler = (msg, vm, trace) => {
    console.warn('Vue Warning:', msg)
    console.warn('Warning Trace:', trace)
}

console.log('Mounting app...')
app.mount('#app')
console.log('App mounted')
