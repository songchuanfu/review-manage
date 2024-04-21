/** 流程表单操作 */

layui.define(['config', 'admin'], function (exports) {
    var $ = layui.jquery;
    var config = layui.config;
    var admin = layui.admin;
    
    var curUser = config.getUser();

    //表单解析：公共方法
    
    
    var flowForm = {
        URL_Add:'',//[Var] 新增或修改表单URL @Tag mainForm
        URL_Delete:'',//[Var] 删除表单URL @Tag mainForm
        URL_FormData:'',//[Var] 表单数据URL @Tag mainForm
        URL_UpdateBusinessData:'',//[Var] 回写业务数据URL @Tag mainForm
        formId:admin.util.getUrlParam('formId'),//[Var]表单模板ID @Tag mainForm
        jFormTemp:null,//[Var] 表单模板 (JSON) @Tag mainForm
        jFormData:null,//[Var] 表单数据 (JSON) @Tag mainForm
        jFormSubData:[],//[Var] 表单子表数据 (JSON) @Tag mainForm
        arrFormButton:null, //表单按钮
        arrFormButton_Show:[], //当前显示的按钮
        arrFormButton_Loading:false, //正在加载表单按钮
        formStateCode:'', //表单状态代码getParamEx('formStateCode');
        jFormState:{}, //表单状态JSON //{EditMode:true, EditField:[], LabelField:[], HideObject:[]};  //表单状态
        tmpFID:'',
        FID:admin.util.getUrlParam('FID')?admin.util.getUrlParam('FID'):admin.util.getHash('FID'),
        moduleId:admin.util.getUrlParam('moduleId'),
        appId:'',//=moduleIdf
        bizId:'', //业务ID
        flowLabel:admin.util.getUrlParam('LABEL'),//getParamEx('flowLabel'),
        flowVer:admin.util.getUrlParam('VERSION'),//getParamEx('flowVer');
        piid:admin.util.getUrlParam('piid'),//getParamEx('piid');
        aiid:admin.util.getUrlParam('aiid'),//getParamEx('aiid');
        wiid:admin.util.getUrlParam('wiid'),//getParamEx('wiid');
        timeLoadFormData:0,
        loadFormData_Loading:false
    };

    //解析表单
    flowForm.parseForm = function(){
        
        flowForm.initFormState();

        if (typeof(layui.flowBiz.parseForm_Part_SetContentBefore)=='function') layui.flowBiz.parseForm_Part_SetContentBefore(); //内部

        if (typeof(funPage_ParseForm)=='function') funPage_ParseForm(); //外部自行解析表单

        //设置标题
        var str = $.trim($('#divDocTitle').html());
        if(str==""){
            str = "起草";
            if(flowForm.jFormData.subject){
                str = flowForm.jFormData.subject;
            }else if(flowForm.jFormData.bizName){
                str = flowForm.jFormData.bizName;
            }
        }else if(flowForm.FID){
            str = flowForm.jFormData.subject;//解决修改标题保存,Title不会变更
        }
        $('#divDocTitle').html(str);

        
    }

    //重新生成表单状态JSON
    flowForm.initFormState = function(){
        var stateJson = frameEngine.getStateJson();
        flowForm.jFormState.ExceptField=[];
        flowForm.jFormState.EditMode = admin.util.isNullOrEmpty(stateJson.stateDoc.formstate)||(stateJson.stateDoc.formstate=='STATE_001');
        if (frameEngine.getJSonParam().wstatus==2001||frameEngine.getJSonParam().pstatus==2001){//已办
            flowForm.jFormState.EditMode=false;
		}
    }

    //加载表单数据
    flowForm.loadFormData = function(callback){
        var timTem = (new Date()).getTime();
        flowForm.loadFormData_Loading=true;
        admin.req(flowForm.URL_FormData,{id:flowForm.FID},function (json,o){
            flowForm.timeLoadFormData = (new Date()).getTime()-timTem;
            flowForm.loadFormData_Loading=false;
            if(json.code!=0){ admin.error(json.msg); return; } //closeSelf();
            flowForm.jFormData=json.data;

            if (flowForm.piid=='')flowForm.piid=flowForm.jFormData.flowPiid;
            if ((flowForm.formId=='')&&(flowForm.jFormData.formId) && (flowForm.jFormData.flowState=='NOFLOW')){
                flowForm.formId=admin.def(flowForm.jFormData.formId);
            }
            if (typeof(callback)=='function') callback();
        },'get');
    }

    
    window.op = {};

    (function(){
        /*********************************操作条按钮条件判断begin***************************************/
        //[Func] 是否流程按钮 @Tag formOP
        op.isFlowBtn = function(btn){
            if(op.isTrash()) return false;
            if(flowForm.jFormData.flowState=="NOFLOW") return true;//无流程直接返回true
            if(!op.hasPiid()) return false;
            if(op.isDone()) return false;		//文件已办毕，涉及流程的不能显示，返回false
            if(!window.frameEngine) return false;//流程该对象为空直接返回false
            if(!frameEngine.isEngine) return false;//非流程直接返回false
            var flowBtn = frameEngine.getStateJson().stateDoc.operations;
            if(!btn && op.CUR_BUTTON){
                btn = op.CUR_BUTTON.BUTTON_REALNAME;
                if(op.isMember(btn,flowBtn)) return true;
                btn = op.CUR_BUTTON.BUTTON_NAME;
                return (op.isMember(btn,flowBtn));
            }
            return (op.isMember(btn,flowBtn));
        }
        //[Func] name的值是否等于value @Tag formOP
        op.equals = function(name,value){ return (flowForm.jFormData[name] == value); }
        //[Func] value是否在list中 @Tag formOP
        op.isMember = function(value,list){
            if(!list) return false;
            var reg = new RegExp('(;|,|^)\\s*' + value + '\\s*(;|,|$)','ig');
            return reg.test(list);
            // var flag = ";";
            // if(list.indexOf(",")!=-1) flag = ",";
            // if((flag+list+flag).indexOf(flag+value+flag)!=-1) return true;
            // else return false;
        }
        //[Func] 是否可编辑 @Tag formOP
        op.isEdit = function(){
            if(!flowForm.jFormState) return false;
            if(!flowForm.jFormState.EditMode && flowForm.jFormState.ExceptField.length==0) return false;
            return true;
        }
        //[Func] 是否作废 @Tag formOP
        op.isTrash = function(){ return (flowForm.jFormData.C_TrashFlag=="1"); }
        //[Func] 是否新文档 @Tag formOP
        op.isNew = function(){ return (flowForm.jFormData.FID || flowForm.FID)?false:true; }
        //[Func] 是否办毕 @Tag formOP
        op.isDone = function(){ return (flowForm.jFormData.flowState=="DONE"); }
        //[Func] 是否办毕人 @Tag formOP
        op.isDoneUser = function(){ return (flowForm.jFormData.flowEndUser==curUser.userName); }
        //[Func] 是否登记人 @Tag formOP
        op.isCreater = function(){ return (flowForm.jFormData.C_CreaterId==curUser.userName); }
        //[Func] 流程是否启动 @Tag formOP
        op.isFlowing = function(){ return (flowForm.jFormData.flowState=="DOING" || flowForm.jFormData.flowState=="DONE"); }
        //[Func] 流程是否显示撤回按钮 @Tag formOP
        op.isFlowRevoke = function(){
            if(op.isTrash()) return false;
            if(!op.hasPiid()) return false;
            var passUser = "";
            try{passUser = frameEngine.getProcessJson().PASSUSER;}catch(e){}
            //兼容判断发送群组的情况，发送群组时C_FlowCurUserId是群组id
            var bool = false;
            for(var i=0;curUser.roleList && i<curUser.roleList.length;i++){
                if(op.isMember(curUser.roleList[i],flowForm.jFormData.flowCurUserId)){bool = true;break;}
            }
            return (!op.isMember(curUser.userName,flowForm.jFormData.flowCurUserId) && !bool && op.isMember(curUser.userName, passUser) && op.isDoing());
        }
        //[Func] 是否存储piid @Tag formOP
        op.hasPiid = function(){ return (flowForm.jFormData && flowForm.jFormData.flowPiid && parseInt(flowForm.jFormData.flowPiid,10)>0) || (window.piid && parseInt(window.piid,10)>0) }
        //[Func] 是否拟稿 @Tag formOP
        op.isDraft = function(){ return (flowForm.jFormData.flowState=="NEWFLOW"); }
        //[Func] 是否在办 @Tag formOP
        op.isDoing = function(){ return (flowForm.jFormData.flowState=="DOING"); }
        //[Func] 是否待办用户 @Tag formOP
        op.isTodoUser = function () {
            var condition1 = op.isMember(curUser.userName, flowForm.jFormData.flowCurUserId);
            var condition2 = false;
            if (typeof(frameEngine) == "undefined") {
                condition2 = false;
            } else {
                condition2 = op.isMember(curUser.userName, frameEngine.getJSonParam().todouser);
            }
            return condition2 || condition2;
        }


        //[Func] 是否生成正式文件 @Tag formOP
        op.isPrinted = function(){ return op.equals("PRINTED","1"); }
        //[Func] 是否生成版式文件 @Tag formOP
        op.isCebed = function(){ return op.hasMss("JobBody") || op.hasMss("JobAttach"); }
        //[Func] 是否已盖章文件 @Tag formOP
        op.isCebStamped = function(){ return op.hasMss("StampBody"); }
        //[Func] 是否有type,附件|Attach、正文|Body @Tag formOP
        op.hasMss = function(type){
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
        op.isMss = function(){return op.hasMss("Attach") || op.hasMss("Body");}
        //[Func]  @Tag formOP
        op.isToEnd = function(){
            if(!frameEngine.isEngine)return false;
            var transition = frameEngine.getStateJson().transition;
            if(transition){
                if(jt.isArray(transition)){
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
        op.isWriteOpinion = function(){
            if(op.isTrash()) return false;
            if(!op.hasPiid()) return false;
            if(!window.frameEngine || !frameEngine.isEngine)return false;
            var availabel = frameEngine.getStateJson().stateNotion.availabel;
            return (availabel && availabel !=0 );
        }
        //[Func] 是否编号 @Tag formOP
        op.isDocMark = function(pre){
            if(!pre) pre = "C";
            if(flowForm.jFormData && flowForm.jFormData[pre+"_DocMark"]) return true;
            else return false;
        }
        //[Func] 是否模块管理员 @Tag formOP
        op.isModuleMgr = function(mId){
            if(!mId) mId = moduleId; 
            if(!mId) return false;
            var list = curUser.roleList;
            list = jt.Obj2Str(list);
            if(list.indexOf("m_"+mId+"_")!=-1) return true;
            return false;
        }
        //[Func] 是否业务管理员 @Tag formOP
        op.isBusinessMgr = function(mId){
            if(!mId) mId = moduleId; 
            if(!mId) return false;
            var list = curUser.roleList;
            list = jt.Obj2Str(list);
            if(list.indexOf("b_"+mId+"_")!=-1) return true;
            return false;
        }
        //[Func] 是否文档管理员 @Tag formOP
        op.isDocMgr = function(mId){ return (op.isModuleMgr(mId) || op.isBusinessMgr(mId)); }

        /*********************************操作条按钮条件判断end***************************************/

    })();
    

    exports('flowForm', flowForm);
});
