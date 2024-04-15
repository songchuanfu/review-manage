<template>
	<view class="container">
		<!-- <view class="left-bottom-sign"></view> -->
		<!-- <view class="back-btn yticon icon-zuojiantou-up" @click="navBack"></view> -->
		<!-- <view class="right-top-sign"></view> -->
		<!-- 设置白色背景防止软键盘把下部绝对定位元素顶上来盖住输入框等 -->
		<view class="wrapper">
			<view class="wrapper-top">
				<view class="login-page-top">
					<view class="left-top-sign">LOGIN</view>
					<view class="welcome">
						欢 迎 回 来 ！
						<!-- <u-toast ref="uToast" /> -->
					</view>
				</view>
				<image src="../../static/login-bg.png" class="login-bg"></image>
			</view>
			<view class="input-content">
				<u-form :model="form" ref="uForm" :rules="rules" :errorType="errorType">
					<u-form-item :label-position="labelPosition" prop="username" :borderBottom="false">
						<view class="u-flex">
							<u-icon name="account" size="40" color="#19AB84"></u-icon>
							<u-input v-model="form.username" :border="border" placeholder="请输入账号"
								:custom-style="loginInputCustomStyle" maxlength="30"></u-input>
						</view>
					</u-form-item>
					<u-line color="#2EB976"></u-line>
					<u-form-item :label-position="labelPosition" prop="password" :borderBottom="false">
						<view class="u-flex">
							<u-icon name="lock" size="40" color="#19AB84"></u-icon>
							<u-input v-model="form.password" :password-icon="false" :border="border" type="password"
								placeholder="请输入密码" :custom-style="loginInputCustomStyle" :maxlength="30"></u-input>
						</view>
					</u-form-item>
					<u-line color="#2EB976"></u-line>
				</u-form>
				<u-button class="confirm-btn" hover-class="none" :hair-line="false" @click="submit" :disabled="logining"
					:custom-style="loginBtnCustomStyle">登录</u-button>
			</view>
		</view>
		<u-no-network></u-no-network>
	</view>
</template>

<script>
	import SM from '@/common/libs/SM.js';
	export default {
		data() {
			return {
				// content:"<img id='{AAF81033-AFB4-4E3A-899D-FC4D40C0DFC8}' src='https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1601369494495&di=1fdc7d40c7ff2cb41a77524fcc020f5d&imgtype=0&src=http%3A%2F%2Fimg1.imgtn.bdimg.com%2Fit%2Fu%3D262505506%2C3304484275%26fm%3D214%26gp%3D0.jpg' align='center' style='border: 0px; display: block; margin: 0px auto; width: 397px; height: 567px; max-width: 900px !important;' contentid='' width='397' height='567'/>",
				// style: {
				// 	img:"width:100% !important;max-width:100% !important;"
				// 	// "video::-webkit-media-controls-fullscreen-button":"display:none"
				// },
				labelPosition: 'left',
				errorType: ['toast'],
				border: false,
				check: false,
				publicKey: '',
				form: {
					username: '',
					password: ''
				},
				rules: {
					username: [{
							required: true,
							message: '请输入账号',
							trigger: ['change', 'blur'],
						},
						{
							min: 3,
							max: 30,
							message: '账号长度在3到30个字符',
							trigger: ['change', 'blur'],
						}
					],
					password: [{
							required: true,
							message: '请输入密码',
							trigger: ['change', 'blur'],
						},
						// {
						// 	// 正则不能含有两边的引号
						// 	pattern: /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]+\S{5,12}$/,
						// 	message: '需同时含有字母和数字，长度在6-12之间',
						// 	trigger: ['change','blur'],
						// }
					],
				},
				logining: false,
				loginBtnCustomStyle: {
					width: '630rpx',
					height: '88rpx',
					background: 'linear-gradient(90deg, #63A4DA, #2EB999, #2EB976)',
					borderRadius: '44rpx',
					fontSize: '34rpx',
					marginTop: '80rpx',
					border: 0,
					color: "#FFFFFF"
				},
				loginInputCustomStyle: {
					marginLeft: '24rpx',
					fontSize: '30rpx',
					color: '#2EB976',
					width: "520rpx"
				}

			}
		},
		//恢复水印
		onUnload() {
			uni.$emit('ly-show-watermark');
		},
		onLoad() {
			console.log("login")
			this.getPublicKey();
		},
		onShow() {
			//不开启水印
			uni.$emit('ly-hide-watermark');
		},
		onReady() {
			this.$refs.uForm.setRules(this.rules);
		},
		methods: {
			getPublicKey() {
				let config = this.$setting;
				let params = {
					isBlur: config.isEnableBlur
				}
				this.$u.api.login.getPublicKey(params).then(res => {
					console.log(res)
					if (!res.code) {
						let pkey = "";
						pkey = !config.isEnableBlur ? config.pubKey + res.data : config.processKey(config.pubKey) +
							config.processKey(res.data);
						this.$u.vuex("vuex_publicKey", pkey);
					} else {
						this.$u.toast("获取公钥失败")
					}
				})
			},
			navBack() {
				uni.navigateBack();
			},
			submit() {
				this.$refs.uForm.validate(valid => {
					if (valid) {
						let param = {};
						// userName: SM.SG_sm2Encrypt("wyj", this.vuex_publicKey),
						// password: SM.SG_sm2Encrypt("1qaz@WSX", this.vuex_publicKey)
						param.userName = SM.SG_sm2Encrypt(this.form.username, this.vuex_publicKey);
						param.password = SM.SG_sm2Encrypt(this.form.password, this.vuex_publicKey);
						this.$u.uShowLoading("正在登录..");
						this.$u.login(param);
					} else {
						this.$u.msg('验证失败');
					}
				});
			},
			getDict(key) {
				this.$u.api.admin.getItemsByDictKey(key).then(res => {
					console.log(res)
					if (res.length) {
						res.forEach(el => {
							el.show = true;
							el.checked = false;
						})
						this.$data[key + "List"] = res;
					}
				})
			},
			//微信手机号授权
			wxPhoneLogin(e) {
				console.log(e);
				this.$u.wxPhoneLogin(e);
			}
		},

	}
