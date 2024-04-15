<template>
	<view class="container">
		<view class="top">
			<view class="top">
				<u-gap height="20" bg-color="#F4F4F4"></u-gap>
				<u-cell-group :border="false">
					<u-cell-item title="流程环节" :value="vuex_flowSpecial.curTransition"  :border-bottom="false" :border-top="false" @click="vuex_flowSpecial.transitionShow = true"></u-cell-item>
				</u-cell-group>
			</view>
			
		</view>
		<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		<view class="path-box u-col-top" >
			<view class="">
				<u-input v-model="vuex_flowSpecial.wdeadline" label-width="200" placeholder="请输入办理时限" label="办理时限(天)" type="number">
				</u-input>
			</view>
			<u-gap height="20" bg-color="#F4F4F4"></u-gap>
			<view class=" u-col-top" style="height: calc(100% - 100rpx);">
				<orgUserTree @cancel="vuex_flowSpecial.showSpecial=false" @confirm="confirmSend"></orgUserTree>
			</view>
		</view>
		
		<u-picker v-model="vuex_flowSpecial.transitionShow" :list="vuex_flowSpecial.TransitionList" @confirm="confirm" :default-value="[0]"></u-picker>
	
	</view>
	
</template>

<script>
	export default {
		props: {
			
		},
		computed: {
		},
		data() {
			return {
				userSelShow:false
			};
		},
		onShow() {
				alert(111)
		},
		methods: {
			//确认选择流程环节
			confirm(e) {
				// console.log(e);
				this.$u.vuex('vuex_flowSpecial.curTransition', e[0].label);
			},
			confirmSend(args){
				//选择的路径信息
				let curTransition = null;
				this.vuex_flowSpecial.TransitionList.forEach((d,i)=>{
					if(d.label==this.vuex_flowSpecial.curTransition)curTransition = d;return false;
				})
				let tinfo_to =  curTransition.value;//选择环节
				
				let selectUserArr = [];//选择人员

				args[0].forEach((d,i)=>{
					selectUserArr.push(d.userName+'/'+d.orgCode+'/@'+d.fullName);
				})
				
				this.$emit('confirm',[selectUserArr,tinfo_to,null,this.vuex_flowSpecial.wdeadline]);
			}
			
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		height: 100%;
		background-color: #F4F4F4;
	}
	.top{
		height: 130rpx;
	}

	.path-box {
		background-color: #FFFFFF;
		height: calc(100% - 150rpx);
	}

	.operate-box {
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

