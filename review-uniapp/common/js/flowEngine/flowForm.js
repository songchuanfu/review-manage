// vm为一个Vue的实例，也即每个页面的"this"
import vm from '../../../main.js'
import * as flowEngine from "./flowEngine.js"
import * as flowBiz from "./flowBiz.js"
/**
 * 表单操作
 */

const curUser = vm.vuex_user;

export let FlowFormData ={
	curVM:null,
	URL_Add:'',//[Var] 新增或修改表单URL @Tag mainForm
	URL_Delete:'',//[Var] 删除表单URL @Tag mainForm
	URL_FormData:'',//[Var] 表单数据URL @Tag mainForm
	URL_UpdateBusinessData:'',//[Var] 回写业务数据URL @Tag mainForm
	formId:'',//[Var]表单模板ID @Tag mainForm
	jFormTemp:{},//[Var] 表单模板 (JSON) @Tag mainForm
	jFormData:null,//[Var] 表单数据 (JSON) @Tag mainForm
	arrFormButton:null, //表单按钮
	formStateCode:'', //表单状态代码getParamEx('formStateCode');
	jFormState:{}, //表单状态JSON //{EditMode:true, EditField:[], LabelField:[], HideObject:[]};  //表单状态
	tmpFID:'',
	FID:'',
	moduleId:'',
	appId:'',//=moduleIdf
	bizId:'', //业务ID
	flowLabel:'',
	flowVer:'',
	piid:'',
	aiid:'',
	wiid:'',
	timeLoadFormData:0,
	loadFormData_Loading:false,
	CUR_BUTTON:null
}

//解析表单
export function parseForm(vmObj){
	FlowFormData.curVM = vmObj;
	initFormState();
	if (typeof(flowBiz.parseForm_Part_SetContentBefore)=='function') flowBiz.parseForm_Part_SetContentBefore(); //内部
	try{
		if (typeof(FlowFormData.curVM.funPage_ParseForm)=='function') FlowFormData.curVM.funPage_ParseForm(); //外部自行解析表单
	}catch(e){
		//TODO handle the exception
	}
	

	//设置标题
	let str = "";//todo
	if(str==""){
		str = "起草";
		if(FlowFormData.jFormData.subject){
			str = FlowFormData.jFormData.subject;
		}else if(FlowFormData.jFormData.bizName){
			str = FlowFormData.jFormData.bizName;
		}
	}else if(FlowFormData.FID){
		str = FlowFormData.jFormData.subject;//解决修改标题保存,Title不会变更
	}
	//todo $('#divDocTitle').html(str);
}

//重新生成表单状态JSON
export function initFormState(){
	let stateJson = flowEngine.FlowEngineData.stateJson;
	FlowFormData.jFormState.ExceptField=[];
	FlowFormData.jFormState.EditMode = vm.$u.isNullOrEmpty(stateJson.stateDoc.formstate)||(stateJson.stateDoc.formstate=='STATE_001');
	if (flowEngine.FlowEngineData.flowJson.wstatus==2001){//已办
		FlowFormData.jFormState.EditMode=false;
	}
}

//加载表单数据
export function loadFormData(){
	return new Promise((resolve,reject) => {
        var timTem = (new Date()).getTime();
        FlowFormData.loadFormData_Loading=true;
        vm.$u.get(FlowFormData.URL_FormData,{id:FlowFormData.FID}).then(json => {
            resolve(json);
        });
	})
}

//释放内存
export function resetParams(){
	FlowFormData = {
		curVM:null,
		URL_Add:'',//[Var] 新增或修改表单URL @Tag mainForm
		URL_Delete:'',//[Var] 删除表单URL @Tag mainForm
		URL_FormData:'',//[Var] 表单数据URL @Tag mainForm
		URL_UpdateBusinessData:'',//[Var] 回写业务数据URL @Tag mainForm
		formId:'',//[Var]表单模板ID @Tag mainForm
		jFormTemp:{},//[Var] 表单模板 (JSON) @Tag mainForm
		jFormData:null,//[Var] 表单数据 (JSON) @Tag mainForm
		arrFormButton:null, //表单按钮
		formStateCode:'', //表单状态代码getParamEx('formStateCode');
		jFormState:{}, //表单状态JSON //{EditMode:true, EditField:[], LabelField:[], HideObject:[]};  //表单状态
		tmpFID:'',
		FID:'',
		moduleId:'',
		appId:'',//=moduleIdf
		bizId:'', //业务ID
		flowLabel:'',
		flowVer:'',
		piid:'',
		aiid:'',
		wiid:'',
		timeLoadFormData:0,
		loadFormData_Loading:false,
		CUR_BUTTON:null
	}
	vm.$u.vuex('vuex_flowSend',{})
	vm.$u.vuex('vuex_flowCancel',{})
	vm.$u.vuex('vuex_flowOpinion',{})
	vm.$u.vuex('vuex_flowProcess',{})
	vm.$u.vuex('vuex_flowSpecial',{})
}

/************************************条件判断begin********************************************/

 //[Func] 是否流程按钮 @Tag formOP
