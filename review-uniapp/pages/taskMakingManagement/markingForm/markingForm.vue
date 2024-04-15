<template>
	<view class="container">
		<!-- 表单 -->
		<scroll-view scroll-y="true" class="page-scroll_view">
			<view class="u-p-24">
				<u-form :model="taskForm" ref="uForm" label-width="160">
					<u-form-item label="任务标题" required prop="title">
						<u-input v-model="taskForm.title" :disabled="formDisabled"  />
					</u-form-item>
					<u-form-item label="任务要求" required prop="reportRequireCode" class="task-remark_form_item">
						<u-checkbox-group>
							<u-checkbox v-model="item.checked" v-for="(item, index) in reportList" :key="index"
								:name="item.name" :disabled="formDisabled">{{item.name}}</u-checkbox>
						</u-checkbox-group>
					</u-form-item>
					<u-form-item label="完成期限" required right-icon="arrow-right" prop="endTime">
						<u-input v-model="taskForm.endTime" disabled placeholder="请选择" @click="doneTimeCaledarShow = true"/>
					</u-form-item>
					<u-form-item label="发布人">
						<u-input v-model="taskForm.createName" disabled />
					</u-form-item>
					<u-form-item label="联系电话">
						<u-input v-model="taskForm.phone" disabled />
					</u-form-item>
					<u-form-item label="任务说明" class="task-remark_form_item" prop="remark">
						<u-input v-model="taskForm.remark" type="textarea" border :disabled="formDisabled" :height="80"
							:auto-height="false" />
					</u-form-item>
					<u-form-item label="附件" class="task-remark_form_item" prop="taskFiles">
						<u-upload :action="uploadParams.action" ref="upload" show-progress :header="uploadParams.uploadHeader"
							:deletable="taskForm.publishStatus ==0" :custom-btn="!(taskForm.publishStatus ==0)"
							:file-list="fileList" @on-remove="fileRemove" :max-size="maxSize" @on-success="uploadSuccess">
						</u-upload>
					</u-form-item>
					<u-form-item label="执行范围" class="task-remark_form_item" required prop="makeExecutes">
							<u-input v-model="makeExecutesText" type="textarea" disabled @click="taskOrgTreeShow = true"
							placeholder="请选择执行范围" />
					</u-form-item>
				</u-form>
			</view>
		</scroll-view>
		
		<!-- 日期选择 -->
		<u-calendar v-model="doneTimeCaledarShow" mode="date" @change="doneTimeCaledarConfirm" max-date="2099-12-31"></u-calendar>
		<!-- 执行范围弹窗 -->
		<u-popup v-model="taskOrgTreeShow" mode="right" width="100%">
			<taskOrgTreeComponents @cancel="taskOrgTreeShow = false" @confirm="confirmAssign"
				:defaultTree="taskForm.makeExecutes"></taskOrgTreeComponents>
		</u-popup>
		
			
		<!-- 底部按钮 -->
		<view class="footer u-border-top u-flex">
			<u-button :customStyle="footerBtnCustomStyle" @click="$u.back()">
				<u-icon name="arrow-leftward" size="30" margin-top="10" :color="vuex_main_color" label="关闭"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" @click="resetForm" v-if="taskForm.publishStatus !=1">
				<u-icon name="reload" size="30" margin-top="10" :color="vuex_main_color" label="重置" label-pos="bottom"
					:label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" @click="verifyForm('save')" v-if="taskForm.publishStatus !=1">
				<u-icon name="checkmark" size="30" margin-top="10" :color="vuex_main_color" label="保存"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" v-if="taskForm.publishStatus ==0 && taskForm.id"
				@click="verifyForm('publish')">
				<u-icon name="arrow-right-double" size="30" margin-top="10" :color="vuex_main_color" label="发布任务"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
		</view>
	</view>
</template>

