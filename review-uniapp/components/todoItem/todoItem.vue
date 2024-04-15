<template>
	<view>
		<view class="todo-item u-m-b-24">
			<view class="u-flex u-col-top u-border-bottom">
				<view class="todo-avatar">{{$u.stringIntercept(item.channelName,2,'begin')}}</view>
				<view class="u-m-l-22 u-flex-9 u-font-24">
					<view class="u-font-30 u-m-b-18" style="color: #000000;">{{item.title}}</view>
					<view class="u-flex u-m-b-24">
						<view class="u-m-r-16 task-desc-label">任务类型</view>
						<view>{{item.channelName}}</view>
					</view>
					<view class="u-flex u-m-b-24">
						<view class="u-m-r-16 task-desc-label">任务要求</view>
						<view>{{item.demandName}}</view>
					</view>
					<!-- <view class="u-flex u-col-top u-m-b-24">
						<view class="u-m-r-16 task-desc-label">任务简述</view>
						<view class="u-flex u-flex-wrap ">
							<view class="u-m-r-20">
								<text class="u-m-r-10 desc">点赞总数</text>
								<text class="u-font-32 ">99999</text>
							</view>
							<view class="u-m-r-20">
								<text class="u-m-r-10 desc">转发总数</text>
								<text class="u-font-32">999999</text>
							</view>
							<view>
								<text class="u-m-r-10 desc">评论总数</text>
								<text class="u-font-32">999999</text>
							</view>
						</view>
					</view> -->
					<view class="u-flex u-m-b-24">
						<view class="u-m-r-16 task-desc-label">任务时间</view>
						<view>{{item.dataTime}}</view>
					</view>
				</view>
			</view>
			<view class="u-flex u-p-t-26 u-p-b-4 u-row-between u-p-l-126" @click="viewDoneSituation" @click.stop>
				<view class="create-time">{{item.createTime}}</view>
				<view class="">{{item.status ==='1'?'已办':'待办'}}</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: "todoItem",
		props: {
			item: {
				type: Object,
				default () {
					return {}
				}
			}
		},
		data() {
			return {

			};
		},
		methods: {
			viewDoneSituation() {
				// 查看发布任务完成情况
				if (this.item.publishStatus != 1) return false;
				this.$u.navTo({
					url: '/pages/task/taskCompletessDetail/taskCompletessDetail',
					params: {
						id: this.item.id,
						demandName:encodeURIComponent(this.item.demandName),
						title:encodeURIComponent(this.item.title),
						type:"task"
					}
				})
			}
		}
	}
</script>

<style lang="scss">
	$color-3FC4FE:#3FC4FE;

	.todo-item {
		padding: 22rpx 30rpx 20rpx 16rpx;
		color: #333;
		background: $my-bg-color-white;

		.todo-avatar {
			width: 88rpx;
			height: 88rpx;
			border-radius: 50%;
			background: $color-3FC4FE;
			text-align: center;
			line-height: 88rpx;
			color: $my-bg-color-white;
		}

		.task-desc-label {
			min-width: 100rpx;
			color: $my-size-level-three-color;
		}

		.desc~text {
			color: $u-primary;
			font-weight: bolder;
		}

		.create-time {
			color: $my-size-level-three-color;
		}

		.create-time~view {
			color: $u-primary;
		}
	}
</style>
