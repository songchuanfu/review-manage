//自定义，工具类
const install = (Vue, vm) => {

	//检测是否登录，否则自动跳到登录页
	const checkLogin = (params = {}) => {
		//未登陆
		let pages = getCurrentPages();
		// console.log("pages",pages);
		// console.log("vm",vm.vuex_hasLogin);
		if (!vm.vuex_hasLogin || (!vm.vuex_hasLogin && !/login/i.test(pages[pages.length - 1].route))) {
			let url = vm.$setting.contextPath + 'pages/login/login';
			// console.log(vm.$setting)
			uni.reLaunch({
				url:url,
				success: () => {
					// #ifdef APP-PLUS
						//跳转完页面后再关闭启动页
						plus.navigator.closeSplashscreen();
					// #endif
				}
			})
		}else{
			// #ifdef APP-PLUS
				//跳转完页面后再关闭启动页
				plus.navigator.closeSplashscreen();
			// #endif
		}
	}

	//通用页面跳转，判断是否登录，未登陆，跳转到登录页
	const navTo = (options = {}, params = false) => {
		//已经登陆
		if (vm.vuex_hasLogin) {
			vm.$u.route(options, params);
		}
		//未登陆，跳转到登录页
		else {
			let url = vm.$setting.contextPath + 'pages/login/login';
			vm.$u.route(url);
		}
	}

	//登陆
	const login = (params = {}) => {
		uni.showLoading({
			mask: true,
			title: '登录中...'
		})
		vm.$u.api.login.loginSubmit(params).then(res => {
			if (res.code == 0) {
				uni.hideLoading();
				res.data.token_createTime = new Date().getTime();
				vm.$u.vuex('vuex_token', res.data);
				getPrivateKey();

				vm.$u.api.admin.getItemsByDictKey("taskUrlDemand").then(res => {
					console.log(res)
					if (res.length) {
						let Demand = [];
						res.forEach(el => {
							Demand.push({
								domain: el.itemKey,
								name: el.remark.split("。")[0],
							})
						})
						vm.$u.vuex("vuex_taskType", Demand)
						// vm.$setting.taskType = Demand;
					}
				})
				vm.$u.uShowLoading();
				vm.$u.api.user.getUserInfo({}).then(res => {
					if (res.code == 0) {
						vm.$u.toast('登录成功');
						vm.$u.vuex('vuex_hasLogin', true);
						vm.$u.vuex('vuex_user', res.data);
						let tabbar = vm.$u.deepClone(getApp().globalData.g_tabbar);
						if(!vm.$u.isPermissShow('taskPublish-list-done') && !vm.$u.isPermissShow('makePublish-list-done')){
							for (let i=0;i<tabbar.length;i++) {
								if(tabbar[i].midButton){
									console.log(i)
									tabbar.splice(i,1);
								}
							}
						}
						vm.$u.vuex('vuex_tabbar', tabbar);
						uni.switchTab({
							url: vm.$setting.contextPath + 'pages/index/index'
						});
					} else {
						vm.$u.toast('获取用户信息失败');
					}
				})
			} else {
				// vm.$u.toast('登录失败');
			}
		})
	}
	//注销
	const logout = () => {
		vm.$u.api.login.logout({}).then(res => {
			vm.$u.navToLogin();
		}).catch(res => {
			vm.$u.navToLogin();
		})

	}

	const getPrivateKey = () => {
		let params = {
			isBlur: vm.$setting.isEnableBlur
		}
		vm.$u.api.user.getPrivateKey(params).then(res => {
			let resData = res;
			if (!resData.code) {
				let privateKey = "";
				if (vm.$setting.isEnableBlur) {
					privateKey = vm.$setting.processKey(vm.$setting.priKey) + vm.$setting.processKey(
						resData.data);
				} else {
					privateKey = vm.$setting.priKey + resData.data;
				}
				vm.$u.vuex('vuex_privateKey', privateKey);
				// getApp().globalData.g_privateKey = privateKey;
			} else {
				vm.$u.toast('信息解密失败')
			}
		})
	}

	//跳转到登录页
	const navToLogin = () => {
		vm.$u.vuex('vuex_token', '');
		vm.$u.vuex('vuex_user', '');
		vm.$u.vuex('vuex_hasLogin', false);
		//是否集成i国网
		let bIGateway = false;
		try {
			if (mam.navigator) bIGateway = true;
		} catch (e) {}

		if (bIGateway) {
			mam.navigator.appmenu.exitApp();
		} else {
			setTimeout(() => {
				let pages = getCurrentPages();
				if (/login/i.test(pages[0].route)) {
					return;
				}
				uni.reLaunch({
					url: vm.$setting.contextPath + 'pages/login/login'
				})

			}, 1500)
		}
	}
	//判断token是否有效
	const isEffectiveToken = () => {
		let isEffective = false;
		try {
			let token = vm.vuex_token;
			if (token && token.expires_in) {
				isEffective = (new Date().getTime() - token.token_createTime) / 1000 < token.expires_in - 5;
			}
		} catch (e) {}

		return isEffective;
	}
	//token过期处理
	const dealTokenRefresh = () => {
		return new Promise((resolve, reject) => {
			if (vm.$u.isEffectiveToken()) {
				resolve();
			} else {
				let isActive = false;
				let token = vm.vuex_token;
				let lastReqTime = vm.vuex_lastReqTime;
				if (lastReqTime && token && token.expires_in && token.refresh_token) {
					isActive = (new Date().getTime() - lastReqTime) / 1000 < token.expires_in;
					//活跃用户或i国网模式刷新token
					let bIGW = false; //是否为i国网
					try {
						if (mam.navigator) bIGW = true;
					} catch (e) {}
					if (isActive || bIGW) {
						vm.$u.api.login.refreshToken({
							refresh_token: token.refresh_token
						}).then(res => {
							console.log(res)
							if (res.code == 0) {
								res.data.token_createTime = new Date().getTime();
								vm.$u.vuex('vuex_token', res.data);
								resolve(res);
							} else {
								//销毁token，跳转登录页
								vm.$u.navToLogin();
							}

						})
					} else {
						//销毁token，跳转登录页
						vm.$u.navToLogin();
					}
				}
			}

		})
	}

	//tips消息提示(由于uni中无法通过js创建元素，所以需要在页面中调用<toast />组件，再通过ref开启)
	const msg = (uToast, title, option, callback) => {
		if (!uToast) return;
		let defOption = {
			title: title,
			type: 'default',
			position: 'center',
			icon: true,
			duration: 2000,
			url: '',
			isTab: false, //跟url配合使用
			back: false
		};
		defOption = vm.$u.deepMerge(defOption, option);
		if (typeof callback == 'function') defOption.callback = callback;
		uToast.show(defOption);
	}
	//重写消息提示
	function toast(title, option, success) {
		let defOption = {
			title: title,
			position: 'center',
			icon: 'none',
			duration: 1500
		};
		defOption = vm.$u.deepMerge(defOption, option);
		if (typeof success == 'function') defOption.success = success;
		uni.showToast(defOption);
	}
	//确认框
	function confirm(content, success, option) {
		let defOption = {
			title: '提示',
			content: content || '提示内容',
			cancelText: '取消',
			confirmText: '确认',
			success: (e) => {
				if (e.confirm) {
					success();
				}
			}
		};
		defOption = vm.$u.deepMerge(defOption, option);
		uni.showModal(defOption);
	}

	// 返回方法重写
	const back = () => {
		if (getCurrentPages().length == 1) {
			uni.switchTab({
				url: vm.vuex_tabbar[0].pagePath
			})
			return false;
		}
		uni.navigateBack({})
	}

	// 显示loading
	const uShowLoading = function(title) {
		uni.showLoading({
			mask: true,
			title: title || ""
		})
	}

	/**
	 * Promise封装wx.login
	 */
	const wxlogin = () => {
		return new Promise(function(resolve, reject) {
			wx.login({
				success: (res) => {
					if (res.code) {
						resolve(res);
					} else {
						reject(res);
					}
				},
				fail: (err) => {
					reject(err);
				}
			});
		});
	}

	/**
	 * 微信手机号授权登陆
	 * @param {}} e 
	 */

	const loginWxPhonelogin = (e) => {
		uni.showLoading({
			mask: true,
			title: '登录中...'
		})
		//let res = await vm.$u.wxlogin();

		vm.$u.wxlogin().then((res) => {

			var wxcode = res.code;
			let loginParam = {};
			console.log(wxcode);
			loginParam.wxAppid = vm.$setting.wxAppid;
			loginParam.wxcode = wxcode;
			loginParam.encryptedData = e.detail.encryptedData;
			loginParam.ivStr = e.detail.iv;
			vm.$u.api.login.wxPhoneLogin(loginParam).then(res => {
				if (res.code == 0) {
					uni.hideLoading();
					res.data.token_createTime = new Date().getTime();
					vm.$u.toast('登录成功');
					vm.$u.vuex('vuex_hasLogin', true);
					vm.$u.vuex('vuex_token', res.data);
					vm.$u.api.user.getUserInfo({}).then(res => {
						if (res.code == 0) {
							vm.$u.vuex('vuex_user', res.data);
							uni.navigateBack({});
						} else {
							vm.$u.toast('获取用户信息失败');
						}
					})
				} else {
					vm.$u.toast('微信手机授权登录失败');
				}
			});
		}).catch((err) => {
			console.log(err);
			vm.$u.toast('微信手机授权登录失败');
		})
	}


	/***************app管理工具类***************/
	/**
	 * 检测是否需要更新版本
	 */
	const checkUpdateApp = () => {
		return new Promise(function(resolve, reject) {
			let data = {};
			let token = vm.vuex_token;
			let access_token = '';
			if (token) {
				access_token = token.access_token;
			}
			let params = {
				clientId: vm.$setting.clientId,
				appType: 'APP',
				accessToken: access_token
			}
			plus.runtime.getProperty(plus.runtime.appid, widgetInfo => {
				//获取服务器最新版本信息
				vm.$u.api.login.getLatestVersion(params).then(res => {
					let latestVersion = res.data;
					if (latestVersion) {
						if (latestVersion.version === widgetInfo.version) {
							vm.$u.toast("当前是最新版了!");
							return;
						}
						data.update_title = '发现新的版本，请点击升级'
						data.update_type = latestVersion.type //0是热更新，1整包更新
						if (latestVersion.isForced == true) {
							data.is_update_app = true; //是否强制更新，不能关闭
						}
						if (plus.os.name.toLowerCase() === 'android') {
							data.update_url = latestVersion.androidLink;
						} else {
							data.update_url = latestVersion.iosLink;
						}
						if (latestVersion.description) {
							data.update_des = JSON.parse(latestVersion.description);
						}
						data.is_update_app = true //打开更新窗口
						resolve(data);
					} else {
						vm.$u.toast("未发现新版本！");
						reject("版本更新检测异常！");
					}
				}).catch((err) => {
					vm.$u.toast("版本更新检测异常！");
					reject(err);
				});
			});
		});
	}


	let comFun = {
		checkLogin,
		navTo,
		login,
		logout,
		navToLogin,
		msg,
		toast,
		confirm,
		isEffectiveToken,
		dealTokenRefresh,
		wxlogin,
		loginWxPhonelogin,
		checkUpdateApp,
		back,
		uShowLoading,
		getPrivateKey
	};

	// vm.$u.fn = {
	// 	navTo,login,logout
	// };
	Object.assign(Vue.prototype.$u, comFun);

}

export default {
	install
}
