import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

// 导入 fontawesome 图标库
import { library } from '@fortawesome/fontawesome-svg-core'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { faWeibo, faQq } from '@fortawesome/free-brands-svg-icons'

library.add(faWeibo, faQq)

import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 引入 element-plus 的中文语言包
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 全局导入 Element Plus 图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 引入 axios 和 vue-axios，并通过 provide 供组件注入
import axios from 'axios'
import VueAxios from 'vue-axios'

// 引入图片裁剪插件 vue-cropper
import VueCropper from 'vue-cropper'
import 'vue-cropper/dist/index.css'

const app = createApp(App)

// 全局注册 fontawesome 图标组件
app.component('font-awesome-icon', FontAwesomeIcon)

app.use(createPinia())
app.use(router)
// 全局设置 element-plus 组件中的文字为中文
app.use(ElementPlus, {
  locale: zhCn
})
app.use(VueAxios, axios)
app.use(VueCropper)
app.provide('axios', app.config.globalProperties.axios)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')
