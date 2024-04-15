<template>
	<view class="container">
		<!-- <u-navbar title="待办" :is-back="false" back-icon-color="#FFFFFF" title-size="40" title-color="#FFFFFF"
			:background="{background:vuex_main_color}">
		</u-navbar> -->
		<u-sticky :h5-nav-height="stickyHeight">
			<!-- 只能有一个根元素 -->
			<view class="sticky">
				<u-tabs :list="tabsList" :is-scroll="false" :current="current" @change="tabsChange"></u-tabs>
			</view>
		</u-sticky>
		<!-- 列表 -->
		<view class="todo-list">
			<u-gap height="20" :bg-color="gapBgColor"></u-gap>
			<view class="todo-item u-m-b-24" v-for="(item,index) in todoList" :key="index">
				<view class="" @click="$u.navTo({url:item.pageURL,params:{id:item.dataId}})">
					<todoItem :item="item" :key="item.id"></todoItem>
				</view>
				<u-gap height="20" :bg-color="gapBgColor"></u-gap>
			</view>
			<u-empty text="暂无数据" mode="list" v-if="!todoList.length" marginTop="400"></u-empty>
		</view>
		<u-loadmore :status="loading.status" v-show="todoList.length" :icon-type="loading.iconType"
			:load-text="loading.loadText" />
		<!-- 列表 END -->
		
		<midButtonMenu></midButtonMenu>
		<tabBar :list="vuex_tabbar" :fixed="true" :placeholder="true" :safeAreaInsetBottom="true"
			:active-color="vuex_main_color" :inactive-color="vuex_defalut_color"></tabBar>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				tabsList: [{
					name: '网评待办',
					opeStatus: "0"
				},
				{
					name: '制作待办',
					opeStatus: "1"
				},
				],
				current: 0,
				todoList: [],
				pageInfo: {
					page: 1,
					limit: 10,
					total: 0
				},
				gapBgColor: "rgb(244, 244, 244)",
				loading: {
					status: "loadmore",
					loadText: {
						loadmore: '轻轻上拉',
						loading: '努力加载中',
						nomore: '实在没有了'
					},
					iconType: 'flower',
				},
				stickyHeight: 44
			};
		},
		onLoad() {
			if (this.vuex_token) {
				this.$u.uShowLoading();
				this.getTaskManageList();
			}
		},
		onPullDownRefresh() {
			// this.todoList = [];
			this.pageInfo.page = 1;
			this.pageInfo.total = 0;
			this.loading.status = "loading";
			this.getTaskManageList();
		},
		onReachBottom() {
			if (this.pageInfo.total == 1) {
				this.loading.status = "nomore";
				return false;
			}
			if (this.pageInfo.total >= this.pageInfo.page) {
				this.loading.status = "loading";
				this.$u.debounce(this.getTaskManageList, 800)
			}
		},
		methods: {
			tabsChange(e) {
				this.current = e;
				this.pageInfo.page = 1;
				this.pageInfo.total = 0;
				this.loading.status = "loadmore";
				this.$u.uShowLoading();
				this.getTaskManageList();
			},
			getTaskManageList() {
				let params = {
					opeStatus: this.tabsList[this.current].opeStatus,
					page: this.pageInfo.page,
					limit: this.pageInfo.limit
				}
				this.$u.api.statis.getHomeMoreTodo(params).then(res => {
					uni.stopPullDownRefresh()
					const {
						code,
						data,
						count
					} = res;
					let keyArray = ["id", "title", "demandName", "demandCode", "createTime", "beginTime",
						"endTime", "shareChannelName", "shareChannelCode", "publishStatus"
					];
					if (!code) {
						data.forEach(el => {
							// let o = this.vuex_taskType.find(e => {
							// 	// console.log(e)
							// 	return el.taskUrl.indexOf(e.domain) > -1
							// })
							// el.channelName = !o ? "未知" : o.name;
							el.status = 0;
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
						if (this.pageInfo.page === 1) {
							this.todoList = data;
						} else {
							this.todoList = [...this.todoList, ...data];
						}
						this.pageInfo.total = this.$u.getTotalPageCount(count, this.pageInfo.limit);
						if (this.pageInfo.total == 1 || this.pageInfo.page == this.pageInfo.total) {
							this.loading.status = "nomore"
						} else {
							this.loading.status = "loadmore"
						};
						if (this.pageInfo.total > 1) ++this.pageInfo.page;
					}
				}).catch(err => {
					uni.stopPullDownRefresh()
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		.todo-item {
			/deep/ {
				.todo-item {
					margin-bottom: 0 !important;
				}
			}
		}
	}
</style>
