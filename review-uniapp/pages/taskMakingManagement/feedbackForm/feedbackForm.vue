<template>
	<view class="container u-p-t-24">
		<view class="u-flex mark-detail u-p-20 u-m-b-24"  v-if="feedBackForm.backStatus ==1">
			<view class="second-text">
				成果评分：
			</view>
			<u-rate :count="10" v-model="feedBackForm.score" :min-count='5' :disabled="true"></u-rate>
			<view class="u-m-l-20">
				{{feedBackForm.score}}分
			</view>
		</view>
		<view class="mark-detail u-p-20">
			<view class="u-font-32 u-m-b-24" style="font-weight: bold;">
				{{markDetail.title}}
			</view>
			<block v-for="(item,index) in taskDetailKey" :key="index">
				<view class="u-flex u-col-top u-m-b-24 u-font-28">
					<view class="task-info_label">{{item.label}}</view>
					<view class="task-info_txt u-flex-1 u-flex u-row-between" v-if="item.key =='taskFiles'">
						<view class="" v-if="!markDetail[item.key]">无</view>
						<view class="file" v-for="(item, index) in markDetail[item.key]" :key="index">
							<u-lazy-load :image="$setting.baseURL+item.uploadUrl" img-mode="top left"
								@click="preview(index)">
							</u-lazy-load>
						</view>
					</view>
					<view class="task-info_txt" :class="[item.key=='taskUrl'?'link-style':'']" v-else @click="$u.openURLOROpenApp(markDetail[item.key].replace('#/', ''))">
						{{markDetail[item.key]}}
					</view>
				</view>
			</block>
		</view>
		
		<!-- 反馈表单 -->
		<view class="feed-back-form">
			<u-form :model="feedBackForm" ref="uForm" >
				<u-form-item label="任务链接" required prop="taskUrl" label-position="top">
					<u-input v-model="feedBackForm.taskUrl" :disabled="formDisabled" v-if="feedBackForm.backStatus ==0" placeholder="链接以http或https开头,如:https://www.xxx.com" />
					<view class="link-style" v-else @click="$u.openURLOROpenApp(feedBackForm.taskUrl.replace('#/', ''))">
						{{feedBackForm.taskUrl}}
					</view>
				</u-form-item>
				<u-form-item label="任务说明" class="task-remark_form_item" prop="commentTxt" label-position="top" >
					<u-input v-model="feedBackForm.commentTxt" type="textarea" border :disabled="formDisabled" :height="80"
						:auto-height="false" />
				</u-form-item>
				<u-form-item label="反馈附件" class="task-remark_form_item" label-position="top">
					<u-upload :action="uploadParams.action" :formData="uploadFormData" ref="upload" show-progress
						:deletable="feedBackForm.backStatus ==0" :custom-btn="!(feedBackForm.backStatus ==0)"
						:header="uploadParams.uploadHeader" :file-list="fileList" @on-remove="fileRemove"
						:max-size="maxSize" @on-success="uploadSuccess">
					</u-upload>
				</u-form-item>
			</u-form>
		</view>
		
		<!-- 底部按钮 -->
		<view class="footer u-border-top u-flex">
			<u-button :customStyle="footerBtnCustomStyle" @click="$u.back()">
				<u-icon name="arrow-leftward" size="30" margin-top="10" :color="vuex_main_color" label="关闭"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" @click="verifyForm('execute')"
				v-if="feedBackForm.backStatus ==0 && feedBackForm.id">
				<u-icon name="arrow-right-double" size="30" margin-top="10" :color="vuex_main_color" label="确认执行"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				id: "",
				markDetail: {
					title: "",
					createName: "",
					phone: "",
					remark: "",
					reportRequireName: "",
					reportRequireCode: "",
					taskFiles: []
				},
				feedBackForm: {
					backStatus:0,
					id:"",
					taskUrl:"",
					commentTxt:"",
					uploadType:[],
					taskFiles:[],
					makeId:"",
					score:5
				},
				formDisabled:false,
				footerBtnCustomStyle: {
					lineHeight: "normal",
				},
				taskDetailKey: [{
						label: "任务要求",
						key: "reportRequireName"
					},
					{
						label: "联系人",
						key: "createName"
					},
					{
						label: "联系电话",
						key: "phone"
					},
					{
						label: "任务说明",
						key: "remark"
					},
					{
						label: "任务附件",
						key: "taskFiles"
					}
				],
				// 上传组件相关参数
				uploadParams:{},
				fileList:[],
				maxSize:10 * 1024 * 1024,
				uploadFormData:{},
				// 上传组件相关参数 END
				formRules:{
					taskUrl: [{
						required: true,
						message: '请输入任务链接',
						trigger: ['change', 'blur'],
					}, ],
				}
			};
		},
		onLoad(options) {
			this.id = options.id;
			this.uploadParams = this.$u.uploadModuleParams("makeBackFile");
			this.uploadFormData.makeId = this.id;
			this.getMarkDetail();
			this.getFeedBackDetail();
		},
		onReady() {
			this.$refs.uForm.setRules(this.formRules);
		},
		methods: {
			verifyForm(type){
				this.$refs.uForm.validate(valid => {
					if(valid){
						this.feedBackForm.uploadType = [];
						if (this.feedBackForm.taskFiles.length > 0) {
							this.feedBackForm.taskFiles.forEach(el => {
								//picture：图片audio：音频video：视频 document文档
								if (this.$setting.isAudio(el.fileExt)) this.feedBackForm.uploadType.push('audio');
								if (this.$setting.isVideo(el.fileExt)) this.feedBackForm.uploadType.push('video');
								if (this.$setting.isPicture(el.fileExt)) this.feedBackForm.uploadType.push('picture');
								if (this.$setting.isDocument(el.fileExt)) this.feedBackForm.uploadType.push('document');
							})
						}
						if (type == 'execute') {
							//您是否要确认执行该任务，确认执行成功后不能再次修改该任务内容？
							uni.showModal({
								confirmColor: this.vuex_main_color,
								content: "您是否要确认执行该任务，确认执行成功后不能再次修改该任务内容？",
								success: (e) => {
									if (e.confirm) {
										this.$u.uShowLoading();
										this.executeOrSave(type);
									}
								}
							})
							return false;
						}
					}
				})
			},
			executeOrSave(type){
				let params = this.$u.deepClone(this.feedBackForm);
				if (type == 'save') params.backStatus = 0;
				if (type == 'execute') params.backStatus = 1;
				this.$u.api.task.makeBackSaveOrUpdateBack(params).then(res=>{
					const {
						code,
						data
					} = res;
					if (!code) {
						this.$u.toast("操作成功");
						this.feedBackForm.backStatus = params.backStatus;
					}
				})
			},
			uploadSuccess(data, index, lists, name) {
				console.log(lists)
				this.fileList = JSON.parse(JSON.stringify(lists))
				if (!data.code) {
					this.feedBackForm.taskFiles.push(data.data);
				}
			},
			fileRemove(index, lists, name) {
				console.log(this.fileList)
				console.log(index, lists, name);
				if (!this.fileList[index].response.code) {
					let data = this.fileList[index].response.data;
					console.log(data)
					this.feedBackForm.removeFiles.push(data.id);
					let idx = this.feedBackForm.taskBackFiles.findIndex(el => {
						return el.id == data.id;
					})
					if (idx > -1) this.feedBackForm.taskBackFiles.splice(idx, 1);
				}
				this.fileList.splice(index, 1);
			},
			preview(e) {
				let imgArr = [];
				this.markDetail.taskFiles.forEach(el => {
					imgArr.push(this.$setting.baseURL + el.uploadUrl)
				})
				this.$u.previewImage(imgArr,e);
			},
			getMarkDetail() {
				// 制作详情
				this.$u.uShowLoading();
				this.$u.api.task.makeManageSelectById({
					id: this.id
				}).then(res => {
					const {code,data} = res;
					if (!code) {
						Object.keys(this.markDetail).forEach(key => {
							this.markDetail[key] = data[key];
						})
					}
				})
			},
			getFeedBackDetail() {
				// 反馈详情
				this.$u.uShowLoading();
				this.$u.api.task.makeBackMakeByUserId({
					makeid: this.id
				}).then(res => {
					const {code,data} = res;
					if (!code) {
						Object.keys(this.feedBackForm).forEach(key => {
							this.feedBackForm[key] = data[key];
						})
						this.formDisabled = this.feedBackForm.backStatus ==1;
						this.feedBackForm.removeFiles =[];
						this.feedBackForm.uploadType = !this.feedBackForm.uploadType?[]:this.feedBackForm.uploadType;
						this.feedBackForm.taskFiles = !this.feedBackForm.taskFiles?[]:this.feedBackForm.taskFiles;
						this.feedBackForm.taskFiles.forEach(el => {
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
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.container {
		min-height: 100%;
		background: $my-bg-main-color;
		padding-bottom: 140rpx;
		
		.mark-detail {
			width: 93.5%;
			background: $my-bg-color-white;
			border-radius: 12rpx;
			margin: 0 auto;

			.task-info_label {
				min-width: 150rpx;
				margin-right: 22rpx;
				color: #666666;
			}

			.task-info_txt {
				word-break: break-all;
				white-space: pre-wrap;
				color: #333333;

				.file {
					width: 200rpx;
					height: 200rpx;
					border-radius: 8rpx;
					overflow: hidden;
					margin-bottom: 20rpx;
				}
			}

			.link-style {
				text-decoration: underline;
				color: $u-primary;
			}
		}
		.feed-back-form{
			width: 93.5%;
			background: $my-bg-color-white;
			border-radius: 12rpx;
			margin: 0 auto;
			margin-top: 24rpx;
			padding: 0 20rpx;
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
