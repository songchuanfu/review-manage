<template>
	<view class="charts-box">
		<qiun-data-charts type="ring" :opts="opts" :chartData="chartData" />
	</view>
</template>

<script>
	export default {
		name: "customPieCharts",
		data() {
			return {
				chartData: {},
				//您可以通过修改 config-ucharts.js 文件中下标为 ['pie'] 的节点来配置全局默认参数，如都是默认参数，此处可以不传 opts 。实际应用过程中 opts 只需传入与全局默认参数中不一致的【某一个属性】即可实现同类型的图表显示不同的样式，达到页面简洁的需求。
				opts: {
					color: ["#7482FB", "#3E96F6", "#16C6B0"],
					title: {
						name: ""
					},
					subtitle: {
						name: ""
					},
					padding: [20, 55, 25, 10],
					fontSize: 10,
					extra: {
						ring: {
							ringWidth: 25,
							offsetAngle: -80,
							customRadius: 40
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
				this.$u.api.statis.getRwqkGroupByExecuteStatus().then(result => {
					//模拟服务器返回数据，如果数据格式和标准格式不同，需自行按下面的格式拼接
					const {
						code,
						data
					} = result;
					if (!code) {
						let seriesData = [];
						data.forEach(el => {
							switch (el.executeStatus) {
								case "0":
									seriesData.push({
										"name": "待办任务",
										"value": el.rwqkNum,
										"labelText": `待办:${el.rwqkRate}`,
										"legendText": `待办任务 ${el.rwqkNum}（个）`
									})
									break;
								case "1":
									seriesData.push({
										"name": "已办任务",
										"value": el.rwqkNum,
										"labelText": `已办:${el.rwqkRate}`,
										"legendText": `已办任务 ${el.rwqkNum}（个）`
									})
									break;
								case "2":
									seriesData.push({
										"name": "办结任务",
										"value": el.rwqkNum,
										"labelText": `办结:${el.rwqkRate}`,
										"legendText": `办结任务 ${el.rwqkNum}（个）`
									})
									break;
							}
						})
						let res = {
							series: [{
								data: seriesData
							}]
						};
						this.chartData = JSON.parse(JSON.stringify(res));
					}
				})
			},
		}
	};
</script>

<style lang="scss" scoped>
	/* 请根据实际需求修改父元素尺寸，组件自动识别宽高 */
	.charts-box {
		width: 100%;
		height: 100%;
	}
</style>
