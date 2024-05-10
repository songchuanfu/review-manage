<template>
	<view class="container">
		<u-navbar title="网评管理系统" :is-back="false" :title-size="40" :background="{background:vuex_main_color}"
			title-color="#ffffff" :border-bottom="false" class="cutoms-navbar"></u-navbar>
		<!-- <image src="@/static/images/top-bg.png" mode="widthFix" class="top-bg" :style="{top:topBgSite}"></image> -->
		<!-- 主体内容 -->
		<view class="">
			<view class="banner-wrap">
				<u-swiper :list="bannerList" bgColor="" loading :height="280" imgMode="scaleToFill"></u-swiper>
			</view> 
			<!-- 任务统计 -->
			<view class="u-p-t-34 u-p-l-22 u-p-r-28" style="background: #F8F9FC;">
				<u-section title="任务统计" sub-title="" font-size='32' sub-color="#999999" :show-line="false"
					:right="false">
				</u-section>
				<view class="u-m-t-20 task-statis">
					<u-grid :col="2" :border="false" hover-class="none">
						<block v-for="(item,index) in taskStatisMenuList" :key="index">
							<u-grid-item v-if="item.isPer" :style="{background:item.backgroundColor}"
								style="width: 48.5%;border-radius: 10rpx;" :class="[(index+1)%2!=0?'u-m-r-20':'']"
								class="u-m-b-20">
								<view class="u-p-l-32 u-p-r-24 u-flex u-row-between u-rela" style="width: 100%;">
									<view class="grid-text">
										<view class="u-font-34" style="font-weight: bold;">
											{{item.name}}
										</view>
										<view class="u-m-t-22"
											style="color: #333333;opacity: .7;font-weight: 500;word-break: break-all;">
											<text class="u-font-40 u-m-r-10">{{item.number || 0}}</text>
											<text class="u-font-32">条</text>
										</view>
									</view>
									<u-icon :name="item.icon" :size="item.size" class="u-abso" style="right: 24rpx;">
									</u-icon>
								</view>
							</u-grid-item>
						</block>
					</u-grid>
				</view>
			</view>
			<!-- 任务统计 END -->
			<!-- 菜单项 -->
			<view class="u-p-t-34 u-p-l-22 u-p-r-28 u-p-b-20" style="background: #F8F9FC;">
				<u-section title="快捷菜单" sub-title="" font-size='32' sub-color="#999999" :show-line="false"
					:right="false">
				</u-section>
			</view>
			<view class="menu-wrap">
				<u-grid :border="false" :col="4">
					<block v-for="(item,index) in menuList" :key="index">
						<u-grid-item @click="gridClick(index)" v-if="item.isPer">
							<u-icon :customStyle="{paddingTop:20+'rpx'}" :name="item.icon" :size="120"></u-icon>
							<text class="grid-text u-font-24">{{item.title}}</text>
						</u-grid-item>
					</block>
				</u-grid>
			</view>
			<!-- 菜单项 END -->
			<!-- 最新待办 -->
			<view class="u-p-t-34 u-p-l-22 u-p-r-28 u-p-b-20" style="background: #F8F9FC;">
				<u-section title="最新待办" sub-title="查看更多" font-size='32' sub-color="#999999" :show-line="false"
					@click="gotoToDoPage">
				</u-section>
			</view>
			<!-- 最新待办 EDN -->
			<!-- 列表 -->
			<view class="todo-list">
				<view class="todo-item u-m-b-24" v-for="(item,index) in todoList" :key="index">
					<view class="" @click="$u.navTo({url:item.pageURL,params:{id:item.dataId}})"
						:key="item.dataId">
						<todoItem :item="item"></todoItem>
					</view>
				</view>
				<view class="empty-wrap" v-if="!todoList.length">
					<u-empty text="暂无数据" mode="list"></u-empty>
				</view>
			</view>
			<!-- 列表 END -->
		</view>
		<!-- 主体内容 END -->

		<!-- <u-loadmore :status="vuex_loadingStatus.status" v-show="todoList.length"
			:icon-type="vuex_loadingStatus.iconType" :load-text="vuex_loadingStatus.loadText" /> -->

		<!-- #ifdef APP-PLUS -->
		<!-- app端水印 -->
		<canvas v-if="showCanvas" class="watermarkCans" canvas-id="watermarkCanvas"></canvas>
		<!-- #endif -->

		<!-- 自定义tabbar -->
		<midButtonMenu></midButtonMenu>
		<tabBar :list="vuex_tabbar" :fixed="true" :placeholder="true" :mid-button="false" :safeAreaInsetBottom="true"
			:active-color="vuex_main_color" :inactive-color="vuex_defalut_color"></tabBar>
		<!-- 自定义tabbar END -->
	</view>
</template>

