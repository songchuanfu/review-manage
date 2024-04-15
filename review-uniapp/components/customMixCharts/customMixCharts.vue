<template>
	<view class="charts-box">
		<qiun-data-charts type="mix" :opts="opts" :chartData="chartData" :onzoom="true" :ontouch="true" />
	</view>
</template>

<script>
	export default {
		name: "customMixCharts",
		data() {
			return {
				chartData: {},
				//您可以通过修改 config-ucharts.js 文件中下标为 ['mix'] 的节点来配置全局默认参数，如都是默认参数，此处可以不传 opts 。实际应用过程中 opts 只需传入与全局默认参数中不一致的【某一个属性】即可实现同类型的图表显示不同的样式，达到页面简洁的需求。
				opts: {
					color: ["#1890FF", "#91CB74", "#FAC858", "#EE6666", "#73C0DE", "#3CA272", "#FC8452", "#9A60B4",
						"#ea7ccc"
					],
					padding: [15, 15, 0, 15],
					enableScroll:true,
					legend: {},
					dataLabel:false,
					xAxis: {
						disableGrid: true,
						itemCount:10,
						labelCount:5
					},
					yAxis: {
						disabled: false,
						disableGrid: false,
						splitNumber: 5,
						gridType: "dash",
						dashLength: 4,
						gridColor: "#CCCCCC",
						padding: 10,
						showTitle: true,
						data: [{
								position: "right",
								title: "完成率(%)",
								textAlign: "left"
							},{
								position: "left",
								title: "数量(个)"
							},
						]
					},
					extra: {
						mix: {
							column: {
								width: 20
							}
						}
					},
				}
			};
		},	
		created() {
			this.getServerData();
		},
		methods: {
			getServerData() {
				this.$u.api.statis.getUnitStatisList({page:1,limit:999}).then(result=>{
					const {code,data} = result;
					if(!code){
						//模拟服务器返回数据，如果数据格式和标准格式不同，需自行按下面的格式拼接
						let categories = [];
						let seriesOne =[];
						let seriesTwo =[];
						data.forEach(el=>{
							categories.push(el.unitName);
							seriesOne.push(el.taskNum);
							seriesTwo.push(el.taskDoneRate);
						})
						let res = {
							categories: categories,
							series: [
								{
									name: "发布量",
									index: 1,
									type: "column",
									"color": "#7482FB",
									data: seriesOne,
									format:"unitStatisColumn"
								},
								{
									name: "完成率",
									type: "line",
									color: "#FF8A64",
									addPoint:true,
									// legendShape:"circle",
									data: seriesTwo,
									format:"unitStatisLine"
								},
							],
						};
						this.chartData = JSON.parse(JSON.stringify(res));
					}
				})
			},
		}
	};
</script>

<style scoped lang="scss">
	/* 请根据实际需求修改父元素尺寸，组件自动识别宽高 */
	.charts-box {
		width: 100%;
		height: 100%;
	}
</style>
