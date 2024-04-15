<template>
	<view class="container u-p-t-24 u-p-b-130">
		<view class="task-info u-p-24">
			<block v-for="(item,index) in taskDetailKey" :key="index">
				<view class="u-flex u-col-top u-m-b-24 u-font-28">
					<view class="task-info_label">{{item.label}}</view>
					<view class="task-info_txt" v-if="item.key =='doneMethod'">
						{{taskDetail[item.key]=='0'?'手动':'自动'}}完成
					</view>
					<view class="task-info_txt u-flex-1 u-flex u-row-between" v-else-if="item.key =='taskFiles'">
						<view class="" v-if="!taskDetail[item.key]">无</view>
						<view class="file" v-for="(item, index) in taskDetail[item.key]" :key="index">
							<u-lazy-load :image="$setting.baseURL+item.uploadUrl" img-mode="scaleToFill"
								@click="preview(index)">
							</u-lazy-load>
						</view>
					</view>
					<view class="task-info_txt" :class="[item.key=='taskUrl'?'link-style':'']" v-else
						@click="infoClick(item.key)">
						{{taskDetail[item.key]}}
					</view>
				</view>
			</block>
		</view>

		<!-- 反馈信息 -->
		<view class="task-info">
			<view v-if="sendComment" class="m-form u-p-24">
				<view class="u-border-bottom">
					<view class="u-font-28 item-title u-p-b-15">
						评论信息 ({{taskForm.commentTxt.length}}/300)
					</view>
				</view>
				<view>
					<u-input v-model="taskForm.commentTxt" :disabled="taskForm.backStatus==1" :height="100"
						:border="true" type="textarea" :autoHeight="true" maxlength="300" placeholder="请输入评论信息"
						:custom-style="inputFont" />
				</view>
			</view>
			<view v-else class="m-form u-p-24">
				<view class="u-border-bottom">
					<view class="u-font-28 item-title u-p-b-15">
						反馈说明 ({{taskForm.commentTxt.length}}/300)
					</view>
				</view>
				<view>
					<u-input v-model="taskForm.commentTxt" :disabled="taskForm.backStatus==1" :height="100"
						:border="true" type="textarea" :autoHeight="true" maxlength="300" placeholder="请输入反馈说明"
						:custom-style="inputFont" />
					<view class="u-flex u-row-flex">
						<block v-if="taskForm.backStatus ==0">
							<view class="u-p-10" v-for="(item,index) in flagArr" :key="index">
								<u-button size="mini" shape="circle" :type="item.style? 'primary': 'default'"
									@click="setFeedbackInfo(item.label,0)">{{item.label}}</u-button>
							</view>
						</block>
					</view>
				</view>
				<view class="u-border-bottom">
					<view class="u-font-28 item-title u-p-t-15 u-p-b-15">
						反馈图片
					</view>
				</view>
				<view>
					<u-upload :action="action" :formData="uploadFormData" ref="upload" show-progress
						:deletable="taskForm.backStatus ==0" :custom-btn="!(taskForm.backStatus ==0)"
						:header="uploadHeader" :file-list="fileList" @on-remove="fileRemove"
						:max-size="10 * 1024 * 1024" @on-success="uploadSuccess">
					</u-upload>
				</view>
			</view>
		</view>

		<view class="footer u-border-top u-flex">
			<u-button :customStyle="footerBtnCustomStyle" @click="$u.back()">
				<u-icon name="arrow-leftward" size="30" margin-top="10" :color="vuex_main_color" label="关闭"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" @click="verifyForm('save')" v-if="taskForm.backStatus !=1">
				<u-icon name="checkmark" size="30" margin-top="10" :color="vuex_main_color" label="保存"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<!-- #ifdef APP-PLUS -->
			<u-button :customStyle="footerBtnCustomStyle" @click="uniShare">
				<u-icon name="share" size="30" margin-top="10" :color="vuex_main_color" label="分享" label-pos="bottom"
					:label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<!-- #endif -->
			<u-button :customStyle="footerBtnCustomStyle" @click="verifyForm('execute')"
				v-if="taskForm.backStatus ==0 && taskForm.id">
				<u-icon name="arrow-right-double" size="30" margin-top="10" :color="vuex_main_color" label="确认执行"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
		</view>

	</view>
</template>

