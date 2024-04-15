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
				<view class="task-item u-m-b-24" :key="item.backId">
					<view class="u-p-b-16 u-p-t-16 u-p-l-22 u-border-bottom u-flex u-row-between"
						@click="$u.navTo({url:'/pages/taskMakingManagement/gradeForm/gradeForm',params:{makeId:item.id,backId:item.backId}})">
						<view class="u-flex-1 u-line-1">
							{{item.title}}
						</view>
						<view class="backStatus">
							{{item.scoreFlag == 1?'已评分':'待评分'}}
							<!-- <u-icon :name="require('@/static/images/label-bg.png')" size="66"></u-icon> -->
						</view>
					</view>
					<view class="u-font-24 u-p-t-22 u-p-b-24 u-p-l-24 u-p-r-24 u-border-bottom"
						@click="$u.navTo({url:'/pages/taskMakingManagement/gradeForm/gradeForm',params:{makeId:item.id,backId:item.backId}})">
						<view class="u-flex u-m-b-22">
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" size="16" color="#2EB976"></u-icon>
							<view class="u-m-l-10">
								<text class="second-text">成果评分：</text>
								<text>{{item.score}}</text>
							</view>
						</view>
						<view class="u-flex u-m-b-22">
							<u-icon name="clock-fill" color="#BBBBC7"></u-icon>
							<view class="u-m-l-10">
								<text class="second-text">完成期限：</text>
								<text>{{item.endTime}}</text>
							</view>
						</view>
						<view class="u-m-b-14 u-flex">
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" size="16" color="#FAC018"></u-icon>
							<view class="u-m-l-10">
								{{item.backUnitName}} - {{item.backUserName}}
							</view>
						</view>
						<!-- <view class="u-flex u-m-b-14">
							<u-icon name="yk_yuanquan_fill" custom-prefix="custom-icon" size="16" color="#2EB976"></u-icon>
							<view class="u-m-l-10" style="word-break: break-all;">
								{{item.taskUrl}}
							</view>
						</view> -->
					</view>
					<!-- <view class="u-flex u-text-center u-p-t-18 u-p-b-16" @click="viewTaskCompleteList(index)">
						<view class="u-flex-6 u-font-24">
							<view class="u-font-32" style="font-weight: bold;color: #0076F6;">
								9999999
							</view>
							<view class="u-m-t-12">
								已完成
							</view>
						</view>
						<u-line color="#E1E1E1" direction='col' length="60" />
						<view class="u-flex-6 u-font-24">
							<view class="u-font-32" style="font-weight: bold;color: #CC0000;">
								9999999
							</view>
							<view class="u-m-t-12">
								未完成
							</view>
						</view>
					</view> -->
				</view>
				<u-gap height="20" :bg-color="gapBgColor" :key="index"></u-gap>
			</template>
			<u-empty text="暂无数据" mode="list" v-if="!taskList.length" marginTop="400"></u-empty>
			<u-loadmore :status="loading.status" v-show="taskList.length" :icon-type="loading.iconType"
				:load-text="loading.loadText" />
		</view>
		
		<!-- <u-popup v-model="completenessShow" mode="bottom"  height="700rpx" closeable border-radius="12">
			<view v-if="completenessShow">
				<view class="u-flex u-p-t-28 u-p-r-86 u-p-b-28 u-p-l-32 u-font-32 complete-header">
					<view class="u-line-1">【{{taskList[listIdx].reportRequireName}}】</view>
					<view class="u-flex-1 u-line-1">{{taskList[listIdx].title}}</view>
				</view>
				<view class="task-completess_list">
					<block v-for="(item,index) in 10" :key="index">
						<view class="u-border-bottom u-flex u-p-t-30 u-p-b-30" @click="navTo(id)">
							<view class="u-flex-6 u-p-r-20 u-line-1 u-font-32">国网北京市电力公司{{index}}</view>
							<view class="u-flex-3 u-font-28">已完成(999)</view>
							<view class="u-flex-3 u-font-28" style="color: #999;">未完成(999)</view>
						</view>
					</block>
				</view>
			</view>
		</u-popup> -->

	</view>
</template>

<script>
	export default {
		data() {
			return {
				tabsList: [{
					name: '待评分',
					scoreFlag: 0
				}, {
					name: '已评分',
					scoreFlag: 1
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
				// completenessShow:false,
				listIdx:0
			};
		},
		onLoad() {
			this.$u.uShowLoading();
			this.getMakeBackList();
		},
		onPullDownRefresh() {
			// this.todoList = [];
			this.loading.page = 1;
			this.loading.total = 0;
			this.loading.status = "loading";
			this.getMakeBackList();
		},
		onReachBottom() {
			if (this.loading.total == 1) {
				this.loading.status = "nomore";
				return false;
			}
			if (this.loading.total >= this.loading.page) {
				this.loading.status = "loading";
				this.$u.debounce(this.getMakeBackList, 800)
			}
		},
		methods: {
			// navTo(id){
			// 	this.$u.navTo({url:'/pages/task/taskCompletessDetail/taskCompletessDetail'});
			// 	 this.completenessShow = !this.completenessShow;
			// },
			// viewTaskCompleteList(idx){
			// 	this.completenessShow = !this.completenessShow;
			// 	this.listIdx = idx;
			// },
			tabsChange(e) {
				this.$u.uShowLoading();
				this.current = e;
				this.loading.page = 1;
				this.loading.total = 0;
				this.taskList = [];
				this.getMakeBackList();
			},
			getMakeBackList() {
				let params = {
					backStatus: 1,
					scoreFlag: this.tabsList[this.current].scoreFlag,
					page: this.loading.page,
					limit: this.loading.limit,
					taskUserId:this.vuex_user.id
				}
				this.$u.api.task.getMakeBackList(params).then(res => {
					const {
						code,
						data,
						count
					} = res;
					if (!code) {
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
		
		.task-completess_list{
			padding: 100rpx 24rpx 24rpx 24rpx;
		}
		.complete-header{
			font-weight: bolder;
			position: fixed;
			top: 0;
			left: 0;
			width: 100%;
			background: #fff;
			z-index: 2;
		}
	}
</style>
