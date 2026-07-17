import { createApp } from 'vue'
import 'vant/lib/index.css'
import App from './App.vue'
import router from './router'
import { Toast } from 'vant'
import { restoreAuth } from './stores/auth'

// 应用启动时从 localStorage 恢复登录状态
restoreAuth()

const app = createApp(App)
app.use(router)
app.use(Toast)
app.mount('#app')
