// vm为一个Vue的实例，也即每个页面的"this"
import vm from '../../../main.js'
import * as flowEngine from "./flowEngine.js"
import * as flowForm from "./flowForm.js"

/**
 * 流程业务操作
 */

const curUser = vm.vuex_user;

export let FlowBizData ={
	curVM:null,
	formStateCode:'',//vm.$u.getUrlParam('formStateCode'); //表单状态代码
	jFormState:{}, //表单状态JSON //{EditMode:true, EditField:[], LabelField:[], HideObject:[]};  //表单状态
	bEngineLoaded:false, // 引擎IFrame是否已加载
	loadEngine_Loading:false,
	loadEngine_callback:null
}

/*
*初始化
* */
export function init(vmObj){
	FlowBizData.curVM = vmObj;
	// try{FlowBizData.curVM.$data.showLoading = true;}catch(e){}
	
	return new Promise((resolve,reject) => {
		//表单按钮
		if (flowForm.FlowFormData.jFormTemp && (flowForm.FlowFormData.jFormTemp.FORM_BUTTON)) flowForm.FlowFormData.arrFormButton = flowForm.FlowFormData.jFormTemp.FORM_BUTTON;
		initParam();
	})
}

//加载表单数据,初始化变量
export function initParam (){
	if (vm.$u.isNullOrEmpty(flowForm.FlowFormData.bizId)) { vm.$u.toast('参数缺失'); return; }
	if (vm.$u.isNullOrEmpty(flowForm.FlowFormData.FID)) {  //////////// 起草状态
		if (!flowForm.FlowFormData.jFormData) flowForm.FlowFormData.jFormData={};
	   
		// flowForm.FlowFormData.jFormData.bizType = vm.$u.getUrlParam('docWord');
	   
		flowForm.FlowFormData.jFormData.companyName = curUser.companyName;
		flowForm.FlowFormData.jFormData.cmpanyId = curUser.companyCode;
		flowForm.FlowFormData.jFormData.flowState='NEWFLOW';
		flowForm.FlowFormData.jFormData.formId= flowForm.FlowFormData.formId; //表单名称
		flowForm.FlowFormData.jFormData.flowLabel = flowForm.FlowFormData.flowLabel;
		flowForm.FlowFormData.jFormData.flowVer = flowForm.FlowFormData.flowVer;
	   
		if (vm.$u.isNullOrEmpty(flowForm.FlowFormData.flowLabel) || vm.$u.isNullOrEmpty(flowForm.FlowFormData.flowVer)) {
			if (vm.$u.isNullOrEmpty(flowForm.FlowFormData.formId)){
				vm.$u.toast('流程Label或版本缺失'); return;
			}
			flowForm.FlowFormData.jFormData.flowState='NOFLOW'; //无流程表单
		}
		loadEngine().then(res => {
			loadForm();
		});
	}else{  //////////// 非起草状态
		flowForm.loadFormData().then(res =>{
			initParam_LoadFormData(res);
		});
	}
}

//加载引擎相关 Frame
export function loadEngine(callback){
	return new Promise((resolve,reject) => {
        // FlowBizData.loadEngine_callback=callback;
        if (flowForm.FlowFormData.jFormData.flowState=='NOFLOW') { //无流程
            UpdateFormTopInfo();
            doWithEngineData(flowForm.jFormState.FID);
            FlowBizData.bEngineLoaded=true;
            // if(typeof(FlowBizData.loadEngine_callback)=='function') FlowBizData.loadEngine_callback(); //loadForm();
        }else{ //有流程
            flowForm.FlowFormData.flowLabel  = vm.$u.isNullOrEmpty(flowForm.FlowFormData.jFormData.flowLabel)?flowForm.FlowFormData.flowLabel:flowForm.FlowFormData.jFormData.flowLabel;
            flowForm.FlowFormData.flowVer = vm.$u.isNullOrEmpty(flowForm.FlowFormData.jFormData.flowVer)?flowForm.FlowFormData.flowVer:flowForm.FlowFormData.jFormData.flowVer;
            flowForm.FlowFormData.piid = vm.$u.isNullOrEmpty(flowForm.FlowFormData.jFormData.flowPiid)?flowForm.FlowFormData.piid:flowForm.FlowFormData.jFormData.flowPiid;
            if(vm.$u.isNullOrEmpty(flowForm.FlowFormData.piid)) flowForm.FlowFormData.piid = "";
            if ((flowForm.FlowFormData.jFormData.flowState=="DONE")&&(vm.$u.isNullOrEmpty(flowForm.FlowFormData.piid)||vm.$u.isNullOrEmpty(flowForm.FlowFormData.flowLabel)||vm.$u.isNullOrEmpty(flowForm.FlowFormData.flowVer))){ //流程办毕
                UpdateFormTopInfo();
                //更新一下文档的状态
                if(vm.$u.isNotNullOrEmpty(flowForm.FlowFormData.FID) && vm.$u.isNotNullOrEmpty(flowForm.FlowFormData.piid)){
                    funSetEngineDataStatus(flowForm.FlowFormData.FID,flowForm.FlowFormData.piid);
                }
                FlowBizData.bEngineLoaded=true;
                loadForm().then(res => {
					resolve();
				});
            }else{
                let EType = '';
                let EId = '';
                FlowBizData.loadEngine_Loading=true;
				flowEngine.init(FlowBizData.curVM,flowForm.FlowFormData.FID, flowForm.FlowFormData.flowLabel, flowForm.FlowFormData.flowVer, flowForm.FlowFormData.jFormData.companyId, flowForm.FlowFormData.piid, flowForm.FlowFormData.aiid, flowForm.FlowFormData.wiid).then(res => {
					resolve();
				})
            }
        }
    })
}

