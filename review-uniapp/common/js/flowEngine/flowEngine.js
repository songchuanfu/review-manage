// vm为一个Vue的实例，也即每个页面的"this"
import vm from '../../../main.js'
import * as flowBiz from "./flowBiz.js"
import * as flowForm from "./flowForm.js"

/**
 * 流程引擎核心组件
 */

const curUser = vm.vuex_user;

/**
 * 流程交互全局请求
 * @type {{}}
 */
const requestJson = {
	REQ_DRAFT: "draftrequest", // 流程起草与流程实例文档信息休息
	REQ_TRANSITION: "transitionrequest", //路径查询
	REQ_ASSIGNMENT: "assignmentrequest", //人员查询
	REQ_STATESUBMIT: "statesubmitrequest", //发送、办毕
	REQ_CANCELENDSUBMIT: "cancelendsubmitrequest", //取消办毕
	REQ_QUERY_CANCELSUBMIT: "querycancelsubmitrequest", //查询可以撤办的待办
	REQ_CANCELSUBMIT: "cancelstatesubmitrequest", //【撤办操作】第二步进行撤办操作
	REQ_QUERY_CLOSEWORKITEM: "querycloseworkitemrequest", //【结束处理】结束处理第一步请求查询哪些人员待办可以处理
	REQ_CLOSE_WORKITEM: "closeworkitemrequest", //【结束处理】根据选择的人员待办信息 结束待办处理
	REQ_QUERY_REEXECUTE_CANDIDATES: "queryreexecutecandidatesrequest", //【取消办结】第一步查询可以取消办结环节
	REQ_CANCELENDPROCESS: "cancelendprocessinstancerequest", //【取消办结】第二步与流程引擎交互
	REQ_SPECIAL_STATESUBMIT: "specialstatesubmitrequest", //【特送】
	REQ_SWITCHTEMPLATE: "switchtemplaterequest", //【流程切换】
	REQ_URGE: "urgerequest", //【手动催办】
	REQ_TODO: "todorequest", //【查询待办人员信息】
	REQ_REVOKE: "revokerequest", //【文件作废请求】
	REQ_RESUME: "resumerequest", //【取消作废】
	REQ_DELTE: "deleterequest", //删除
	REQ_FORCEEND: "forceendrequest", //强制办结
	REQ_CHECKIN: "checkinrequest", //签收
	REQ_RESUBMIT: "resubmitrequest", //补发
	REQ_HANDNOTIFY: "handnotifyrequest" //手动知会
};

/**
 * 全局流程交互对象
 * @type
 */
let flowJson = {
	docid: "", //文档id
	ptlabel: "", //流程模板标签字段
	ptversion: "", //流程模板版本字段
	piid: "", //流程实例id
	ptname: "", //流程模板名称
	companyid: curUser.companyCode, //单位id
	aiid: "", //流程环节实例id
	wiid: "", //流程待办id
	stateid: "", //流程环节id
	statename: "", //流程环节名称
	formersid: "", //前一个环节id
	pstatus: "", //流程实例状态值
	username: curUser.fullName, //用户名称
	userinfo: "", //发送生成的用户信息
	wstatus: "", //待办状态
	todouser: "", //待办用户
	todostate: "", //待办环节
	passuser: "", //经办用户
	passstate: "", //经办环节
	viewed: "", //文是否已经已阅
	oriuserinfo: "", //原始人员信息
	oriusername: "", //原始人员名称
	pdeadline: "" //流程实例办毕时限
};

/**
 * 初始化返回流程对象
 * @type {null}
 */
export let FlowEngineData = {
	requestJson: requestJson,
	flowJson: flowJson,
	curVM: null,
	engineServletUrlHttp: vm.$setting.ms_engine_api + "engine/engineRequest", //流程业务请求
	engineServletUrlCore: vm.$setting.ms_engine_api + "engine/engineServlet", //流程引擎交互请求URL
	isEngine: false,
	initResultJson: null, //包含流程环节信息与待办信息
	stateJson: null, //选择的环节信息
	processJson: null, //选择的待办信息
	TransAndUser: [], //发送获取到的路径与人员信息
	engineConfigJson: null, //流程引擎配置的参数对象
	sendJson: null,
	todoBusinessType: '', //填写意见时 触发的会签、签发等特殊内容
	xmlCancelSubmitObj: null,
}

//释放内存
export function resetParams(){
	flowJson = {
		docid: "", //文档id
		ptlabel: "", //流程模板标签字段
		ptversion: "", //流程模板版本字段
		piid: "", //流程实例id
		ptname: "", //流程模板名称
		companyid: curUser.companyCode, //单位id
		aiid: "", //流程环节实例id
		wiid: "", //流程待办id
		stateid: "", //流程环节id
		statename: "", //流程环节名称
		formersid: "", //前一个环节id
		pstatus: "", //流程实例状态值
		username: curUser.fullName, //用户名称
		userinfo: "", //发送生成的用户信息
		wstatus: "", //待办状态
		todouser: "", //待办用户
		todostate: "", //待办环节
		passuser: "", //经办用户
		passstate: "", //经办环节
		viewed: "", //文是否已经已阅
		oriuserinfo: "", //原始人员信息
		oriusername: "", //原始人员名称
		pdeadline: "" //流程实例办毕时限
	}
	FlowEngineData = {
		requestJson: requestJson,
		flowJson: flowJson,
		curVM: null,
		engineServletUrlHttp: vm.$setting.ms_engine_api + "engine/engineRequest", //流程业务请求
		engineServletUrlCore: vm.$setting.ms_engine_api + "engine/engineServlet", //流程引擎交互请求URL
		isEngine: false,
		initResultJson: null, //包含流程环节信息与待办信息
		stateJson: null, //选择的环节信息
		processJson: null, //选择的待办信息
		TransAndUser: [], //发送获取到的路径与人员信息
		engineConfigJson: null, //流程引擎配置的参数对象
		sendJson: null,
		todoBusinessType: '', //填写意见时 触发的会签、签发等特殊内容
		xmlCancelSubmitObj: null,
	}
	
}

/**
 * 流程引擎初始化函数
 * @param vmObj vue对象
 * @param FID 文档id
 * @param ptLabel 流程标签
 * @param ptVer 流程模板
 */
