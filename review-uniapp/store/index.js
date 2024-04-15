import Vue from 'vue'
import Vuex from 'vuex'
Vue.use(Vuex)

let lifeData = {};

try {
	// 尝试获取本地是否存在lifeData变量，第一次启动APP时是不存在的
	lifeData = uni.getStorageSync('reviewLifeData');
} catch (e) {

}

// 需要永久存储，且下次APP启动需要取出的，在state中的变量名
let saveStateKeys = ['vuex_user', 'vuex_hasLogin', 'vuex_token', 'vuex_publicKey', 'vuex_lastReqTime',
	'vuex_privateKey', 'vuex_taskType','vuex_tabbar'
];

// 保存变量到本地存储中
const saveLifeData = function(key, value) {
	// 判断变量名是否在需要存储的数组中
	if (saveStateKeys.indexOf(key) != -1) {
		// 获取本地存储的lifeData对象，将变量添加到对象中
		let tmp = uni.getStorageSync('reviewLifeData');
		// 第一次打开APP，不存在lifeData变量，故放一个{}空对象
		tmp = tmp ? tmp : {};
		tmp[key] = value;
		// 执行这一步后，所有需要存储的变量，都挂载在本地的lifeData对象中
		uni.setStorageSync('reviewLifeData', tmp);
	}
}
const store = new Vuex.Store({
	state: {
		// 如果上面从本地获取的lifeData对象下有对应的属性，就赋值给state中对应的变量
		// 加上vuex_前缀，是防止变量名冲突，也让人一目了然
		vuex_user: lifeData.vuex_user ? lifeData.vuex_user : {},
		vuex_token: lifeData.vuex_token ? lifeData.vuex_token : '',
		vuex_publicKey: lifeData.vuex_publicKey ? lifeData.vuex_publicKey : '',
		vuex_lastReqTime: lifeData.vuex_lastReqTime ? lifeData.vuex_lastReqTime : '',
		vuex_hasLogin: lifeData.vuex_hasLogin ? lifeData.vuex_hasLogin : false,
		vuex_privateKey: lifeData.vuex_privateKey ? lifeData.vuex_privateKey : "",
		vuex_taskType: lifeData.vuex_taskType ? lifeData.vuex_taskType : "",
		// 如果vuex_version无需保存到本地永久存储，无需lifeData.vuex_version方式
		vuex_version: '1.0.0',
		vuex_demo: '绛紫',
		vuex_main_color: "#0076F6",
		vuex_defalut_color: "#666666",
		vuex_loadingStatus: {
			status: "loadmore",
			loadText: {
				loadmore: '轻轻上拉',
				loading: '努力加载中',
				nomore: '实在没有了'
			},
			iconType: 'flower',
		},
		vuex_midButtonShow:false,
		vuex_midbuttonleft:"50%",
		vuex_tabbar:lifeData.vuex_tabbar ? lifeData.vuex_tabbar : [
			// {
			// 	iconPath: "shouye",
			// 	selectedIconPath: "shouyexuanzhong",
			// 	text: '首页',
			// 	pagePath: '/pages/index/index',
			// 	customIcon: true
			// },
			// {
			// 	iconPath: "daiban",
			// 	selectedIconPath: "daiban1",
			// 	text: '待办',
			// 	pagePath: '/pages/todo/todo',
			// 	customIcon: true
			// },
			// {
			// 	iconPath: "https://cdn.uviewui.com/uview/common/min_button.png",
			// 	selectedIconPath: "https://cdn.uviewui.com/uview/common/min_button_select.png",
			// 	text: '发布',
			// 	midButton: true,
			// 	midButtonSize:"180",
			// 	customIcon: false,
			// },
			// // {
			// // 	iconPath: "tongxunlu",
			// // 	selectedIconPath: "bg-maillist",
			// // 	text: '通讯录',
			// // 	pagePath: '/pages/addressBook/addressBook',
			// // 	customIcon: true
			// // },
			// {
			// 	iconPath: "wode",
			// 	selectedIconPath: "wodedangxuan",
			// 	text: '我的',
			// 	pagePath: '/pages/user/user',
			// 	customIcon: true
			// }
		],
		//流程发送框数据
		vuex_flowSend: {},
		//流程撤办框数据
		vuex_flowCancel: {},
		//流程意见
		vuex_flowOpinion: [],
		//流程记录
		vuex_flowProcess: [],
		//流程特送
		vuex_flowSpecial: {},
		//流程按钮
		vuex_flowBtn: {
			btnList: [],
			moreBtnList: [],
			moreBtnShow: false,
			FORM_BUTTON: [{
					BUTTON_SCRIPT: "showMoreBtn()",
					BUTTON_NAME: "更多",
					BUTTON_CODE: "BTN_FORM_MORE",
					BUTTON_REALNAME: "更多",
					BUTTON_ICON: "more-dot-fill",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "closeSelf()",
					BUTTON_NAME: "关闭",
					BUTTON_CODE: "BTN_FORM_CLOSE",
					BUTTON_REALNAME: "表单关闭",
					BUTTON_ICON: "close",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "actFormSave()",
					BUTTON_NAME: "保存",
					BUTTON_CODE: "BTN_FORM_SAVE",
					BUTTON_REALNAME: "表单保存",
					BUTTON_ICON: "checkbox-mark",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "callTrashDoc();",
					BUTTON_NAME: "作废",
					BUTTON_CODE: "BTN_FORM_TRASH",
					BUTTON_REALNAME: "表单作废",
					BUTTON_ICON: "trash",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "cancelTrashDoc();",
					BUTTON_NAME: "取消作废",
					BUTTON_CODE: "BTN_FORM_RESTORE",
					BUTTON_REALNAME: "表单取消作废",
					BUTTON_ICON: "trash-fill",
					BUTTON_FORMULA: "COMMON"
				},
				// { BUTTON_SCRIPT: "DraftWord()", BUTTON_NAME: "起草正文", BUTTON_CODE: "BTN_FILE_DRAFT_WORD", BUTTON_REALNAME: "起草正文", BUTTON_ICON: "16_50.png", BUTTON_FORMULA: "COMMON" },
				// { BUTTON_SCRIPT: "ApproveWord()", BUTTON_NAME: "批阅正文", BUTTON_CODE: "BTN_FILE_APPROVE_WORD", BUTTON_REALNAME: "批阅正文", BUTTON_ICON: "16_51.png", BUTTON_FORMULA: "COMMON" },
				// { BUTTON_SCRIPT: "ViewWord()", BUTTON_NAME: "查看正文", BUTTON_CODE: "BTN_FILE_VIEW_WORD", BUTTON_REALNAME: "查看正文", BUTTON_ICON: "16_18.png", BUTTON_FORMULA: "COMMON" },
				{
					BUTTON_SCRIPT: "actFlowSend()",
					BUTTON_NAME: "发送",
					BUTTON_CODE: "BTN_FLOW_SEND",
					BUTTON_REALNAME: "发送",
					BUTTON_ICON: "zhuanfa",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "actFlowEnd()",
					BUTTON_NAME: "办理完毕",
					BUTTON_CODE: "BTN_FLOW_END",
					BUTTON_REALNAME: "办理完毕",
					BUTTON_ICON: "file-text",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "actFlowReturnBack()",
					BUTTON_NAME: "退回",
					BUTTON_CODE: "BTN_FLOW_BACK",
					BUTTON_REALNAME: "退回",
					BUTTON_ICON: "arrow-leftward",
					BUTTON_FORMULA: "COMMON"
				},
				{
					BUTTON_SCRIPT: "actFlowCancel()",
					BUTTON_NAME: "撤办",
					BUTTON_CODE: "BTN_FLOW_CANCEL",
					BUTTON_REALNAME: "撤办",
					BUTTON_ICON: "backspace",
					BUTTON_FORMULA: "COMMON"
				},
				// { BUTTON_SCRIPT: "actFlowShowGraphic()", BUTTON_NAME: "流程跟踪图", BUTTON_CODE: "BTN_FLOW_SHOWGRAPHIC", BUTTON_REALNAME: "流程跟踪图", BUTTON_ICON: "16_10.png", BUTTON_FORMULA: "COMMON" },
				// { BUTTON_SCRIPT: "actFlowOpinionView()", BUTTON_NAME: "查看意见", BUTTON_CODE: "BTN_FLOW_OPINION_VIEW", BUTTON_REALNAME: "查看意见", BUTTON_ICON: "16_10.png", BUTTON_FORMULA: "COMMON" },
				// { BUTTON_SCRIPT: "actFlowSendUrgency()", BUTTON_NAME: "催办", BUTTON_CODE: "BTN_FLOW_URGENCY", BUTTON_REALNAME: "催办", BUTTON_ICON: "16_4.png", BUTTON_FORMULA: "COMMON" },
				{
					BUTTON_SCRIPT: "actFlowCancelEnd()",
					BUTTON_NAME: "取消办毕",
					BUTTON_CODE: "BTN_FLOW_CANCEL_END",
					BUTTON_REALNAME: "流程取消办毕",
					BUTTON_ICON: "play-left",
					BUTTON_FORMULA: "COMMON"
				}
			]
		},
		vuex_bRefesh: false
	},
	mutations: {
		$uStore(state, payload) {
			// 判断是否多层级调用，state中为对象存在的情况，诸如user.info.score = 1
			let nameArr = payload.name.split('.');
			let saveKey = '';
			let len = nameArr.length;
			if (len >= 2) {
				let obj = state[nameArr[0]];
				for (let i = 1; i < len - 1; i++) {
					obj = obj[nameArr[i]];
				}
				obj[nameArr[len - 1]] = payload.value;
				saveKey = nameArr[0];
			} else {
				// 单层级变量，在state就是一个普通变量的情况
				state[payload.name] = payload.value;
				saveKey = payload.name;
			}
			// 保存变量到本地，见顶部函数定义
			saveLifeData(saveKey, state[saveKey])
		}
	}
})

export default store