//处理流程办结后再次打开流程时流程数据状态未更新问题
export  function  funSetEngineDataStatus(docId,piid){
	return new Promise((resolve,reject) => {
        let postData = {};
        postData.requesttype = "indexpageopenrequest";
        postData.requestmsg =  vm.$u.Obj2Str({
            "piinfo":{
                "userinfo":curUser.userId+"/"+curUser.orgCode,
                "username":curUser.fullName,
                "companyid":curUser.companyCode,
                "piid":piid,
                "docid":docId
            }
        });
        flowEngine.postJSON(vm.$setting.ms_engine_api + "/EngineServlet", postData).then(json =>{
            if (json && json.errorCode == "0") {
            } else {
                vm.$u.toast("与流程交互更新状态失败");
                return;
            }
        });
	})
}

export function initParam_LoadFormData(json){
	flowForm.FlowFormData.loadFormData_Loading=false;
	if(json.code!=0){ vm.$u.toast(json.msg); return; } //closeSelf();
	flowForm.FlowFormData.jFormData=json.data;
	
	if (flowForm.FlowFormData.piid=='')flowForm.FlowFormData.piid=flowForm.FlowFormData.jFormData.flowPiid;
	if ((flowForm.FlowFormData.formId=='')&&(flowForm.FlowFormData.jFormData.formId) && (flowForm.FlowFormData.jFormData.flowState=='NOFLOW')){
	    flowForm.FlowFormData.formId=vm.$u.def(flowForm.FlowFormData.jFormData.formId);
	}
	
	flowForm.FlowFormData.appId = flowForm.FlowFormData.jFormData.moduleId;
	flowForm.FlowFormData.bizId = flowForm.FlowFormData.jFormData.bizId;
	if (flowForm.piid=='') flowForm.FlowFormData.piid = flowForm.FlowFormData.jFormData.flowPiid;
	loadEngine().then(res => {
		loadForm();
	});
}

//更新表单顶部信息
export function UpdateFormTopInfo(bWithEngineInfo){
	let infoUser = '<span>当前用户：' + curUser.fullName + '</span><span>开始时间：' + vm.$u.dateFormat('yyyy-MM-dd hh:mm')+'</span>';
	let infoEngine ='';
	if(bWithEngineInfo){
		//选择的待办实例信息
		let selProcessJson = flowEngine.FlowEngineData.processJson;
		//选择的环节信息
		let selStateJson = flowEngine.FlowEngineData.stateJson;
		let engineStateName ="";

		if(selProcessJson){
			engineStateName  = selProcessJson.TODOSTATE ? selProcessJson.TODOSTATE:(selProcessJson.STATE_NAME ?selProcessJson.STATE_NAME : selStateJson.name);
			// engineStateName  = selProcessJson.STATE_NAME ? selProcessJson.STATE_NAME:(selProcessJson.STATE_NAME ?selProcessJson.STATE_NAME : selStateJson.name);
			if (selProcessJson.PSTATUS == "2001") engineStateName = "已办结";
		}else{
			engineStateName = selStateJson.name;
		}
		if(!engineStateName) engineStateName = "未知状态";
		
		infoEngine = "<span>当前流程："+selStateJson.ptname+"</span><span>当前状态："+engineStateName+'</span>';
	}
	//todo $('#docTopInfo').html(infoEngine + infoUser);
}

