<template>
  <view class="container">
    <view class="form-item">
      <text class="label">原密码：</text>
      <input type="password" class="input" v-model="oldPassword" placeholder="请输入原密码" />
    </view>
    <view class="form-item">
      <text class="label">新密码：</text>
      <input type="password" class="input" v-model="newPassword" placeholder="请输入新密码" />
    </view>
    <view class="form-item">
      <text class="label">确认密码：</text>
      <input type="password" class="input" v-model="confirmPassword" placeholder="请再次输入新密码" />
    </view>
    <view class="form-item">
      <text class="label">验证码：</text>
      <input type="text" class="input" v-model="verifyCode" placeholder="请输入手机验证码" />
      <button :disabled="isVerifyCodeButtonDisabled" @click="getVerifyCode" class="get-verify-code-btn">
        获取验证码
        <text v-if="isVerifyCodeButtonDisabled" class="countdown">{{ verifyCodeCountdown }}</text>
      </button>
    </view>

    <button @click="submitForm" class="submit-btn" :disabled="!verifyCode">提交</button>
    </view>

</template>

<script>
	import mUpdateAppTip from '@/components/app-update/updateAppTip.vue'
	export default {
		components: {
			mUpdateAppTip
		},
		data() {
			return {
				version: "",
				//版本更新信息
				updateApp: {
					version: '1.0.0',
					update_type: 0, //0是热更新，1整包更新
					update_url: '', //更新的地址
					update_title: '发现新的版本，请点击升级',
					update_des: [],
					is_update_app: false, //是否更新，打开更新窗口
					is_forced_update: false, //是否强制升级
				},

        oldPassword: '',
        newPassword: '',
        confirmPassword: '',
        verifyCode: '',
        verifyCodeSentTime: null, // 验证码发送时间
        verifyCodeTimer: null, // 倒计时计时器
        verifyCodeInterval: 60, // 验证码倒计时秒数
        verifyCodeBtnText: '', // 验证码按钮文字
        isVerifyCodeButtonDisabled: false, // 控制验证码按钮的禁用状态
        verifyCodeCountdown: 60, // 初始倒计时时间
      };
		},
		onLoad(options) {
			// #ifdef APP-PLUS
			this.version = plus.runtime.version;
			// #endif
			// #ifdef H5
			this.version = getApp().globalData.version;
			// #endif

      // 获取缓存用户id
      if (options.id) {

      }
		},

    methods: {



      async getVerifyCode() {
        if (this.isVerifyCodeButtonDisabled) {
          return; // 如果按钮已禁用，则不执行任何操作
        }

        // 假设这里有一个发送验证码到用户手机的函数
        // await sendVerifyCodeToUserPhone();

        this.startVerifyCodeCountdown();
      },
      startVerifyCodeCountdown() {
        this.isVerifyCodeButtonDisabled = true; // 设置按钮为禁用状态
        this.verifyCodeSentTime = Date.now();
        this.verifyCodeCountdown = this.verifyCodeInterval; // 设置初始倒计时

        this.verifyCodeTimer = setInterval(() => {
          const now = Date.now();
          const remainingTime = this.verifyCodeSentTime + (this.verifyCodeInterval * 1000) - now;

          if (remainingTime > 0) {
            this.verifyCodeCountdown = Math.ceil(remainingTime / 1000); // 更新倒计时时间
          } else {
            this.isVerifyCodeButtonDisabled = false; // 倒计时结束，重置按钮状态
            this.verifyCodeCountdown = this.verifyCodeInterval; // 重置倒计时时间
            this.verifyCodeSentTime = null;
            clearInterval(this.verifyCodeTimer);
            this.verifyCodeTimer = null;
            // 可以在这里添加重新发送验证码的提示或按钮
          }
        }, 1000);
      },


			navTo(url) {
				this.$u.navTo(this.$setting.contextPath + url);
			},
			//退出登录
			toLogout() {
				this.$u.confirm('确定要退出登录么', r => {
					this.$u.uShowLoading();
					this.$u.logout();
				})
			},
			//switch
			switchChange(e) {
				let statusTip = e.detail.value ? '打开' : '关闭';
				this.$api.msg(`${statusTip}消息推送`);
			},
			//版本检测
			checkUpdateApp() {
				this.$u.checkUpdateApp().then(res => {
					console.log(res);
					if (res) {
						this.updateApp = res;
					}
				});
			},
			//app取消更新
			updateClose: function() {
				this.updateApp.is_update_app = false;
			},

      submitForm() {
        // 表单验证
        if (!this.oldPassword) {
          uni.showToast({
            title: '请输入原密码',
            icon: 'none',
          });
          return;
        }
        if (!this.newPassword) {
          uni.showToast({
            title: '请输入新密码',
            icon: 'none',
          });
          return;
        }
        if (this.newPassword !== this.confirmPassword) {
          uni.showToast({
            title: '两次输入的新密码不一致',
            icon: 'none',
          });
          return;
        }
        if (!this.verifyCode) {
          uni.showToast({
            title: '请输入验证码',
            icon: 'none',
          });
          return;
        }

        // 假设这里调用一个后端接口来更新密码
        // 调用API的代码...

        uni.showToast({
          title: '密码修改成功',
          icon: 'success',
        });
      },
    },
  }
</script>

<style lang='scss' scoped>
	page {
		background-color: #F8F9FC;
	}

  .container {
    height: 100%;
    background-color: #F8F9FC;

    display: flex;
    flex-direction: column;
    align-items: flex-start; /* 改为从顶部开始对齐 */
    padding: 20px;
  }

  .form-item {
    display: flex;
    align-items: center; /* 垂直居中对齐 */
    margin-bottom: 15px; /* 每个表单项之间的间距 */
  }

  .label {
    text-align: left;
    margin-right: 10px; /* 标签和输入框之间的间距 */
  }

  .input {
    flex: 1; /* 占据剩余空间 */
    border: 1px solid #ccc;
    border-radius: 5px;
    padding: 10px;
    height: 40px; /* 设置固定高度以确保对齐 */
    box-sizing: border-box; /* 包含内边距和边框 */
  }

  .get-verify-code-btn {
    height: 40px; /* 与输入框高度相同 */
    line-height: 40px; /* 垂直居中文本 */
    padding: 0 15px; /* 调整内边距以适应文本 */
    background-color: #007aff;
    color: white;
    border: none;
    border-radius: 5px;
    cursor: pointer;
    margin-left: 10px; /* 与输入框之间的间距 */
  }

  .submit-btn {
    background-color: #007aff;
    color: white;
    border: none;
    border-radius: 5px;
    cursor: pointer;
  }


  .list-cell {
		display: flex;
		align-items: baseline;
		padding: 20upx $page-row-spacing;
		line-height: 60upx;
		position: relative;
		background: #fff;
		justify-content: center;

		&.log-out-btn {
			margin-top: 40upx;

			.cell-tit {
				color: $base-color;
				text-align: center;
				margin-right: 0;
			}
		}

		&.cell-hover {
			background: #fafafa;
		}

		&.b-b:after {
			left: 30upx;
		}

		&.m-t {
			margin-top: 16upx;
		}

		.cell-more {
			align-self: baseline;
			font-size: $font-lg;
			color: $font-color-light;
			margin-left: 10upx;
		}

		.cell-tit {
			flex: 1;
			font-size: $font-base + 2upx;
			color: $font-color-dark;
			margin-right: 10upx;
		}

		.cell-tip {
			font-size: $font-base;
			color: $font-color-light;
		}

		switch {
			transform: translateX(16upx) scale(.84);
		}






  }
</style>