<script>
	const sign = require("@/common/js/sign.js");
	// #ifdef APP-PLUS 
	import UniShare from 'uni_modules/uni-share/js_sdk/uni-share.js';
	const uniShare = new UniShare();
	// #endif
	export default {
		data() {
			return {
				taskForm: {
					id: "",
					taskBackFiles: [],
					backStatus: 0,
					commentTxt: "",
					uploadType: [],
					removeFiles: []
				},
				taskDetail: {},
				taskDetailKey: [{
						label: "任务标题",
						key: "title"
					},
					{
						label: "任务链接",
						key: "taskUrl"
					},
					{
						label: "任务描述",
						key: "remark"
					},
					{
						label: "任务附件",
						key: "taskFiles"
					},
					{
						label: "任务类型",
						key: "demandName"
					},
					{
						label: "任务渠道",
						key: "shareChannelName"
					},
					{
						label: "任务完成方式",
						key: "doneMethod"
					},
					{
						label: "任务时间",
						key: "taskTime"
					}
				],
				sendComment: false,
				inputFont: {
					paddingLeft: '20rpx',
					fontSize: '28rpx'
				},
				footerBtnCustomStyle: {
					lineHeight: "normal",
				},
				flagArr: [{
					label: "已点赞",
					style: false
				}, {
					label: "已分享",
					style: false
				}, {
					label: "已转发",
					style: false
				}, {
					label: "已评论",
					style: false
				}],
				action: "",
				fileList: [],
				uploadHeader: {},
				uploadFormData: {}
			};
		},
		async onLoad(options) {
			// params:{taskId:item.taskId,backid:item.id}
			// this.taskForm.id = options.backid;
			this.taskForm.taskId = options.id;
			this.$u.uShowLoading();
			await this.getSelectByTaskId();
			this.$u.uShowLoading();
			await this.getTaskManageById();
			this.uploadFormData = {
				taskid: options.taskId
			}
			this.action =
				`${this.$setting.baseURL}/taskFile/upload?fileBizName=taskBackFile&access_token=${this.vuex_token.access_token}`;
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
		onBackPress({
			from
		}) {
			if (from == 'backbutton') {
				this.$nextTick(function() {
					uniShare.hide()
				})
				return uniShare.isShow;
			}
		},
		methods: {
			uniShare() {
				uniShare.show({
					content: { //公共的分享参数配置  类型（type）、链接（herf）、标题（title）、summary（描述）、imageUrl（缩略图）
						type: 0,
						href: this.taskDetail.taskUrl,
						title: this.taskDetail.title,
						summary: '',
						imageUrl:!this.taskDetail.taskFiles?"":this.$setting.baseURL+this.taskDetail.taskFiles[0].uploadUrl
					},
					menus: [{
							"img": "/static/sharemenu/wechatfriend.png",
							"text": "微信好友",
							"share": { //当前项的分享参数配置。可覆盖公共的配置如下：分享到微信小程序，配置了type=5
								"provider": "weixin",
								"scene": "WXSceneSession"
							}
						},
						{
							"img": "/static/sharemenu/wechatmoments.png",
							"text": "微信朋友圈",
							"share": {
								"provider": "weixin",
								"scene": "WXSceneTimeline"
							}
						},
						{
							"img": "/static/sharemenu/weibo.png",
							"text": "微博",
							"share": {
								"provider": "sinaweibo"
							}
						},
						{
							"img": "/static/sharemenu/qq.png",
							"text": "QQ",
							"share": {
								"provider": "qq"
							}
						},
						{
							"img": "/static/sharemenu/copyurl.png",
							"text": "复制",
							"share": "copyurl"
						},
						{
							"img": "/static/sharemenu/more.png",
							"text": "更多",
							"share": "shareSystem"
						}
					],
					cancelText: "取消分享",
				}, e => { //callback
					console.log(uniShare.isShow);
					console.log(e);
				})
			},
			shareLink() {
				// 分享链接
				// #ifdef APP-PLUS
				plus.share.sendWithSystem({
					type: "text",
					content: '分享链接',
					href: this.taskDetail.taskUrl
				}, function() {
					console.log('分享成功');
				}, function(e) {
					console.log('分享失败：' + JSON.stringify(e));
				});
				// #endif
			},
			infoClick(key) {
				if (key !== 'taskUrl') return false;
				this.$u.openURLOROpenApp(this.taskDetail[key].replace("#/", "")) //this.taskDetail[key]
			},
			openUrl(url) {
				// https://m.weibo.cn/6456594777/4735367460686491
				let schemeURL = "";
				let i = url.lastIndexOf("\/");
				let questionIdx = url.indexOf("?");
				let articleId = url.substring(i + 1, questionIdx > -1 ? questionIdx : url.length);
				if (url.indexOf("weibo") > -1) {
					schemeURL = "sinaweibo://detail?mblogid=" + this.$u.weiboId2Mblogid(url)
				} else if (url.indexOf("weixin") > -1) {
					schemeURL = ""
				} else if (url.indexOf("163.com") > -1) {
					schemeURL = "newsapp://doc/" + url.substring(i + 1, url.indexOf("html") - 1);
				} else if (url.indexOf("toutiao") > -1) {
					// 仅支持PC端复制的链接，app复制的链接不知道长短链接转换方法无法跳转
					// schemeURL ="snssdk141://detail?groupid=7064486269967090208"
					let u = url.split("/?");
					i = u[0].lastIndexOf("\/");
					articleId = u[0].substring(i + 1, u[0].length);
					console.log(u)
					schemeURL = `snssdk141://detail?groupid=${articleId}`
				} else if (url.indexOf("douyin") > -1) {
					// snssdk1128://aweme/detail/6850749343767596296
					schemeURL = ""
				} else if (url.indexOf("kwai") > -1) {
					// kwai://work/5221923782104138503
					schemeURL = ""
				} else if (url.indexOf("app.people.cn") > -1) {
					// peopleplus://firstTest?articleId=4638982066324480&type=common&sysCode=article&mw_cp_sysCode=article&mw_cp_type=common&mw_cp_articleId=4638982066324480
					// let articleId = url.substring(i + 1,url.length);
					// "newsapp://doc/"+url.substring(i + 1,url.indexOf("html")-1);
					schemeURL =
						`peopleplus://firstTest?articleId=${articleId}&type=common&sysCode=article&mw_cp_sysCode=article&mw_cp_type=common&mw_cp_articleId=${articleId}`
				} else if (url.indexOf("ifeng.com") > -1) {
					// let articleId = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
					schemeURL = `comifengnewsclient://call?type=doc&id=https://nine.ifeng.com/GetNewsDocs?aid=${articleId}`
				} else if (url.indexOf("sohu.com") > -1) {
					// https://3g.k.sohu.com/h5apps/t/feed?snstype=1&action=903&uid=930110937-6713701847661983275-U&commentId=null
					let serialId = url.substring(i + 2, questionIdx > -1 ? questionIdx : url.length);
					schemeURL = `sohunews://pr/news://newsId=${serialId}`;
				} else if (url.indexOf("qq.com") > -1) {
					// qqnews://article_9527?nm=TWF2022031400290605&chlid=news_news_top&articletype=0&startextras={"path":"a","shareinfo":"a|normal_top_fixed_bar|normal|J|"}&from=unknown&pagetype=unknown&extinfo=
					console.log(questionIdx)
					// let nm = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
					schemeURL = `qqnews://article_9527?nm=${articleId.replace(".html","")}`;
				} else if (url.indexOf("yidianzixun.com") > -1) {
					console.log(questionIdx)
					// let nm = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
					let pramsArr = url.split("?");
					i = pramsArr[0].lastIndexOf("\/");
					articleId = pramsArr[0].substring(i + 1, pramsArr[0].length);
					schemeURL =
						`yidian://deeplink?deep_data={"deep_message":{"action_method":"CLICK_DOC","docid":${articleId},"source_appid":"yidian"}}`;
				} else if (url.indexOf("tieba.baidu") > -1) {
					schemeURL = `com.baidu.tieba://`
					// com.baidu.tieba://unidispatch/pb?obj_locate=pb_footer_client_down&obj_source=wise&obj_name=pb&obj_param2=safari&has_token=1&bdid=D6A628266EF43B1A31F5E50DC6503876&qd=scheme&refer=pb&extdata=%7B%7D&fr=bpush&tid=7773842297
				} else if (url.indexOf("bbs.tianya.cn") > -1) {
					let pramsArr = url.split("-");
					schemeURL = `tianyaqing://noteDetail?categoryId=${pramsArr[1]}&noteId=${pramsArr[2]}`
					//tianyaqing://noteDetail?categoryId=funinfo&noteId=7940744
				}
				console.log(schemeURL)
				// #ifdef APP-PLUS
				plus.runtime.openURL(schemeURL, (err) => {
					console.log(err)
					// plus.runtime.openURL(url)
					uni.navigateTo({
					    url: '/pages/setting/webViewLink/webViewLink?link='+url,
						fail(err) {
							console.log(err)
						}
					});
				})
				// #endif
				// #ifdef H5
				// alert(schemeURL)
				window.location.href = schemeURL;
				// #endif
			},
			verifyForm(type) {
				this.taskForm.uploadType = [];
				if (this.taskForm.taskBackFiles.length > 0) {
					this.taskForm.taskBackFiles.forEach(el => {
						//picture：图片audio：音频video：视频 document文档
						if (this.$setting.isAudio(el.fileExt)) this.taskForm.uploadType.push('audio');
						if (this.$setting.isVideo(el.fileExt)) this.taskForm.uploadType.push('video');
						if (this.$setting.isPicture(el.fileExt)) this.taskForm.uploadType.push('picture');
						if (this.$setting.isDocument(el.fileExt)) this.taskForm.uploadType.push('document');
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
				this.$u.uShowLoading();
				this.executeOrSave(type);
			},
			executeOrSave(type) {
				let params = this.$u.deepClone(this.taskForm);
				if (type == 'save') params.backStatus = 0;
				if (type == 'execute') params.backStatus = 1;
				params.taskId = this.taskDetail.id;
				console.log(params)
				this.$u.api.task.saveOrUpdateBack(params).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						this.$u.toast("操作成功");
						this.taskForm.backStatus = params.backStatus;
					}
				})
			},
			fileRemove(index, lists, name) {
				console.log(this.fileList)
				console.log(index, lists, name);
				if (!this.fileList[index].response.code) {
					let data = this.fileList[index].response.data;
					console.log(data)
					this.taskForm.removeFiles.push(data.id);
					let idx = this.taskForm.taskBackFiles.findIndex(el => {
						return el.id == data.id;
					})
					if (idx > -1) this.taskForm.taskBackFiles.splice(idx, 1);
				}
				this.fileList.splice(index, 1);
			},
			uploadSuccess(data, index, lists, name) {
				console.log(lists)
				this.fileList = JSON.parse(JSON.stringify(lists))
				if (!data.code) {
					this.taskForm.taskBackFiles.push(data.data);
				}
			},
			setFeedbackInfo(info, flag) {
				if (this.taskForm.commentTxt.length > 0) {
					this.taskForm.commentTxt += '、' + info;
				} else {
					this.taskForm.commentTxt += info;
				}
			},
			preview(e) {
				let imgArr = [];
				this.taskDetail.taskFiles.forEach(el => {
					imgArr.push(this.$setting.baseURL + el.uploadUrl)
				})
				this.$u.previewImage(imgArr, e);
			},
			getSelectByTaskId() {
				this.$u.api.task.taskBackMakeByUserId({
					taskid: this.taskForm.taskId,
					// backid: this.taskForm.id,
					// backid
				}).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						console.log(data)
						Object.keys(this.taskForm).forEach(key => {
							this.taskForm[key] = data[key];
						})
						// this.taskForm = data;
						this.taskForm.taskBackFiles = !this.taskForm.taskBackFiles ? [] : this.taskForm
							.taskBackFiles;
						this.taskForm.removeFiles = !this.taskForm.removeFiles ? [] : this.taskForm.removeFiles;
						this.taskForm.commentTxt = !this.taskForm.commentTxt ? "" : this.taskForm.commentTxt;
						this.taskForm.taskBackFiles.forEach(el => {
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
			},
			getTaskManageById() {
				this.$u.api.task.getTaskManageById({
					id: this.taskForm.taskId
				}).then(res => {
					const {
						code,
						data
					} = res;
					if (!code) {
						this.taskDetail = data;
						// this.taskDetail.taskTime = data.beginTime + "~" + data.endTime;
						this.taskDetail.taskTime = data.endTime;
						if (this.taskDetail.shareChannelName.indexOf("微博") > -1 && this.taskDetail.demandName
							.indexOf("评论") > -
							1) {
							this.sendComment = true;
						}
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	page,
	.container {
		background: #F2F3F5;
		min-height: 100%;

		.task-info {
			width: 93.6%;
			background: #fff;
			border-radius: 8rpx;
			margin: 0 auto;
			margin-bottom: 24rpx;

			.task-info_label {
				min-width: 166rpx;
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