//加载表单 ,解析表单(parseForm)之前 检查条件
export function loadForm(){
	// if (flowForm.formId=='') return;
	//检查表单加载条件
	let bOK=true;
	
	if (bOK) flowForm.parseForm(FlowBizData.curVM);

	//加载意见(非起草环节)
	if(viewOpinion()&&!flowForm.isDraft())loadOpinion();

	//加载流程日志(非起草环节)
	if(!flowForm.isDraft())loadProcessLog();
}

//加载意见
export function loadOpinion(){
	let piid = flowForm.FlowFormData.jFormData.flowPiid;
	vm.$u.api.flow.getTemplateList({method:"getOpinionByPiid",piid:piid}).then(res =>{
		if(res.code==0){
			vm.$u.vuex('vuex_flowOpinion', res.data.result);
		}
	})
}

//加载流程记录
export function loadProcessLog(){
	let piid = flowForm.FlowFormData.jFormData.flowPiid;
	let docid = flowForm.FlowFormData.jFormData.id;
	vm.$u.api.flow.getProcessLog({docid:docid,piid:piid,startIndex:1,pageSize:1000}).then(res =>{
		if(res.code==0){
			res.data.processStrList.forEach((d,i)=>{
				// try {if(d[6])d[6] = d[6].replace(/<span (.*?)>|<\/span>/gi,"");} catch (e) {}
			})
			vm.$u.vuex('vuex_flowProcess', res.data.processStrList.reverse() );
		}
	})
}

//开始设置内容之前
export function parseForm_Part_SetContentBefore(){
	initFormButton(); //初始化按钮
	
}

//初始化表单按钮
export function initFormButton(){
	let arr = flowForm.FlowFormData.arrFormButton;
	let arrShow = [];
	//计算权限
	for (let i=0; i<arr.length; i++){
		let isShow = false;
		let btnFormula = vm.$u.def(arr[i].BUTTON_FORMULA);
		let btnCode = arr[i].BUTTON_CODE;
		let btnScript = vm.$u.def(arr[i].BUTTON_SCRIPT);
		if (btnScript == "") {
			if (commonBtn[btnCode]) {
				arr[i].BUTTON_SCRIPT=commonBtn[btnCode].script;
			}
		}
		if (btnFormula == "COMMON") {
			if (commonBtn[btnCode]) {
				btnFormula = commonBtn[btnCode].formula;
			}
		}
		if (!btnFormula) {
			isShow = true;
		} else {
			flowForm.FlowFormData.CUR_BUTTON = arr[i];
			isShow = eval(btnFormula);
		}
		// 文档作废,隐藏除[还原 || 删除]外的其他按钮
		if(flowForm.FlowFormData.jFormData.C_TrashFlag=="1" && (btnCode!="BTN_FORM_RESTORE" && btnCode!="BTN_FORM_DELETE")) isShow = false;
		// 文档未作废,隐藏还原按钮
		if(flowForm.FlowFormData.jFormData.C_TrashFlag!="1" && btnCode=="BTN_FORM_RESTORE") isShow = false;
		if(isShow){
			//“起草正文”保存正文后变成“编辑正文”
			if(btnCode=="BTN_FILE_DRAFT_WORD"){
				let haveBody = false;
				//op.IsSaveWord由content.js赋值
				try{haveBody = flowForm.hasMss("BODY") || flowForm.IsSaveWord;}catch(e){}
				if(haveBody) arr[i].BUTTON_NAME = arr[i].BUTTON_NAME.replace("起草","编辑");
			}
			arrShow[arrShow.length] = arr[i];
		}
	}
	
	let btnList = [],moreBtnList = [];
	//显示按钮
	if(arrShow.length>4){
		arrShow.forEach((item,index) => {
			if(index<3){
				btnList.push(item);
			}else{
				item.text = item.BUTTON_NAME;
				moreBtnList.push(item);
			}
		})
		let moreBtn = { BUTTON_SCRIPT: "showMoreBtn()", BUTTON_NAME: "更多", BUTTON_CODE: "BTN_FORM_MORE", BUTTON_REALNAME: "更多", BUTTON_ICON: "more-dot-fill", BUTTON_FORMULA: "COMMON" };
		btnList.push(moreBtn);
	}else{
		btnList = arrShow;
	}
	vm.$u.vuex('vuex_flowBtn.btnList', btnList);
	vm.$u.vuex('vuex_flowBtn.moreBtnList', moreBtnList);

	//todo flowEngineInitButton();
}

