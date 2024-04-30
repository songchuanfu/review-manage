<template>
	<view class="container">
		<!--		<view class="u-border-top">
			<u-cell-group>
				<u-cell-item  title="账号与安全" @click="navTo('pages/set/account')"></u-cell-item>
			</u-cell-group>
		</view>
		<view class="u-m-t-30">
			<u-cell-group>
				<u-cell-item  title="新消息通知"  @click="navTo('pages/set/notice')"></u-cell-item>
				<u-cell-item  title="通用设置"  @click="navTo('pages/set/common')"></u-cell-item>
			</u-cell-group>
		</view>-->
    <form @submit.prevent="handleSubmit">
      <view class="u-p-t-30">
        <u-cell-group>
          <!-- <u-cell-item  title="帮助与反馈" ></u-cell-item> @click="navTo('pages/set/about')" -->
          <u-cell-item title="当前用户" :arrow="false" >{{this.authStatus}}</u-cell-item>
        </u-cell-group>
      </view>
      <view class="form-item">
        <input type="text" placeholder="请输入姓名" v-model="name" class="input-text" />
      </view>
      <view class="form-item">
        <input type="text" placeholder="请输入身份证号" v-model="idCard" class="input-text" />
      </view>
      <view class="form-item">
        <button type="primary" @click="handleSubmit" class="submit-btn">提交</button>
      </view>
    </form>

    <view class="list-cell log-out-btn u-border-top u-border-bottom" @click="toLogout">
			<text class="cell-tit">退出</text>
		</view>

		<!-- #ifdef APP-PLUS -->
		<mUpdateAppTip @updateClose="updateClose" :update_title="updateApp.update_title"
			:is_forced_update="updateApp.is_forced_update" :update_des="updateApp.update_des"
			:update_type="updateApp.update_type" :update_url="updateApp.update_url"
			:is_update_app="updateApp.is_update_app"></mUpdateAppTip>
		<!-- #endif -->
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

        name: '',
        idCard: '',
        userId: '',
        id: '',
        authStatus: '未认证'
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
        this.userId = options.id;
        this.getAuth({
          id: this.userId
        })
      }
		},
		methods: {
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

      handleSubmit() {
        if (!this.name || !this.idCard) {
          uni.showToast({
            title: '请完整填写姓名和身份证号',
            icon: 'none'
          });
          return;
        }
        // 这里可以添加提交表单的逻辑，例如发送到服务器
        let params = {
          fullName: this.name,
          idcardNo: this.idCard,
          userId: this.userId,
          id: this.id
        }
        console.log('提交表单:', params);
        this.userAuth(params)
      },

      userAuth(params) {
        this.$u.api.task.userAuth(params).then(res => {
          const {
            code,
            data
          } = res;
          if (!code) {
            this.$u.toast("认证成功");
            this.authStatus = data.authStatus=='1'?'已认证':'未认证';
            this.navTo({url:'/pages/setting/setting/auth',params:{id: vuex_user.id}})
          }
        })
      },

      getAuth(params) {
        this.$u.api.task.getAuth(params).then(res => {
          const {
            code,
            data
          } = res;
          if (!code) {
            this.authStatus = data.authStatus=='1'?'已认证':'未认证';
            this.id = data.id;

            this.name = data.fullName;
            this.idCard = data.idcardNo;

          }
        })
      },

    }
	}
</script>

<style lang='scss' scoped>
	page {
		background-color: #F8F9FC;
	}
	.container{
		height: 100%;
		background-color: #F8F9FC;
	}


  .form-item {
    margin: 40px;
  }

  .input-text {
    width: 100%;
    height: 40px;
    padding: 0 10px;
    border: 1px solid #ccc;
    border-radius: 5px;
    font-size: 16px;
  }

  .submit-btn {
    width: 100%;
    height: 45px;
    color: #fff;
    border: none;
    border-radius: 5px;
    font-size: 18px;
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