<script>
	import SM from '@/common/libs/SM.js';
	const sign = require("@/common/js/sign.js");
	export default {
		data() {
			return {
				taskForm: {
					id: "",
					title:"",
					publishStatus: 0,
					reportRequire: "",
					reportRequireCode:"",
					reportRequireName:"",
					layTransferLeftCheck:"",
					doneTime: "",
					beginTime:"",
					endTime:"",
					createName: "",
					phone: "",
					remark: "",
					makeExecutes:[],
					taskFiles:[],
					removeFiles:[],
					uploadType:[]
				},
				defaultTree:[],
				reportList: [{
					name: '成功发布后上报',
					checked: false,
					value:0
				}, {
					name: '上传链接',
					checked: false,
					value:1
				}, {
					name: '上传截图',
					checked: false,
					value:2
				}, ],
				footerBtnCustomStyle: {
					lineHeight: "normal",
				},
				formDisabled: false,
				taskOrgTreeShow: false,
				doneTimeCaledarShow:false,
				makeExecutesText:"",
				// 上传组件相关参数
				// action:"",
				// uploadHeader:{},
				uploadParams:{},
				fileList:[],
				maxSize:10 * 1024 * 1024,
				// 上传组件相关参数 END
				taskFormRules:{
					title: [{
						required: true,
						message: '请输入任务标题',
						trigger: ['change', 'blur'],
					}, ],
					reportRequireCode: [{
						validator:(rule, value, callback)=>{	
							let ruleBol = false;
							this.reportList.forEach(el => {
								if (el.checked) {
									ruleBol = true;
								}
							})
							return ruleBol;
						},
						message: '请选择任务要求'
					}, ],
					endTime: [{
						required: true,
						message: '请输入选择完成期限',
						trigger: ['change', 'blur'],
					}, ],
					makeExecutes: [{
						validator: (rule, value, callback) => {
							console.log(value.length > 0)
							return value.length > 0;
						},
						message: '请选择执行范围'
					}, ],
				}
			};
		},
		onLoad(options) {
			this.taskForm.createName = this.vuex_user.fullName;
			this.taskForm.phone = SM.SG_sm2Decrypt(this.vuex_user.mobile, this.vuex_privateKey);
			this.taskForm.layTransferLeftCheck = this.vuex_user.id;
			this.uploadParams = this.$u.uploadModuleParams("makeFile");
			
			this.taskForm.id = options.id;
			if(options.id){
				this.$u.uShowLoading();
				this.makeManageSelectById();
			}
		},
		onReady() {
			this.$refs.uForm.setRules(this.taskFormRules);
		},
		methods:{
			uploadSuccess(data, index, lists, name) {
				console.log(lists)
				this.fileList = JSON.parse(JSON.stringify(lists))
				if (!data.code) {
					this.taskForm.taskFiles.push(data.data);
				}
			},
			fileRemove(index, lists, name) {
				console.log(this.fileList)
				console.log(index, lists, name);
				if (!this.fileList[index].response.code) {
					let data = this.fileList[index].response.data;
					console.log(data)
					this.taskForm.removeFiles.push(data.id);
					let idx = this.taskForm.taskFiles.findIndex(el => {
						return el.id == data.id;
					})
					if (idx > -1) this.taskForm.taskFiles.splice(idx, 1);
				}
				this.fileList.splice(index, 1);
			},
			confirmAssign(e){
				let orgUserArr = [],nameArr =[];
				e.forEach(el=>{
					// orgUserArr.push({
					// 	excuteType: "",
					// 	groupAllId: el.groupAllId,
					// 	groupId: el.groupId,
					// 	groupName: el.groupName ? el.groupName : el.userType == 1 ? el.fullName : el.name,
					// })
					nameArr.push(el.groupName ? el.groupName : el.userType == 1 ? el.fullName : el.name)
				})
				this.makeExecutesText = nameArr.toString();
				this.taskForm.makeExecutes = e;
			},
			doneTimeCaledarConfirm(e) {
				this.taskForm.endTime = e.result;
				this.taskForm.doneTime = e.result;
			},
			verifyForm(type){
				this.$refs.uForm.validate(valid => {
					if (valid) {
						// 任务要求
						this.taskForm.reportRequireCode =[];
						this.taskForm.reportRequireName =[];
						this.reportList.forEach((el, idx) => {
							if (el.checked) {
								this.taskForm.reportRequireCode.push(el.value);
								this.taskForm.reportRequireName.push(el.name);
							}
						})
						this.taskForm.reportRequire = this.taskForm.reportRequireCode[this.taskForm.reportRequireCode.length-1];
						this.taskForm.reportRequireCode = this.taskForm.reportRequireCode.toString();
						this.taskForm.reportRequireName = this.taskForm.reportRequireName.toString();
						// 循环文件列表对应文件uploadType
						this.taskForm.uploadType = [];
						if (this.taskForm.taskFiles.length > 0) {
							this.taskForm.taskFiles.forEach(el => {
								//picture：图片audio：音频video：视频 document文档
								if (this.$setting.isAudio(el.fileExt)) this.taskForm.uploadType.push(
									'audio');
								if (this.$setting.isVideo(el.fileExt)) this.taskForm.uploadType.push(
									'video');
								if (this.$setting.isPicture(el.fileExt)) this.taskForm.uploadType.push(
									'picture');
								if (this.$setting.isDocument(el.fileExt)) this.taskForm.uploadType.push(
									'document');
							})
						}
						
						if (type == 'publish') {
							//您是否要发布该任务，发布成功后不能再次修改该任务内容？
							uni.showModal({
								confirmColor: this.vuex_main_color,
								content: "您是否要发布该任务，发布成功后不能再次修改该任务内容？",
								success: (e) => {
									if (e.confirm) {
										this.$u.uShowLoading();
										this.saveOrUpdateTaskManage(type);
									}
								}
							})
							return false;
						}
						this.$u.uShowLoading();
						this.saveOrUpdateTaskManage(type);
					}else{
						
					}
				})
			},
			saveOrUpdateTaskManage(type){
				let params = this.$u.deepClone(this.taskForm);
				if (type == 'save') params.publishStatus = 0;
				if (type == 'publish') params.publishStatus = 1;
				params.makeExecutes = [];
				this.taskForm.makeExecutes.forEach(el => {
					params.makeExecutes.push({
						groupId: el.groupId,
						groupName: el.fullName || el.name || el.groupName,
						excuteType: el.excuteType ? el.excuteType : el.userType == 1 ? 0 :1, //执行范围0人员1单位2角色
						groupAllId: el.groupAllId ,//单位id全路径
						unitId:!el.userType?el.groupId:el.orgId ||el.unitId,
						unitName:!el.userType?el.groupName|| el.name:el.orgName||el.unitName,
						makeId:this.taskForm.id
					})
				})
				this.$u.api.task.makeSaveOrUpdate(params).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						this.$u.toast("操作成功");
						this.taskForm.id = data.id;
						this.taskForm.publishStatus = data.publishStatus;
						this.formDisabled = this.taskForm.publishStatus == 1;
						this.taskForm.removeFiles = [];
					}
				}).catch(err=>{
					console.log(err)
				})
			},
			makeManageSelectById(){
				this.$u.api.task.makeManageSelectById({id:this.taskForm.id}).then(res=>{
					const {
						code,
						data
					} = res;
					if (!code) {
						Object.keys(this.taskForm).forEach(key => {
							this.taskForm[key] = data[key];
							// if (key == "doneTime") {
							// 	// this.taskForm[key] = data.beginTime + "~" + data.endTime;
							// 	this.taskForm[key] = data.endTime;
							// }
						})
						this.reportList.forEach(el=>{
							if(this.taskForm.reportRequireCode.includes(el.value)){
								el.checked = !el.checked;
							}
						})
						this.taskForm.removeFiles = [];
						this.taskForm.makeExecutes = !this.taskForm.makeExecutes ? [] : this.taskForm.makeExecutes;
						let a = [];
						this.taskForm.makeExecutes.forEach(el => {
							a.push(el.groupName)
						})
						this.makeExecutesText = a.toString();
						this.taskForm.taskFiles = !this.taskForm.taskFiles ? [] : this.taskForm.taskFiles;
						this.taskForm.taskFiles.forEach(el => {
							// el.url = this.$setting.baseURL + el.uploadUrl;
							el.response = {};
							el.response.code = 0;
							el.response.data = {
								id: el.id
							};
							this.fileList.push({
								...el,
								url: this.$setting.baseURL + el.uploadUrl
							})
						})
						this.formDisabled = this.taskForm.publishStatus == 1;
					}
				})
			},
			resetForm() {
				// 重置表单
				this.$refs.uForm.resetFields();
				this.taskForm.makeExecutes = [];
				this.taskForm.taskFiles = [];
				this.fileList.forEach(el=>{
					if(!el.response.code){
						this.taskForm.removeFiles.push(el.response.data.id);
					}
				})
				this.fileList = [];
				
				this.$refs.upload.clear();
				this.makeExecutesText = "";
				this.reportList.forEach(el => {
					el.checked = false;
				})
			},
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		min-height: 100%;
		background: #fff;
	}

	.container {
		.page-scroll_view {
			height: 100%;
			padding-bottom: 130rpx !important;
			box-sizing: border-box;

			.task-remark_form_item {
				/deep/ {
					.u-form-item--left {
						align-items: flex-start;
					}
				}
			}
		}

		.footer {
			width: 100%;
			height: 120rpx;
			position: fixed;
			bottom: 0;
			left: 0;
			background: $my-bg-color-white;
			z-index: 11;

			/deep/ {
				.u-btn::after {
					border-radius: 0;
					border: 0;
				}
			}
		}
	}
</style>