//流程保存成功后执行
export function engineSaveFlow_After(json){
	return new Promise((resolve,reject)=>{
		var bAdd = vm.$u.isNullOrEmpty(flowForm.FlowFormData.FID);
		if (bAdd&&json) {
			flowForm.FlowFormData.FID = json.id;
			flowForm.FlowFormData.jFormData.FID = json.id;
		}
		
		if(json){
			flowForm.FlowFormData.jFormData = json;
			initFormButton(json.id);
		}

		try{
			flowForm.parseForm(FlowBizData.curVM);
		}catch(e){
			vm.$u.toast('解析表单出错'+ e);
		}
		resolve();
	})
}

//检测表单是否修改
export function checkFormModified(){
	//todo
	return false;
}



/**
 * 引擎加载完成后执行
 * */
export function funAfterEngineFrameLoad() {
	return new Promise((resolve, reject) => {
		FlowBizData.loadEngine_Loading=false;
		FlowBizData.bEngineLoaded=true;
		if(null!=flowEngine && flowEngine.FlowEngineData.isEngine==true){
			//选择的环节信息
			var selStateJson = flowEngine.FlowEngineData.stateJson;
			//获取流程节点信息, 并获取所使用表单及状态
			if(vm.$u.def(flowForm.FlowFormData.formId)==''){
				//当此时表单id还没有设定时
				// flowForm.formId = selStateJson.stateDoc.form;
			}
			FlowBizData.formStateCode = selStateJson.stateDoc.formstate;
			UpdateFormTopInfo(true);
			try{
				if(typeof(FlowBizData.curVM.funPage_AfterEngineFrameLoad)=='function')FlowBizData.curVM.funPage_AfterEngineFrameLoad();//页面回调
			}catch(e){
				//TODO handle the exception
			}
		}else{
			UpdateFormTopInfo();
		}
		// FlowBizData.loadEngine_callback();
		// try{FlowBizData.curVM.$data.showLoading = false;}catch(e){}
	})
}

//按钮事件转发
export function flowBtnClick(btnCode){
	let arr = flowForm.FlowFormData.arrFormButton;
	for (let i=0; i<arr.length; i++){
		if(arr[i].BUTTON_CODE==btnCode)eval(arr[i].BUTTON_SCRIPT);
	}
}

//关闭按钮事件
export function closeSelf(){
	vm.$u.vuex('vuex_bRefesh',true);
	uni.navigateBack({});
}

//查看更多按钮
export function showMoreBtn(){
	vm.vuex_flowBtn.moreBtnShow = true;
}

//保存按钮事件
export function actFormSave(callback){
	FlowBizData.curVM.flowSave().then(res => {
		if(typeof(callback)=='function')callback();
	})
}

//作废按钮事件--作废 1(作废)、0(还原)、-1(删除)
export function callTrashDoc(opeType){
	opeType = opeType?opeType:1;
	var sText = '确定'+(opeType?(opeType==1?'作废':'删除'):'还原')+'文件？';
	vm.$u.confirm(sText,function(){
		var docJson = {};
		docJson.piid = flowForm.FlowFormData.piid;
		flowEngine.engineTrashOperateFlow(docJson,opeType).then(res =>{
			if(res.errorCode == 0){
				if(typeof(FlowBizData.curVM.funPage_ActFlowTrash)=='function')FlowBizData.curVM.funPage_ActFlowTrash(opeType);
			}else{
				vm.$u.toast('操作失败！')
			}
		})
	})
}

export function cancelTrashDoc(){
	callTrashDoc(0);
}

//发送按钮事件
export function actFlowSend(){
	if(checkFormModified()){
		actFormSave(flowEngine.engineSubmitFlowFun);
	}else{
		flowEngine.engineSubmitFlowFun();
	}
}

//[FUN]按钮方法--特送
export function actFlowSpecialSubmit(){flowEngine.flowSpecialSubmit();}
//[FUN]按钮方法--办毕
export function actFlowEnd(){
	if(checkFormModified()){
		actFormSave(flowEngine.engineEndSubmit);
	}else{
		flowEngine.engineEndSubmit();
	}
}
//[FUN]按钮方法--退回
export function actFlowReturnBack(){vm.$u.confirm('是否执行退回操作？',function(){flowEngine.flowReturnBack();})}
//[FUN]按钮方法--撤办
export function actFlowCancel(){vm.$u.confirm('是否执行撤办操作？',function(){flowEngine.engineCancelSubmit();})}
//[FUN]按钮方法--取消办结
export function actFlowCancelEnd(){vm.$u.confirm('是否执行取消完毕操作？',function(){flowEngine.engineCancelEndSubmit();})}

