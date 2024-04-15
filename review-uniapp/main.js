/*
 * @Desc: ---   ----
 * @Date: 2020-04-22 12:29:21
 * @LastEditors: 王
 * @LastEditTime: 2020-04-22 15:18:39
 */
import Vue from 'vue'
import App from './App'

Vue.config.productionTip = false

App.mpType = 'app'

// 引入全局uView
import uView from 'uview-ui'
Vue.use(uView)

// 此处为演示vuex使用，非uView的功能部分
import store from '@/store'

// 引入uView提供的对vuex的简写法文件
let vuexStore = require('@/store/$u.mixin.js')
Vue.mixin(vuexStore)

// 引入uView对小程序分享的mixin封装
let mpShare = require('uview-ui/libs/mixin/mpShare.js');
Vue.mixin(mpShare)

// tabbar组件
import tabBar from "@/components/customTabbar.vue"
Vue.component('tabBar', tabBar)

// 组织用户树组件 
import orgUserTree from "@/components/orgUserTree.vue"
Vue.component('orgUserTree', orgUserTree)

// 流程引擎发送组件 
import flowEnSend from "@/components/flowEngine/flowEnginSend.vue"
Vue.component('flowEnSend', flowEnSend)

// 流程引擎撤办组件 
import flowCancel from "@/components/flowEngine/flowCancel.vue"
Vue.component('flowCancel', flowCancel)

// 流程特送组件 
import flowSpecial from "@/components/flowEngine/flowSpecial.vue"
Vue.component('flowSpecial', flowSpecial)

import setting from '@/common/js/setting.js'

//挂在系统配置项
Vue.prototype.$setting = setting; 

const app = new Vue({
  store,
  ...App
})

//公共方法
import com from '@/common/js/com.js'
Vue.use(com, app)

//设备调用通用接口
import deviceApi from '@/common/js/deviceApi.js'
Vue.use(deviceApi, app)

import util from '@/common/js/util.js'
Vue.use(util, app)

// http拦截器，将此部分放在new Vue()和app.$mount()之间，才能App.vue中正常使用
import httpInterceptor from '@/common/http.interceptor.js'
Vue.use(httpInterceptor, app)

// http接口API抽离，免于写url或者一些固定的参数
import httpApi from '@/common/http.api.js'
Vue.use(httpApi, app)


app.$mount()

// 导出"app"对象(也即页面的"this"实例)
export default app
