<template>
	<view class="container u-p-24">
		<view class="task-charts">
			<view class="title u-font-30 u-border-bottom u-p-l-26">
				任务情况
			</view>
			<view class="pie-charts">
				<customRingCharts class="" />
			</view>
		</view>
		<view class="task-charts">
			<view class="title u-font-30 u-border-bottom u-p-l-26">
				任务总量
			</view>
			<view class="bar-charts u-p-b-24">
				<customBarCharts class="" />
			</view>
		</view>
		<view class="task-charts">
			<view class="title u-font-30 u-border-bottom u-p-l-26">
				各单位任务统计
			</view>
			<view class="mix-charts u-p-b-24">
				<customMixCharts class="" />
			</view>
		</view>
		<!-- <view class="task-charts">
			<view class="title u-font-30 u-border-bottom u-p-l-26">
				热门传播
			</view>
			<view class="u-p-b-26 u-p-r-28 u-p-l-20 u-p-t-16">
				<view class="u-flex" v-for="item in 10" :key="item">
					<view class="ranking-num u-m-r-16" :style="{color:item ==1?'#FC4F50':item ==2?'#FE793F':item ==3?'#5FA9F8':''}">
						{{item}}
					</view>
					<view class="u-line-1 u-flex-10 u-font-26">
						题标题测测试文本测试标题标题标标题... 标题标题测试文本测试标题标题标标标测 标题标题测测试文本测试标题标题标标题... 标题标题测测试文本测
					</view>
					<view class="u-flex-1 u-flex u-m-l-42">
						<u-icon name="huo" :color="vuex_main_color" size="26" custom-prefix="custom-icon"></u-icon>
						<text class="u-font-26 u-m-l-6" style="color: #333;">100</text>	
					</view>
				</view>
			</view>
		</view> -->
		<view class="task-charts">
			<view class="title u-font-30 u-border-bottom u-p-l-26">
				积分排名
			</view>
			<view class="u-p-b-26 u-p-r-28 u-p-l-20 u-p-t-16">
				<view class="u-flex" v-for="(item,index) in integralRankingList" :key="index">
					<view class="ranking-num u-m-r-16"
						:style="{color:(index+1) ==1?'#FC4F50':(index+1) ==2?'#FE793F':(index+1) ==3?'#5FA9F8':''}">
						{{(index+1)}}
					</view>
					<view class="u-m-r-32 u-line-1 user-name u-font-26">
						{{item.name}}
					</view>
					<view class="u-line-1 u-flex-10 u-font-26">
						{{item.commpany}}
					</view>
					<view class="u-flex u-m-l-42">
						<view class="u-font-22" style="color: #BBC7C2;">
							积分数：
						</view>
						<text class="u-font-26 u-m-l-6"
							:style="{color:(index+1) ==1?'#FC4F50':(index+1) ==2?'#FE793F':(index+1) ==3?'#5FA9F8':'#1C9399'}">{{item.integral}}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				integralRankingList: [{
					name: "李雷",
					commpany: "国网北京市电力公司",
					integral: "1023"
				}, {
					name: "林丽丽",
					commpany: "国网北京市电力公司",
					integral: "999"
				}, {
					name: "曹飞",
					commpany: "国网天津市电力公司",
					integral: "888"
				}, {
					name: "刘蓓",
					commpany: "国网山西省电力公司",
					integral: "712"
				}, {
					name: "关雨",
					commpany: "国网上海市电力公司",
					integral: "698"
				}, {
					name: "张一飞",
					commpany: "国网江苏省电力公司",
					integral: "666"
				}, {
					name: "马杰",
					commpany: "国网浙江省电力公司",
					integral: "634"
				}, {
					name: "韩梅梅",
					commpany: "国网安徽省电力公司",
					integral: "598"
				}, {
					name: "黄小红",
					commpany: "国网福建省电力有限公司",
					integral: "576"
				}, {
					name: "周明明",
					commpany: "国网黑龙江省电力有限公司",
					integral: "542"
				},],
			};
		},
		onLoad() {
			// this.getRwqkGroupByExecuteStatus();
			// this.getRwzlGroupByDemand();
			// this.getUnitStatisList();
		},
		methods:{
			getRwqkGroupByExecuteStatus(){
				this.$u.api.statis.getRwqkGroupByExecuteStatus().then(res=>{
					
				})
			},
			getRwzlGroupByDemand(){
				this.$u.api.statis.getRwzlGroupByDemand().then(res=>{
					
				})
			},
			getUnitStatisList(){
				this.$u.api.statis.getUnitStatisList({page:1,limit:999}).then(res=>{
					
				})
			},
		}
	}
</script>

<style lang="scss" scoped>
	page,
	.container {
		background: #F2F3F5;

		.task-charts {
			width: 100%;
			margin: 0 auto;
			background: $my-bg-color-white;
			border-radius: 8rpx;
			margin-bottom: 24rpx;
			color: #2A2A2A;

			.title {
				line-height: 80rpx;
				font-weight: bold;
			}

			.pie-charts {
				width: 100%;
				height: 348rpx;
			}

			.bar-charts {
				height: 318rpx;
			}

			.mix-charts {
				height: 418rpx;
			}

			.ranking-num {
				font-size: 28rpx;
				font-family: YouSheBiaoTiHei;
				font-weight: bold;
				color: #1C9399;
				line-height: 48rpx;
				width: 32rpx;
			}

			.user-name {
				width: 80rpx;
				max-width: 80rpx;
			}
		}


	}
</style>
