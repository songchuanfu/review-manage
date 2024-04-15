<template>
	<view class="container">
		<scroll-view scroll-y="true" class="page-scroll_view u-p-t-24">
			<view class="u-flex wrap" v-if="backDetail.backStatus == 1">
				<view class="">
					评分：
				</view>
				<u-rate :count="10" v-model="backDetail.score" :min-count='5' :disabled="backDetail.backStatus ==0 || backDetail.scoreFlag==1"></u-rate>
				<view class="u-m-l-20">
					{{backDetail.score}}分
				</view>
			</view>
			<view class="wrap">
				<block v-for="(item,index) in (type=='task'?taskDetailKey:makeDetailKey)" :key="index">
					<view class="u-flex u-col-top u-m-b-24 u-font-28">
						<view class="task-info_label">{{item.label}}</view>
						<view class="task-info_txt u-flex-1 u-flex u-row-between" v-if="item.key =='taskFiles'">
							<view class="" v-if="!manageDetail[item.key]">无 </view>
							<view class="file" v-for="(itm, index) in manageDetail[item.key]" :key="index">
								<u-lazy-load :image="$setting.baseURL+itm.uploadUrl" img-mode="scaleToFill"
									@click="preview({idx:index,dataKey:'manageDetail',itemKey:item.key})">
								</u-lazy-load>
							</view>
						</view>
						<view class="task-info_txt" :class="[item.key=='taskUrl'?'link-style':'']" v-else
							@click="infoClick({dataKey:'manageDetail',itemKey:item.key})"> 
							{{manageDetail[item.key]}}
						</view>
					</view>
				</block>
			</view>
			<view class="wrap">
				<block v-for="(item,index) in (type=='task'?taskBackDetailKey:makeBackDetailKey)" :key="index">
					<view class="u-flex u-col-top u-m-b-24 u-font-28">
						<view class="task-info_label">{{item.label}}</view>
						<view class="task-info_txt u-flex-1 u-flex u-row-between" v-if="item.key =='taskFiles' || item.key =='taskBackFiles'">
							<view class="" v-if="!backDetail[item.key]">无</view>
							<view class="file" v-for="(itm, index) in backDetail[item.key]" :key="index">
								<u-lazy-load :image="$setting.baseURL+itm.uploadUrl" img-mode="scaleToFill"
									@click="preview({idx:index,dataKey:'backDetail',itemKey:item.key})">
								</u-lazy-load>
							</view>
						</view>
						<view class="task-info_txt" :class="[item.key=='taskUrl'?'link-style':'']" v-else
							@click="infoClick({dataKey:'backDetail',itemKey:item.key})">
							{{backDetail[item.key]}}
						</view>
					</view>
				</block>
			</view>
		</scroll-view>
		
		<view class="footer u-border-top u-flex">
			<u-button :customStyle="footerBtnCustomStyle" @click="$u.back()">
				<u-icon name="arrow-leftward" size="30" margin-top="10" :color="vuex_main_color" label="关闭"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
			<u-button :customStyle="footerBtnCustomStyle" v-if="backDetail.scoreFlag !=1 && backDetail.id && backDetail.backStatus ==1"
				@click="verifyForm">
				<u-icon name="arrow-right-double" size="30" margin-top="10" :color="vuex_main_color" label="评分"
					label-pos="bottom" :label-color="vuex_main_color" :label-size="30"></u-icon>
			</u-button>
		</view>
	</view>
</template>

<script>
	import key from "./js/itemKeyData.js"
	export default {
		data() {
			return {
				type:'',
				makeId:"",
				backId:"",
				taskId:"",
				manageDetail:{},//任务详情
				backDetail:{
					score:5
				},//执行详情
				footerBtnCustomStyle: {
					lineHeight: "normal",
				},
				...key
			};
		},
		onLoad(options) {
			Object.keys(options).forEach(key => {
				this[key] = options[key];
			})
			this.$u.uShowLoading();
			this.getManageDetail();
			this.getBackDetail();
		},
		methods:{
			verifyForm(){
				this.$u.uShowLoading();
				let params = {
					id:this.backId,
					backStatus:1,
					score:this.backDetail.score,
					// taskId:this.taskId
				}
				this.type=='task'?params.taskId =this.taskId:params.makeId = this.makeId;
				this.$u.api.task[this.type=='task'?'saveOrUpdateBack':'makeBackSaveOrUpdateBack'](params).then(res=>{
					const {code} = res;
					if(!code){
						this.$u.toast("操作成功！")
					}
				})
			},
			preview(e) {
				console.log(e)
				let imgArr = [];
				this[e.dataKey][e.itemKey].forEach(el => {
					imgArr.push(this.$setting.baseURL + el.uploadUrl)
				})
				this.$u.previewImage(imgArr,e.idx);
			},
			infoClick(e) {
				console.log(e)
				if (e.itemKey !== 'taskUrl') return false;
				this.$u.openURLOROpenApp(this[e.dataKey][e.itemKey].replace('#/', ''))
				// this.openUrl(this[e.dataKey][e.itemKey].replace("#/", "")) //this.taskDetail[key]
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
					plus.runtime.openURL(url)
				})
				// #endif
				// #ifdef H5
				// alert(schemeURL)
				window.location.href = schemeURL;
				// #endif
			},
			getManageDetail(){
				// 获取网评制作 || 任务详情
				let params = {};
				if(this.type == "task"){
					params.id = this.taskId;
				}else{
					params.id = this.makeId;
				}
				this.$u.api.task[this.type=='task'?'getTaskManageById':'makeManageSelectById'](params).then(res=>{
					const {code,data} = res;
					if(!code){
						this.manageDetail = data;
					}
				})
			},
			getBackDetail(){
				// 获取网评制作 || 任务办理详情
				let params = {};
				if(this.type == "task"){
					params.taskid = this.taskId;
					params.backid = this.backId;
				}else{
					params.id = this.backId;
				}
				this.$u.api.task[this.type=='task'?'getSelectByTaskId':'makeBackSelectById'](params).then(res=>{
					const {code,data} = res;
					if(!code){
						this.backDetail = data;
						this.backDetail.score = !data.score?5:data.score
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
page,.container{
	height: 100%;
	background: #F2F3F5;
}
.container{
	.page-scroll_view{
		height: 100%;
		padding-bottom: 132rpx;
		box-sizing: border-box;
		
		.wrap{
			width: 93.6%;
			margin: 0 auto;
			border-radius: 8rpx;
			background: #FFFFFF;
			padding: 24rpx;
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
