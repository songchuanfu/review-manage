<template>
	<view class="user-org-container">
		<!-- <view class="close-box" @click="close">
			<u-icon name="close" size="40"></u-icon>
		</view> -->
		<!-- <u-sticky> -->
		<view class="header">
			<!-- 只能有一个根元素 -->
			<view class="sticky u-padding-20">
				<view class="" >
					<u-search placeholder="搜索" v-model="keyword" @search="searchMember" @custom="searchMember"></u-search>
				</view>
				<view class="u-p-20" style="background-color: #FFFFFF;">
					<scroll-view scroll-x="true" class="tree-scroll-view">
						<view class="u-flex u-flex-nowrap u-col-center">
							<block v-for="(item,index) in selectArr" :key="item.id">
								<view class="crumbs-item" :style="{color:index == selectArr.length-1?'#999':''}" @click="perPagesCrumbs(index)">
									<text>{{item.name}}</text>
								</view>
								<u-icon name="arrow-right" v-show="!(index == selectArr.length-1)" color="#e1e1e1" size="28"></u-icon>
							</block>
						</view>
					</scroll-view>
				</view>
			</view>
		</view>
		<view class="container">
		<!-- </u-sticky> -->
			<u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>
			<view class="all u-p-20">
				<u-checkbox v-model="allRadio" shape="circle" @change="allCheckboxChange" :disabled="currentTree.length>0?false:true">全选</u-checkbox>
			</view>
			<u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>
			<!-- 部门 -->
			<view class="department">
				
				<block v-for="(item,index) in currentTree" :key="item.id">
					<view class="u-flex u-col-center u-p-t-20 u-p-l-20 u-p-r-20" v-if="!item.hasOwnProperty('userType')">
						<u-checkbox v-model="item.check" shape="circle" @change="checkboxChange" @click.stop></u-checkbox>
						<view class="u-flex u-row-between u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20" style="width: 100%;">
							<view class="" style="width: 70%;" @click="checkDepartment(index)">
								<text>{{item.name}}</text>
								<!-- <text style="color: #CCCCCC;">（{{item.peoNumber}}人）</text> -->
							</view>
							<view class="u-flex" v-if="item.isFolder" :style="{color:!item.check?'#077FF6':'#ccc'}" @click="nextDepartment(index)" @click.stop>
								<u-line color="#e1e1e1" length="30" direction="col" margin="0 20rpx" />
								<u-icon name="icon_subordinate" custom-prefix="custom-icon" :color="!item.check?'#077FF6':'#ccc'" size="38"></u-icon>
								<text class="u-m-l-10">下级</text>
							</view>
						</view>
					</view>
					<u-gap v-if="(currentTree.length>index+1)&&index&&item.hasOwnProperty('userType')&&currentTree[index+1].hasOwnProperty('userType')&&(!currentTree[index-1].hasOwnProperty('userType'))" height="20" bg-color="rgb(242, 242, 242)"></u-gap>
					<!-- 人员 -->
					<view class="personnel" v-if="item.hasOwnProperty('userType')">
						<view class="u-flex personnel-item u-p-20">
							<u-checkbox v-model="item.check" shape="circle" @change="checkboxChange"></u-checkbox>
							<u-avatar :text="item.name" mode="circle" bg-color="#077FF6" size="70"></u-avatar>
							<view class="u-flex u-row-between u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20 u-m-l-20" style="width: 100%;"
							 @click="checkDepartment(index)">
								<view class="">
									<text>{{item.name}}</text>
								</view>
							</view>
						</view>
					</view>
				</block>
			</view>
		</view>
		<!-- 底部按钮 -->
		<view class="footer b-btn u-flex u-row-between u-p-20 u-border-top">
			<view class="u-line-1" style="color: #077FF6;">
				<text>已选择：</text>
				<text @click="isUPopup = true">{{seletcTxt}}</text>
			</view>
			<view>
				<u-button size="mini" :custom-style="confBtnCustomStyle" :hair-line="false" :disabled="chosenData.length>0?false:true" @click="confirm">确定</u-button>
				<u-button size="mini" :custom-style="{'margin-left':'20rpx'}" @click="cancel">取消</u-button>
			</view>
			
		</view>

		<!-- 已选择 -->
		<u-popup v-model="isUPopup" mode="right" :closeable="true" width="100%">
			<view class="" style="height: 100%;">
				<scroll-view scroll-y="true" class="u-p-t-46" style="height: 100%; box-sizing: border-box;">
					<view class="u-p-l-20 u-p-r-20">
						<block v-for="(item,index) in chosenData" :key="item.id">
							<view class="chosen-item u-p-t-20 u-p-b-20 u-border-bottom u-flex u-row-between">
								<view class="u-flex">
									<view class="u-margin-right-10" v-if="!item.isLevelOne">
										<u-avatar :text="item.name" mode="circle" bg-color="#077FF6" size="70"></u-avatar>
									</view>
									<view class="">
										{{item.name}}
									</view>
								</view>
								<view class="remove-class u-p-10" @click="removeNode(item.id)">
									移除
								</view>
							</view>
						</block>
					</view>
				</scroll-view>
			</view>
		</u-popup>
	</view>
