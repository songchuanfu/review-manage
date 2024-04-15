<template>
	<view style="touch-action: none;">
		<u-mask  :show="vuex_midButtonShow" :zoom="false"
			:custom-style="{background:'rgba(0, 0, 0, 0)'}" z-index="900" @click="toggleMask">
			<view class="wrap" @click.stop >
				<!-- :style="{left:(vuex_midbuttonleft+(warpDomInfo.width/2))+'rpx'}" -->
				<scroll-view scroll-y="true" style="max-height: 550rpx;min-height: 230rpx;">
					<view>
						<block v-for="(item,index) in midMenuList" :key="index">
							<view class="u-flex u-p-t-25 u-p-b-25 u-p-l-25 u-p-r-25 u-border-bottom" @click="midButtonClick"
								:data-url="item.url" :data-idx="index" v-if="item.isShow">
								<!-- <image src="/static/index/midbutton-weibo-icon.png" mode=""></image> -->
								<u-icon :name="item.icon" size="36" :color="vuex_main_color"></u-icon>
								<view class="u-m-l-28 button-txt u-line-1">{{item.title}}</view>
							</view>
						</block>
					</view>
				</scroll-view>
			</view>
		</u-mask>
	</view>
</template>

<script>
	export default {
		name: "midButtonMenu",
		data() {
			return {
				midMenuList: [{
					title: "网评任务",
					icon: "",
					url: "/pages/task/issueTask/issueTask",
					isShow: this.$u.isPermissShow('taskPublish-list-done')
				}, {
					title: "制作任务",
					icon: "",
					url: "/pages/taskMakingManagement/markingForm/markingForm",
					isShow: this.$u.isPermissShow('makePublish-list-done')
				}],
				warpDomInfo:{}
			};
		},
		mounted() {
			// const query = uni.createSelectorQuery().in(this);
			// query.select('.wrap').boundingClientRect(data => {
			//   console.log("得到布局位置信息",(data));
			//   console.log("节点离页面顶部的距离为" + data.top);
			//   this.warpDomInfo = data;
			// }).exec();
		},
		methods: {
			toggleMask(){
				this.$u.vuex("vuex_midButtonShow",false);
			},
			midButtonClick(e) {
				let cur = e.currentTarget.dataset;
				uni.navigateTo({
					url: cur.url,
					success:()=> {
						this.$u.vuex("vuex_midButtonShow",false)
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.wrap {
		position: absolute;
		left: 50%;
		bottom: 50px;
		transform: translate(-50%, 0);
		border-radius: 24rpx;
		min-width: 300rpx;
		max-width: 400rpx;
		max-height: 600rpx;
		background: url("@/static/images/midbutton-bg.png") no-repeat;
		background-size: 100% 100%;
		padding-bottom: 30rpx;
		touch-action: none;

		image {
			width: 36rpx;
			height: 36rpx;
		}

		.button-txt {
			font-size: 32rpx;
			color: #FFFFFF;
		}
	}
</style>