export function init(vmObj, FID, ptLabel, ptVer, companyId, piid, aiid, wiid, EType, EId) {
	FlowEngineData.curVM = vmObj;
	return new Promise((resolve, reject) => {
		if (vm.$u.isNullOrEmpty(FID) && vm.$u.isNullOrEmpty(ptLabel) && vm.$u.isNullOrEmpty(ptVer)) {
			vm.$u.toast("流程交互参数异常，流程退出");
			return;
		}
		if (vm.$u.isNotNullOrEmpty(FID)) FlowEngineData.flowJson.docid = FID;
		if (vm.$u.isNotNullOrEmpty(ptLabel)) FlowEngineData.flowJson.ptlabel = ptLabel;
		if (vm.$u.isNotNullOrEmpty(ptVer)) FlowEngineData.flowJson.ptversion = ptVer;
		if (vm.$u.isNotNullOrEmpty(piid)) FlowEngineData.flowJson.piid = piid;
		if (vm.$u.isNotNullOrEmpty(aiid)) FlowEngineData.flowJson.aiid = aiid;
		if (vm.$u.isNotNullOrEmpty(wiid)) FlowEngineData.flowJson.wiid = wiid;

		let postData = {};
		postData.docId = FlowEngineData.flowJson.docid;
		postData.ptLabel = FlowEngineData.flowJson.ptlabel;
		postData.ptVersion = FlowEngineData.flowJson.ptversion;
		postData.piid = FlowEngineData.flowJson.piid;
		postData.aiid = FlowEngineData.flowJson.aiid;
		postData.wiid = FlowEngineData.flowJson.wiid;
		postJSON(FlowEngineData.engineServletUrlHttp, postData).then(json => {
			if (json && json.errorCode == "0" && json.data && json.data[0]) {
				FlowEngineData.initResultJson = json.data[0];
				FlowEngineData.isEngine = true;
				FlowEngineData.engineConfigJson = typeof(json.data_desc) == "object" ? json.data_desc : JSON.parse(json.data_desc);
			}

			_initAfter(FID, ptLabel, ptVer, companyId, EType, EId).then(res => {
				resolve(res);
			});
		});
	})
}

export function _initAfter(docId, ptlabel, ptver, companyId, EType, EId) {
	return new Promise((resolve, reject) => {
		if (FlowEngineData.isEngine == true) {
			//先临时赋值 保证初始化正常进行 如果大于一条 后续选择后再进行修改
			FlowEngineData.stateJson = FlowEngineData.initResultJson.states[0];
			FlowEngineData.processJson = FlowEngineData.initResultJson.process[0];

			if (FlowEngineData.initResultJson.process.length > 1) {
				//流程引擎待办人一个流程实例具有多个环节待办  todo
				showSelectProcessWorkitemWin(FlowEngineData.initResultJson.process);
			} else {
				if (FlowEngineData.initResultJson.process.length == 1) {
					_setJSonParam(FlowEngineData.initResultJson.process[0]);
				}
			}
			_setJsonPramWithNoProcess();
		}
		flowJson.docid = vm.$u.def(FlowEngineData.flowJson.docid, docId);
		flowJson.ptlabel = vm.$u.def(FlowEngineData.flowJson.ptlabel, ptlabel);
		flowJson.ptversion = vm.$u.def(FlowEngineData.flowJson.ptversion, ptver);
		flowJson.companyid = vm.$u.def(FlowEngineData.flowJson.companyid, companyId);
		if (typeof(flowBiz.funAfterEngineFrameLoad) == 'function') {
			flowBiz.funAfterEngineFrameLoad()
		};

		/**
		 子页面调用父页面中的规约方法
		 */
		//当显示附言的方法存在时，查询附言并返回 
		if (typeof(FlowEngineData.curVM.showEngineAppertain) == 'function') {
			_engineInitAppertainNew().then(res => {
				FlowEngineData.curVM.showEngineAppertain(res);
			});
		}

		/**
		 * 当打开记录时 修改状态操作
		 */
		if (FlowEngineData.flowJson.docid && FlowEngineData.flowJson.piid) {
			let postData = {};
			// debugger
			// console.log(FlowEngineData.flowJson)
			postData.requesttype = "indexpageopenrequest";
			postData.requestmsg = vm.$u.Obj2Str({
				"piinfo": {
					"userinfo":  curUser.userName + "/" + curUser.orgCode,
					"username":  curUser.userName,
					"companyid": curUser.companyId,
					"piid": FlowEngineData.flowJson.piid,
					"docid": FlowEngineData.flowJson.docid
				}
			});
			postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
				if (json && json.errorCode == "0") {
					resolve(json);
				} else {
					vm.$u.toast("与流程交互更新状态失败");
					return;
				}
			});
		}
		resolve();
	})
}


export function _setJSonParam(todoWorkitemObject) {
	FlowEngineData.flowJson.piid = todoWorkitemObject.PROCESS_INSTANCEID; //流程实例ID
	FlowEngineData.flowJson.aiid = todoWorkitemObject.ACTIVITY_INSTANCEID; //流程环节实例ID
	FlowEngineData.flowJson.wiid = todoWorkitemObject.ID; //流程待办实例ID
	FlowEngineData.flowJson.stateid = todoWorkitemObject.STATE_ID; //流程环节ID
	FlowEngineData.flowJson.formersid = todoWorkitemObject.FORMERSID; //待办的前一个环节ID
	FlowEngineData.flowJson.pstatus = todoWorkitemObject.PSTATUS; //流程实例的状态 2001 结束 2002 在办
	FlowEngineData.flowJson.userinfo = todoWorkitemObject.USERINFO; //由流程引擎计算的待办人员的userinfo信息
	FlowEngineData.flowJson.ptlabel = todoWorkitemObject.PTLABEL;
	FlowEngineData.flowJson.ptversion = todoWorkitemObject.PTVERSION;
	FlowEngineData.flowJson.companyid = vm.$u.def(todoWorkitemObject.PTCOMPANYID, curUser.companyId); //流程模板的单位ID
	FlowEngineData.flowJson.wstatus = todoWorkitemObject.STATUS;
	FlowEngineData.flowJson.ptname = todoWorkitemObject.PT_NAME;
	FlowEngineData.flowJson.statename = todoWorkitemObject.STATE_NAME;
	FlowEngineData.flowJson.todostate = todoWorkitemObject.TODOSTATE;
	FlowEngineData.flowJson.todouser = todoWorkitemObject.TODOUSER;
	FlowEngineData.flowJson.passuser = todoWorkitemObject.PASSUSER;
	FlowEngineData.flowJson.passstate = todoWorkitemObject.PASSSTATE;
	FlowEngineData.flowJson.viewed = todoWorkitemObject.VIEWED;
	FlowEngineData.flowJson.oriuserinfo = todoWorkitemObject.ORIUSERINFO;
	FlowEngineData.flowJson.oriusername = todoWorkitemObject.ORIG_HANDLER_NAME;
	FlowEngineData.flowJson.username = todoWorkitemObject.HANDLER_NAME ? todoWorkitemObject.HANDLER_NAME : curUser.userName;

	_setJsonPramWithNoProcess();
}

