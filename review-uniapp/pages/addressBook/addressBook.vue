<template>
	<view class="container">
		<u-sticky>
			<!-- 只能有一个根元素 -->
			<view class="sticky">
				<view class="search-wrap">
					<u-search placeholder="搜索" v-model="keyword" shape="square" :show-action="false"></u-search>
				</view>
				<view class="bread-crumb-wrap u-p-l-24 u-p-r-24">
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
				<u-gap height="24" bg-color="#EDEFF2"></u-gap>
			</view>
		</u-sticky>
		<view class="addressbook-list">
			<block v-for="(item,index) in addressBookList" :key="item.id">
				<view class="item u-flex u-p-24" @click="nextDepartment(index)">
					<view class="book-avatar u-m-r-28 u-font-28" v-if="item.userType == 1">
						{{$u.stringIntercept(item.fullName,2)}}
					</view>
					<view class="u-border-bottom u-flex-1 u-p-b-22 u-p-t-24">
						<view class="u-font-32">
							{{item.fullName || item.name}}
						</view>
						<view class="u-font-28">
							<text v-for="itm in item.roles" :key="itm.id">{{itm.roleName}}</text>
						</view>
					</view>
					<u-icon name="arrow-right" color="#CBCBCB" size="28" v-show="item.userType!=='1'"></u-icon>
				</view>
			</block>
			<u-empty text="暂无数据" mode="data" v-if="!addressBookList.length" margin-top="300"></u-empty>
		</view>
		
		
		<midButtonMenu></midButtonMenu>
		<tabBar :list="vuex_tabbar" :fixed="true" :placeholder="true" :mid-button="false" :safeAreaInsetBottom="true"
			:active-color="vuex_main_color" :inactive-color="vuex_defalut_color"></tabBar>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				keyword:"",
				crumbsList: [{
					name: "全部",
					index: -1,
					id: ""
				}],
				addressBookList:[]
			};
		},
		onLoad() {
			this.crumbsList[0].name = this.vuex_user.companyName;
			this.crumbsList[0].id = this.vuex_user.companyId;
			this.getAddressBook(this.crumbsList[0].id);
		},
		onBackPress(event) {
			if(this.crumbsList.length>1){
				this.perPagesCrumbs(this.crumbsList.length-2);
				return true;
			}
		},
		methods:{
			nextDepartment(idx){
				if(this.addressBookList[idx].userType == 1){
					uni.navigateTo({
						url:"/pages/addressBookDetail/addressBookDetail?id="+this.addressBookList[idx].id
					})
					return false;
				}
				this.crumbsList.push(this.addressBookList[idx]);
				let pid = this.addressBookList[idx].id;
				uni.showLoading({});
				this.keyword = "";
				this.getAddressBook(pid);
			},
			perPagesCrumbs(idx) {
				let pid = this.crumbsList[idx].id;
				if (!idx) {
					pid = this.vuex_user.companyId;
				}
				this.crumbsList.splice(idx + 1, this.crumbsList.length - idx);
				uni.showLoading({});
				this.keyword = "";
				this.getAddressBook(pid);
			},
			getAddressBook(pid){
				this.$u.api.org.getOrgUserTree({
					pid,
				}).then(res => {
					const {
						code,
						data
					} = res;
					console.log(res)
					if (!code) {
						this.addressBookList = data;
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	page {
		height: 100%;
	}

	.container {
		height: 100%;
		background: $my-bg-color-white;
		.sticky{
			background: $my-bg-color-white;
			.search-wrap{
				padding: 16rpx 24rpx;
			}
			.bread-crumb-wrap{
				.crumbs-scroll-view{
					height: 60rpx;
					width: 100%;
					.crumbs-item {
						// min-width: 100rpx;
						white-space: nowrap;
						padding: 10rpx;
						color: $u-primary;
						&:last-child {
							color: #999;
						}
					}
				}
			}
		}
		.addressbook-list{
			.item{
				padding-top: 20rpx !important;
				padding-bottom: 0 !important;
				.book-avatar{
					width: 80rpx;
					height: 80rpx;
					border-radius: 50%;
					line-height: 80rpx;
					text-align: center;
					background: $u-primary;
					color: $my-bg-color-white;
				}
			}
		}
	}
</style>
