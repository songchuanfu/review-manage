<template>
	<view class="charts-box">
		<qiun-data-charts type="bar" :opts="opts" :chartData="chartData"/>
	</view>
</template>

<script>
	export default {
		name: "customBarCharts",
		data() {
			return {
				chartData:{},
				opts: {
					legend:{
						show:false
					},
					xAxis:{
						gridType:"dash",
						gridColor:"#EEEEEEE",//#EEEEEEE
						disabled:true
					},
					extra:{
						bar:{
							width:18,
							barBorderRadius:[2,2,2,2]
						},
					}
				}
			};
		},
		created() {
			this.getServerData();
		},
		methods: {
			getServerData() {
				this.$u.api.statis.getRwzlGroupByDemand().then(r=>{
					const {code,data} = r;
					if(!code){
						//服务器返回数据，如果数据格式和标准格式不同，需自行按下面的格式拼接;
						let chartsData = data;
						console.log(chartsData)
						let res = {
							categories: ["转发", "点赞", "评论", "分享"],
							series: [{
									name: "",
									data: [{
										value:chartsData[3].value,
										color:"#4C71F9"
									}, {
										value:chartsData[0].value,
										color:"#3E96F6"
									}, {
										value:chartsData[2].value,
										color:"#16C6B0"
									}, {
										value:chartsData[1].value,
										color:"#F3B933"
									},]
								},
							]
						};
						this.chartData = JSON.parse(JSON.stringify(res));
					}
				})
			},
		}
	}
</script>

<style lang="scss" scoped>
	/* 请根据实际需求修改父元素尺寸，组件自动识别宽高 */
	.charts-box {
		width: 100%;
		height: 100%;
	}
</style>
