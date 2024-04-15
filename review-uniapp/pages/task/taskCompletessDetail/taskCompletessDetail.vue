<template>
	<view class="container">
		<u-gap height="24" bg-color="#F2F3F5"></u-gap>
		<view class="task-title">
			<u-section :title="`【${demandName}】${title}`" font-size="32" :right="false" :line-color='vuex_main_color'>
			</u-section>
		</view>
		<u-gap height="24" bg-color="#F2F3F5"></u-gap>
		<u-sticky>
			<!-- 只能有一个根元素 -->
			<view class="sticky u-border-bottom">
				<u-tabs :list="tabsList" :is-scroll="false" :current="tabsCur" @change="tabsChange" bar-width="148" bar-height="6" :bar-style="{borderRadius:0}"></u-tabs>
			</view>
		</u-sticky>
		<!-- <u-gap height="18" bg-color="#F2F3F5"></u-gap> -->

		<view class="list">
			<view class="item u-flex" v-for="(item,index) in list" :key="item.id" @click="navTo(index)">
				<view class="item-avatar">{{$u.stringIntercept(item.userName,2)}}</view>
				<view class="u-m-l-28 u-border-bottom u-p-b-22" style="width: 84%;">
					<view class="u-flex u-m-b-12 u-row-between u-col-top">
						<view class="u-font-32 user-name" style="">{{item.userName}}</view>
						<view class="u-font-28">{{item.createTime}}</view>
					</view>
					<view class="u-font-28 u-flex u-row-between">
						<view class="">
							{{item.unitName}}
						</view>
						<view class="" v-if="item.backStatus==1" style="color: #F5AA00;">
							评分：{{item.score}}
						</view>
					</view>
				</view>
			</view>
			<u-empty text="暂无数据" mode="list" v-if="!list.length" marginTop="400"></u-empty>
		</view>
		<u-loadmore :status="loading.status" v-show="list.length" :icon-type="loading.iconType"
			:load-text="loading.loadText" class="u-m-b-20" />
	</view>
</template>

<script>
	export default {
		data() {
			return {
				title:"",
				demandName:"",
				id:"",
				type:"",
				unitId:"",
				list:[],
				tabsList:[{
					name:"已完成(0)",
					label:"已完成",
					value:1
				},{
					name:"未完成(0)",
					label:"未完成",
					value:0
				}],
				tabsCur:0,
				loading:{
					page:1,
					limit:10,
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
		async onLoad(options) {
			this.title = decodeURIComponent(options.title);
			this.demandName = decodeURIComponent(options.demandName);
			this.id = decodeURIComponent(options.id);
			this.unitId = options.unitId;
			this.type =options.type;
			this.uri = this.type =="task"?"taskBack/selectByTaskId":"makeBack/selectByMakeId";
			this.$u.uShowLoading();
			await this.getList();
			this.getTotal();
		},
		onReachBottom() {
			if (this.loading.total == 1) {
				this.loading.status = "nomore";
				return false;
			}
			if (this.loading.total >= this.loading.page) {
				this.loading.status = "loading";
				this.$u.debounce(this.getList, 800)
			}
		},
		methods:{
			navTo(idx){
				this.$u.navTo({
					url: '/pages/taskMakingManagement/gradeForm/gradeForm',
					params:{
						type:this.type,
						makeId:this.id,
						backId:this.list[idx].id,
						taskId:this.id
					}
				})
			},
			async tabsChange(e){
				this.tabsCur = e;
				this.$u.uShowLoading();
				this.loading.page = 1;
				this.loading.total = 0;
				await this.getList();
				this.getTotal();
			},
			getList(){
				// 获取列表
				let params = {
					backStatus:this.tabsList[this.tabsCur].value,
					page:this.loading.page,
					limit:this.loading.limit,
					unitId:this.unitId
				};
				this.type =="task"?params.taskid = this.id:params.makeId = this.id;
				if(!params.unitId)delete params.unitId;
				this.$u.api.task.getPublishTaskDoneSituation(params,this.uri).then(res=>{
					const {code,data,count} = res;
					if(!code){
						if(this.loading.page == 1){
							this.list = []
						}
						this.loading.total = this.$u.getTotalPageCount(count, this.loading.limit);
						if (this.loading.total > 1) ++this.loading.page;
						this.list = [...this.list,...data];
						if (this.loading.total == 1 || this.loading.page == this.loading.total) {
							this.loading.status = "nomore"
						} else {
							this.loading.status = "loadmore"
						};
					}
				})
			},
			getTotal(){
				// 获取已完成，未完成数量
				for(let i=0;i<=1;i++){
					let params = {
						backStatus:this.tabsList[i].value,
						page:1,
						limit:1,
						unitId:this.unitId
					};
					this.type =="task"?params.taskid = this.id:params.makeId = this.id;
					if(!params.unitId)delete params.unitId;
					this.$u.api.task.getPublishTaskDoneSituation(params,this.uri).then(res=>{
						const {code,count} = res;
						if(!code){
							this.tabsList[i].name = this.tabsList[i].label+`(${count})`
						}
					})
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	page {
		height: 100%;
	}

	.container {
		// background: #F2F3F5;
		background: #fff;
		height: 100%;

		.task-title {
			padding:29rpx 24rpx;
			background: $my-bg-color-white;
		}
		
		.list{
			background-color: $my-bg-color-white;
			.item{
				padding: 18rpx 24rpx;
				color: $my-size-level-three-color;
				.item-avatar{
					width: 80rpx;
					height: 80rpx;
					background: $my-main-color-blue;
					border-radius: 50%;
					text-align: center;
					line-height: 80rpx;
					color: $my-bg-color-white;
				}
				.user-name{
					color: #333333;max-width: 57%;
					word-break: break-all;
					white-space: pre-wrap;
				}
			}
		}
	}
</style>
