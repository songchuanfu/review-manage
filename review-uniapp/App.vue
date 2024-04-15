<script>
	export default {
		// 此处globalData为了演示其作用，不是uView框架的一部分
		globalData: {
			// username: '白居易',
			version: "1.0.8",
			systemInfo: uni.getSystemInfoSync(),
			g_privateKey: "",
			g_tabbar: [{
					iconPath: "shouye",
					selectedIconPath: "shouyexuanzhong",
					text: '首页',
					pagePath: '/pages/index/index',
					customIcon: true
				},
				{
					iconPath: "daiban",
					selectedIconPath: "daiban1",
					text: '待办',
					pagePath: '/pages/todo/todo',
					customIcon: true
				},
				{
					iconPath: "/static/images/min_button_select.png",
					selectedIconPath: "/static/images/min_button_select.png",
					text: '',
					midButton: true,
					midButtonSize: "180",
					customIcon: false,
				},
				{
					iconPath: "email",
					selectedIconPath: "email-fill",
					text: '消息',
					pagePath: '/pages/message/message',
					customIcon: false
				},
				// {
				// 	iconPath: "tongxunlu",
				// 	selectedIconPath: "bg-maillist",
				// 	text: '通讯录',
				// 	pagePath: '/pages/addressBook/addressBook',
				// 	customIcon: true
				// },
				{
					iconPath: "wode",
					selectedIconPath: "wodedangxuan",
					text: '我的',
					pagePath: '/pages/user/user',
					customIcon: true
				}
			],
		},

		// 这里需要注意的是，如果我们需要在App.vue中使用userName
		// 使用getApp().globalData.userName是不行，因为此时getApp()尚未生成
		// 1. 非V3模式，可以通过this.$scope.globalData获取
		// 2. V3模式，可以通过getApp({allowDefault: true}).globalData获取
		// 详见uni-app文档：https://uniapp.dcloud.io/collocation/frame/window?id=getapp
		onLaunch() {
			// let systemInfo = uni.getSystemInfoSync();
			// 1.1.0版本之前关于http拦截器代码，已平滑移动到/common/http.interceptor.js中
			// 注意，需要在/main.js中实例化Vue之后引入如下(详见文档说明)：
			// import httpInterceptor from '@/common/http.interceptor.js'
			// Vue.use(httpInterceptor, app)
			//console.log(this.$scope.globalData.userName);
			//开启强制登录
			setTimeout(() => {
				if (this.$setting.isForceLogin) {
					this.$u.checkLogin();
					// if (!this.vuex_hasLogin) {
					// 	// this.$u.route({
					// 	// 	url: '/pages/login/login',
					// 	// })
					// }
				}
			}, 20)			
			try {
				let os = plus.os.name;
				if (os === "Android") {
					let activity = plus.android.runtimeMainActivity();
					plus.android.invoke(plus.android.invoke(activity, "getWindow"), "addFlags", 0x00002000);
				}
			} catch (e) {
				//TODO handle the exception
			}
		},
		//启动时，或从后台进入前台显示
		onShow() {
			//开启强制登录
			// if (this.$setting.isForceLogin) {
			// 	this.$u.checkLogin();
			// }
		}
	}
</script>
<style>
	page {
		height: 100%;
		background: #F2F3F5;
	}
</style>
<style lang="scss">
	@import "./static/iconfont/iconfont.css";
	@import "uview-ui/index.scss";
	
	body {
		font-family: PingFangSC;
		background: #F2F3F5;
	}
	.link-style {
		text-decoration: underline;
		color: $u-primary;
		word-wrap: break-word;
		white-space: pre-wrap;
		word-break: break-all;
	}
	
	.second-text{
		color: #999;
	}

	@font-face {
		font-family: YouSheBiaoTiHei;
		src: url('@/static/font/YouSheBiaoTiHei-2.ttf');
	}

	// $u-warning: #f9ae3d;
	// $u-success: #5ac725;
	// $u-error: #f56c6c;
	// $u-info: #909399;
	/*每个页面公共css */
</style>