export function _setJsonPramWithNoProcess() {
	FlowEngineData.flowJson.stateid = vm.$u.def(FlowEngineData.flowJson.stateid, FlowEngineData.stateJson.sid);
	FlowEngineData.flowJson.statename = vm.$u.def(FlowEngineData.flowJson.statename, FlowEngineData.stateJson.name);
	FlowEngineData.flowJson.ptname = vm.$u.def(FlowEngineData.flowJson.ptname, FlowEngineData.initResultJson.ptname);
}

/**
 * 查询附言信息
 * @returns {String}
 */
export function _engineInitAppertainNew() {
	return new Promise((resolve, reject) => {
		if (!(FlowEngineData.flowJson.piid && FlowEngineData.flowJson.aiid)) return '';
		let engineServletUrl = vm.$setting.ms_engine_api + "engine/engineQuery/queryAppertain"; //流程引擎访问的地址
		postJSON(engineServletUrl, FlowEngineData.flowJson).then(json => {
			if (json.errorCode != '0') return;
			// let innerHtml = "";
			// for (let i = 0, j = json.data.length; i < j; i++) {
			// 	innerHtml += json.data[0].USERNAME + "：" + json.data[0].CONTENT;
			// }
			// if (innerHtml != '') {
			// 	innerHtml = '附言：<span>' + innerHtml + '</span>'
			// 	resolve(innerHtml);
			// }
			resolve(json);
		});
		return '';
	})
}

/**
 * 点击保存按钮触发
 1、业务方对表单数据进行维护保存
2、调用流程引擎方法创建流程实例 此处为第二步
* @param docJson
*/
export function engineSaveFlow(docJson) {
	return new Promise((resolve, reject) => {
		//当流程实例ID为空说明还没有流程实例时创建流程实例
		//在文档保存后传递的文档参数json对象 在该对象上面添加参数
		if (vm.$u.isNullOrEmpty(FlowEngineData.flowJson.docid)) FlowEngineData.flowJson.docid = flowForm.FlowFormData.FID;
		if (vm.$u.isNotNullOrEmpty(docJson.piid) && vm.$u.isNullOrEmpty(FlowEngineData.flowJson.piid)) FlowEngineData.flowJson
			.piid = docJson.piid; //shiah新增
		if (vm.$u.isNotNullOrEmpty(docJson.wiid) && vm.$u.isNullOrEmpty(FlowEngineData.flowJson.wiid)) FlowEngineData.flowJson
			.wiid = docJson.wiid; //shiah新增
		if (vm.$u.isNotNullOrEmpty(docJson.aiid) && vm.$u.isNullOrEmpty(FlowEngineData.flowJson.aiid)) FlowEngineData.flowJson
			.aiid = docJson.aiid; //shiah新增

		var draftRequest = {
			"piinfo": {
				"userinfo": curUser.userName + "/" + curUser.orgCode, //用户ID/用组织ID
				"username": curUser.fullName, //用户名称
				"companyid": curUser.companyCode, //单位ID
				"ptlabel": FlowEngineData.flowJson.ptlabel, //流程模板标签
				"ptversion": FlowEngineData.flowJson.ptversion, //流程模板版本
				"piid": FlowEngineData.flowJson.piid, //流程实例
				"deptname": curUser.orgName,
				"sendtype": "app"
			},
			"docinfo": docJson
		}

		var postData = {};
		postData.requesttype = requestJson.REQ_DRAFT; //"draftrequest";
		postData.requestmsg = vm.$u.Obj2Str(draftRequest);

		postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
			if (json.errorCode == '0') {
				FlowEngineData.flowJson.userinfo = curUser.userName + "/" + curUser.orgCode;
				var rsJson = json.resultMsg;
				if (rsJson.aiid && rsJson.aiid != "") {
					FlowEngineData.flowJson.aiid = rsJson.aiid;
				}
				if (rsJson.wiid && rsJson.wiid != '') {
					FlowEngineData.flowJson.wiid = rsJson.wiid;
				}
				FlowEngineData.flowJson.piid = rsJson.piid;
				resolve(json);
			} else {
				vm.$u.toast(json.msg);
			}
		});
	})
}

/**
 * 作废|还原|删除文档
 * @param {String} docJson 
 * @param {String} opeType 操作类型: 1(作废)、0(还原)、-1(删除)
 * @param {Function} callback callback(json,xhr)
 * @Tag biz view form
 */
export function engineTrashOperateFlow(docJson, opeType) {
	return new Promise((resolve, reject) => {
		//当流程实例ID为空说明还没有流程实例时创建流程实例
		//在文档保存后传递的文档参数json对象 在该对象上面添加参数
		if (vm.$u.isNotNullOrEmpty(docJson.piid) && vm.$u.isNullOrEmpty(FlowEngineData.flowJson.piid)) FlowEngineData.flowJson
			.piid = docJson.piid; //shiah新增

		let trashRequest = {
			"piinfo": {
				"userinfo": curUser.userName + "/" + curUser.orgCode, //用户ID/用组织ID
				"username": curUser.fullName, //用户名称
				"companyid": curUser.companyCode, //单位ID
				"piid": FlowEngineData.flowJson.piid //流程实例
			}
		}
		let requesttype = requestJson.REQ_REVOKE;
		if (opeType == 0) requesttype = requestJson.REQ_RESUME;
		if (opeType == -1) requesttype = requestJson.REQ_DELTE;

		var postData = {};
		postData.requesttype = requesttype;
		postData.requestmsg = vm.$u.Obj2Str(trashRequest);

		postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
			if (json.errorCode == '0') {
				resolve(json);
			} else {
				vm.$u.toast(json.msg);
			}
		});
	})
}

