// vm为一个Vue的实例，也即每个页面的"this"
import vm from '../../../main.js'
import setting from "@/common/js/setting.js";
// console.log(uni.$u)
//获取公钥	
let getPublicKey = (params = {}) => uni.$u.get(setting.ms_auth_api + 'oauth/user/getPublicKey', params);

//登录
let loginSubmit = (params = {}) => uni.$u.post(setting.ms_auth_api + 'oauth/user/token', params);

//token续期
let refreshToken = async (params = {}) => await uni.$u.post(setting.ms_auth_api + 'oauth/user/refresh_token', params);

//注销
let logout = (params = {}) => uni.$u.get(setting.ms_auth_api + 'oauth/remove/token?access_token='+vm.vuex_token.access_token, params);

// 微信手机授权
let wxPhoneLogin = (params = {}) => uni.$u.post(setting.ms_auth_api + 'oauth/wxPhone/token', params);

//获取APP最新版本
//let getLatestVersion = (params = {}) =>  vm.$u.get(setting.ms_auth_api + 'oauth/getLatestVersion', params);
let getLatestVersion = (params = {}) =>  uni.$u.get(setting.ms_mobile_api + 'mobileversion/getLatestVersion', params);


module.exports = {
	getPublicKey,
	loginSubmit,
	refreshToken,
	logout,
	wxPhoneLogin,
	getLatestVersion
}

