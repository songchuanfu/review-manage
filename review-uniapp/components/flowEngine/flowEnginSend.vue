<template>
	<view class="container">
		<view class="top">
			<u-gap height="20" bg-color="#F4F4F4"></u-gap>
			<u-cell-group :border="false">
				<u-cell-item title="流程路径" :value="vuex_flowSend.curTransition"  :border-bottom="false" :border-top="false" @click="vuex_flowSend.transitionShow = true"></u-cell-item>
			</u-cell-group>
			<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		</view>
		<view class="path-box u-flex u-col-top" >
			<view class="u-flex-6">
				<view class="">
					流程环节和人员
				</view>
				<view class="u-padding-left-20 u-padding-right-20">
					<u-collapse :accordion="false">
						<u-collapse-item :title="item.name" :open="true" v-for="(item,index) in vuex_flowSend.Candidateslist" :key="index">
							<u-checkbox-group  :wrap="true" shape="circle">
								<u-checkbox v-model="subItem.checked" v-for="(subItem, idx) in item.children" :key="idx" :name="subItem.text" @change="selectUser(subItem)" >{{subItem.text}}</u-checkbox>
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
					<view v-for="(item,index) in vuex_flowSend.Candidateslist" :key="index">
						<view class="u-flex"  v-for="(subItem, idx) in item.children" :key="idx" style="padding:5rpx">
							<view class="u-flex" v-if="subItem.checked">
								<u-icon name="icon_people_fill" custom-prefix="custom-icon" color="#077FF6" size="38"></u-icon>
								<view class="u-margin-left-10">
									{{subItem.text +(vuex_flowSend.stateShow?'/'+subItem.sname:'')}}
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<view v-if="vuex_flowSend.opinionShow||vuex_flowSend.appertainShow">
			<u-gap height="20" bg-color="#F4F4F4" v-if="vuex_flowSend.opinionShow"></u-gap>
			<view class="u-flex-6 opinion-box" v-if="vuex_flowSend.opinionShow">
				<u-input  v-model="vuex_flowSend.defOpinion" type="textarea" label-width="0" :border-bottom="false"  placeholder="请填写意见">
				</u-input>
			</view>
			<u-gap height="20" bg-color="#F4F4F4" v-if="vuex_flowSend.appertainShow"></u-gap>
			<view class="u-flex-6 appertain-box" v-if="vuex_flowSend.appertainShow">
				<u-input  v-model="vuex_flowSend.appertain" type="textarea" label-width="0" :border-bottom="false"  placeholder="请填写附言">
				</u-input>
			</view>
			
		</view>
		<u-gap height="20" bg-color="#F4F4F4"></u-gap>
		<view class="operate-box u-flex u-border-top">
			<view class="u-flex u-row-center u-flex-6" style="color: #077FF6;height: 100%;" @click="engineSubmit">
				<u-icon name="checkmark-circle-fill" color="#077FF6" size="48"></u-icon>
				<text class="u-margin-left-10">确认</text>
			</view>
			<u-line color="#F4F4F4" direction='col' margin="0 20rpx"></u-line>
			<view class="u-flex u-row-center u-flex-6" style="height: 100%;" @click="close">
				<u-icon name="icon_roundclose_fill" custom-prefix="custom-icon" color="#676767" size="48"></u-icon>
				<text class="u-margin-left-10">取消</text>
			</view>
		</view>

		<u-picker v-model="vuex_flowSend.transitionShow" :list="vuex_flowSend.TransitionList" @confirm="confirm" :default-value="[0]"></u-picker>
	</view>
</template>

