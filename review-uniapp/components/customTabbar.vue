<template>
	<view>
		<u-tabbar class="custom-tabbar" :list="list" :before-switch="beforeSwitch" v-model="current" :show="show" :bg-color="bgColor"
			:height="height" :icon-size="iconSize" :mid-button-size="midButtonSize" :active-color="activeColor"
			:inactive-color="inactiveColor" :mid-button="midButton" :border-top="borderTop"></u-tabbar>
	</view>
</template>

<script>
	export default {
		/**
		 * @description 二次封装uview的tabbar组件，增加了customTabbar参数，其余参数配置与uview tabbar组件一致
		 * */
		props: {
			// 显示与否
			show: {
				type: Boolean,
				default: true
			},
			// 是否为自定义动态tabbar
			customTabbar: {
				type: Boolean,
				default: true
			},
			// 整个tabbar的背景颜色
			bgColor: {
				type: String,
				default: '#ffffff'
			},
			// tabbar的高度，默认50px，单位任意，如果为数值，则为rpx单位
			height: {
				type: [String, Number],
				default: '50px'
			},
			// 非凸起图标的大小，单位任意，数值默认rpx
			iconSize: {
				type: [String, Number],
				default: 40
			},
			// 凸起的图标的大小，单位任意，数值默认rpx
			midButtonSize: {
				type: [String, Number],
				default: 90
			},
			// 激活时的演示，包括字体图标，提示文字等的演示
			activeColor: {
				type: String,
				default: '#303133'
			},
			// 未激活时的颜色
			inactiveColor: {
				type: String,
				default: '#606266'
			},
			// 配置参数
			list: {
				type: Array,
				default () {
					return []
				}
			},
			// 是否显示顶部的横线
			borderTop: {
				type: Boolean,
				default: true
			},
			// 是否显示中部的凸起按钮
			midButton: {
				type: Boolean,
				default: false
			},
		},
		data() {
			return {
				current: 0
			};
		},
		created() {
			// this.$u.isPermissShow('taskPublish-list-done')
			// this.$u.isPermissShow('makePublish-list-done')
			// setTimeout(()=>{
			// 	const query = uni.createSelectorQuery().in(this);
			// 	query.select('.u-tabbar__content__item__minbutton').boundingClientRect(data => {
			// 	  console.log("得到布局位置信息" + JSON.stringify(data));
			// 	  console.log("节点离页面顶部的距离为" + data.top);
			// 	}).exec();
			// },5000)
		},
		mounted() {
			// const query = uni.createSelectorQuery().in(this);
			// query.select('.u-tabbar__content__item__minbutton').boundingClientRect(data => {
			//   console.log("得到布局位置信息",(data));
			//   console.log("节点离页面顶部的距离为" + data.top);
			//   console.log(data.left+data.width)
			//   if(this.list.length<5){
			// 	  this.$u.vuex("vuex_midbuttonleft",data.left)
			// 	  // #ifdef H5
			// 	  this.$u.vuex("vuex_midbuttonleft",data.left+60)
			// 	  // #endif
			//   }else{
			// 	  this.$u.vuex("vuex_midbuttonleft",data.left)
			//   }
			// }).exec();
		},
		methods: {
			beforeSwitch(index) {
				// console.log(index)
				// console.log(this.$u)
				if (this.list[index].midButton) {
					this.$u.vuex('vuex_midButtonShow', !this.vuex_midButtonShow);
					this.$forceUpdate();
					return false;
				}
				this.$u.vuex('vuex_midButtonShow', false);
				// 跳转前判断，是否为自定义动态tabbar，如果是则采用uni.reLaunch方式跳转
				if (this.customTabbar && this.list[index].pagePath) {
					this.current = index;
					uni.reLaunch({
						url: this.list[index].pagePath
					})
					return false;
				} else {
					return true
				}
			},
		}
	}
</script>

<style lang="scss">
	.custom-tabbar{
		/deep/ {
			.u-tabbar__content__item__minbutton {
				.u-tabbar__content__item__button {
					width: 120rpx;
					height: 76rpx;
			
					.u-icon {
						width: 100%;
						height: 100%;
						.u-icon__img {
							width: 100% !important;
							height: 100% !important;
						}
					}
				}
			}
		}
		
	}
	
</style>