</template>
<script>
	export default {
		data() {
			return {
				pid:'',
				keyword: '',
				allRadio: false,
				currentTree: [],
				selectArr: [{
					name: "公司",
					index: -1,
					id: ""
				}],
				chosenData: [],
				seletcTxt: '',
				confBtnCustomStyle: {
					color: "#FFF",
					backgroundColor: "#077FF6",
					opacity: 0.4,
					margin: 0,
					border: 0
				},
				isUPopup: false,
			};
		},
		created() {
			// this.currentTree = this.tree;
			this.init();
		},
		onShow() {
			this.init();
		},
		methods: {
			init(){
				this.loadTreeByPid().then(res=>{
					if(res.code==0)this.currentTree = res.data;
				})
				
			},
			loadTreeByPid(pid){
				pid = pid||this.pid;
				return new Promise((resolve,reject)=>{
					this.$u.api.org.getOrgUserTree({pid:pid}).then(res=>{
						resolve(res);
					})
				})
			},
			allCheckboxChange() {
				// 当前节点全选
				for (let i = 0; i < this.currentTree.length; i++) {
					if (this.allRadio) {
						this.currentTree[i].check = true
					} else {
						this.currentTree[i].check = false
					}
				}
				this.judgeCheckAll()
				this.currentChosenDataFun(this.chosenData)
			},
			checkboxChange(e) {
				this.judgeCheckAll()
				this.currentChosenDataFun(this.chosenData)
			},
			checkDepartment(idx) {
				this.currentTree[idx].check = !this.currentTree[idx].check
				this.judgeCheckAll()
				this.currentChosenDataFun(this.chosenData)
			},
			judgeCheckAll() {
				// 判断是否全选以及设置当前已选数据
				let allBoolean = true
				for (let i = 0; i < this.currentTree.length; i++) {
					if (!this.currentTree[i].check) {
						allBoolean = false
						// return
					}
				}
				this.allRadio = !this.currentTree.length ? false : allBoolean
			},
			currentChosenDataFun() {
				let seletcTxtStr = ""
				let num = 0
				let leveOneNum = 0
				let data = []
				const getData = (list) => {
					list.forEach(el => {
						if (el.check) {
							// console.log(el)
							if (el.isFolder) {
								++leveOneNum
							} else {
								++num
							}
							seletcTxtStr = !leveOneNum ? `${num}人` : `${num}人,其中有${leveOneNum}个部门`
							data.push(el)
						} 
					})
				}
				getData(this.currentTree)
				this.seletcTxt = seletcTxtStr
				this.chosenData = data
				this.confBtnCustomStyle.opacity = data.length > 0 ? 1 : 0.4
			},
			nextDepartment(idx) {
				// 点击下级
				if (this.currentTree[idx].check) return
				// console.log(this.currentTree[idx].isLevelOne)
				// 如果为一级节点则在导航上添加一个面包屑
				if (this.currentTree[idx].isFolder) {
					// 面包屑数据
					this.selectArr.push({
						name: this.currentTree[idx].name,
						index: idx,
						nextIdx: this.selectArr[this.selectArr.length - 1].index,
						id: this.currentTree[idx].id
					})

				}
				
				// 设置当前选中的数据
				this.loadTreeByPid(this.currentTree[idx].id).then(res=>{
					if(res.code==0)this.currentTree = res.data;
					this.judgeCheckAll();
				})
				
			},
			perPagesCrumbs(idx) {
				// 面包屑往回点事件
				
				this.loadTreeByPid(this.selectArr[idx].id).then(res=>{
					if(res.code==0)this.currentTree = res.data;
					this.selectArr.splice(idx + 1, (this.selectArr.length - idx))
					this.judgeCheckAll()
				})
				
			},
			removeNode(id) {
				// 移除已选择的角色
				const getData = (list) => {
					list.forEach(el => {
						if (id === el.id) {
							el.check = false
							this.allRadio = false
						} else {
							getData(el.childNode)
						}
					})
				}
				getData(this.tree)
				this.currentChosenDataFun()
			},
			searchMember(val){
				console.log(val)
				this.allRadio = false
				let data = []
				const getData = (list) => {
					list.forEach(el => {
						if (el.name.indexOf(val) !== -1) {
							// console.log(el)
							data.push(el)
						} else {
							getData(el.childNode)
						}
					})
				}
				getData(this.tree)
				this.currentTree = data
			},
			cancel(){
				this.$emit('cancel')
			},
			confirm(){
				this.$emit('confirm',[this.chosenData])
			}
		}
	}
</script>

<style lang="scss" scoped>
	.user-org-container {
		padding-bottom: 100rpx;
		height: 100%;
		width: 100%;
		overflow: hidden;
		background-color: #FFFFFF;
	}
	.close-box{
		position: fixed;
		top: 20rpx;
		right: 20rpx;
	}
	.sticky {
		background-color: #FFFFFF;
	}
	.all{
		background-color: #FFFFFF;
	}
	.header{
		height: 200rpx;
		padding-top: 20rpx;
	}
	
	.container{
		height: calc(100% - 200rpx);
		overflow: hidden;
	}
	.footer{
		height: 100rpx;
	}
	
	.department{
		height: calc(100% - 150rpx);
		overflow: auto;
		background-color: #FFFFFF;
	}

	.tree-scroll-view {
		height: 60rpx;
		width: 100%;

		.crumbs-item {
			// min-width: 100rpx;
			white-space: nowrap;
			padding: 10rpx;
			color: #077FF6;

			&:last-child {
				color: #999;
			}
		}
	}

	

	.personnel-item /deep/ .u-avatar,
	.chosen-item /deep/ .u-avatar {
		color: #FFF;
		font-size: 28rpx !important;
	}

	.b-btn {
		width: 100%;
		height: 100rpx;
		// position: fixed;
		// bottom: 0;
		// left: 0;
		// z-index: 4;
		background-color: #FFFFFF;
	}

	.chosen-item {
		background-color: #FFFFFF;
	}

	.remove-class {
		color: #FF0000;
		font-size: 32rpx;
	}
</style>