<script>
	export default {
		props:{
			curTransition: {
				type:String,
				default:''
			},
			TransitionList: {
				type: Array,
				default () {
					return []
				}
			},
			Candidateslist:{
				type: Array,
				default () {
					return []
				}
			},
			transitionShow: {
				type:Boolean,
				default:false
			}
		},
		methods: {
			//确认选择流程环节
			confirm(e) {
				// console.log(e);
				this.$u.vuex('vuex_flowSend.curTransition', e[0].label);
				this.clear();
				let to,name,bReject=this.vuex_flowSend.bReject,toNode;
				this.vuex_flowSend.TransitionList.forEach((d,i)=>{
					if(d.label==e[0].label)this.$emit('transitionSelectChange',[d.value.split('@')[1],d.value.split('@')[0],bReject,d.value.split('@')[2]])
				})
				
			},
			clear(){
				for(let i=0;i<this.vuex_flowSend.Candidateslist.length;i++){
					for(let j=0;j<this.vuex_flowSend.Candidateslist[i].children.length;j++){
						this.vuex_flowSend.Candidateslist[i].children[j].checked = false
					}
				}
			},
			close(){
				this.$emit('closeWin');
			},
			//用户选择
			selectUser(item){
				//1:限选1人    2:多人    3:每部门1人
				let selOption = item.selectoption; 
				if(item.checked&&(selOption==1||selOption==3)){
					this.vuex_flowSend.Candidateslist.forEach((d,i)=>{
						if(item.sid == d.id){
							d.children.forEach((sd,si)=>{
								if(selOption==1&&sd.checked&&sd.value!=item.value){
									item.checked = false;
									this.$u.toast('抱歉，该环节限选1人');
									return false;
								}else if(selOption==3&&sd.checked&&sd.value!=item.value){
									let curOrg = sd.value.substring(sd.value.indexOf('/')+1,sd.value.lastIndexOf('/'));
									let selOrg = item.value.substring(item.value.indexOf('/')+1,item.value.lastIndexOf('/'));
									if(curOrg==selOrg){
										item.checked = false;
										this.$u.toast('抱歉，每部门限选1人');
										return false;
									}
								}
							})
						}
					})
				}
				return true;
			},
			//点击确定按钮进行发送
			engineSubmit(){
				//选择的路径信息
				let curTransition = null;
				this.vuex_flowSend.TransitionList.forEach((d,i)=>{
					if(d.label==this.vuex_flowSend.curTransition)curTransition = d;return false;
				})
				
				let temptinfo = curTransition.value.split("@");
				let tinfo_to =(temptinfo[2] && temptinfo[2]!="")?temptinfo[2]:temptinfo[1] ;
				let tinfo_to_name = temptinfo[0];
				//判断发送人员是否选择
				var arrSelectUser = [];
				let count = 0;
				this.vuex_flowSend.Candidateslist.forEach((d,i)=>{
					var jo = {user:[],state:{}};
					jo.state.id = d.id;
					jo.state.name = d.name;
					jo.state.execType = d.type;
	
					d.children.forEach((sd,si)=>{
						if(sd.checked){
							var aUser={};
							aUser.text = sd.text;
							aUser.value = sd.id; 
							aUser.itemTxt = sd.text;
							aUser.itemVal = d.id;
							jo.user.push(aUser);
							count ++;
						}
					})
					arrSelectUser.push(jo);
				})
	
	
				if (!count){ this.$u.toast('请选择发送人员'); return; }
				
				let selUserId = '';
	
				for (var i=0; i<arrSelectUser.length; i++){
					// if(arrSelectUser.length>1&&arrSelectUser[i].user.length==0){ this.$u.toast('并发每个环节都必须指定发送人员'); return;}
					for (var j=0; j<arrSelectUser[i].user.length; j++){ selUserId += (selUserId==''?'':',') + arrSelectUser[i].user[j].value; } 
				}
				
				let stateInfoJson = this.vuex_flowSend.stateInfoJson;
				let stateNotion = stateInfoJson.stateNotion;
	
				//获取附言信息
				
				//判断是否为必填意见
				if(stateNotion.availabel =='1' && stateNotion.dialog!='0'){
					if(this.$u.isNullOrEmpty(this.vuex_flowSend.defOpinion)){
						this.$u.toast('请填写意见');
						return;
					}
				}
			   
				//引擎请求的xml串
				var sXML = "";
				//传递的参数
				var json = {};
				json.tinfo_to = tinfo_to;
				json.tinfo_name = tinfo_to_name;
				json.rejectrequest = (this.vuex_flowSend.isreject=="yes"?"true":"false");
				json.resubmitrequest = false;
				json.state = arrSelectUser;
				//发送请求，获取流程引擎返回结果
				let postData = {};
				postData.xmlJson = json; //拼接xml需要的json
				postData.opinion = this.vuex_flowSend.defOpinion;//意见信息
				postData.appertain = this.vuex_flowSend.appertain;//附言信息
				postData.flowinfo = this.$u.Obj2Str(this.vuex_flowSend.flowJson);
				postData.selUserId = selUserId;
				this.$emit('flowSend',[postData]);
				// parent.frameEngine.engineSubmitFlowFunAfter(postData);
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
