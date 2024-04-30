<template>
	<view class="container" :class="[`u-p-t-${pageTop}`]">
		<!-- <u-navbar :is-back="false" title="　" :border-bottom="false"></u-navbar> -->
		<view class="user-top-bg"></view>
		<view class="u-flex user-box u-p-46 ">
			<view class="u-m-r-24">
				<u-avatar :src="pic" size="128"></u-avatar>
			</view>
			<view class="u-flex-1">
				<view class="u-font-34 u-p-b-26" style="font-weight: bold;" @click="navTo()">{{vuex_user.nickName || vuex_user.fullName || '请登录'}}</view>
				<view class="u-font-14 u-tips-color u-flex">
					<!-- <view class="">
						{{vuex_user.nickName || vuex_user.fullName || '请登录'}}
					</view> -->
					<u-icon name="/static/images/integral-icon.png" size='30'></u-icon>
					<view class="u-font-30 u-m-l-12" v-if="vuex_hasLogin" >
						<text class="u-m-r-14">我的积分:</text>
						<text class="u-font-34" style="color:#0076F6;opacity: .8;">{{Math.floor(Math.random() * 100) + 1}}</text>
					</view>
				</view>
			</view>
		</view>

		<view class="u-m-t-66">
			<u-cell-group>
				<u-cell-item :border-bottom="false"  :border-top="false" :arrow="false" icon="setting" :icon-style="{color:'#2EB976'}" icon-size="48" title="设置"
					:title-style="{color:'#333',fontSize:'30rpx',fontWeight:500}" @click="navTo('/pages/setting/setting/setting')">
					<view class="" slot="right-icon">
						<u-icon name="arrow-right" size="14" color="#CBCBCB"></u-icon>
					</view>
				</u-cell-item>
			</u-cell-group>
		</view>


    <view class="u-m-t-66">
      <u-cell-group>
        <u-cell-item :border-bottom="false"  :border-top="false" :arrow="false" icon="checkmark-circle" :icon-style="{color:'#2EB976'}" icon-size="48" title="身份认证"
                     :title-style="{color:'#333',fontSize:'30rpx',fontWeight:500}" @click="$u.navTo({url:'/pages/setting/auth/auth',params:{id: vuex_user.id}})">
          <view class="" slot="right-icon">
            <u-icon name="arrow-right" size="14" color="#CBCBCB"></u-icon>
          </view>
        </u-cell-item>
      </u-cell-group>
    </view>

    <view class="u-m-t-66">
      <u-cell-group>
        <u-cell-item :border-bottom="false"  :border-top="false" :arrow="false" icon="edit-pen" :icon-style="{color:'#2EB976'}" icon-size="48" title="密码修改"
                     :title-style="{color:'#333',fontSize:'30rpx',fontWeight:500}" @click="$u.navTo({url:'/pages/setting/pwdModify/pwdModify',params:{id: vuex_user.id}})">
          <view class="" slot="right-icon">
            <u-icon name="arrow-right" size="14" color="#CBCBCB"></u-icon>
          </view>
        </u-cell-item>
      </u-cell-group>
    </view>


		<midButtonMenu></midButtonMenu>
		<tabBar :list="vuex_tabbar" :fixed="true" :placeholder="true" :safeAreaInsetBottom="true"
			:active-color="vuex_main_color" :inactive-color="vuex_defalut_color"></tabBar>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				pic: require('@/static/logo.png'),
				show: true,
				pageTop:40
			}
		},
		onLoad() {
			this.pageTop = this.pageTop+uni.getSystemInfoSync().statusBarHeight;
		},
		methods: {
			/**
			 * 统一跳转接口,拦截未登录路由
			 * navigator标签现在默认没有转场动画，所以用view
			 */
			navTo(url) {
				this.$u.navTo(url);
			}
		}
	}
</script>

<style lang="scss" scoped>
	page {
	}

	.container {
		position: relative;
		// padding-top: 40rpx;
		height: 100%;
		background-color: #F8F9FC;
		.user-top-bg {
			width: 100%;
			height: 200rpx;
			background: $u-primary;
			border-bottom-left-radius: 50%;
			border-bottom-right-radius: 50%;
			position: absolute;
			top: 0;
			left: 0;
		}

		.user-box {
			background-color: #fff;
			position: relative;
			z-index: inherit;
			width: 93.6%;
			margin: 0 auto;
			border-radius: 10rpx;
			box-shadow: 0px 6rpx 34rpx -4rpx rgba(0,0,0,0.1);
			-webkit-box-shadow: 0px 6rpx 34rpx -4rpx rgba(0,0,0,0.1);
			-moz-box-shadow: 0px 6rpx 34rpx -4rpx rgba(0,0,0,0.1);
		}
	}


	.camera {
		width: 54px;
		height: 44px;

		&:active {
			background-color: #ededed;
		}
	}
</style>
