<template>
	<view class="container">
		<view class="top">
			<u-gap height="20" bg-color="#F4F4F4"></u-gap>
			<u-cell-group :border="false">
				<u-cell-item title="选择网评员专责" :border-bottom="false" :border-top="false" :arrow="false" ></u-cell-item>
			</u-cell-group>
			<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		</view>
		<view class="path-box u-flex u-col-top" >
			<view class="u-flex-6">
				<view class="">
					单位和人员
				</view>
				<view class="u-padding-left-20 u-padding-right-20">
					<u-collapse :accordion="false">
						<u-collapse-item :title="item.companyName" :open="true" v-for="(item,index) in orgUserList" :key="index">
							<u-checkbox-group  :wrap="true" shape="circle">
								<u-checkbox v-model="subItem.checked" v-for="(subItem, idx) in item.children" :key="idx" :name="subItem.fullName" @change="selectUser(subItem)" >{{subItem.fullName}}</u-checkbox>
							</u-checkbox-group>
						</u-collapse-item>
					</u-collapse>
				</view>
			</view>
			<u-line color="#ddd" direction='col' margin="0 20rpx"></u-line>
			<view class="u-flex-6">
				<view class="">
					<text>选择结果</text>
					<text class="u-margin-left-20" style="color: #077FF6;" @click="clear">清除</text>
				</view>
				<view class="u-padding-20">
					<view v-for="(item,index) in orgUserList" :key="index">
						<view class="u-flex"  v-for="(subItem, idx) in item.children" :key="idx" style="padding:2rpx">
							<view class="u-flex" v-if="subItem.checked" @click="subItem.checked=false">
								<u-icon name="icon_people_fill" custom-prefix="custom-icon" color="#077FF6" size="38"></u-icon>
								<view class="u-margin-left-10">{{subItem.fullName}}</view>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		<view class="operate-box u-flex u-border-top">
			<view class="u-flex u-row-center u-flex-6" style="color: #077FF6;height: 100%;" @click="sendSubmit">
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
    data() {
      return {
        orgUserList:[],
        roleName:'',
      };
    },
		methods: {
      init(obj){
        if(obj){
          this.roleName = obj.roleName ? obj.roleName : '';
        }
        this.orgUserList = [];
        this.loadTreeByRole().then(res=>{
          if(res.code==0)
            this.orgUserList = res.data;
        })
      },
      loadTreeByRole(){
        return new Promise((resolve,reject)=>{
          this.$u.api.task.findRoleUserTree({name:this.roleName}).then(res=>{
            resolve(res);
          });
        })
      },
			clear(){
        this.orgUserList.forEach(c=>{
          c.children.forEach(item=>{
            item.checked = false;
          })
        });
			},
			close(){
				this.$emit('cancel');
			},
			//用户选择
			selectUser(item){
        //每个部门只能选一人
				if(item.checked){
					this.orgUserList.forEach((d,i)=>{
						if(item.companyId == d.id){
							d.children.forEach((sd,si)=>{
								if(sd.checked&&sd.userId!=item.userId){
									item.checked = false;
									this.$u.toast('抱歉，每部门限选1人');
									return false;
								}
							})
						}
					})
				}
				return true;
			},
			//点击确定按钮进行发送
      sendSubmit(){
				//判断发送人员是否选择
				var arrSelectUser = [];
				let count = 0;
				this.orgUserList.forEach((d,i)=>{
					d.children.forEach((sd,si)=>{
						if(sd.checked){
              arrSelectUser.push({
                userName:sd.userName,
                fullName:sd.fullName,
                companyId:sd.companyId,
                companyName:sd.companyName
              });
							count ++;
						}
					});
				})
				if (!count){ this.$u.toast('请选择发送人员'); return; }
				this.$emit('taskSend',arrSelectUser);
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
	.appertain-box,.opinion-box{
		height: 150rpx;
		background-color: #FFFFFF;
	}
</style>