</script>

<style lang='scss' scoped>
	page {
		background: #fff;
	}

	.wrapper-top {
		height: 488rpx;
		padding-top: 128rpx;
		padding-left: 60rpx;
		margin-bottom: 68rpx;
	}

	.login-bg {
		width: 100%;
		position: absolute;
		top: 0;
		left: 0;
	}

	.login-page-top {
		position: relative;
		z-index: 3;
	}

	.container {
		/* padding-top: 50px; */
		position: relative;
		width: 100vw;
		height: 100vh;
		overflow: hidden;
		background: #fff;
	}

	.wrapper {
		position: relative;
		z-index: 90;
		background: #fff;
		padding-bottom: 40upx;
	}

	.left-top-sign {
		font-size: 110rpx;
		color: $page-color-base;
		opacity: .15;
		position: relative;
	}


	.welcome {
		position: relative;
		/* left: 50upx; */
		top: -90rpx;
		font-size: 60rpx;
		color: #FFFFFF;
		text-shadow: 1px 0px 1px rgba(0, 0, 0, .3);
	}

	.input-content {
		padding: 0 60upx;
	}

	.input-item {
		display: flex;
		flex-direction: column;
		align-items: flex-start;
		justify-content: center;
		padding: 0 30upx;
		background: $page-color-light;
		height: 120upx;
		border-radius: 4px;
		margin-bottom: 50upx;

		&:last-child {
			margin-bottom: 0;
		}

		.tit {
			height: 50upx;
			line-height: 56upx;
			font-size: $font-sm+2upx;
			color: $font-color-base;
		}

		input {
			height: 60upx;
			font-size: $font-base + 2upx;
			color: $font-color-dark;
			width: 100%;
		}
	}

	.confirm-btn {
		width: 630upx;
		height: 76upx;
		line-height: 76upx;
		border-radius: 50px;
		margin-top: 70upx;
		background: $uni-color-primary;
		color: #fff;
		font-size: $font-lg;
		position: relative;
		z-index: 999;
		&:after {
			border-radius: 100px;
		}
	}
</style>
