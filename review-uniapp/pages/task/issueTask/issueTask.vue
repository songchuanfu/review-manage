<template>
	<view class="container">
		<u-navbar title="任务发布" :title-size="40" back-icon-color="#fff" :background="{background:vuex_main_color}"
			title-color="#ffffff" :border-bottom="false" class="cutoms-navbar"></u-navbar>
		<scroll-view scroll-y="true" class="page-scroll_view">
			<view class="u-p-24">
				<u-form :model="taskForm" ref="uTaskForm" :labelWidth="160">
					<u-form-item label="任务标题" required="" prop="title">
						<u-input v-model="taskForm.title" :disabled="formDisabled" />
					</u-form-item>
					<u-form-item label="任务链接" required prop="taskUrl" :class="[taskForm.publishStatus ==0?'':'task-remark_form_item']">
						<u-input v-model="taskForm.taskUrl" @input="taskUriChange" :disabled="formDisabled"
							v-if="taskForm.publishStatus ==0"
							placeholder="链接以http或https开头,如:https://www.xxx.com"/>
						<view class="link-style" v-else
							@click="$u.openURLOROpenApp(taskForm.taskUrl.replace('#/', ''))">
							{{taskForm.taskUrl}}
						</view>
					</u-form-item>
					<u-form-item label="任务要求" required prop="demandCode">
						<u-checkbox-group :active-color="vuex_main_color">
							<template v-for="(item, index) in taskDemandList">
								<u-checkbox v-model="item.checked" :name="item.itemKey" v-if="item.show" :key="index"
									:disabled="formDisabled">
									{{ item.itemValue }}
								</u-checkbox>
							</template>
						</u-checkbox-group>
					</u-form-item>
					<u-form-item label="分享渠道" required prop="shareChannelCode" class="task-remark_form_item">
						<u-checkbox-group>
							<u-checkbox v-model="item.checked" v-for="(item, index) in taskShareChannelList"
								:key="index" :name="item.itemKey" :disabled="formDisabled">
								{{ item.itemValue }}
							</u-checkbox>
						</u-checkbox-group>
					</u-form-item>
					<u-form-item label="完成期限" required prop="endTime">
						<u-input v-model="taskForm.endTime" disabled @click="doneTimeCaledarShow = true"
							placeholder="请选择完成期限" />
					</u-form-item>
					<u-form-item label="完成方式">
						<u-radio-group v-model="taskForm.doneMethod">
							<u-radio v-for="(item, index) in doneModeList" :key="index" :name="item.val"
								:disabled="formDisabled">
								{{item.name}}
							</u-radio>
						</u-radio-group>
					</u-form-item>
					<u-form-item label="任务说明" class="task-remark_form_item" prop="remark">
						<u-input v-model="taskForm.remark" type="textarea" border :disabled="formDisabled" :height="80"
							:auto-height="false" />
					</u-form-item>
					<u-form-item label="附件" class="task-remark_form_item">
						<u-upload :action="action" ref="upload" show-progress :header="uploadHeader"
							:deletable="taskForm.publishStatus ==0" :custom-btn="!(taskForm.publishStatus ==0)"
							:file-list="fileList" @on-remove="fileRemove" :before-remove="removeBefore"
							:max-size="10 * 1024 * 1024" @on-success="uploadSuccess">
						</u-upload>
					</u-form-item>
					<u-form-item label="组织类型" class="task-remark_form_item" required prop="taskExecutes">
						<u-radio-group v-model="taskForm.organizeType">
							<u-radio @change="organizeTypeChange" v-for="(item, index) in organizeTypeList" :key="index"
								:name="item.value" :disabled="formDisabled">
								{{item.name}}
							</u-radio>
						</u-radio-group>
					</u-form-item>
					<u-form-item label="执行范围" class="task-remark_form_item" required prop="taskExecutes">
						<u-input v-model="taskExecutesText" type="textarea" disabled @click="taskOrgTreeShow = true"
							placeholder="请选择执行范围" v-if="taskForm.organizeType ==0" />
						<view class="" v-else>
							<u-checkbox-group>
								<u-checkbox v-model="item.checked" v-for="(item, index) in taskRoleConfigList"
									:key="index" :name="item.itemKey" :disabled="formDisabled">{{item.itemValue}}
								</u-checkbox>
							</u-checkbox-group>
						</view>
					</u-form-item>
				</u-form>
			</view>
		</scroll-view>
		<view class="footer u-border-top u-flex">
			<u-button :customStyle="footerBtnCustomStyle" @click="$u.back()">
				<u-icon name="arrow-leftward" size="30" margin-top="10" :color="vuex_main_color" label="关闭"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
				<!-- 	<view class="btn-content">
					<u-icon name="arrow-leftward"></u-icon>
					<view class="">关闭</view>
				</view> -->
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
		<u-popup v-model="taskOrgTreeShow" mode="right" width="100%">
			<taskOrgTreeComponents @cancel="taskOrgTreeShow = false" @confirm="confirmAssign"
				:defaultTree="taskForm.taskExecutes"></taskOrgTreeComponents>
		</u-popup>
		<u-calendar v-model="doneTimeCaledarShow" mode="date" @change="doneTimeCaledarConfirm" max-date="2099-12-31">
		</u-calendar>
	</view>
