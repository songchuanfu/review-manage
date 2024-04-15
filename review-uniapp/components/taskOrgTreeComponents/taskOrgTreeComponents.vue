<template>
	<view class="container">
		<view class="u-p-20 u-padding-top-40">
			<u-search placeholder="输入用户名,在结果中搜索" v-model="keyword" @custom="search" @search="search" maxlength="50">
			</u-search>
		</view>
		<view class="u-p-l-20" style="background-color: #FFFFFF;">
			<scroll-view scroll-x="true" class="crumbs-scroll-view">
				<view class="u-flex u-flex-nowrap u-col-center">
					<block v-for="(item,index) in crumbsList" :key="$u.guid()">
						<view class="crumbs-item" :style="{color:index == crumbsList.length-1?'#999':''}"
							@click="perPagesCrumbs(index)">
							<text>{{item.name}}</text>
						</view>
						<u-icon name="arrow-right" v-if="!(index == crumbsList.length-1)" color="#e1e1e1" size="28">
						</u-icon>
					</block>
				</view>
			</scroll-view>
		</view>
		<view class="org u-p-10">
			<scroll-view scroll-y="true" style="height: 100%;">
				<view>
					<block v-for="(item,index) in orgTree" :key="item.id">
						<view class="u-flex u-col-center u-p-t-20 u-p-l-20 u-p-r-20">
							<view class="u-flex u-row-between u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20"
								style="width: 100%;">
								<view class="u-flex">
									<u-checkbox v-model="item.check" shape="circle" @click.stop
										@change="personnelChange" :name="item.id"></u-checkbox>
									<view class="" style="width: 90%;" @click="clickParentNode(index)">
										<text>{{item.name}}</text>
									</view>
								</view>
								<!-- :style="{color:!item.check?'#077FF6':'#ccc'}" -->
								<view class="u-flex" style="color: #077FF6;" v-if="item.isParent"
									@click="nextDepartment(index)" @click.stop>
									<u-line color="#e1e1e1" length="30" direction="col" margin="0 20rpx" />
									<u-icon name="icon_subordinate" custom-prefix="custom-icon" color="#077FF6"
										size="38"></u-icon>
									<text class="u-m-l-10">下级</text>
								</view>
							</view>
						</view>
					</block>
				</view>
			</scroll-view>
		</view>
		<u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>
		<view class="personnel u-p-10">
			<scroll-view scroll-y="true" style="height: 100%;">
				<!-- 无数据提示 -->
				<u-empty text="暂无数据" mode="data" v-if="!personnelTree.length" margin-top="0"></u-empty>
				<view v-if="personnelTree.length">
					<block v-for="(item,index) in personnelTree" :key="item.id">
						<view class="u-flex u-col-center u-p-t-20 u-p-l-20 u-p-r-20">
							<u-checkbox v-model="item.check" shape="circle" @click.stop @change="personnelChange"
								:name="item.id"></u-checkbox>
							<view
								class="u-flex u-flex-col u-row-between u-col-top u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20"
								style="width: 100%;" @click="checkDepartment(index)">
								<view class="u-flex" style="width: 100%;">
									<text class="u-margin-right-40">{{item.fullName }}</text>
									<text class="u-margin-left-40 color-75">账号：{{item.userName}}</text>
								</view>
								<view class="u-font-20 color-75 u-margin-top-10">
									<text>单位名称：{{item.orgName}}</text>
								</view>
							</view>
						</view>
					</block>
				</view>
				<!-- 	<u-loadmore :status="loading.status" bg-color="#fff" icon-color="#35BFB7"
					:load-text="loading.loadText" @loadmore="onreachBottom" v-if="totalPage>1" /> -->
			</scroll-view>
		</view>
		<!-- 底部按钮 -->
		<view class="footer b-btn u-flex u-row-between u-p-20 u-border-top">
			<view class="u-line-1" style="color: #077FF6;">
				<text v-if="isShowCheck">已选择：</text>
				<text @click="isUPopup = true" v-if="isShowCheck">
					{{!chosenData.length ? "" : `${this.chosenData.length}人/单位`}}
				</text>
			</view>
			<view>
				<!-- <u-button size="mini" :custom-style="confBtnCustomStyle" :hair-line="false" :disabled="chosenData.length>0?false:true"
				 @click="confirm">确定</u-button> -->
				<u-button size="mini" :custom-style="{'margin-left':'20rpx'}" @click="cancel">返回</u-button>
			</view>
		</view>


		<!-- 已选择 -->
		<u-popup v-model="isUPopup" mode="right" :closeable="true" width="90%">
			<view class="" style="height: 100%;">
				<scroll-view scroll-y="true" class="u-p-t-80" style="height: 100%; box-sizing: border-box;">
					<view class="u-p-l-20 u-p-r-20">
						<block v-for="(item,index) in chosenData" :key="item.id">
							<view class="chosen-item u-p-t-20 u-p-b-20 u-border-bottom u-flex u-row-between">
								<view class="u-flex">
									<view class="u-margin-right-10" v-if="!item.isLevelOne">
										<u-avatar :text="item.fullName|| item.name || item.groupName" mode="circle"
											bg-color="#077FF6" fontColor="#fff" size="70">
										</u-avatar>
									</view>
									<view class="">
										{{item.fullName || item.name || item.groupName}}
									</view>
								</view>
								<view class="remove-class u-p-10" @click="removeNode(index)">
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
		name: "taskOrgTreeComponents",
		props: {
			defaultTree: {
				type: Array,
				default () {
					return []
				}
			}
		},
		data() {
			return {
				keyword: "",
				crumbsList: [{
					name: "全部",
					index: -1,
					id: ""
				}],
				orgTree: [],
				personnelTree: [],
				originalPersonnelTree: [], //原始用户数据，用于前端关键字检索
				totalPage: 0,
				loading: {
					status: "loadmore",
					loadText: {
						loadmore: '轻轻上拉',
						loading: '努力加载中',
						nomore: '实在没有了'
					}
				},
				isShowCheck: true,
				chosenData: [],
				isUPopup: false,
				seletcTxt: "",
				groupAllId: "",
				isLoading:false
				// orgId:""
			};
		},
		methods: {
			search() {
				this.onSearch();
			},
			perPagesCrumbs(idx) {
				if(this.isLoading) return;
				this.isLoading = true;
				let pid = this.crumbsList[idx].id;
				if (!idx) {
					pid = this.vuex_user.companyId;
				}
				this.crumbsList.splice(idx + 1, this.crumbsList.length - idx);
				this.$u.uShowLoading();
				this.keyword = "";
				this.getOrgTree(pid);
			},
			removeNode(idx) {
				// 移除已选项
				// this.chosenData[idx].check = false;
				this.orgTree.forEach(el => {
					if (el.id == this.chosenData[idx].groupId) el.check = false;
				})
				this.personnelTree.forEach(el => {
					if (el.id == this.chosenData[idx].groupId) el.check = false;
				})
				this.chosenData.splice(idx, 1);
				// this.seletcTxt = !this.chosenData.length ? "" : `${this.chosenData.length}人/部门`;
				// this.confBtnCustomStyle.opacity = !this.chosenData.length ? 0.4 : 1;
				this.confirm()
			},
			confirm() {
				let cData = JSON.parse(JSON.stringify(this.chosenData))
				// console.log(this.orgTree)
				// console.log(this.personnelTree)
				this.orgTree.forEach(el => {
					console.log(el.check)
					let idx = cData.findIndex(reslut => {
						return el.id == reslut.groupId
					})
					if (el.check && idx == -1) {
						cData.push({
							...el,
							groupAllId: this.groupAllId + '' + el.id,
							groupId: el.id
						})
					}
					if (idx > -1 && !el.check) {
						cData.splice(idx, 1)
					}
				})
				this.personnelTree.forEach(el => {
					// console.log(el.check)
					let idx = cData.findIndex(reslut => {
						return el.id == reslut.groupId
					})
					if (el.check && idx == -1) {
						cData.push({
							...el,
							groupId: el.id,
							groupAllId: this.groupAllId.search(el.orgId) > -1 ?
								`${this.groupAllId}${el.id}` : `${this.groupAllId}${el.orgId},${el.id}`
						})
					}
					if (idx > -1 && !el.check) {
						cData.splice(idx, 1)
					}
				})
				// this.personnelTree.forEach(el=>{
				// 	console.log(el.check)
				// 	let idx = cData.findIndex(el => {
				// 		return id == el.id
				// 	})
				// 	console.log(idx)
				// })
				this.chosenData = cData;
				// this.seletcTxt = this.chosenData.length + "人/部门";
				this.$emit("confirm", this.chosenData);
			},
			cancel() {
				this.keyword = "";
				this.$emit('cancel');
			},
			nextDepartment(idx) {
				if(this.isLoading) return;
				this.isLoading = true;
				this.$u.uShowLoading();
				let pid = this.orgTree[idx].id;
				this.crumbsList.push(this.orgTree[idx]);
				this.keyword = "";
				this.getOrgTree(pid)
			},
			refactoringData(data, pid) {
				// console.log(data);
				// console.log(pid);
				let arr = [];
				let parid = "";
				data.forEach(el => {
					if (el.id == pid && (el.pid || el.orgId)) {
						parid = el.pid || el.orgId;
						arr.push(el)
					}
					if (el.id == pid) {
						let cIdx = this.chosenData.findIndex(res => {
							return res.groupId == el.id;
						})
						this.chosenData.splice(cIdx, 1);
						this.personnelTree.forEach(f => {
							if (f.id == el.id) f.check = false;
						})
						this.orgTree.forEach(f => {
							if (f.id == el.id) f.check = false;
						})
					}

				})
				if (arr.length) {
					console.log("10000", arr)
					this.refactoringData(arr, parid)
				}
				// console.log(arr)
			},
			clickParentNode(idx) {
				let pid = this.orgTree[idx].id;
				this.keyword = "";
				if(this.isLoading) return;
				this.isLoading = true;
				this.$u.uShowLoading();
				this.getUserTree(pid);
				// if(!this.orgTree[idx].isParent){
				// 	this.getUserTree(pid)
				// 	return false;
				// }
				// this.getOrgTree(pid);
			},
			onSearch() {
				// 前端检索
				let keyword = this.keyword;
				let searchReslut = [];
				this.originalPersonnelTree.forEach(el => {
					if (!!el.fullName.match(keyword)) {
						searchReslut.push(el)
						console.log(searchReslut)
					}
				})
				this.personnelTree = searchReslut;
			},
			personnelChange(e) {
				// this.orgTree e:{name: "485483ca7405635d60320ea96ddc716d" value: true}
				console.log(e);
				if (e.value) {
					let result = "";
					result = this.personnelTree.find(el => {
						return el.id == e.name;
					});
					result = result || this.orgTree.find(el => {
						return el.id == e.name;
					});
					this.refactoringData(this.chosenData, result.orgId || result.pid)
				}
				setTimeout(() => {
					this.confirm();
				}, 200)
			},
			checkDepartment(idx) {
				this.personnelTree[idx].check = !this.personnelTree[idx].check;
				// this.refactoringData()
				this.confirm();
			},
			getOrgTree(pid = "") {
				this.$u.api.org.getOrgTree({
					pid
				}).then(res => {
					setTimeout(()=>{
						this.isLoading = false;
					},1000)
					uni.hideLoading();
					const {
						code,
						data
					} = res;
					console.log(res)
					if (!code) {
						data.forEach(el => {
							let idx = this.chosenData.findIndex(reslut => {
								return el.id == reslut.groupId
							})
							el.check = idx > -1 ? true : false;
						})
						this.orgTree = data;
						this.groupAllId = "";
						this.crumbsList.forEach(el => {
							this.groupAllId += el.id + ","
						})
						console.log("groupAllId-----", this.groupAllId)
						console.log("crumbsList-----", this.crumbsList)
						this.getUserTree(pid)
					}
				}).catch(err=>{
					this.isLoading = false;
					uni.hideLoading();
				})
			},
			getUserTree(pid = "") {
				this.$u.api.org.getOrgUserTree({
					pid
				}).then(res => {
					uni.hideLoading();
					setTimeout(()=>{
						this.isLoading = false;
					},1000)
					const {
						code,
						data
					} = res;
					console.log(res)
					if (!code) {
						let userArray = [];
						data.forEach(el => {
							let idx = this.chosenData.findIndex(reslut => {
								return el.id == reslut.groupId
							})
							el.check = idx > -1 ? true : false;
							if (el.userType) userArray.push(el);
						})
						this.personnelTree = userArray;
						this.originalPersonnelTree = userArray;
					}
				}).catch(err=>{
					this.isLoading = false;
					uni.hideLoading();
				})
			}
		},
		created() {
			this.chosenData = this.defaultTree;
			let orgId = "";
			if (this.vuex_user.companyLevel == 1) {
				orgId = this.vuex_user.province;
			} else {
				orgId = this.vuex_user.companyId;
			}
			this.crumbsList[0].name = this.vuex_user.companyName;
			this.crumbsList[0].id = this.vuex_user.orgId;
			// this.seletcTxt = !this.chosenData.length ? "" : `${this.chosenData.length}人/部门`;
			this.getOrgTree(orgId);
		},
		destroyed() {
			uni.hideLoading();
			this.isLoading = false;
		}
	}
</script>

<style lang="scss">
	.container {
		overflow-y: hidden;
		max-height: 100vh;

		.crumbs-scroll-view {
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

		.org {
			height: 480rpx;
			// background-color: #000;
		}

		.personnel {
			height:calc(100vh - 60rpx - 104rpx - 480rpx - 20rpx - 110rpx);
			// background-color: #ddd;
		}
	}
</style>