export function isFlowBtn(btn){
	if(isTrash()) return false;
	if(FlowFormData.jFormData.flowState=="NOFLOW") return true;//无流程直接返回true
	if(!hasPiid()) return false;
	if(isDone()) return false;		//文件已办毕，涉及流程的不能显示，返回false
	if(!flowEngine) return false;//流程该对象为空直接返回false
	if(!flowEngine.FlowEngineData.isEngine) return false;//非流程直接返回false
	var flowBtn = flowEngine.FlowEngineData.stateJson.stateDoc.operations;
	if(!btn && FlowFormData.CUR_BUTTON){
		btn = FlowFormData.CUR_BUTTON.BUTTON_REALNAME;
		if(isMember(btn,flowBtn)) return true;
		btn = FlowFormData.CUR_BUTTON.BUTTON_NAME;
		return (isMember(btn,flowBtn));
	}
	return (isMember(btn,flowBtn));
}
//[Func] name的值是否等于value @Tag formOP
export function equals(name,value){ return (FlowFormData.jFormData[name] == value); }
//[Func] value是否在list中 @Tag formOP
export function    isMember(value,list){
	if(!list) return false;
	var reg = new RegExp('(;|,|^)\\s*' + value + '\\s*(;|,|$)','ig');
	return reg.test(list);
}
//[Func] 是否可编辑 @Tag formOP
export function   isEdit(){
	if(!FlowFormData.jFormState) return false;
	if(!FlowFormData.jFormState.EditMode && FlowFormData.jFormState.ExceptField.length==0) return false;
	return true;
}
//[Func] 是否作废 @Tag formOP
export function  isTrash(){ return (FlowFormData.jFormData.C_TrashFlag=="1"); }
//[Func] 是否新文档 @Tag formOP
export function   isNew(){ return (FlowFormData.jFormData.FID || FlowFormData.FID)?false:true; }
//[Func] 是否办毕 @Tag formOP
export function   isDone(){ return (FlowFormData.jFormData.flowState=="DONE"); }
//[Func] 是否办毕人 @Tag formOP
export function   isDoneUser(){ return (FlowFormData.jFormData.flowEndUser==curUser.userName); }
//[Func] 是否登记人 @Tag formOP
export function   isCreater(){ return (FlowFormData.jFormData.C_CreaterId==curUser.userName); }
//[Func] 流程是否启动 @Tag formOP
export function   isFlowing(){ return (FlowFormData.jFormData.flowState=="DOING" || FlowFormData.jFormData.flowState=="DONE"); }
//[Func] 流程是否显示撤回按钮 @Tag formOP
export function  isFlowRevoke(){
	if(isTrash()) return false;
	if(!hasPiid()) return false;
	var passUser = "";
	try{passUser = flowEngine.FlowEngineData.processJson.PASSUSER;}catch(e){}
	//兼容判断发送群组的情况，发送群组时C_FlowCurUserId是群组id
	var bool = false;
	for(var i=0;curUser.roleList && i<curUser.roleList.length;i++){
		if(isMember(curUser.roleList[i],FlowFormData.jFormData.flowCurUserId)){bool = true;break;}
	}
	return (!isMember(curUser.userName,FlowFormData.jFormData.flowCurUserId) && !bool && isMember(curUser.userName, passUser) && isDoing());
}
//[Func] 是否存储piid @Tag formOP
export function   hasPiid(){ return (FlowFormData.jFormData && FlowFormData.jFormData.flowPiid && parseInt(FlowFormData.jFormData.flowPiid,10)>0) || (window.piid && parseInt(window.piid,10)>0) }
//[Func] 是否拟稿 @Tag formOP
export function   isDraft(){ return (FlowFormData.jFormData.flowState=="NEWFLOW"); }
//[Func] 是否在办 @Tag formOP
export function   isDoing(){ return (FlowFormData.jFormData.flowState=="DOING"); }
//[Func] 是否待办用户 @Tag formOP
export function   isTodoUser () {
	var condition1 = isMember(curUser.userId, FlowFormData.jFormData.flowCurUserId);
	var condition2 = false;
	if (typeof(flowEngine) == "undefined") {
		condition2 = false;
	} else {
		condition2 = isMember(curUser.userId, flowEngine.FlowEngineData.flowJson.todouser);
	}
	return condition2 || condition2;
}


//[Func] 是否生成正式文件 @Tag formOP
export function   isPrinted(){ return equals("PRINTED","1"); }
//[Func] 是否生成版式文件 @Tag formOP
export function   isCebed(){ return hasMss("JobBody") || hasMss("JobAttach"); }
//[Func] 是否已盖章文件 @Tag formOP
export function  isCebStamped(){ return hasMss("StampBody"); }
//[Func] 是否有type,附件|Attach、正文|Body @Tag formOP
export function  hasMss(type){
	if(!type) return false;
	var bool = false;
	var arr = []||arrAttachment;
	if(window.egovCommon && egovCommon.FileMetaList) arr = egovCommon.FileMetaList;
	for(var i=0;i<arr.length;i++){
		if ( (type!='') && (arr[i].format.toLowerCase()!=type.toLowerCase()) ) continue;
		bool = true;
		break;
	}
	return bool;
}
//[Func] 是否有正文或者附件,用于控制查看正文页签 @Tag formOP
export function   isMss(){return hasMss("Attach") || hasMss("Body");}
//[Func]  @Tag formOP
export function   isToEnd(){
	if(!flowEngine.FlowEngineData.isEngine)return false;
	var transition = flowEngine.FlowEngineData.stateJson.transition;
	if(transition){
		if(Array.isArray(transition)){
			for(var i= 0;i<transition.length;i++){
				if(transition[i].to=='step0') return true;
			}
		}else{
			if(transition.to=='step0') return true;
		}
	}
	return false;
}
//[Func] 填写意见 @Tag formOP
export function  isWriteOpinion(){
	if(isTrash()) return false;
	if(!hasPiid()) return false;
	if(!flowEngine || !flowEngine.FlowEngineData.isEngine)return false;
	var availabel = flowEngine.FlowEngineData.stateJson.stateNotion.availabel;
	return (availabel && availabel !=0 );
}
//[Func] 是否编号 @Tag formOP
export function   isDocMark(pre){
	if(!pre) pre = "C";
	if(FlowFormData.jFormData && FlowFormData.jFormData[pre+"_DocMark"]) return true;
	else return false;
}

/************************************条件判断end********************************************/