<script>
	import SM from '@/common/libs/SM.js';
	import watermark from '@/js_sdk/ly-watermark/commons/watermark.js';
	export default {
		mixins: [watermark],
		data() {
			return {
				// 水印内容，请以这个命名为准
				canvasText: ' ',
				bannerList: [{
					image: '/static/images/banner.png',
				}],
				topBgSite: 0,
				menuList: [
					// {
					// 	title: "任务发布",
					// 	icon: "/static/images/task-issue-icon.png",
					// 	path: "/pages/task/issueTask/issueTask",
					// 	isPer: this.$u.isPermissShow('taskPublish-list-done')
					// },
					{
						title: "网评任务",
						icon: "/static/images/wp-task-icon.png",
						path: "/pages/task/taskIssueTodo/taskIssueTodo",
						isPer: this.$u.isPermissShow('taskPublish-list-done')
					},
					{
						title: "任务办理",
						icon: "/static/images/task-todo-icon.png",
						path: "/pages/task/taskTodo/taskTodo",
						isPer: this.$u.isPermissShow('taskExecute-list-done')
					},
					{
						title: "制作任务",
						icon: "/static/images/task-make-icon.png",
						path: "/pages/taskMakingManagement/taskMaking/taskMaking",
						isPer: this.$u.isPermissShow('makePublish-list-done')
					}, {
						title: "成果上报",
						icon: "/static/images/results-report-icon.png",
						path: "/pages/taskMakingManagement/makingFeedback/makingFeedback",
						isPer: this.$u.isPermissShow('makeBack-list-done')
					},
					{
						title: "评分列表",
						icon: "/static/images/grade-icon.png",
						path: "/pages/taskMakingManagement/makingGrade/makingGrade",
						isPer: this.$u.isPermissShow('makeScore-list-done')
					},
					{
						title: "统计分析",
						icon: "/static/images/charts-icon.png",
						path: "/pages/statistics/index/index",
						isPer: this.$u.isPermissShow('mobile-statis-menu')
					}, {
						title: "管理中心",
						icon: "/static/images/admin-center-icon.png",
						path: "",
						isPer: this.$u.isPermissShow('mobile-statis-menu')
					}
				],
				taskStatisMenuList: [{
						name: "当前待办",
						number: 0,
						icon: "/static/images/statis-todo-icon.png",
						backgroundColor: "#F8ECED",
						size: 88,
						isPer: true,
						ajaxURI: "getHomepageNewData"
					},
					{
						name: "当前进行中",
						number: 0,
						icon: "/static/images/statis-doing-icon.png",
						backgroundColor: "#E8ECFB",
						size: 74,
						isPer: true,
						ajaxURI: "getHomeTodo"
					},
					{
						name: "累计办理",
						number: 0,
						icon: "/static/images/statis-accum-icon.png",
						backgroundColor: "#F9F2EA",
						size: 78,
						isPer: this.$u.isPermissShow('home-AllDoneBack'),
						ajaxURI: "getAllDoneBack"
					},
					{
						name: "本周办理",
						number: 0,
						icon: "/static/images/statis-weeks-icon.png",
						backgroundColor: "#DFF5EF",
						size: 86,
						isPer: this.$u.isPermissShow('home-CurWeekDoneBack'),
						ajaxURI: "getCurWeekDoneBack"
					},
					{
						name: "累计发布",
						number: 0,
						icon: "/static/images/statis-weeks-icon.png",
						backgroundColor: "#DFF5EF",
						size: 86,
						isPer: this.$u.isPermissShow('home-AllPublish'),
						ajaxURI: "getAllPublish"
					},
					{
						name: "本周发布",
						number: 0,
						icon: "/static/images/statis-weeks-icon.png",
						backgroundColor: "#DFF5EF",
						size: 86,
						isPer: this.$u.isPermissShow('home-CurWeekPublish'),
						ajaxURI: "getCurWeekPublish"
					}
				],
				todoList: [],

			};
		},
		async onLoad() {
			// await this.getPublicKey();
			// await this.userLogin();
			// if(this.vuex_token){
			// 	uni.startPullDownRefresh({})
			// 	this.getTaskManageList();
			// }

		},
		onShow() {
			if (this.vuex_token) {
				// uni.startPullDownRefresh({})
				this.getTaskManageList();
				this.getAllAjax();
				this.canvasText = this.vuex_user.fullName;
				uni.$emit('ly-show-watermark');
			}
		},
		onReady() {
			// this.$u.vuex("vuex_loadingStatus.status", "loading");
			let view = uni.createSelectorQuery().in(this).select(".cutoms-navbar");
			view.boundingClientRect(data => {
				// console.log("得到布局位置信息" + JSON.stringify(data));
				// console.log("节点离页面顶部的距离为" + data.top);
				this.topBgSite = !data ? 0 : (data.top + data.height) + 'px';
			}).exec();
		},
		// 注意一定要在mounted中调用！！否则可能会绘制无效（不同HbuilderX版本差异）
		mounted() {
			this.initWatermark(); // 可以在水印内容准备好后执行初始化
			this.getCarouselImage();
		},
		onPullDownRefresh() {
			// this.todoList = [];
			this.getAllAjax();
			this.getTaskManageList();
		},
		methods: {
			gridClick(idx) {
				uni.navigateTo({
					url: this.menuList[idx].path
				})
			},
			gotoToDoPage() {
				uni.switchTab({
					url: "/pages/todo/todo"
				})
			},
			getAllAjax() {
				let statisAjaxArr = [];
				let statisIndexArr  = [];
				for (var i = 0; i < this.taskStatisMenuList.length; i++) {
					// 请求列表添加请求,保存有权限的菜单下标
					if(this.taskStatisMenuList[i].isPer){
						statisAjaxArr.push(this.getStatisNumber(this.taskStatisMenuList[i].ajaxURI));
						statisIndexArr.push(i);
					}
				}
				Promise.all(statisAjaxArr).then(res => {
					// console.log(res);
					// 回显数量
					res.forEach((el,idx)=>{
						this.taskStatisMenuList[statisIndexArr[idx]].number = res[idx];
					})
				})
			},
			getStatisNumber(ajaxUri) {
				return new Promise((resolve, reject) => {
					let params = {}
					if (ajaxUri === "getHomepageNewData") {
						params.page = 1;
						params.limit = 1;
						params.status = 0;
					}
					this.$u.api.statis[ajaxUri](params).then(res => {
						const {
							code,
							data,
							count
						} = res;
						if (!code) {
							resolve(ajaxUri === "getHomepageNewData" ? count : data)
						}
					})
				})

			},
			getTaskManageList() {
				let params = {
					status: 0,
					page: 1,
					limit: 2
				}
				this.$u.api.statis.getHomepageNewData(params).then(res => {
					uni.stopPullDownRefresh()
					const {
						code,
						data,
						count
					} = res;
					if (!code) {
						data.forEach(el => {
							// let o = this.vuex_taskType.find(e => {
							// 	// console.log(e)
							// 	return el.taskUrl.indexOf(e.domain) > -1
							// })
							// el.channelName = !o ? "未知" : o.name;
							el.status = "0";
							switch (el.dataType) {
								case "1":
									el.channelName = "网评任务发布";
									el.pageURL = "/pages/task/issueTask/issueTask";
									break;
								case "2":
									el.channelName = "网评任务反馈";
									el.pageURL = "/pages/task/taskDetail/taskDetail";
									break;
								case "3":
									el.channelName = "制作任务发布";
									el.pageURL = "/pages/taskMakingManagement/markingForm/markingForm";
									break;
								case "4":
									el.channelName = "制作任务反馈";
									el.pageURL = "/pages/taskMakingManagement/feedbackForm/feedbackForm";
									break;
							}
						})
						this.todoList = data;
						// this.todoList = [...this.todoList, ...d];
						// let totalPage = this.$u.getTotalPageCount(count,10);
						// if(totalPage == 1) this.$u.vuex("vuex_loadingStatus.status","nomore")
						// console.log(this.$u.getTotalPageCount(count,10))

					}
				}).catch(err => {
					uni.stopPullDownRefresh()
				})
			},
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
			getCarouselImage() {
				let config = this.$setting;
				let params = {
					isBlur: config.isEnableBlur
				}
				this.$u.api.task.getCarouselImage(params).then(res => {
					console.log(res)
					if (!res.code) {
						let result = res.data;
						
						result.forEach(el => {
							let ek = el.carouselImageFile;
							ek.forEach(em => {
								this.bannerList.push({
									image: config.baseURL+em.uploadUrl,  
								});
							})
						})
						
					} else {
						console.log('获取轮播图异常...');
					}
				})
			},
			userLogin() {
				let params = {
					userName: SM.SG_sm2Encrypt("wyj", this.vuex_publicKey),
					password: SM.SG_sm2Encrypt("1qaz@WSX", this.vuex_publicKey)
				}
				this.$u.api.login.loginSubmit(params).then(res => {
					console.log(res)
					if (!res.code) {
						this.$u.vuex("vuex_token", res.data);
						this.getTaskManageList();
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		background: #fff;

		.top-bg {
			width: 100%;
			height: 248rpx;
			position: fixed;
			top: 0;
			left: 0;
		}

		.banner-wrap {
			width: 702rpx;
			margin: 0 auto;
			box-shadow: 0px 0px 10rpx 4rpx rgba(0, 118, 246, 0.3);
			-webkit-box-shadow: 0px 0px 10rpx 4rpx rgba(0, 118, 246, 0.3);
			-moz-box-shadow: 0px 0px 10rpx 4rpx rgba(0, 118, 246, 0.3);
			border-radius: 4rpx;
		}

		// 统计区域
		.task-statis {
			.grid-text {
				width: 100%;
			}
		}

		.menu-wrap {
			color: #333333;
			font-size: 26rpx;
			font-family: PingFangSC;
			background: #fff;
			position: relative;
			z-index: 1;
		}

		.todo-list {
			position: relative;
			z-index: 2;
			background: #F8F9FC;

			.empty-wrap {
				background: $my-bg-color-white;
				height: 500rpx;
			}
		}



		/* 请注意这里一定要设置宽高 */
		.watermarkCans {
			width: 250rpx;
			height: 250rpx;
			position: absolute;
			z-index: -1;
		}
	}
</style>
