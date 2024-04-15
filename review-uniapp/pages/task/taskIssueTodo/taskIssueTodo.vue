<template>
	<view class="container">
		<u-sticky>
			<!-- 只能有一个根元素 -->
			<view class="sticky">
				<u-tabs :list="tabsList" :is-scroll="false" :current="current" @change="tabsChange"></u-tabs>
			</view>
		</u-sticky>
		<view class="task-list">
			<u-gap height="20" :bg-color="gapBgColor"></u-gap>
			<template v-for="(item,index) in taskList">
				<view class="task-item u-m-b-24" :key="item.id">
					<view class="u-p-b-16 u-p-t-16 u-p-l-22 u-border-bottom u-flex u-row-between"
						@click="$u.navTo({url:'/pages/task/issueTask/issueTask',params:{id:item.id}})">
						<view class="u-flex-1 u-line-1">
							{{item.title}}
						</view>
						<view class="backStatus">
							{{item.publishStatus == 1?'已办理':'未办理'}}
							<!-- <u-icon :name="require('@/static/images/label-bg.png')" size="66"></u-icon> -->
						</view>
					</view>
					<view class="u-font-24 u-p-t-22 u-p-b-24 u-p-l-24 u-p-r-24 u-border-bottom"
						@click="$u.navTo({url:'/pages/task/issueTask/issueTask',params:{id:item.id}})">
						<view class="u-flex u-m-b-22">
							<u-icon name="clock-fill" color="#BBBBC7"></u-icon>
							<view class="u-m-l-10">
								<text class="second-text">完成期限：</text>
								<text>{{item.endTime}}</text>
								<!-- {{item.beginTime}} ~ {{item.endTime}} -->
							</view>
						</view>
						<view class="u-m-b-14 u-flex">
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" color="#FAC018"></u-icon>
							<view class="u-m-l-10">
								<text class="second-text">任务类型：</text>
								<text>{{item.demandName}}</text>
							</view>
						</view>
						<view class="u-m-b-14 u-flex" >
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" color="#FAC018"></u-icon>
							<view class="u-m-l-10 u-flex" style="width: 100%;">
								<text class="second-text">分享渠道：</text>
								<view class="u-line-1" style="width: 77%;">{{item.shareChannelName}}</view>
							</view>
						</view>
						<view class="u-flex" v-if="item.publishStatus ==1">
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" color="#2EB976"></u-icon>
							<view class="u-flex u-flex-wrap">
								<block v-for="(item,index) in item.taskDemand" :key="index">
									<view class="u-flex u-m-l-10">
										<view class="">
											{{item.name}}总数
										</view>
										<view class="u-font-32 u-m-l-10" style="color:#0076F6;">
											{{item.value}}
										</view>
									</view>
								</block>
							</view>
						</view>
					</view>
					<view class="u-flex u-text-center u-p-t-18 u-p-b-16" @click="viewTaskCompleteList(index)" v-if="item.publishStatus ==1">
						<view class="u-flex-6 u-font-24">
							<view class="u-font-32" style="font-weight: bold;color: #0076F6;">
								{{item.doneNum || 0}}
							</view>
							<view class="u-m-t-12">
								已完成
							</view>
						</view>
						<u-line color="#E1E1E1" direction='col' length="60" />
						<view class="u-flex-6 u-font-24">
							<view class="u-font-32" style="font-weight: bold;color: #CC0000;">
								{{item.todoNum ||0 }}
							</view>
							<view class="u-m-t-12">
								未完成
							</view>
						</view>
					</view>
				</view>
				<u-gap height="20" :bg-color="gapBgColor" :key="index"></u-gap>
			</template>
			<u-empty text="暂无数据" mode="list" v-if="!taskList.length" marginTop="400"></u-empty>
			<u-loadmore :status="loading.status" v-show="taskList.length" :icon-type="loading.iconType"
				:load-text="loading.loadText" />
		</view>

		<u-popup v-model="completenessShow" mode="bottom" height="700rpx" closeable border-radius="12">
			<view v-if="completenessShow">
				<view class="u-flex u-p-t-28 u-p-r-86 u-p-b-28 u-p-l-32 u-font-32 complete-header">
					<view class="u-line-1">【{{taskList[listIdx].demandName}}】</view>
					<view class="u-flex-1 u-line-1">{{taskList[listIdx].title}}</view>
				</view>
				<view class="task-completess_list">
					<scroll-view scroll-y="true" style="height: 560rpx;" @scrolltolower="getUnitStatisListOnReachBottom">
						<view>
							<block v-for="(item,index) in statisUnitList" :key="index">
								<view class="u-border-bottom u-flex u-p-t-30 u-p-b-30" @click="navTo({id:taskList[listIdx].id,unitId:item.unitId})">
									<view class="u-flex-6 u-p-r-20 u-line-1 u-font-32">{{item.unitName}}</view>
									<view class="u-flex-3 u-font-28">已完成({{item.taskPersonNum||0}})</view>
									<view class="u-flex-3 u-font-28" style="color: #999;">未完成({{item.taskPersonNoNum||0}})</view>
								</view>
							</block>
						</view>
						<u-empty text="暂无数据" mode="list" v-if="!statisUnitList.length" marginTop="400"></u-empty>
						<u-loadmore :status="unitLoading.status" v-show="statisUnitList.length" :icon-type="unitLoading.iconType"
							:load-text="unitLoading.loadText" />
					</scroll-view>
				</view>
			</view>
		</u-popup>
		
		<!-- 创建按钮 -->
		<view class="add-btn u-flex u-row-center"
			@click="$u.navTo({url:'/pages/task/issueTask/issueTask'})" v-if="$u.isPermissShow('taskPublish-list-done') && !tabsList[current].publishStatus">
			<u-icon name="plus" size="50" color="#fff"></u-icon>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				tabsList: [{
					name: '待办',
					publishStatus: 0
				}, {
					name: '已办',
					publishStatus: 1
				}],
				current: 0,
				taskList: [],
				gapBgColor: "rgb(244, 244, 244)",
				loading: {
					page: 1,
					limit: 10,
					total: 0,
					status: "loadmore",
					loadText: {
						loadmore: '轻轻上拉',
						loading: '努力加载中',
						nomore: '实在没有了'
					},
					iconType: 'flower',
				},
				taskDemand: [{
					label: "转发",
					key: "transmitNum"
				}, {
					label: "评论",
					key: "commentNum"
				}, {
					label: "分享",
					key: "shareNum"
				}, {
					label: "点赞",
					key: "likeNum"
				}],
				completenessShow: false,
				listIdx: 0,
				statisUnitList:[],
				unitLoading:{
					page:1,
					total:0,
					status: "loadmore",
					loadText: {
						loadmore: '轻轻上拉',
						loading: '努力加载中',
						nomore: '实在没有了'
					},
					iconType: 'flower',
				}
			};
		},
		onLoad() {
			this.$u.uShowLoading();
			this.getTaskManageList();
		},
		onPullDownRefresh() {
			// this.todoList = [];
			this.loading.page = 1;
			this.loading.total = 0;
			this.loading.status = "loading";
			this.getTaskManageList();
		},
		onReachBottom() {
			if (this.loading.total == 1) {
				this.loading.status = "nomore";
				return false;
			}
			if (this.loading.total >= this.loading.page) {
				this.loading.status = "loading";
				this.$u.debounce(this.getTaskManageList, 800)
			}
		},
		methods: {
			navTo(e) {
				this.$u.navTo({
					url: '/pages/task/taskCompletessDetail/taskCompletessDetail',
					params: {
						demandName: encodeURIComponent(this.taskList[this.listIdx].demandName),
						title: encodeURIComponent(this.taskList[this.listIdx].title),
						type: "task",
						id: e.id,
						unitId:e.unitId
					}
				});
				this.completenessShow = !this.completenessShow;
			},
			viewTaskCompleteList(idx) {
				this.listIdx = idx;
				this.$u.uShowLoading();
				this.statisUnitList = [];
				this.unitLoading.page = 1;
				this.unitLoading.status = "loadmore";
				this.getUnitStatisList();
			},
			tabsChange(e) {
				this.$u.uShowLoading();
				this.current = e;
				this.loading.page = 1;
				this.loading.total = 0;
				this.taskList = [];
				this.getTaskManageList();
			},
			getTaskManageList() {
				let params = {
					publishStatus: this.tabsList[this.current].publishStatus,
					page: this.loading.page,
					limit: this.loading.limit
				}
				this.$u.api.task.getTaskManageList(params).then(res => {
					const {
						code,
						data,
						count
					} = res;
					if (!code) {
						if(!!data.length && this.tabsList[this.current].publishStatus == 1){
							data.forEach(el=>{
								this.getBackCountByTaskId(el.id);
								this.getRwzlGroupByDemand(el.id);
							})
						}
						if (this.loading.page === 1) {
							this.taskList = data;
						} else {
							this.taskList = [...this.taskList, ...data];
						}
						this.loading.total = this.$u.getTotalPageCount(count, this.loading.limit);
						if (this.loading.total == 1 || this.loading.page == this.loading.total) {
							this.loading.status = "nomore"
						} else {
							this.loading.status = "loadmore"
						};
						if (this.loading.total > 1) ++this.loading.page;
					}

				})
			},
			getBackCountByTaskId(taskId){
				this.$u.api.statis.getBackCountByTaskId({taskId}).then(res=>{
					const {code,data} = res;
					if(!code && data){
						this.taskList.forEach(el=>{
							if(taskId == el.id){
								el.doneNum = data.doneNum;
								el.todoNum = data.todoNum;
							}
						})
						this.$forceUpdate()
					}
				})
			},
			getRwzlGroupByDemand(taskId){
				this.$u.api.statis.getRwzlGroupByDemand({taskId}).then(res=>{
					const {code,data} = res;
					if(!code && data){
						this.taskList.forEach(el=>{
							if(taskId == el.id){
								el.taskDemand = data;
							}
						})
						this.$forceUpdate()
					}
				})
			},
			getUnitStatisListOnReachBottom(){
				// this.$u.uShowLoading();
				if (this.unitLoading.total == 1) {
					this.unitLoading.status = "nomore";
					return false;
				}
				if (this.unitLoading.total >= this.unitLoading.page) {
					this.unitLoading.status = "loading";
					this.$u.debounce(this.getUnitStatisList, 800)
				}
			},
			getUnitStatisList(){
				let params = {
					taskId:this.taskList[this.listIdx].id,
					limit:10,
					page:this.unitLoading.page
				}
				this.$u.api.statis.getUnitStatisList(params).then(res=>{
					const {code,data,count} = res;
					if(!code && data){
						this.completenessShow = true;
						this.unitLoading.total = this.$u.getTotalPageCount(count,params.limit);
						if (this.unitLoading.total == 1 || this.unitLoading.page == this.unitLoading.total) {
							this.unitLoading.status = "nomore"
						} else {
							this.unitLoading.status = "loadmore"
						};
						if (this.unitLoading.total > 1) ++this.unitLoading.page;
						this.statisUnitList = [...this.statisUnitList,...data];
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	page,
	.container {
		background: #F2F3F5;
		height: calc(100% - 88rpx);

		.task-list {
			min-height: 100%;

			.task-item {
				width: 93.6%;
				background: #fff;
				margin: 0 auto;
				border-radius: 8rpx;
				box-shadow: 0px 3rpx 8rpx 0px rgba(0, 0, 0, 0.05);

				.backStatus {
					background: url(@/static/images/label-bg.png);
					background-size: 100% 100%;
					color: #fff;
					font-size: 24rpx;
					padding: 8rpx 8rpx 8rpx 26rpx;
				}
			}
		}

		.task-completess_list {
			height: 100%;
			padding: 100rpx 24rpx 24rpx 24rpx;
		}

		.complete-header {
			font-weight: bolder;
			position: fixed;
			top: 0;
			left: 0;
			width: 100%;
			background: #fff;
			z-index: 2;
		}
		.add-btn {
			width: 100rpx;
			height: 100rpx;
			border-radius: 50%;
			background: $u-primary;
			position: fixed;
			right: 30rpx;
			bottom: 200rpx;
			z-index: 9;
			box-shadow: 0px 0px 6rpx 0px rgba(0, 0, 0, 0.58);
			-webkit-box-shadow: 0px 0px 6rpx 0px rgba(0, 0, 0, 0.58);
			-moz-box-shadow: 0px 0px 6rpx 0px rgba(0, 0, 0, 0.58);
		}
	}
</style>