//发送前检测
export function engineSubmitFlowFun_Check() {
	//文档保存并与流程关联后 发送方法生效
	if (vm.$u.isNullOrEmpty(FlowEngineData.flowJson.piid)) {
		vm.$u.toast("请先保存文档信息！");
		return false;
	}
	//发送前验证环节是否可用
	let validAction = FlowEngineData.stateJson.action;
	let ifValidPass = false;
	if (vm.$u.isNotNullOrEmpty(validAction)) {
		if (typeof(FlowEngineData.curVM.flow_Action_Before) == 'function') {
			let json = {};
			json.requestType = "stateAction";
			json.action = validAction;
			ifValidPass = FlowEngineData.curVM.flow_Action_Before(json);
		} else {
			ifValidPass = true;
		}
	} else {
		if (typeof(FlowEngineData.curVM.flow_Action_Before) == 'function') {
			ifValidPass = FlowEngineData.curVM.flow_Action_Before(FlowEngineData.initResultJson);
		} else {
			ifValidPass = true;
		}
	}
	//验证不通过
	if (!ifValidPass) {
		vm.$u.toast("流程发送前业务端验证不通过，流程发送终止。");
		return false;
	}
	return true;
}

/**
 * 弹出窗口中获取发送路径与人员信息
 * sTransType类型: send:发送   reject:退回  sendOther:转办 all:所有
 * @returns {*}
 */
export function getTransitionAndUser(sTransType) {
	sTransType = vm.$u.def(sTransType, 'send');
	if (sTransType == 'all') return FlowEngineData.TransAndUser || [];
	let arr = [];
	FlowEngineData.TransAndUser.forEach(function(d, i) {
		if (d.transType == sTransType) arr.push(d);
	})
	return arr;
}

/**
 * 提供外界方法
 * 根据选择路径查询发送人员
 * @param _to
 * @param _name
 * @param callback
 * @param _toNode 对于并发环节该值必须
 */
export function engineCandicationQuery(_to, _name, _isreject, _toNode) {
	return new Promise((resolve, reject) => {

		let item = TransAndUser_FindItem(_to, _isreject);
		//检查是否已经查询过用户，已有用户，不再查询
		if (item && ((item.data || []).length > 0)) {
			resolve(item);
			return;
		}

		_toNode = vm.$u.def(_toNode, "");

		let assignmentJson = {
			"piinfo": { //流程实例信息
				"userinfo": FlowEngineData.flowJson.userinfo, //该值需要与处理的待办中的人员信息匹配
				"username": FlowEngineData.flowJson.username, //用户名称
				"companyid": FlowEngineData.flowJson.companyid, //用户单位
				"piid": FlowEngineData.flowJson.piid, //流程实例ID
				"aiid": FlowEngineData.flowJson.aiid, //  环节实例ID
				"stateid": FlowEngineData.flowJson.stateid, //环节ID,
				"formersid": FlowEngineData.flowJson.formersid //前一个环节ID
			},
			"context": { //用户判断路径是否显示的变量条件
				"params": {
					"C_CurUser": "zhangsan"
				}
			},
			"tinfo": { //路径信息
				"to": _to, //路径ID
				"name": _name, //路径名称
				"reject": vm.$u.def(_isreject, false) ? true : false, //是否退回
				"toNode": _toNode //环节实际ID 并发环节使用
			}
		};

		assignmentJson.context.params = vm.$u.parseJSON(_getContextJson());

		let postData = {};
		postData.requesttype = requestJson.REQ_ASSIGNMENT;
		postData.requestmsg = vm.$u.Obj2Str(assignmentJson);
		//发送请求，获取流程引擎返回结果
		postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
			if (json.errorCode != 0) {
				vm.$u.toast(json.errorInfo || '加载路径人员失败', '加载路径人员', 5000);
				return;
			}
			let rsJson = json.resultMsg.candidates;
			item.data = rsJson;
			TransAndUser_CheckUser(item);
			resolve(item);
		});
	})
}

/**
 * 提供外界方法
 * 发送前获取路径以及当路径只有一个时包括该路径下人员
 * @param isreject
 * @param fun
 */
export function engieShowTransitionAndUser_query(isreject) {
	return new Promise((resolve, reject) => {
		let bReject = vm.$u.def(isreject, false);
		let sTransType = bReject ? 'reject' : 'send';
		let arr = getTransitionAndUser(sTransType);
		//检查是否已经查询过路径，已有路径，不再查询
		if (arr.length > 0 && !FlowEngineData.bReload) resolve(arr);
		let transitionJson = {
			"piinfo": {
				"userinfo": FlowEngineData.flowJson.userinfo, //用户ID/用组织ID
				"username": FlowEngineData.flowJson.username ? FlowEngineData.flowJson.username : curUser.userName, //用户名称
				"companyid": FlowEngineData.flowJson.companyid ? FlowEngineData.flowJson.companyid : curUser.companyId, //单位ID
				"piid": FlowEngineData.flowJson.piid, //流程实例ID 多次调用为修改操作
				"stateid": FlowEngineData.flowJson.stateid, //当前环节ID
				"aiid": FlowEngineData.flowJson.aiid, //当前环节实例ID
				"formersid": FlowEngineData.flowJson.formersid //前一个环节ID
			},
			"context": { //关联文档信息
				"params": {
					"key": "value" //流程引擎配置的流转参数等
				}
			},
			"rejectrequest": bReject, //是否退回
			"resubmitrequest": false //是否补发
		}

		transitionJson.context.params = vm.$u.parseJSON(_getContextJson());
		//引擎请求的xml串
		let postData = {};
		postData.requesttype = requestJson.REQ_TRANSITION;
		postData.requestmsg = vm.$u.Obj2Str(transitionJson);

		//发送请求，获取流程引擎返回结果
		postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
			if (json.errorCode == 0) {
				let rsJson = json.resultMsg;
				TransAndUser_PushItem(rsJson.transitions, sTransType);
				resolve();
			} else {
				vm.$u.toast(json.errorInfo);
			}

		});
	})
}

/**
 根据配置的应用接口参数，获取表单元素值
 */
