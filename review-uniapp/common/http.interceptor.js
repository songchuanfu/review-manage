// 这里的vm，就是我们在vue文件里面的this，所以我们能在这里获取vuex的变量，比如存放在里面的token
// 同时，我们也可以在此使用getApp().globalData，如果你把token放在getApp().globalData的话，也是可以使用的

/**跨域是浏览器的专用概念，指js代码访问自己来源站点之外的站点。比如A站点网页中的js代码，请求了B站点的数据，就是跨域。
A和B要想被认为是同域，则必须有相同的协议（比如http和https就不行）、相同域名、和相同端口号（port）。
如果你是做App、小程序等非H5平台，是不涉及跨域问题的。
稍微例外的是iOS的wkWebview，在5+App，或uni-app的web-view组件及renderjs中，由于WKWebview限制也会产生跨域，这方面另见专题文章：https://ask.dcloud.net.cn/article/36348。uni-app在App的普通js代码不运行在Webview下，不存在跨域问题。
**/
//开发模式，如果用普通谷歌浏览器，则需要配置为h5BaseUrl
//H5模式会存在跨域,代理地址由配置文件manifest.json  H5模块中配置

const base64 = require("./libs/base64.js")
const sign = require("./js/sign.js")
const SM = require("./libs/SM.js").default

// const h5BaseUrl = '/api';
// const appBaseUrl = 'http://localhost:30001';

const install = (Vue, vm) => {
	const baseURL = vm.$setting.baseURL;
	Vue.prototype.$u.http.setConfig({
		baseUrl: baseURL,
		// 如果将此值设置为true，拦截回调中将会返回服务端返回的所有数据response，而不是response.data
		// 设置为true后，就需要在this.$u.http.interceptor.response进行多一次的判断，请打印查看具体值
		originalData: true, 
		loadingTime: 2000, //在此时间内，请求还没回来的话，就显示加载中动画，单位ms
		// 设置自定义头部content-type
		header: {
			'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
			'Access-Control-Allow-Origin':'*',
			// 'ClientType' : 'Web'
		}
	});
	// 请求拦截，配置Token等参数
	Vue.prototype.$u.http.interceptor.request = async(config) => {
		// let url = config.url;
		// //console.log(url);
		// let method = url.substring(url.lastIndexOf("/")+1);
		// config.url = jsonBaseURL + method + ".json";
		//config.header.Token = 'xxxxxx';
		// config.header.Authorization = vm.vuex_token;
		
		// 方式一，存放在vuex的token，假设使用了uView封装的vuex方式，见：https://uviewui.com/components/globalVariable.html
		// config.header.token = vm.token;
		
		// 方式二，如果没有使用uView封装的vuex方法，那么需要使用$store.state获取
		// config.header.token = vm.$store.state.token;
		
		// 方式三，如果token放在了globalData，通过getApp().globalData获取
		// config.header.token = getApp().globalData.username;
		
		// 方式四，如果token放在了Storage本地存储中，拦截是每次请求都执行的，所以哪怕您重新登录修改了Storage，下一次的请求将会是最新值
		// const token = uni.getStorageSync('token');
		// config.header.token = token;
		// 使用数组的includes方法来匹配接口设置Content-Type
		// let urlArrTest = ['taskManage/saveOrUpdateTaskManage',];
		// let cTypeBol = urlArrTest.includes(config.url);
		// console.log(config.url);
		// if (cTypeBol) {
		// 	config.header['Content-Type'] = "application/json";
		// 	config.data = JSON.stringify(config.data);
		// } else {
		// 	config.header['Content-Type'] = "application/x-www-form-urlencoded;charset=UTF-8"
		// }
		
		config.url += ((config.url.indexOf('?') == -1) ? '?' : '&') + 't=' + Number(new Date());
		
		config.header.Authorization = !vm.vuex_publicKey ? "" :`Basic ${SM.SG_sm2Encrypt(vm.$setting.clientId + ":" + vm.$setting.clientSecret,vm.vuex_publicKey)}`
		// console.log(config)
		let token = vm.vuex_token;
		let noToken = false;
		//oauth 请求不需要token
		if(/oauth/i.test(config.url))noToken = true;
		let headers =[];
		if(token&&!noToken){
			// await vm.$u.dealTokenRefresh().then(res => {
			// 	token = vm.vuex_token;
			// 	headers = sign.getSignHeadersByToken(token,config);
			// 	config.header.Authorization = 'Bearer ' + token.access_token;
			// })
			token = vm.vuex_token;
			headers = sign.getSignHeadersByToken(token, config);
			config.header.Authorization = 'Bearer ' + token.access_token;
		}else{
			//未登陆获取签名头部
			headers = sign.getSignHeadersByClient(vm.$setting.clientId, vm.$setting.clientSecret,config);
		}
		//参数签名
		for (var i = 0; i < headers.length; i++) {
			config.header[headers[i].name] = headers[i].value;
		}
		vm.$u.vuex('vuex_lastReqTime', new Date().getTime());
		return config; 
	}
	// 响应拦截，判断状态码是否通过
	Vue.prototype.$u.http.interceptor.response = (res) => {
		// 如果把originalData设置为了true，这里得到将会是服务器返回的所有的原始数据
		// 判断可能变成了res.statueCode，或者res.data.code之类的，请打印查看结果
		uni.stopPullDownRefresh();
		uni.hideLoading();
		let resVal = res; //返回值
		// alert(JSON.stringify(resVal));
		if (resVal.statusCode == 200 || resVal.statusCode == 401) {
			uni.hideLoading();
			if (resVal.data.code == 403) {
				vm.$u.toast("没有访问权限")
			}
			if (resVal.data.code != 0 && resVal.data.code != 403 && !resVal.data.length) {
				vm.$u.toast(resVal.data.msg)
			}
			if(resVal.statusCode == 401 || resVal.data.code == 401){
				vm.$u.navToLogin(res.data.msg =="Invalid access token"?'登录态已失效，请重新登录！':res.data.msg);
			}
			resVal.data.msg = resVal.data.msg == "Invalid access token"?'登录态已失效，请重新登录！':resVal.data.msg;
			return resVal.data;
		} else {
			console.log(resVal);
			uni.hideLoading();
			let msg = resVal.hasOwnProperty('data') ? resVal.data.msg : resVal.errMsg;
			msg = resVal.statusCode == 500 ?resVal.data.error:msg;
			// msg = resVal.statusCode == 403?"没有访问权限（403）":msg;
			msg = resVal.statusCode == 404?"request Not Found(404)":msg;
			vm.$u.toast(msg || `请求错误！(${resVal.statusCode})`);
			let errorVal = {
				errMsg: resVal.errMsg,
				data: {
					data: resVal.hasOwnProperty('data') ? resVal.data : null,
					code: 1,
					msg: msg,
				}
			}
			return errorVal.data;
		}
		// 如果把originalData设置为了true，这里得到将会是服务器返回的所有的原始数据
		// 判断可能变成了res.statueCode，或者res.data.code之类的，请打印查看结果
		// try{
		// 	if(res.code == 0) {
		// 		// 如果把originalData设置为了true，这里return回什么，this.$u.post的then回调中就会得到什么
		// 		return res;  
		// 	}
		// 	// 401-需要用户登录 402-需要自动刷新token 403-无权限 
		// 	else if(res.code == 401) {
		// 		vm.$u.navToLogin();
		// 		return res;  
		// 	}
		// 	else return {code:1,msg:'操作失败'};
		// }catch(e){
		// 	return {code:1,msg:'操作失败'};
		// }
		
	}
	
	
}




export default {
	install
}