</template>

<script>
	const sign = require("@/common/js/sign.js")
	export default {
		data() {
			return {
				taskForm: {
					id: "",
					title: "",
					taskUrl: "",
					doneMethod: 0,
					taskExecutes: [],
					remark: "",
					shareChannelName: "",
					shareChannelCode: "",
					demandCode: '',
					demandName: '',
					doneTime: "",
					taskFiles: [],
					uploadType: [],
					removeFiles: [],
					beginTime: "",
					endTime: "",
					publishStatus: 0,
					organizeType: 0,
					roleCode: "",
					roleName: "",
				},
				taskDemandList: [],
				taskShareChannelList: [],
				taskUrlDemandList: [],
				taskRoleConfigList: [],
				doneModeList: [{
					name: "手动",
					val: 0
				}, {
					name: "自动",
					val: 1
				}],
				organizeTypeList: [{
					name: "按单位",
					value: 0
				}, {
					name: "按类型",
					value: 1
				}],
				doneTimeCaledarShow: false,
				action: "",
				fileList: [],
				uploadHeader: {},
				footerBtnCustomStyle: {
					lineHeight: "normal",
				},
				taskOrgTreeShow: false,
				taskExecutesText: "",
				taskFormRules: {
					title: [{
						required: true,
						message: '请输入任务标题',
						trigger: ['change', 'blur'],
					}, ],
					taskUrl: [{
						required: true,
						message: '请输入任务链接',
						trigger: ['change', 'blur'],
					}, ],
					shareChannelCode: [{
						validator: (rule, value, callback) => {
							let ruleBol = false;
							this.taskShareChannelList.forEach(el => {
								if (el.checked) {
									ruleBol = true;
								}
							})
							return ruleBol;
						},
						message: '请选择分享渠道'
					}, ],
					demandCode: [{
						validator: (rule, value, callback) => {
							let ruleBol = false;
							this.taskDemandList.forEach(el => {
								if (el.show && el.checked) {
									ruleBol = true;
								}
							})
							return ruleBol;
						},
						message: '请选择任务要求'
					}, ],
					taskExecutes: [{
						validator: (rule, value, callback) => {
							if (!this.taskForm.organizeType) {
								return value.length > 0;
							}
							if (this.taskForm.organizeType) {
								let bol = false;
								this.taskRoleConfigList.forEach(el => {
									if (el.checked) {
										bol = true;
									}
								})
								return bol;
							}
						},
						message: '请选择执行范围'
					}, ],

					endTime: [{
						required: true,
						message: '请选择完成期限',
						trigger: ['change', 'blur'],
					}, ],
				},
				formDisabled: false
			};
		},
		async onLoad(options) {
			this.$u.uShowLoading();
			await this.getDict("taskDemand");
			await this.getDict("taskShareChannel");
			await this.getDict("taskUrlDemand");
			await this.getDict("taskRoleConfig");
			if (options.id) {
				this.taskForm.id = options.id;
				setTimeout(() => {
					this.$u.uShowLoading();
					this.getTaskManageById();
				}, 500)
			}
			this.action =
				`${this.$setting.baseURL}/taskFile/upload?fileBizName=taskFile&access_token=${this.vuex_token.access_token}`;
			let headers = sign.getSignHeadersByToken(this.vuex_token, {
				url: this.action,
				data: {},
				responseType: "blob",
				header: {
					"Contnet-Type": 'multipart/form-data'
				}
			});
			for (var i = 0; i < headers.length; i++) {
				this.uploadHeader[headers[i].name] = headers[i].value;
			}
			this.uploadHeader.Authorization = 'Bearer ' + this.vuex_token.access_token;
		},
		onReady() {
			this.$refs.uTaskForm.setRules(this.taskFormRules);
		},
		onBackPress(event) {
			if (this.taskOrgTreeShow) {
				this.taskOrgTreeShow = !this.taskOrgTreeShow;
				return true;
			}
		},
		methods: {
			organizeTypeChange(e) {
				// 组织类型切换
				this.taskForm.roleCode = "";
				this.taskForm.roleName = "";
				this.taskForm.taskExecutes = [];
				this.taskExecutesText = "";
				this.taskRoleConfigList.forEach((el, idx) => {
					el.checked = false;
				})
			},
			verifyForm(type) {
				// 校验表单  保存||发布任务
				console.log(type)
				this.$refs.uTaskForm.validate(valid => {
					if (valid) {
						console.log('验证通过');
						this.taskForm.demandCode = "";
						this.taskForm.demandName = "";
						this.taskForm.shareChannelCode = "";
						this.taskForm.shareChannelName = "";
						this.taskForm.roleCode = "";
						this.taskForm.roleName = "";
						this.taskDemandList.forEach((el, idx) => {
							if (el.show && el.checked) {
								this.taskForm.demandCode += el.itemKey + ","
								this.taskForm.demandName += el.itemValue + ","
							}
						})
						this.taskShareChannelList.forEach((el, idx) => {
							if (el.checked) {
								this.taskForm.shareChannelCode += el.itemKey + ","
								this.taskForm.shareChannelName += el.itemValue + ","
							}
						})
						this.taskRoleConfigList.forEach((el, idx) => {
							if (el.checked) {
								this.taskForm.roleCode += el.itemKey + ","
								this.taskForm.roleName += el.itemValue + ","
							}
						})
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
					} else {
						console.log('验证失败');
					}
				});
			},
			saveOrUpdateTaskManage(type) {
				let params = this.$u.deepClone(this.taskForm);
				if (type == 'save') params.publishStatus = 0;
				if (type == 'publish') params.publishStatus = 1;
				params.taskExecutes = [];
				this.taskForm.taskExecutes.forEach(el => {
					console.log(el)
					params.taskExecutes.push({
						id: "",
						taskId: this.taskForm.id,
						groupId: el.groupId,
						groupName: el.fullName || el.name || el.groupName,
						excuteType: el.excuteType ? el.excuteType : el.userType == 1 ? 0 :
						1, //执行范围0人员1单位2角色
						groupAllId: el.groupAllId, //单位id全路径
						unitId: !el.userType ? el.groupId : el.orgId || el.unitId,
						unitName: !el.userType ? el.groupName || el.name : el.orgName || el.unitName,
					})
				})
				console.log(params);
				this.$u.api.task.saveOrUpdateTaskManage(params).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						this.$u.toast("操作成功");
						this.taskForm.id = data.id;
						this.taskForm.publishStatus = data.publishStatus;
						this.formDisabled = this.taskForm.publishStatus == 1;
					}
				})
			},
			taskUriChange() {
				// 根据链接匹配可选的任务要求
				let urlDemandResult = this.taskUrlDemandList.find(el => {
					console.log(this.taskForm.taskUrl.search(el.itemKey))
					return this.taskForm.taskUrl.search(el.itemKey) > -1
				})
				if (urlDemandResult) {
					this.taskDemandList.forEach(el => {
						if (urlDemandResult.itemValue.search(el.itemKey) == -1) {
							el.show = false;
						} else {
							el.show = true;
						}
					})
				}
			},
			resetForm() {
				// 重置表单
				this.$refs.uTaskForm.resetFields();
				this.taskForm.taskExecutes = [];
				this.taskForm.taskFiles = [];
				this.fileList.forEach(el => {
					if (!el.response.code) {
						this.taskForm.removeFiles.push(el.response.data.id);
					}
				})
				this.fileList = [];

				this.$refs.upload.clear();
				this.taskExecutesText = "";
				this.taskDemandList.forEach(el => {
					el.checked = false;
					el.show = true;
				})
				this.taskShareChannelList.forEach(el => {
					el.checked = false
				})
			},
			confirmAssign(e) {
				// 任务范围确认
				this.taskForm.taskExecutes = e;
				let a = [];
				e.forEach(el => {
					a.push(el.groupName ? el.groupName : el.userType == 1 ? el.fullName : el.name)
				})
				this.taskExecutesText = a.toString();
				console.log(e)
			},
			doneTimeCaledarConfirm(e) {
				console.log(e)
				// this.taskForm.beginTime = e.result;
				this.taskForm.endTime = e.result;
				// this.taskForm.doneTime = e.startDate + " ~ " + e.endDate
				this.taskForm.doneTime = e.result
			},
			removeBefore(index, lists, ) {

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
			uploadSuccess(data, index, lists, name) {
				console.log(lists)
				this.fileList = JSON.parse(JSON.stringify(lists))
				if (!data.code) {
					this.taskForm.taskFiles.push(data.data);
				}
			},
			getDict(key) {
				this.$u.api.admin.getItemsByDictKey(key).then(res => {
					//console.log('字典取值： '+ JSON.stringify(res.data))
					if (res.data.length) {
						res.data.forEach(el => {
							el.show = true;
							el.checked = false;
						})
						this.$data[key + "List"] = res.data;
					}
				})
			},
			getTaskManageById() {
				this.$u.api.task.getTaskManageById({
					id: this.taskForm.id
				}).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						console.log(data)
						Object.keys(this.taskForm).forEach(key => {
							this.taskForm[key] = data[key];
							// if (key == "doneTime") {
							// 	this.taskForm[key] = data.beginTime + "~" + data.endTime;
							// }
						})
						this.taskForm.removeFiles = [];
						this.taskForm.taskExecutes = !this.taskForm.taskExecutes ? [] : this.taskForm.taskExecutes;
						this.taskForm.roleCode = !this.taskForm.roleCode ? "" : this.taskForm.roleCode;
						let a = [];
						this.taskForm.taskExecutes.forEach(el => {
							// el.scopeId = el.id
							a.push(el.groupName)
						})
						this.taskRoleConfigList.forEach(el => {
							if (this.taskForm.roleCode.indexOf(el.itemKey) > -1) {
								el.checked = true;
							}
						})
						this.taskExecutesText = a.toString();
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
						let demandCodeArr = !this.taskForm.demandCode ? [] : this.taskForm.demandCode.split(",");
						let shareChannelCode = !this.taskForm.shareChannelCode ? [] : this.taskForm
							.shareChannelCode.split(",");
						demandCodeArr.forEach(el => {
							this.taskDemandList.forEach(e => {
								if (el == e.itemKey) {
									e.checked = true
								}
							})
						})
						shareChannelCode.forEach(el => {
							this.taskShareChannelList.forEach(e => {
								if (el == e.itemKey) {

									e.checked = true
								}
							})
						});
						this.formDisabled = this.taskForm.publishStatus == 1;
					}
				})
			},

		},
		onUnload() {
			uni.hideLoading()
		}
	}
</script>

<style lang="scss" scoped>
	page,
	.container {
		min-height: 100%;
		background: #fff;

		.page-scroll_view {
			// /* #ifdef H5 */
			// height: calc(100% - 140rpx);
			// /* #endif */
			// /* #ifdef APP-PLUS */
			// padding-bottom: 100rpx;
			// /* #endif */
			padding-bottom: 100rpx;

			// padding-bottom: 102rpx;
			// box-sizing: border-box;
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

			// .btn-content {
			// 	view {
			// 		line-height: normal;
			// 		color: $u-primary;
			// 	}
			// }

			/deep/ {
				.u-btn::after {
					border-radius: 0;
					border: 0;
				}
			}
		}
	}
</style>