export function _getContextJson(_tempFields) {
	let fields = "";
	if (_tempFields && _tempFields != "") {
		fields = _tempFields;
	} else {
		//应用接口中指定的参数名称列表 ;分隔
		fields = FlowEngineData.stateJson.fields;
	}
	if ((fields == null) || (fields == '')) return '{}';
	let arrFld = fields.split(";");
	let result = {};
	for (let i = 0, j = arrFld.length; i < j; i++) {
		try{
			let value = vm.$u.def(FlowEngineData.curVM.getFieldAttr(arrFld[i]), "");
			if (value != "") {
				if (arrFld[i].substring(0, 4) == "FLD_") {
					result[arrFld[i].substring(4)] = value;
				}
				result[arrFld[i]] = value;
			}
		}catch(e){
			//TODO handle the exception
		}
	}
	
	if (typeof(FlowEngineData.curVM.engineGetContextJson) == 'function') {
		result = FlowEngineData.curVM.engineGetContextJson(result, fields, FlowEngineData.stateJson)
	};
	return vm.$u.Obj2Str(result);
}

export function TransAndUser_FindItem(sTransTo, sTransReject, sTransType) {
	sTransType = vm.$u.def(sTransType, '');
	let bReject = vm.$u.def(sTransReject, false);
	for (let i = 0; i < FlowEngineData.TransAndUser.length; i++) {
		let item = FlowEngineData.TransAndUser[i];
		if ((item.to == sTransTo) && (item.isReject == bReject)) {
			if (sTransType == '') return item;
			if (sTransType == item.transType) return item;
		}
	}
	return null;
}

//保存发送路径
//sTransType类型: send:发送   reject:退回  sendOther:转办
export function TransAndUser_PushItem(json, sTransType) {
	json.forEach(function(item, idx) {
		let oTran = TransAndUser_FindItem(item.to, item.reject, sTransType);
		if (oTran != null) return;
		item.isReject = vm.$u.def(item.reject, false);
		item.transType = sTransType;
		item.idx = FlowEngineData.TransAndUser.length;
		item.toNode = vm.$u.def(item.toNode, "");
		item.data = item.candidates;
		FlowEngineData.TransAndUser.push(item);
		TransAndUser_CheckUser(item);
	});
}
//检测路径人员是否单用户
export function TransAndUser_CheckUser(item) {
	if ((item.data || []).length == 0) return;
	let singleUser = null;
	let userCount = 0;

	function checkSingle(arr) {
		if (userCount > 1) return userCount;
		for (let i = 0; i < arr.length; i++) {
			if (arr[i].nodeType == "org_user") {
				singleUser = arr[i];
				userCount++;
			} else {
				if ((arr[i].children || []).length > 0) checkSingle(arr[i].children);
			}
			if (userCount > 1) return userCount;
		}
	}
	initJsonArrTxtVal(item.data);
	checkSingle(item.data);
	if (userCount == 1) {
		item.isSingleUser = true;
		item.singleUser = singleUser;
	} else {
		item.isSingleUser = false;
		item.singleUser = null;
	}
}


//处理 json 中的 Text 和 Value 属性, 反之安全测试软件傻傻分不清楚
function initJsonArrTxtVal(arr) {
	arr.forEach(function(item, idx) {
		if (typeof(item.value) != 'undefined') {
			item.itemVal = item.value;
		}
		if (typeof(item.text) != 'undefined') {
			item.itemTxt = item.text;
		}
		if (Array.isArray(item.children)) initJsonArrTxtVal(item.children);
	});
}

/**
 * 点击发送按钮调用该方法
 * @param isreject 是否退回
 * @param isHaveOpinon 是否已经填写意见
 * @param sCustomPage 自定义选择流程人员页面
 */
export function engineSubmitFlowFun(isreject, ishaveOpinion, sCustomPage) {
	if (!engineSubmitFlowFun_Check()) return;
	//debugger;
	//查询路径与人员信息
	engieShowTransitionAndUser_query(isreject).then(res => {
		//TransAndUser = json;
		let bReject = vm.$u.def(isreject, false);
		let arr = getTransitionAndUser(bReject ? 'reject' : 'send');

		//只有一个发送路径选择且只有一个候选人
		let bSingleUser = ((arr.length == 1) && (arr[0].isSingleUser));
		//判断附言是否必填
		let bNeedNote = FlowEngineData.stateJson.stateDoc.notes == '1';
		//判断意见是否为必填
		let opinionAvailable = FlowEngineData.stateJson.stateNotion.availabel;

		let ifShow = (!bSingleUser) || (bNeedNote);
		if (!ifShow) {
			//判断意见是否为必填
			//如果意见为必填，查看意见是否已经填写
			if (opinionAvailable == '1') ifShow = !ishaveOpinion;
		}
		if (ifShow == true) {
			//弹出窗口前检查
			let func = FlowEngineData.curVM.engineSubmitFlowFun_BeforeDialog;
			if (typeof(func) == 'function') {
				func(isreject, bSingleUser, opinionAvailable, bNeedNote, function(bShowDlg) {
					if (bShowDlg) engineSubmitFlowFun_ShowDialog(isreject, sCustomPage);
				});
			} else {
				engineSubmitFlowFun_ShowDialog(isreject, sCustomPage);
			}
		} else {
			//发送人员不需要选择
			vm.$u.confirm('是否发送给 [' + arr[0].singleUser.text + '] ？', function() {
				_sendSubmitNoWind(arr[0], isreject);
			});
		}
	});
}

export function engineSubmitFlowFun_ShowDialog(isreject, sCustomPage) {
	let bReject = isreject == 'yes';
	let stateInfoJson = FlowEngineData.stateJson;
	let stateNotion = stateInfoJson.stateNotion;
	let stateDoc = stateInfoJson.stateDoc;
	//附言是否需要填写
	let appertainShow = false;
	if (stateDoc.notes == '1') appertainShow = true;
	//dialog 是否显示意见框 availabel 意见是否必填 0 不必填写意见
	let opinionShow = false,
		defOpinion = ''
	if (stateNotion.availabel != 0 && stateNotion.dialog != '0') {
		if (stateNotion.opinionDefaultValue) defOpinion = stateNotion.opinionDefaultValue;
		opinionShow = true;
	}
	let json = getTransitionAndUser(bReject ? 'reject' : 'send');
	let TransitionList = [];
	json.forEach((d, i) => {
		let jo = {};
		jo.label = d.name;
		jo.value = d.name + "@" + d.to + "@" + d.toNode;
		TransitionList.push(jo);
	})
	let curTransition = TransitionList[0].label;
	let flowSendData = {
		showSend: true,
		bReject: bReject,
		flowJson: FlowEngineData.flowJson,
		isreject: isreject,
		stateInfoJson: stateInfoJson,
		transitionShow: false,
		appertainShow: appertainShow,
		appertain: '',
		opinionShow: opinionShow,
		defOpinion: defOpinion,
		curTransition: curTransition || "选择流程路径",
		TransitionList: TransitionList
	}

	setCandidates(json[0].to, json[0].name, bReject, json[0].toNode).then(res => {
		flowSendData.Candidateslist  = vm.vuex_flowSend.Candidateslist;
		flowSendData.stateShow  = vm.vuex_flowSend.stateShow;
		vm.$u.vuex('vuex_flowSend',flowSendData);
		// console.log(vm.vuex_flowSend);
	})


}