/*********************************系统公共按钮begin****************************************/
 export  const commonBtn = {
	 BTN_FORM_MORE: {
	 	name: "更多",
	 	script: "showMoreBtn()",
	 	formula: "showMore()"
	},
	BTN_FORM_CLOSE: {
		name: "关闭",
		script: "closeSelf()",
		formula: "close()"
	},
	BTN_FORM_SAVE: {
		name: "保存",
		script: "actFormSave()",
		formula: "save()"
	},
	BTN_FORM_TRASH: {
		name: "作废",
		script: "callTrashDoc()",
		formula: "trash()"
	},
	BTN_FORM_RESTORE: {
		name: "还原",
		script: "cancelTrashDoc()",
		formula: "restore()"
	},
	BTN_FORM_DELETE: {
		name: "删除",
		script: "callDeleteDoc()",
		formula: "dele()"
	},
	BTN_FILE_DRAFT_WORD: {
		name: "起草正文",
		script: "DraftWord()",
		formula: "draftword()"
	},
	BTN_FILE_APPROVE_WORD: {
		name: "批阅正文",
		script: "ApproveWord()",
		formula: "approveword()"
	},
	BTN_FILE_VIEW_WORD: {
		name: "查看正文",
		script: "ViewWord()",
		formula: "viewword()"
	},
	BTN_FILE_MANAGER_BODYATT: {
		name: "正文管理",
		script: "CreateAttachment('ReceivalBody')",
		formula: "managerBodyAtt()"
	},
	BTN_FILE_VIEW_BODYATT: {
		name: "查看正文(收文)",
		script: "ViewAttachment('ReceivalBody')",
		formula: "viewBodyAtt()"
	},
	BTN_FILE_MAKE_FORMAL: {
		name: "生成正式文件",
		script: "CreateFormalWord()",
		formula: "makeFormal()"
	},
	BTN_FILE_VIEW_FORMAL: {
		name: "查看正式文件",
		script: "ViewFormalWord()",
		formula: "viewFormalWord()"
	},
	BTN_FILE_MAKE_FORMAT: {
		name: "生成版式文件",
		script: "showConcatPdfForm()",
		formula: "makeCebFormal()"
	},
	BTN_FILE_PRINT_FORMAT: {
		name: "打印版式文件",
		script: "printDispatchCEB()",
		formula: "printCebFormal()"
	},
	BTN_FILE_VIEW_FORMAT: {
		name: "查看版式文件",
		script: "ViewJobAttachment()",
		formula: "viewCebFormal()"
	},
	BTN_FILE_VIEW_STAMP: {
		name: "查看盖章文件",
		script: "ViewStampAttachment()",
		formula: "viewStamp()"
	},
	BTN_FILE_VIEW_DRAFTWORD: {
		name: "查看原稿",
		script: "ViewDraftWord()",
		formula: "viewDraftWord()"
	},
	BTN_FILE_MAKE_STAMP: {
		name: "盖章",
		script: "localSealStamp()",
		formula: "makeStamp()"
	},
	BTN_FILE_REMAKE_STAMP: {
		name: "重新盖章",
		script: "localSealStamp('2')",
		formula: "reMakeStamp()"
	},
	BTN_FILE_MANAGER_ATTACH: {
		name: "附件管理",
		script: "CreateAttachment()",
		formula: "managerAttach()"
	},
	BTN_FILE_VIEW_ATTACH: {
		name: "查看附件",
		script: "ViewAttachment()",
		formula: "viewAttach()"
	},
	BTN_FLOW_WRITE_OPINION: {
		name: "填写意见",
		script: "actFlowWriteOpinion()",
		formula: "writeOpinion()"
	},
	BTN_FLOW_SEND: {
		name: "发送",
		script: "actFlowSend()",
		formula: "send()"
	},
	BTN_FLOW_END: {
		name: "办理完毕",
		script: "actFlowEnd()",
		formula: "flowEnd()"
	},
	BTN_FLOW_BACK: {
		name: "退回",
		script: "actFlowReturnBack()",
		formula: "flowBack()"
	},
	BTN_FLOW_CANCEL: {
		name: "撤办",
		script: "actFlowCancel()",
		formula: "cancel()"
	},
	BTN_MARK_DOCMARK: {
		name: "编号",
		script: "funCommDocMarkEvent()",
		formula: "docMark()"
	},
	BTN_MARK_DOCMARK_CLEAR: {
		name: "清号",
		script: "funClearDocMarkEvent()",
		formula: "clearDocMark()"
	},
	BTN_MARK_DEPTMARK: {
		name: "部门编号",
		script: "funDeptDocMarkEvent()",
		formula: "deptDocMark()"
	},
	BTN_MARK_DEPTMARK_CLEAR: {
		name: "清部门号",
		script: "funClearDeptDocMarkEvent()",
		formula: "clearDeptMark()"
	},
	BTN_MARK_DOCMARK2: {
		name: "编号(非发文)",
		script: "funCommDocMarkForNonDispathcEvent()",
		formula: "docMark2()"
	},
	BTN_MARK_DEPTMARK2: {
		name: "部门编号(非发文)",
		script: "funDeptDocMarkForNonDispathcEvent()",
		formula: "deptMark2()"
	},
	BTN_FLOW_NETDISTRI: {
		name: "联网分发",
		script: "funNetDataSend()",
		formula: "netDistri()"
	},
	BTN_FLOW_NETDISTRI_AGAIN: {
		name: "联网重发",
		script: "funNetDataSendAgain()",
		formula: "netDistriAgain()"
	},
	BTN_FLOW_SIGNLIST: {
		name: "查看签收情况",
		script: "funShowSignList()",
		formula: "signList()"
	},
	BTN_FLOW_NETSEND: {
		name: "联网发送",
		script: "funTransferDataSend()",
		formula: "netSend()"
	},
	BTN_FLOW_NETREVOKE: {
		name: "联网撤回",
		script: "funTransferDataRevoke()",
		formula: "netRevoke()"
	},
	BTN_FLOW_NETBACK: {
		name: "联网退回",
		script: "funTransferDataBack()",
		formula: "netBack()"
	},
	BTN_FORM_ARCHIVE: {
		name: "填写归档信息",
		script: "funSetArchiveAMS()",
		formula: "archive()"
	},
	BTN_FLOW_SHOWGRAPHIC: {
		name: "其它操作/流程跟踪图",
		script: "actFlowShowGraphic()",
		formula: "showGraphic()"
	},
	BTN_FLOW_URGENCY: {
		name: "其它操作/催办",
		script: "actFlowSendUrgency()",
		formula: "urgency()"
	},
	BTN_FLOW_ENGINE_NOTIFY: {
		name: "其它操作/知会",
		script: "actFlowHandNotify()",
		formula: "engineNotify()"
	},
	BTN_FLOW_CANCEL_END: {
		name: "其它操作/取消办毕",
		script: "actFlowCancelEnd()",
		formula: "engineNotify()"
	},
	BTN_FILE_DOWNLOAD_ALL: {
		name: "其它操作/正文附件另存为",
		script: "DownloadAllFile()",
		formula: "downLoadAll()"
	},
	BTN_FILE_DOWNLOAD_CEB: {
		name: "其它操作/CEB文件另存为",
		script: "DownloadCEBFile()",
		formula: "downLoadCEB()"
	},
	BTN_FLOW_OPINION_VIEW: {
		name: "其它操作/查看意见",
		script: "actFlowOpinionView()",
		formula: "viewOpinion()"
	},
	BTN_FORM_PRINT: {
		name: "其它操作/打印",
		script: "printForm()",
		formula: "printForm()"
	},
	BTN_FLOW_WORK_CANCEL_COLSE: {
		name: "运维操作/取消办结",
		script: "actFlowCancleClosedWorkItem()",
		formula: "flowCancleColse()"
	},
	BTN_FLOW_SPECIAL_SUBMIT: {
		name: "运维操作/特送",
		script: "actFlowSpecialSubmit()",
		formula: "flowSpecialSubmit()"
	},
	BTN_FLOW_WORK_CLOSE: {
		name: "运维操作/结束处理",
		script: "actFlowCloseWorkItem()",
		formula: "flowWorkClose()"
	},
	BTN_FLOW_MANAGER_OPINION: {
		name: "运维操作/意见管理",
		script: "actFlowOpinionManager()",
		formula: "managerOpinion()"
	},
	BTN_COMMON_MANAGER_AUTH: {
		name: "运维操作/权限变更",
		script: "openDataAuthPage('{SYSURL_bam}/common/changeDataAuth.jsp')",
		formula: "managerAuth()"
	},
	BTN_FILE_OPERATION_ATTACH: {
		name: "运维操作/附件管理",
		script: "ManagerAttach('Attach')",
		formula: "operationAttach()"
	},
	BTN_FILE_OPERATION_BODY: {
		name: "运维操作/正文管理",
		script: "ManagerBody('Body')",
		formula: "operationBody()"
	},
	BTN_FILE_OPERATION_JOBBODY: {
		name: "运维操作/版式文件管理",
		script: "ManagerBody('JobBody')",
		formula: "operationJobBody()"
	},
	BTN_FILE_OPERATION_STAMPBODY: {
		name: "运维操作/盖章文件管理",
		script: "ManagerBody('StampBody')",
		formula: "operationStampBody()"
	},
	BTN_FILE_OPERATION_DRAFT: {
		name: "运维操作/原稿管理",
		script: "ManagerBody('Draft')",
		formula: "operationDraft()"
	},
	BTN_FLOW_TRANSFER_FLOW: {
		name: "转办",
		script: "actFlowSend2OtherHandler()",
		formula: "transferFlow()"
	},
	BTN_FLOW_TRANSFER_INST: {
		name: "转发",
		script: "actFlowSend2WholeInst()",
		formula: "transfer()"
	},
	BTN_FLOW_RESUBMIT: {
		name: "补发",
		script: "actFlowReSubimt()",
		formula: "reSubmit()"
	},
	BTN_FLOW_HANDLERNOTIFY: {
		name: "手动知会",
		script: "actFlowHandNotify()",
		formula: "handlerNotify()"
	}
}
/*********************************系统公共按钮end****************************************/

 /*********************************公共按钮显示条件公式begin***************************************/
 //关闭
 export function close() {
 	return true;
 }
 //更多
 export function showMore() {
 	return false;
 }
 //保存
 export function save() {
 	return flowForm.isEdit() || flowForm.isFlowBtn();
 }
 //作废
 export function trash() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //还原
 export function restore() {
 	return true;
 }
 //删除
 export function dele() {
 	return !flowForm.isNew() && !flowForm.isTrash();
 }
 //起草正文
 export function draftword() {
 	return flowForm.isFlowBtn("起草正文") && !flowForm.isTrash();
 }
 //批阅正文
 export function approveword() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn() && !flowForm.isFlowBtn("起草正文") && !flowForm.isFlowBtn("查看正式文件") && flowForm.hasMss("Body");
 }
 //查看正文
 export function viewword() {
 	return !flowForm.isNew() && !flowForm.isFlowBtn("起草正文") && !flowForm.isFlowBtn("批阅正文") && !flowForm.isFlowBtn("生成正式文件") && !flowForm.isTrash() && flowForm.hasMss("Body") && (flowForm.isFlowBtn() || !flowForm.isTodoUser()) && !flowForm.isPrinted();
 }
 //正文管理
 export function managerBodyAtt() {
 	return !flowForm.isTrash() && flowForm.isFlowBtn("正文管理");
 }
 //查看正文(收文)
 export function viewBodyAtt() {
 	return !flowForm.isNew() && !flowForm.isFlowBtn("正文管理") && flowForm.hasMss("ReceivalBody") && (flowForm.isFlowBtn("查看正文") || !flowForm.isTodoUser());
 }
 //生成正式文件
 export function makeFormal() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn("生成正式文件");
 }
 //查看正式文件
 export function viewFormalWord() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.hasMss("Body") && flowForm.isPrinted();
 }
 //生成版式文件
 export function makeCebFormal() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn("生成版式文件") && flowForm.isPrinted();
 }
 //打印版式文件
 export function printCebFormal() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn("打印版式文件") && (flowForm.isCebStamped() || flowForm.isCebed());
 }
 //查看版式文件
 export function viewCebFormal() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isCebed();
 }
 //查看盖章文件
 export function viewStamp() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isCebStamped();
 }
 //查看原稿
 export function viewDraftWord() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.hasMss("Draft") && flowForm.isPrinted();
 }
 //盖章
 export function makeStamp() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn("盖章") && flowForm.isCebed();
 }
 //重新盖章
 export function reMakeStamp() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn("盖章") && flowForm.isCebStamped();
 }
 //附件管理
 export function managerAttach() {
 	return !flowForm.isTrash() && flowForm.isFlowBtn("附件管理");
 }
 //查看附件
 export function viewAttach() {
 	return !flowForm.isNew() && !flowForm.isFlowBtn("附件管理") && flowForm.hasMss("Attach") && (flowForm.isFlowBtn("查看附件") || !flowForm.isTodoUser());
 }
 //填写意见
 export function writeOpinion() {
 	return !flowForm.isNew() && flowForm.isWriteOpinion() && (flowForm.isTodoUser() || (flowForm.isCreater() && flowForm.isDraft()));
 }
 //发送
 export function send() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //办理完毕
 export function flowEnd() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //退回
 export function flowBack() {
 	return !flowForm.isNew() && flowForm.isFlowBtn("退回");
 }
 
 //撤办
 export function cancel() {
 	return !flowForm.isNew() && flowForm.isFlowRevoke();
 }
 
 //编号
 export function docMark() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('编号') && !flowForm.isDocMark();
 }
 //清号
 export function clearDocMark() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('编号') && flowForm.isDocMark();
 }
 //部门编号
 export function deptDocMark() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('部门编号') && !flowForm.isDocMark('D');
 }
 //清部门号
 export function clearDeptMark() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('部门编号') && flowForm.isDocMark('D');
 }
 //编号(非发文)
 export function docMark2() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('编号') && !flowForm.isDocMark();
 }
 //部门编号(非发文)
 export function deptMark2() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('编号') && !flowForm.isDocMark('D');
 }
 //联网分发
 export function netDistri() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //联网重发
 export function netDistriAgain() {
 	return !flowForm.isNew() && flowForm.isFlowBtn()  && (jFormData.NETSENDFLAG=='1');
 }
 //签收情况查询
 export function signList() {
 	return !flowForm.isNew() && flowForm.isFlowBtn() && (jFormData.NETSENDFLAG=='1');
 }
 //联网发送
 export function netSend() {
 	return true;
 }
 //联网撤回
 export function netRevoke() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn();
 }
 //联网退回
 export function netBack() {
 	return true;
 }
 //填写归档信息
 export function archive() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowBtn('归档');
 }
 //其它操作/流程跟踪图
 export function showGraphic() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //其它操作/催办
 export function urgency() {
 	return !flowForm.isNew() && flowForm.isFlowBtn();
 }
 //其它操作/知会
 // export function engineNotify() {
 // 	return !flowForm.isNew();
 // }
 //其它操作/取消办毕
 export function engineNotify() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isDone() && flowForm.isDoneUser();
 }
 //其它操作/正文附件另存为
 export function downLoadAll() {
 	return !flowForm.isNew() && !flowForm.isTrash() && (flowForm.hasMss("Attach") || flowForm.hasMss("Body") || flowForm.hasMss("ReceivalBody") || flowForm.hasMss("JobBody") || flowForm.hasMss("StampBody"));
 }
 //其它操作/CEB文件另存为
 export function downLoadCEB() {
 	return !flowForm.isNew() && !flowForm.isTrash() && (flowForm.hasMss("JobBody") || flowForm.hasMss("StampBody"));
 }
 //其它操作/查看意见
 export function viewOpinion() {
 	return !flowForm.isNew() && !flowForm.isTrash() && flowForm.isFlowing();
 }
 //其它操作/打印
 export function printForm() {
 	return !flowForm.isNew() && !flowForm.isTrash();
 }
 //运维操作/取消办结
 export function flowCancleColse() {
 	return !flowForm.isNew() && flowForm.isDone();
 }
 //运维操作/特送
 export function flowSpecialSubmit() {
 	return !flowForm.isNew();
 }
 
 //运维操作/结束处理
 export function flowWorkClose() {
 	return !flowForm.isNew();
 }
 //运维操作/意见管理
 export function managerOpinion() {
 	return !flowForm.isNew();
 }
 //运维操作/权限变更
 export function managerAuth() {
 	return !flowForm.isNew();
 }
 //运维操作/附件管理
 export function operationAttach() {
 	return !flowForm.isNew();
 }
 //运维操作/正文管理
 export function operationBody() {
 	return !flowForm.isNew();
 }
 //运维操作/版式文件管理
 export function operationJobBody() {
 	return !flowForm.isNew();
 }
 //运维操作/盖章文件管理
 export function operationStampBody() {
 	return !flowForm.isNew();
 }
 //运维操作/原稿管理
 export function operationDraft() {
 	return !flowForm.isNew();
 }
 //转办
 export function transferFlow() {
 	return !flowForm.isNew();
 }
 //转发
 export function transfer() {
 	return true;
 }
 //补发
 export function reSubmit() {
 	return flowForm.isReSubmit();
 }
 //手动知会
 export function handlerNotify() {
 	return flowForm.isFlowBtn();
 }
/*********************************公共按钮显示条件公式end***************************************/

