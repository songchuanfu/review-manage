<template>
	<view class="container">
		<view class="top">
			<u-cell-group :border="false" >
				<u-cell-item title="选择撤回，将结束选中的办理人办理状态，同时回到本人办理状态。" :arrow="false" :border-bottom="false" :border-top="false" :title-style="{'color':'red'}"></u-cell-item>
			</u-cell-group>
			
		</view>
		<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		<view class="path-box u-col-top" >
			
			<view class="u-flex u-text-center u-font-24 m-table-title">
				<view class="u-flex-1 u-p-l-20">
					<u-checkbox v-model="vuex_flowCancel.allChecked" @change="checkboxChange"></u-checkbox>
				</view>
				<view class="u-flex-3">提交环节名称</view>
				<view class="u-flex-4">撤办环节名称</view>
				<view class="u-flex-2">办理人</view>
			</view>
			<scroll-view scroll-y="true" class="m-scoll-view">
				<block v-for="(item,index) in vuex_flowCancel.list" :key="item.id">
					<view class="u-flex u-text-center u-font-26 list-item u-border-bottom">
						<view class="u-flex-1 u-p-l-20">
							<u-checkbox v-model="item.checked" @change="scollViewCheckboxChange"></u-checkbox>
						</view>
						<view class="u-flex-3 u-line-1">{{item.formerstatename}}</view>
						<view class="u-flex-4 u-line-1">{{item.statename}}</view>
						<view class="u-flex-2 u-line-1">{{item.text}}</view>
					</view>
				</block>
			</scroll-view>
		</view>
		
		<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		<view class="operate-box u-flex u-border-top">
			<view class="u-flex u-row-center u-flex-6" style="color: #077FF6;height: 100%;" @click="confirm">
				<u-icon name="checkmark-circle-fill" color="#077FF6" size="48"></u-icon>
				<text class="u-margin-left-10">确认</text>
			</view>
			<u-line color="#F4F4F4" direction='col' margin="0 20rpx"></u-line>
			<view class="u-flex u-row-center u-flex-6" style="height: 100%;" @click="close">
				<u-icon name="icon_roundclose_fill" custom-prefix="custom-icon" color="#676767" size="48"></u-icon>
				<text class="u-margin-left-10">取消</text>
			</view>
		</view>
	</view>
	
</template>

<script>
	export default {
		props: {
			
			// 撤办数据
			list: {
				type: Array,
				default () {
					return []
				}
			}
		},
		computed: {

		},
		data() {
			return {
				
			};
		},
		methods: {
			// 全选按钮改变
			checkboxChange(e) {
				if (!e.value) {
					this.vuex_flowCancel.list.forEach(el => {
						el.checked = false
					})
				} else {
					this.vuex_flowCancel.list.forEach(el => {
						el.checked = true
					})
				}
			},
			// 单条选中
			scollViewCheckboxChange() {
				let bol = true
				this.vuex_flowCancel.list.forEach(el => {
					if (!el.checked) {
						bol = false
					}
				})
				this.vuex_flowCancel.allChecked = bol
			},
			// 触发上一层hide自定义事件，关闭弹窗
			close() {
				this.$emit('closeWin')
			},
			// 点击确认返回已选中的item值
			confirm() {
				let arr = []
				this.vuex_flowCancel.list.forEach(d => {
					if (d.checked) {
						let sVal = '';
						//按顺序拼接参数已适应flowEngine
						sVal += d.formeraiid;
						sVal += '@'+d.formerstatename;
						sVal += '@'+d.formersid;
						sVal += '@'+d.userid;
						sVal += '@'+d.userorgid;
						sVal += '@'+d.aiid;
						sVal += '@'+d.statename;
						sVal += '@'+d.sid;
						sVal += '@'+d.wiid;
						sVal += '@'+d.value;
						sVal += '@'+d.text;
						arr.push(sVal);
					}
				})
				if (!arr.length) {
					this.$u.toast("请选择需要的撤办环节")
					return false
				}
				this.$emit('clickConfirm',[arr])
				this.$emit('close')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		height: 100%;
		display: flex;
		flex-direction: column;
		background-color: #F4F4F4;
	}
	.top{
		height: 150rpx;
	}

	.path-box {
		background-color: #FFFFFF;
		// height: calc(100% - 650rpx);
		padding: 20rpx;
		flex-grow: 1;
		
	}

	.operate-box {
		// position: fixed;
		// bottom: 0;
		// left: 0;
		width: 100%;
		height: 110rpx;
		background-color: #FFFFFF;

	}
	.m-scoll-view {
		height: 400rpx;
	}
	
	.m-table-title {
		background-color: #e1e1e1;
		height: 60rpx;
		color: #333;
		font-weight: bold;
	}
	
	.list-item {
		height: 80rpx;
	}
	
</style>