/**
 * 设置候选人
 * **/

export function setCandidates(to, name, bReject, toNode) {
	return new Promise((resolve, reject) => {
		engineCandicationQuery(to, name, bReject, toNode).then(json => {
			let stateShow = false; //人员节点是否显示环节信息
			let vs = json.data;
			let Candidateslist = typeof vs == "object" ? vs : vm.$u.parseJSON(vs);
			if (Candidateslist.length > 1) stateShow = true;
			//增加候选人节点信息
			Candidateslist.forEach((d, i) => {
				d.children.forEach((sd, si) => {
					sd.sid = d.id;
					sd.sname = d.name;
				})
			})
			vm.$u.vuex('vuex_flowSend.stateShow', stateShow);
			vm.$u.vuex('vuex_flowSend.Candidateslist', Candidateslist);
			resolve();
		})
	})

}

/**
 * 当路径和人员唯一时 不需要用户选择直接发送
 * @param isreject
 */
export function _sendSubmitNoWind(oTrans, isreject) {
	let xmlJson = {};
	xmlJson.tinfo_to = oTrans.to;
	xmlJson.tinfo_name = oTrans.name;
	xmlJson.rejectrequest = (isreject == "yes" ? "true" : "false");
	// if(SYSCFG.Mobile_SmsSend) xmlJson.msgchannel = "SMS";
	let UserA = {};
	UserA[xmlJson.tinfo_to] = {};
	UserA[xmlJson.tinfo_to].state = {
		'id': oTrans.to
	};
	UserA[xmlJson.tinfo_to].user = new Array();
	let TempUser = oTrans.singleUser;
	UserA[xmlJson.tinfo_to].user.push({
		'value': TempUser.value,
		'text': TempUser.text
	});
	xmlJson.state = UserA;
	let selUserId = TempUser.value;
	let postData = {};
	postData.xmlJson = xmlJson;
	//    if(SYSCFG.Mobile_SmsSend)  postData.txfs = "SMS";//选择的消息发送方式
	postData.flowinfo = vm.$u.Obj2Str(FlowEngineData.flowJson);
	postData.selUserId = selUserId;
	_engineSubmitFlowFunAfter(postData);
}

/**
 * 发送窗口点击发送调用
 * @param postData
 */
export function engineSubmitFlowFunAfter(postData) {
	_engineSubmitFlowFunAfter(postData);
}

/**
 * 发送调用该方法 查询发送人员的代理信息
 * @type {Array}
 */
export function _engineSubmitFlowFunAfter(json) {
	let sendFlag = true;
	if (typeof(FlowEngineData.curVM.flow_Action_Before) == 'function') {
		sendFlag = FlowEngineData.curVM.flow_Action_Before(json)
	}
	if (sendFlag != true) {
		vm.$u.toast("流程发送前业务端验证不通过，流程发送终止。");
		return;
	}
	FlowEngineData.sendJson = json;
	_engineSubmitFlowSendFun(null);
}

/**
 * 流程发送方法(暂不支持代理人、知会)
 * sendJson 全局发送对象 JSP界面或者后台直接拼装传递，完成到发送信息 包含了候选人信息 意见知会等内容
 * gentJson 根据候选人查询的代理配置情况
 * @param json 选择到代理人信息
 * @private
 */
export function _engineSubmitFlowSendFun(selAgentJson) {
	let jPara = FlowEngineData.sendJson.xmlJson;
	let statesubmitrequestJson = {
		"requesttype": requestJson.REQ_STATESUBMIT, // "statesubmitrequest",
		"piinfo": {
			"ptlabel": FlowEngineData.flowJson.ptlabel,
			"ptversion": FlowEngineData.flowJson.ptversion,
			"stateid": FlowEngineData.flowJson.stateid,
			"aiid": FlowEngineData.flowJson.aiid,
			"userinfo": FlowEngineData.flowJson.userinfo,
			"piid": FlowEngineData.flowJson.piid,
			"wiid": FlowEngineData.flowJson.wiid,
			"formersid": FlowEngineData.flowJson.formersid,
			"username": FlowEngineData.flowJson.username ? FlowEngineData.flowJson.username : curUser.userName,
			"msgchannel": jPara.msgchannel,
			"pdeadline": "",
			"maindept": "",
			"companyid": FlowEngineData.flowJson.companyid,
			"sendtype": "app"
		},
		"tinfo": {
			"to": jPara.tinfo_to,
			"name": jPara.tinfo_name,
			"statetype": "",
			"reject": jPara.rejectrequest
		},
		"nextstates": [

		],
		"msginfo": {
			"opinion": FlowEngineData.sendJson.opinion,
			"appertain": FlowEngineData.sendJson.appertain
		},
		//传递到后台到对象值
		"context": {
			"params": {}
		}
	}

	//兼容新的数据格式(EngineUserSelect返回的格式[数组])
	let arrState = [];
	if (Array.isArray(jPara.state)) {
		arrState = jPara.state;
	} else {
		for (let s in jPara.state) arrState.push(jPara.state[s]);
	}
	for (let i = 0; i < arrState.length; i++) {
		let obj = arrState[i];
		let oState = {};
		oState.sid = obj.state.id;
		oState.execType = obj.state.execType;
		oState.grade = 0;
		oState.gradename = "";
		oState.wdeadline = "";
		oState.users = new Array();
		for (let i1 = 0, j1 = obj.user.length; i1 < j1; i1++) {
			let oU = {};
			oU.value = obj.user[i1].value;
			oU.text = obj.user[i1].text.split("/")[0];
			oState.users.push(oU);
		}
		statesubmitrequestJson.nextstates.push(oState);
	}

	let postData = {};
	postData.requesttype = requestJson.REQ_STATESUBMIT; //"statesubmitrequest";//请求类型
	postData.requestmsg = vm.$u.Obj2Str(statesubmitrequestJson); //流程流转核心对象
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		if (json.errorCode == '0') {
			//debugger;
			if (FlowEngineData.todoBusinessType) {
				if (json.todo) {
					json.todo += ";" + FlowEngineData.todoBusinessType;
				} else {
					json.todo = FlowEngineData.todoBusinessType;
				}
			}
			json.winType = true;
			json.sendJson = FlowEngineData.sendJson;
			if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
				_flowEngineOperateAfterInnerFun(json)
			};
		} else {
			vm.$u.toast(json.errorInfo);
		}
	});
}

/**
 * 流程引擎发送等操作后续处理，流程引擎进行一些特殊处理
 * 该处理结束后，再调用业务端端后续方法
 */
export function _flowEngineOperateAfterInnerFun(json) {
	if (json && json.errorCode != "0") {
		vm.$u.toast("流程引擎处理失败：" + json.errorInfo);
		return;
	}
	//调用业务端后续函数
	if (typeof(FlowEngineData.curVM.flow_Action_After) == "function") {
		try {
			FlowEngineData.curVM.flow_Action_After(json);
		} catch (e) {}
	}
}

/**
 * 管理员操作-特送
 * 方法调用入口
 */
export function flowSpecialSubmit() {
	if (vm.$u.isNullOrEmpty(FlowEngineData.flowJson.piid)) {
		vm.$u.toast("请先保存文档信息！");
		return;
	}
	let parentParam = FlowEngineData.flowJson;
	let param = {
		ptlabel: parentParam.ptlabel,
		ptversion: parentParam.ptversion,
		companyid: parentParam.companyid
	};
	vm.$u.api.flow.getAllTransition(param).then(res => {
		if (res.code == 0 && res.data.data.length) {
			let data = res.data.data;
			let TransitionList = [];
			data.forEach((d, i) => {
				let jo = {};
				jo.label = d.sname;
				jo.value = d.sid;
				TransitionList.push(jo);
			})
			let specialData = {
				showSpecial: true,
				transitionShow: false,
				curTransition: TransitionList[0].label,
				TransitionList: TransitionList,
				userList: []
			}
			vm.$u.vuex('vuex_flowSpecial', specialData);
		}
	})
}

/**
 * 管理员操作-特送
 * @param selectUser 选择人员
 * @param tinfo_to 环节
 * @param tx 提醒方式
 * @param wDeadLine 期限
 * 后台交互入口
 */
export function flowSpecialSubmitSend(selectUser, tinfo_to, tx, wDeadLine) {
	var specialReqeustJson = {
		"requesttype": requestJson.REQ_SPECIAL_STATESUBMIT,
		"piinfo": {
			"piid": FlowEngineData.flowJson.piid,
			"username": curUser.fullName,
			"userinfo": curUser.userName + "/" + curUser.orgCode,
			"companyid": curUser.companyCode,
			"msgchannel": tx,
			"sendtype": "app"
		},
		"nextstates": [{
			"sid": tinfo_to,
			"wdeadline": wDeadLine * 24,
			"grade": "",
			"users": []
		}]
	}
	/**
	 *判断全局默认的消息通道是否有值，有值的话添加
	 * */
	// if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
	//     specialReqeustJson.piinfo.msgchannel = specialReqeustJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
	// }

	for (let j = 0, k = selectUser.length; j < k; j++) {
		let user = selectUser[j];
		let us = {};
		us.value = user.split('@')[0];
		us.text = user.split('@')[1];
		specialReqeustJson.nextstates[0].users.push(us);
	}
	let postData = {};
	postData.requesttype = requestJson.REQ_SPECIAL_STATESUBMIT;
	postData.requestmsg = vm.$u.Obj2Str(specialReqeustJson);
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
			if (json.errorCode == "0") {
				vm.$u.toast("操作成功");
			}
			json.winType = "win";
			_flowEngineOperateAfterInnerFun(json)
		};
	});
}

/**
 * 流程引擎流程办毕操作
 */
export function engineEndSubmit() {
	vm.$u.confirm('是否执行办理完毕? (友情提示：该操作将结束本人流程相关处理，不发送给任何人！)', function() {
		engineEndSubmitdo();
	});
}
/**
 * 流程引擎流程办毕
 */
export function engineEndSubmitdo() {
	let statesubmitrequestJson = {
		"requesttype": requestJson.REQ_STATESUBMIT,
		"piinfo": {
			"ptlabel": FlowEngineData.flowJson.ptlabel,
			"ptversion": FlowEngineData.flowJson.ptversion,
			"stateid": FlowEngineData.flowJson.stateid,
			"aiid": FlowEngineData.flowJson.aiid,
			"userinfo": FlowEngineData.flowJson.userinfo,
			"piid": FlowEngineData.flowJson.piid,
			"wiid": FlowEngineData.flowJson.wiid,
			"formersid": FlowEngineData.flowJson.formersid,
			"username": FlowEngineData.flowJson.username,
			"companyid": FlowEngineData.flowJson.companyid,
			"sendtype": "app"
		},
		"tinfo": {
			"to": "step0",
			"name": "流程结束"
		},
		"nextstates": [{
			"sid": "step0"
		}]
	}
	let postData = {};
	postData.requesttype = requestJson.REQ_STATESUBMIT; // "statesubmitrequest";//请求类型
	postData.requestmsg = vm.$u.Obj2Str(statesubmitrequestJson); //流程流转核心对象
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		if (json.errorCode != 0) {
			vm.$u.toast(json.errorInfo);
			return false;
		}
		if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
			json.winType = "win";
			_flowEngineOperateAfterInnerFun(json)
		};
	});
}

/**
 * 退回操作
 */
export function flowReturnBack() {
	engineSubmitFlowFun("yes");
}

/**
 * 撤办操作
 */
export function engineCancelSubmit() {
	let querycancelsubmitrequestJson = {
		"requesttype": requestJson.REQ_QUERY_CANCELSUBMIT, //"querycancelsubmitrequest",
		"piinfo": {
			"piid": FlowEngineData.flowJson.piid,
			"userinfo": FlowEngineData.flowJson.userinfo,
			"username": FlowEngineData.flowJson.username,
			"companyid": FlowEngineData.flowJson.companyid
		}
	}
	let postData = {};
	postData.requesttype = requestJson.REQ_QUERY_CANCELSUBMIT, //"querycancelsubmitrequest";
		postData.requestmsg = vm.$u.Obj2Str(querycancelsubmitrequestJson);
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		if (json.errorCode == 0) {
			FlowEngineData.xmlCancelSubmitObj = json.resultMsg.workitems;
			//todo
			if (!Array.isArray(FlowEngineData.xmlCancelSubmitObj)) {
				FlowEngineData.xmlCancelSubmitObj = vm.$u.parseJSON(FlowEngineData.xmlCancelSubmitObj);
			}
			let tableData = [];
			FlowEngineData.xmlCancelSubmitObj.forEach((item0, idx0) => {
				item0.activities.forEach((item1, idx1) => {
					item1.workitems.forEach((item2, idx2) => {
						let obj = {};
						obj.formeraiid = item0.aiid;
						obj.formerstatename = item0.statename;
						obj.formersid = item0.sid;
						obj.userid = item0.userid;
						obj.userorgid = item0.userorgid;

						obj.aiid = item1.aiid;
						obj.statename = item1.statename;
						obj.sid = item1.sid;
						obj.wiid = item2.wiid;
						obj.value = item2.user.value;
						obj.text = item2.user.text;
						if (!idx2) obj.checked = true;
						tableData.push(obj);
					});
				});
			});
			let flowCancel = {
				showCancel: true,
				allChecked: tableData.length == 1,
				list: tableData
			}
			vm.$u.vuex('vuex_flowCancel', flowCancel);
			//showFlowDialog('撤办选择', sCustomPage, 'flowcancelsubmit', 500, 420);
		} else {
			vm.$u.toast("撤办查询可撤办信息失败：" + json.errorInfo);
		}
	});
}

/**
 * 撤办-2
 * @param arr 选择的操作的待办
 * @param txarr 提醒方式
 * @param cbtype 撤办的方式
 */
export function engineCancelSubmitRequest(arr, txarr) {
	let jsonObj = {
		"requesttype": requestJson.REQ_CANCELSUBMIT, //"cancelstatesubmitrequest",
		"piinfo": {
			"piid": FlowEngineData.flowJson.piid,
			"username": FlowEngineData.flowJson.username,
			"userinfo": FlowEngineData.flowJson.userinfo,
			"companyid": FlowEngineData.flowJson.companyid,
			"msgchannel": txarr,
			"sendtype": "app"
		},
		"formerActivitys": []
	};
	/**
	 *判断全局默认的消息通道是否有值，有值的话添加
	 * */
	// if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
	//     jsonObj.piinfo.msgchannel = jsonObj.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
	// }
	//首先对数据进行判断，验证是否存在多个环节信息，采用对象数组形式处理
	let formeractivityArray = {};
	for (let i = 0, j = arr.length; i < j; i++) {
		let temp = arr[i];
		let tempS = arr[i].split("@");
		if (formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]]) {
			formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]].push(temp);
		} else {
			formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]] = new Array();
			formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]].push(temp);
		}
	}
	for (let a in formeractivityArray) {
		let fact = {};
		fact.aiid = a.split("@")[0];
		fact.statename = a.split("@")[1];
		fact.sid = a.split("@")[2];
		fact.userid = a.split("@")[3];
		fact.userogrid = a.split("@")[4];
		fact.activities = new Array();

		let formeractivity = formeractivityArray[a];
		let activityArray = {};
		for (let o = 0, n = formeractivity.length; o < n; o++) {
			let tempf = formeractivity[o];
			let tempfs = formeractivity[o].split("@");
			if (activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]]) {
				activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]].push(tempf);
			} else {
				activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]] = new Array();
				activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]].push(tempf);
			}
		}

		for (let m in activityArray) {
			let act = {};
			act.aiid = m.split("@")[0];
			act.statename = m.split("@")[1];
			act.sid = m.split("@")[2];
			act.workitems = new Array();
			let activity = activityArray[m];
			for (let j = 0, k = activity.length; j < k; j++) {
				let wis = activity[j].split("@");
				let workitem = {};
				workitem.wiid = wis[8];
				let us = {};
				us.value = wis[9];
				us.text = wis[10];
				workitem.user = us;
				act.workitems.push(workitem);
			}
			fact.activities.push(act);
		}
		jsonObj.formerActivitys.push(fact);
	}

	let postData = {};
	postData.requesttype = requestJson.REQ_CANCELSUBMIT; //"cancelstatesubmitrequest";
	postData.requestmsg = vm.$u.Obj2Str(jsonObj);
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		//根据交互结果弹出结束待办选择窗口
		//json.winType = true;
		json.winType = "win";
		_flowEngineOperateAfterInnerFun(json);
	});
}

/**
 * 取消办毕操作
 */
export function engineCancelEndSubmit() {
	engineCancelEndSubmitdo();
}
/**
 * 取消办毕操作
 */
export function engineCancelEndSubmitdo() {
	let cancelendsubmitJson = {
		"requesttype": requestJson.REQ_CANCELENDSUBMIT, //"cancelendsubmitrequest",
		"piinfo": {
			"piid": FlowEngineData.flowJson.piid,
			"username": FlowEngineData.flowJson.username,
			"userinfo": FlowEngineData.flowJson.userinfo ? FlowEngineData.flowJson.userinfo : (curUser.userName + "/" + curUser
				.orgCode),
			"companyid": FlowEngineData.flowJson.companyid,
			"sendtype": "app"
		}
	}
	let postData = {};
	postData.requesttype = requestJson.REQ_CANCELENDSUBMIT; //"cancelendsubmitrequest";
	postData.requestmsg = vm.$u.Obj2Str(cancelendsubmitJson);
	//发送请求，获取流程引擎返回结果
	postJSON(FlowEngineData.engineServletUrlCore, postData).then(json => {
		if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
			json.winType = "win";
			_flowEngineOperateAfterInnerFun(json);
		};
	});
}

/**
 * 处理post请求
 * */
export function postJSON(sURL, postData) {
	return new Promise((resolve, reject) => {
		vm.$u.post(sURL, postData).then(res => {
			if (res.code == 0) {
				resolve(res.data);
			} else {
				vm.$u.toast('获取数据失败')
			};
		})
	})
}

