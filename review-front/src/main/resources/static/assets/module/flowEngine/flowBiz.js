/** 流程业务操作 */

layui.define(['config', 'admin','flowForm','form'], function (exports) {
    var $ = layui.jquery;
    var config = layui.config;
    var admin = layui.admin;
    var form = layui.form;
    var flowForm = layui.flowForm;

    var curUser = config.getUser();
    
    
    
    var flowBiz = {
        formStateCode:'',//admin.util.getUrlParam('formStateCode'); //表单状态代码
        jFormState:{}, //表单状态JSON //{EditMode:true, EditField:[], LabelField:[], HideObject:[]};  //表单状态
        jParameterData:null, //打开文档所传递的参数
        sDataID:'',
        bEngineLoaded:false, // 引擎IFrame是否已加载
        loadEngine_Loading:false,
        loadEngine_callback:null
    };

    //页面初始化
    flowBiz.init = function(){
        //表单按钮
	    if (flowForm.jFormTemp && (flowForm.jFormTemp.FORM_BUTTON)) flowForm.arrFormButton = flowForm.jFormTemp.FORM_BUTTON;

        flowBiz.initParam();

    }

    //加载表单数据,初始化变量
    flowBiz.initParam = function(){
        if (admin.util.isNullOrEmpty(flowForm.bizId)) { admin.alert('参数缺失'); return; }
        if (admin.util.isNullOrEmpty(flowForm.FID)) {  //////////// 起草状态
            if (!flowForm.jFormData) flowForm.jFormData={};
           
            flowForm.jFormData.bizType = admin.util.getUrlParam('docWord');
           
            flowForm.jFormData.companyName = curUser.companyName;
            flowForm.jFormData.cmpanyId = curUser.companyCode;
            flowForm.jFormData.flowState='NEWFLOW';
            flowForm.jFormData.formId=flowForm.formId; //表单名称
            flowForm.jFormData.flowLabel = flowForm.flowLabel;
            flowForm.jFormData.flowVer = flowForm.flowVer;
           
            if (admin.util.isNullOrEmpty(flowForm.flowLabel) || admin.util.isNullOrEmpty(flowForm.flowVer)) {
                if (admin.util.isNullOrEmpty(flowForm.formId)){
                    admin.alert('流程Label或版本缺失'); return;
                }
                flowForm.jFormData.flowState='NOFLOW'; //无流程表单
            }
            flowBiz.loadEngine(flowBiz.loadForm);
        }else{  //////////// 非起草状态
            //var sData=getXMPValue('xmp_FORM_DATA').trim();
            if (flowForm.jFormData!=null)  { //加载JSP上的FormData数据
                flowBiz.initParam_LoadFormData();
            }else{  //加载FormData数据
                flowForm.loadFormData(flowBiz.initParam_LoadFormData);
            }
        }
    }

    //加载引擎相关 Frame
    flowBiz.loadEngine = function(callback){
        flowBiz.loadEngine_callback=callback;
        if (flowForm.jFormData.flowState=='NOFLOW') { //无流程
            flowBiz.UpdateFormTopInfo();
            flowBiz.doWithEngineData(flowForm.jFormState.FID);
            flowBiz.bEngineLoaded=true;
            if(typeof(flowBiz.loadEngine_callback)=='function') flowBiz.loadEngine_callback(); //loadForm();
        }else{ //有流程
            flowForm.flowLabel  = admin.util.isNullOrEmpty(flowForm.jFormData.flowLabel)?flowForm.flowLabel:flowForm.jFormData.flowLabel;
            flowForm.flowVer = admin.util.isNullOrEmpty(flowForm.jFormData.flowVer)?flowForm.flowVer:flowForm.jFormData.flowVer;
            flowForm.piid = admin.util.isNullOrEmpty(flowForm.jFormData.flowPiid)?flowForm.piid:flowForm.jFormData.flowPiid;
            if(admin.util.isNullOrEmpty(flowForm.piid)) flowForm.piid = "";
            if ((flowForm.jFormData.flowState=="DONE")&&(admin.util.isNullOrEmpty(flowForm.piid)||admin.util.isNullOrEmpty(flowForm.flowLabel)||admin.util.isNullOrEmpty(flowForm.flowVer))){ //流程办毕
                flowBiz.UpdateFormTopInfo();
                //更新一下文档的状态
                if(admin.util.isNotNullOrEmpty(flowForm.FID) && admin.util.isNotNullOrEmpty(flowForm.piid)){
                    flowBiz.funSetEngineDataStatus(flowForm.FID,flowForm.piid);
                }
                flowForm.bEngineLoaded=true;
                flowBiz.loadForm();
            }else{
                var EType = '';//admin.def(flowForm.jParameterData.EType,"");
                var EId = '';//admin.def(flowForm.jParameterData.EId,"");
                var sURL='/components/common/flowEngine/flowEngine.html?ptlabel='+flowForm.flowLabel+'&ptversion='+flowForm.flowVer+'&FID='+flowForm.FID+'&piid='+flowForm.piid+'&aiid='+flowForm.aiid+'&wiid='+flowForm.wiid+'&EType='+EType+"&EId="+EId+'&companyId='+flowForm.jFormData.companyId;
                flowBiz.loadEngine_Loading=true;
                window.open(sURL,'frameEngine_');
            }
        }
    }

    //更新表单顶部信息
    flowBiz.UpdateFormTopInfo = function(bWithEngineInfo){
        var infoUser = '<span>当前用户：' + curUser.fullName + '</span><span>开始时间：' + admin.util.dateFormat('yyyy-MM-dd hh:mm')+'</span>';
        var infoEngine ='';
        if(bWithEngineInfo){
            //选择的待办实例信息
            var selProcessJson = frameEngine.getProcessJson();
            //选择的环节信息
            var selStateJson = frameEngine.getStateJson();
            var engineStateName ="";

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
        $('#docTopInfo').html(infoEngine + infoUser);
    }

    //非流程情况下更新流程的相关数据  知会等
    flowBiz.doWithEngineData = function(fid){
        // if(!fid || fid=="") return;
        // var sURL  = SYSURL.engine +"/engine/outterservice/opeEngineData.action";
        // postJSON(sURL,{fid:fid,userId:curUser.userName},function(json,e){
        //     if(json && json.errorCode!=0){
        //         showMsg(json.errorInfo);
        //     }
        // })
    }

    //处理流程办结后再次打开流程时流程数据状态未更新问题
    flowBiz.funSetEngineDataStatus = function(docId,piid){
        var postData = {};
        postData.requesttype = "indexpageopenrequest";
        postData.requestmsg =  admin.util.Obj2Str({
            "piinfo":{
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "username":curUser.fullName,
                "companyid":curUser.companyCode,
                "piid":piid,
                "docid":docId
            }
        });
        postJSON(admin.getFlowEngineMsApi() + "/EngineServlet", postData, function (json, e) {
            if (json && json.errorCode == "0") {
            } else {
                top.showMsg("与流程交互更新状态失败");
                return;
            }
        });
    }

    //加载表单 ,解析表单(parseForm)之前 检查条件
    flowBiz.loadForm = function(){
        // if (flowForm.formId=='') return;
        //检查表单加载条件
        var bOK=true;
        
        if (bOK) flowForm.parseForm();

        //加载意见(非起草环节)
        if(btnformula.viewOpinion()&&!op.isDraft()){
            flowBiz.loadOpinion('divFlowOpinion');
            flowBiz.toggleTabItem('opinion',true);
        }

        //加载流程日志(非起草环节)
        if(!op.isDraft()){
            flowBiz.loadProcessLog('divFlowLog');
            flowBiz.toggleTabItem('graphic',true);
        }
    }

    //根据标签类型隐藏显示标签
    flowBiz.toggleTabItem = function(tabType,bShow){
        if(admin.util.isNullOrEmpty(tabType))return;
        $('.flow-doc-content .layui-tab .layui-tab-title li').each(function(i,d){
            if($(this).attr('tabType')==tabType){
                bShow?$(this).show():$(this).hide();
                return false;
            }
        })
    }

    flowBiz.initParam_LoadFormData = function(){
        flowForm.appId = flowForm.jFormData.moduleId;
        flowForm.bizId = flowForm.jFormData.bizId;
        if (flowForm.piid=='') flowForm.piid = flowForm.jFormData.flowPiid;
        flowBiz.loadEngine(flowBiz.loadForm);
    }

    //流程保存成功后执行
    flowBiz.engineSaveFlow_After = function(json){
        //浏览器增加hash值，解决刷新问题
        var bAdd=admin.util.isNullOrEmpty(flowForm.FID);
        if (bAdd&&json) {
            flowForm.FID = json.id;
            flowForm.jFormData.FID = json.id;
			admin.util.setHash('FID',flowForm.FID);
        }
        
        if(json){
            flowForm.jFormData = json;
            flowBiz.initFormButton(json.id);
        }

        try{
			flowForm.parseForm();
		}catch(e){
			admin.error('解析表单出错'+ e);
        }
        
    }

    //动态添加删除按钮
    flowBiz.flowEngineInitButton = function(id){
        id = id?id:flowForm.FID;
        if(flowForm.jFormData.flowState=="NOFLOW") return false;//无流程直接返回false
        if(!window.frameEngine) return false;//流程该对象为空直接返回false
        if(!frameEngine.isEngine) return false;//非流程直接返回false
        if(!id)return false;
        //调用流程引擎来进行按钮展现控制
        var roleListStr = '',roleList = [];
        if(curUser.roles&&curUser.roles.length){
            $(curUser.roles).each(function(i,d){
                roleList.push(d.roleCode);
            })
            roleListStr = roleList.join(',');
        }
        frameEngine.flowEngineInitButton( id, curUser.userName, roleListStr, '', function(json){
            //流程操作成功
            if(json.errorCode==0){
                var btnAddList  = json.addButton;
                
                //流程判断后 表单中不应该存在的按钮
                var btnDelList = json.delButton;
                //todo 业务实现 对这些按钮进行隐藏或者不可用
            }
        });
    }

    //初始化表单按钮
    flowBiz.initFormButton = function(){
        var toolbar = $('#divToolbar');
        toolbar.html('');
        var arr = flowForm.arrFormButton;
        var arrShow = [];
        //计算权限
        for (var i=0; i<arr.length; i++){
            var isShow = false;
            var btnFormula = admin.util.def(arr[i].BUTTON_FORMULA);
            var btnCode = arr[i].BUTTON_CODE;
            var btnScript = admin.util.def(arr[i].BUTTON_SCRIPT);
            if (btnScript == "") {
                if (flowBiz.commonBtn[btnCode]) {
                    arr[i].BUTTON_SCRIPT=flowBiz.commonBtn[btnCode].script;
                }
            }
            if (btnFormula == "COMMON") {
                if (flowBiz.commonBtn[btnCode]) {
                    btnFormula = flowBiz.commonBtn[btnCode].formula;
                }
            }
            if (!btnFormula) {
                isShow = true;
            } else {
                op.CUR_BUTTON = arr[i];
                isShow = eval(btnFormula);
            }
            // 文档作废,隐藏除[还原 || 删除]外的其他按钮
            if(flowForm.jFormData.C_TrashFlag=="1" && (btnCode!="BTN_FORM_RESTORE" && btnCode!="BTN_FORM_DELETE")) isShow = false;
            // 文档未作废,隐藏还原按钮
            if(flowForm.jFormData.C_TrashFlag!="1" && btnCode=="BTN_FORM_RESTORE") isShow = false;
            if(isShow){
                //“起草正文”保存正文后变成“编辑正文”
                if(btnCode=="BTN_FILE_DRAFT_WORD"){
                    var haveBody = false;
                    //op.IsSaveWord由content.js赋值
                    try{haveBody = op.hasMss("BODY") || op.IsSaveWord;}catch(e){}
                    if(haveBody) arr[i].BUTTON_NAME = arr[i].BUTTON_NAME.replace("起草","编辑");
                }
                arrShow[arrShow.length] = arr[i];
            }
        }
        //绘画工具条
        var sHTML = '';
        $(arrShow).each(function(i,d){
            sHTML += '<button class="layui-btn" btnCode="'+d.BUTTON_CODE+'" type="button">'+d.BUTTON_NAME+'</button>';
        })
        toolbar.html(sHTML);

        $('#divToolbar .layui-btn').click(function(){
            var curBtnCode = $(this).attr('btnCode');
            $(arrShow).each(function(i,d){
                if(d.BUTTON_CODE == curBtnCode)eval('flowBiz.FORM_BUTTON_ACTION.'+d.BUTTON_SCRIPT);
            })
        })

        flowBiz.flowEngineInitButton();
    }

    //刷新列表
    flowBiz.reloadDocMainGrid = function() {
        if (opener == null) return;
        if (!typeof(opener)) return;
        try {
            opener.reloadMainTable();
        } catch (e) {
            try {
                opener.location.reload();
            }catch (e) { }
        }
    }

    //加载意见
    flowBiz.loadOpinion = function(targetId){
        var sURL = '/components/common/flowEngine/flowOpinion.html';
        $('#'+ targetId).load(sURL, function () {})
    }

    //流程日志
    flowBiz.loadProcessLog = function(targetId){
        var sURL = '/components/common/flowEngine/flowProcessLog.html';
        $('#'+ targetId).load(sURL, function () {})
    }

    //流程引擎待办人一个流程实例具有多个环节待办(flowEngine.js回调)
    window.showSelectProcessWorkitemWin = function(process){
        var sText = '<div style="color:red;padding:5px 3px;">提示：您在该文件中处于多个办理环节，请选择您要办理的环节：</div>';
        var sHTML = '';
        sHTML +='<form id="confirm-password-form" class="layui-form model-form">';
        sHTML +='<div class="model-form-body-noscroll">';
        sHTML +='   <blockquote class="layui-elem-quote">'+sText+'</blockquote>';
        $(process).each(function(idx,item){
            sHTML +='    <div class="layui-form-item ">';
            sHTML += '      <div style="padding:3px;"><label>';
            sHTML += '          <input name="radio_RadioDialog" type="radio" ';
            if(!idx)sHTML += ' checked ';
            sHTML += '          value="'+item.ID+'">'+item.STATE_NAME;
            sHTML += '      </label></div>';
            sHTML +='    </div>';
        });
        sHTML +='</div>';
        sHTML +='<div class="text-right model-form-footer">';
        sHTML +='    <button class="layui-btn layui-btn-primary" type="button" ew-event="closeDialog">取消</button>';
        sHTML +='    <button class="layui-btn" lay-filter="confirm-workitem-submit" lay-submit>确认</button>';
        sHTML +='</div>';
        sHTML +='</form>';
       
        var layerSelectProcessWorkitem = admin.popupCenter({
            type: 1,
            title: '请选择处理环节',
            scrollbar: false,
            area: '450px',
            content: sHTML,
            success:function(){
                form.render();
                form.on('submit(confirm-workitem-submit)', function (data) {
                    var id = $('input[name="radio_RadioDialog"]:checked').val();
                    frameEngine.setSelectProcessWorkitem(id);
                    flowBiz.initFormButton();  //再次初始化按钮
                    flowBiz.UpdateFormTopInfo(true); //更新表单顶部信息
                    layer.close(layerSelectProcessWorkitem);
                    return false;
                });
            },
            end: function () {
                
            }
        });
       
    }

   /*********************************回调函数begin****************************************/

   //流程引擎Frame加载完成
   flowBiz.funAfterEngineFrameLoad = function(){
        flowBiz.loadEngine_Loading=false;
        flowBiz.bEngineLoaded=true;
        if(null!=frameEngine && frameEngine.isEngine==true){
            //选择的环节信息
            var selStateJson = frameEngine.getStateJson();
            //获取流程节点信息, 并获取所使用表单及状态
            if(admin.util.def(flowForm.formId)==''){
                //当此时表单id还没有设定时
                // flowForm.formId = selStateJson.stateDoc.form;
            }
            formStateCode = selStateJson.stateDoc.formstate;
            flowBiz.UpdateFormTopInfo(true);
            admin.util.evalFun('funPage_AfterEngineFrameLoad');
        }else{
            flowBiz.UpdateFormTopInfo();
        }
        flowBiz.loadEngine_callback();
   }

   //开始设置内容之前
   flowBiz.parseForm_Part_SetContentBefore = function(){
        flowBiz.initFormButton(); //初始化按钮
        //flowBiz.ShowDocTabItem(); //加载标签
    }

    //检测表单是否修改
    flowBiz.checkFormModified = function(){
        var jNew = admin.util.Form2Json(flowForm.formId);
        var jOld = flowForm.jFormData;
        for (var sName in jNew) {
            if ((typeof(jOld[sName]) == 'undefined') || (jOld[sName] != jNew[sName])) {
                return true;
            }
        }
        return false;
    }
   
   /*********************************回调begin****************************************/


   /*********************************表单按钮对应的方法begin****************************************/
   flowBiz.FORM_BUTTON_ACTION = {
        //[FUN]按钮方法--关闭表单窗口
        closeSelf:function(){window.opener=null;window.open('','_self');window.close();},
        //[FUN]按钮方法--保存
        actFormSave:function(callback){
            //保存完回调
            window.formSaveAfterCallback = callback;
            if(typeof(funPage_ActFormSave)=='function'){
                //此方法保存需自行拼装表单数据、验证
                funPage_ActFormSave();
            }else{
                //直接模拟layui表单提交，解决layui表单无法手动触发验证问题
                if(admin.util.isNullOrEmpty(flowForm.formId))admin.error('表单不存在');
                $('form[lay-filter="'+flowForm.formId+'"]').find('button[lay-filter="flowMainFormSubmit"]').click();
            }
        },
        //[FUN]按钮方法--作废 1(作废)、0(还原)、-1(删除)
        callTrashDoc:function(opeType){
            opeType = opeType?opeType:1;
            var sText = '确定'+(opeType?(opeType==1?'作废':'删除'):'还原')+'文件？';
            admin.confirm(sText,function(bYes){
                if (!bYes) return;
                var docJson = {};
                docJson.piid = flowForm.piid;
                frameEngine.engineTrashOperateFlow(docJson,opeType,function(res){
                    if(res.errorCode == 0){
                        if(typeof(funPage_ActFlowTrash)=='function')funPage_ActFlowTrash(opeType);
                    }else{
                        admin.error('操作失败！')
                    }
                })
            })
            
            
        },
        //[FUN]按钮方法--发送
        actFlowSend:function(){
            frameEngine.operType = 'send';
            if(flowBiz.checkFormModified()){
                flowBiz.FORM_BUTTON_ACTION.actFormSave(frameEngine.engineSubmitFlowFun);
            }else{
                frameEngine.engineSubmitFlowFun();
            }
            
        },
        //[FUN]按钮方法--特送
        actFlowSpecialSubmit:function(){frameEngine.flowSpecialSubmit();},
        //[FUN]按钮方法--办毕
        actFlowEnd:function(){
            frameEngine.operType = 'end';
            if(flowBiz.checkFormModified()){
                flowBiz.FORM_BUTTON_ACTION.actFormSave(frameEngine.engineEndSubmit);
            }else{
                frameEngine.engineEndSubmit();
            }
        },
        //[FUN]按钮方法--退回
        actFlowReturnBack:function(){admin.confirm('是否执行退回操作？',function(bYes){if(!bYes)return;frameEngine.operType = 'back';frameEngine.flowReturnBack();})},
        //[FUN]按钮方法--撤办
        actFlowCancel:function(){admin.confirm('是否执行撤办操作？',function(bYes){if(!bYes)return;frameEngine.engineCancelSubmit();})},
        //[FUN]按钮方法--取消办结
        actFlowCancelEnd:function(){admin.confirm('是否执行取消完毕操作？',function(bYes){if(!bYes)return;frameEngine.engineCancelEndSubmit();})},
        actFlowWriteOpinion:function(){frameEngine.writeOpinon()},
        //TODO实现
        actFlowShowGraphic:function(){},
        actFlowSendUrgency:function(){},
        cancelTrashDoc:function(){},
        DraftWord:function(){},
        ApproveWord:function(){},
        ViewWord:function(){}
    }
    /*********************************表单按钮对应的方法end****************************************/

    /*********************************系统公共按钮begin****************************************/
    flowBiz.commonBtn = {
        BTN_FORM_CLOSE: {
            name: "关闭",
            script: "closeSelf()",
            formula: "btnformula.close()"
        },
        BTN_FORM_SAVE: {
            name: "保存",
            script: "actFormSave()",
            formula: "btnformula.save()"
        },
        BTN_FORM_TRASH: {
            name: "作废",
            script: "callTrashDoc()",
            formula: "btnformula.trash()"
        },
        BTN_FORM_RESTORE: {
            name: "还原",
            script: "cancelTrashDoc()",
            formula: "btnformula.restore()"
        },
        BTN_FORM_DELETE: {
            name: "删除",
            script: "callDeleteDoc()",
            formula: "btnformula.dele()"
        },
        BTN_FILE_DRAFT_WORD: {
            name: "起草正文",
            script: "DraftWord()",
            formula: "btnformula.draftword()"
        },
        BTN_FILE_APPROVE_WORD: {
            name: "批阅正文",
            script: "ApproveWord()",
            formula: "btnformula.approveword()"
        },
        BTN_FILE_VIEW_WORD: {
            name: "查看正文",
            script: "ViewWord()",
            formula: "btnformula.viewword()"
        },
        BTN_FILE_MANAGER_BODYATT: {
            name: "正文管理",
            script: "CreateAttachment('ReceivalBody')",
            formula: "btnformula.managerBodyAtt()"
        },
        BTN_FILE_VIEW_BODYATT: {
            name: "查看正文(收文)",
            script: "ViewAttachment('ReceivalBody')",
            formula: "btnformula.viewBodyAtt()"
        },
        BTN_FILE_MAKE_FORMAL: {
            name: "生成正式文件",
            script: "CreateFormalWord()",
            formula: "btnformula.makeFormal()"
        },
        BTN_FILE_VIEW_FORMAL: {
            name: "查看正式文件",
            script: "ViewFormalWord()",
            formula: "btnformula.viewFormalWord()"
        },
        BTN_FILE_MAKE_FORMAT: {
            name: "生成版式文件",
            script: "showConcatPdfForm()",
            formula: "btnformula.makeCebFormal()"
        },
        BTN_FILE_PRINT_FORMAT: {
            name: "打印版式文件",
            script: "printDispatchCEB()",
            formula: "btnformula.printCebFormal()"
        },
        BTN_FILE_VIEW_FORMAT: {
            name: "查看版式文件",
            script: "ViewJobAttachment()",
            formula: "btnformula.viewCebFormal()"
        },
        BTN_FILE_VIEW_STAMP: {
            name: "查看盖章文件",
            script: "ViewStampAttachment()",
            formula: "btnformula.viewStamp()"
        },
        BTN_FILE_VIEW_DRAFTWORD: {
            name: "查看原稿",
            script: "ViewDraftWord()",
            formula: "btnformula.viewDraftWord()"
        },
        BTN_FILE_MAKE_STAMP: {
            name: "盖章",
            script: "localSealStamp()",
            formula: "btnformula.makeStamp()"
        },
        BTN_FILE_REMAKE_STAMP: {
            name: "重新盖章",
            script: "localSealStamp('2')",
            formula: "btnformula.reMakeStamp()"
        },
        BTN_FILE_MANAGER_ATTACH: {
            name: "附件管理",
            script: "CreateAttachment()",
            formula: "btnformula.managerAttach()"
        },
        BTN_FILE_VIEW_ATTACH: {
            name: "查看附件",
            script: "ViewAttachment()",
            formula: "btnformula.viewAttach()"
        },
        BTN_FLOW_WRITE_OPINION: {
            name: "填写意见",
            script: "actFlowWriteOpinion()",
            formula: "btnformula.writeOpinion()"
        },
        BTN_FLOW_SEND: {
            name: "发送",
            script: "actFlowSend()",
            formula: "btnformula.send()"
        },
        BTN_FLOW_END: {
            name: "办理完毕",
            script: "actFlowEnd()",
            formula: "btnformula.flowEnd()"
        },
        BTN_FLOW_BACK: {
            name: "退回",
            script: "actFlowReturnBack()",
            formula: "btnformula.flowBack()"
        },
        BTN_FLOW_CANCEL: {
            name: "撤办",
            script: "actFlowCancel()",
            formula: "btnformula.cancel()"
        },
        BTN_MARK_DOCMARK: {
            name: "编号",
            script: "funCommDocMarkEvent()",
            formula: "btnformula.docMark()"
        },
        BTN_MARK_DOCMARK_CLEAR: {
            name: "清号",
            script: "funClearDocMarkEvent()",
            formula: "btnformula.clearDocMark()"
        },
        BTN_MARK_DEPTMARK: {
            name: "部门编号",
            script: "funDeptDocMarkEvent()",
            formula: "btnformula.deptDocMark()"
        },
        BTN_MARK_DEPTMARK_CLEAR: {
            name: "清部门号",
            script: "funClearDeptDocMarkEvent()",
            formula: "btnformula.clearDeptMark()"
        },
        BTN_MARK_DOCMARK2: {
            name: "编号(非发文)",
            script: "funCommDocMarkForNonDispathcEvent()",
            formula: "btnformula.docMark2()"
        },
        BTN_MARK_DEPTMARK2: {
            name: "部门编号(非发文)",
            script: "funDeptDocMarkForNonDispathcEvent()",
            formula: "btnformula.deptMark2()"
        },
        BTN_FLOW_NETDISTRI: {
            name: "联网分发",
            script: "funNetDataSend()",
            formula: "btnformula.netDistri()"
        },
        BTN_FLOW_NETDISTRI_AGAIN: {
            name: "联网重发",
            script: "funNetDataSendAgain()",
            formula: "btnformula.netDistriAgain()"
        },
        BTN_FLOW_SIGNLIST: {
            name: "查看签收情况",
            script: "funShowSignList()",
            formula: "btnformula.signList()"
        },
        BTN_FLOW_NETSEND: {
            name: "联网发送",
            script: "funTransferDataSend()",
            formula: "btnformula.netSend()"
        },
        BTN_FLOW_NETREVOKE: {
            name: "联网撤回",
            script: "funTransferDataRevoke()",
            formula: "btnformula.netRevoke()"
        },
        BTN_FLOW_NETBACK: {
            name: "联网退回",
            script: "funTransferDataBack()",
            formula: "btnformula.netBack()"
        },
        BTN_FORM_ARCHIVE: {
            name: "填写归档信息",
            script: "funSetArchiveAMS()",
            formula: "btnformula.archive()"
        },
        BTN_FLOW_SHOWGRAPHIC: {
            name: "其它操作/流程跟踪图",
            script: "actFlowShowGraphic()",
            formula: "btnformula.showGraphic()"
        },
        BTN_FLOW_URGENCY: {
            name: "其它操作/催办",
            script: "actFlowSendUrgency()",
            formula: "btnformula.urgency()"
        },
        BTN_FLOW_ENGINE_NOTIFY: {
            name: "其它操作/知会",
            script: "actFlowHandNotify()",
            formula: "btnformula.engineNotify()"
        },
        BTN_FLOW_CANCEL_END: {
            name: "其它操作/取消办毕",
            script: "actFlowCancelEnd()",
            formula: "btnformula.engineNotify()"
        },
        BTN_FILE_DOWNLOAD_ALL: {
            name: "其它操作/正文附件另存为",
            script: "DownloadAllFile()",
            formula: "btnformula.downLoadAll()"
        },
        BTN_FILE_DOWNLOAD_CEB: {
            name: "其它操作/CEB文件另存为",
            script: "DownloadCEBFile()",
            formula: "btnformula.downLoadCEB()"
        },
        BTN_FLOW_OPINION_VIEW: {
            name: "其它操作/查看意见",
            script: "actFlowOpinionView()",
            formula: "btnformula.viewOpinion()"
        },
        BTN_FORM_PRINT: {
            name: "其它操作/打印",
            script: "printForm()",
            formula: "btnformula.printForm()"
        },
        BTN_FLOW_WORK_CANCEL_COLSE: {
            name: "运维操作/取消办结",
            script: "actFlowCancleClosedWorkItem()",
            formula: "btnformula.flowCancleColse()"
        },
        BTN_FLOW_SPECIAL_SUBMIT: {
            name: "运维操作/特送",
            script: "actFlowSpecialSubmit()",
            formula: "btnformula.flowSpecialSubmit()"
        },
        BTN_FLOW_WORK_CLOSE: {
            name: "运维操作/结束处理",
            script: "actFlowCloseWorkItem()",
            formula: "btnformula.flowWorkClose()"
        },
        BTN_FLOW_MANAGER_OPINION: {
            name: "运维操作/意见管理",
            script: "actFlowOpinionManager()",
            formula: "btnformula.managerOpinion()"
        },
        BTN_COMMON_MANAGER_AUTH: {
            name: "运维操作/权限变更",
            script: "openDataAuthPage('{SYSURL_bam}/common/changeDataAuth.jsp')",
            formula: "btnformula.managerAuth()"
        },
        BTN_FILE_OPERATION_ATTACH: {
            name: "运维操作/附件管理",
            script: "ManagerAttach('Attach')",
            formula: "btnformula.operationAttach()"
        },
        BTN_FILE_OPERATION_BODY: {
            name: "运维操作/正文管理",
            script: "ManagerBody('Body')",
            formula: "btnformula.operationBody()"
        },
        BTN_FILE_OPERATION_JOBBODY: {
            name: "运维操作/版式文件管理",
            script: "ManagerBody('JobBody')",
            formula: "btnformula.operationJobBody()"
        },
        BTN_FILE_OPERATION_STAMPBODY: {
            name: "运维操作/盖章文件管理",
            script: "ManagerBody('StampBody')",
            formula: "btnformula.operationStampBody()"
        },
        BTN_FILE_OPERATION_DRAFT: {
            name: "运维操作/原稿管理",
            script: "ManagerBody('Draft')",
            formula: "btnformula.operationDraft()"
        },
        BTN_FLOW_TRANSFER_FLOW: {
            name: "转办",
            script: "actFlowSend2OtherHandler()",
            formula: "btnformula.transferFlow()"
        },
        BTN_FLOW_TRANSFER_INST: {
            name: "转发",
            script: "actFlowSend2WholeInst()",
            formula: "btnformula.transfer()"
        },
        BTN_FLOW_RESUBMIT: {
            name: "补发",
            script: "actFlowReSubimt()",
            formula: "btnformula.reSubmit()"
        },
        BTN_FLOW_HANDLERNOTIFY: {
            name: "手动知会",
            script: "actFlowHandNotify()",
            formula: "btnformula.handlerNotify()"
        }
    }
    /*********************************系统公共按钮end****************************************/

    window.btnformula = {};
    /*********************************公共按钮显示条件公式begin***************************************/
    (function(){
         //关闭
         btnformula.close = function () {
            return true;
        }
        //保存
        btnformula.save = function () {
            return op.isEdit() || op.isFlowBtn();
        }
        //作废
        btnformula.trash = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //还原
        btnformula.restore = function () {
            return true;
        }
        //删除
        btnformula.dele = function () {
            return !op.isNew() && !op.isTrash();
        }
        //起草正文
        btnformula.draftword = function () {
            return op.isFlowBtn("起草正文") && !op.isTrash();
        }
        //批阅正文
        btnformula.approveword = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn() && !op.isFlowBtn("起草正文") && !op.isFlowBtn("查看正式文件") && op.hasMss("Body");
        }
        //查看正文
        btnformula.viewword = function () {
            return !op.isNew() && !op.isFlowBtn("起草正文") && !op.isFlowBtn("批阅正文") && !op.isFlowBtn("生成正式文件") && !op.isTrash() && op.hasMss("Body") && (op.isFlowBtn() || !op.isTodoUser()) && !op.isPrinted();
        }
        //正文管理
        btnformula.managerBodyAtt = function () {
            return !op.isTrash() && op.isFlowBtn("正文管理");
        }
        //查看正文(收文)
        btnformula.viewBodyAtt = function () {
            return !op.isNew() && !op.isFlowBtn("正文管理") && op.hasMss("ReceivalBody") && (op.isFlowBtn("查看正文") || !op.isTodoUser());
        }
        //生成正式文件
        btnformula.makeFormal = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn("生成正式文件");
        }
        //查看正式文件
        btnformula.viewFormalWord = function () {
            return !op.isNew() && !op.isTrash() && op.hasMss("Body") && op.isPrinted();
        }
        //生成版式文件
        btnformula.makeCebFormal = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn("生成版式文件") && op.isPrinted();
        }
        //打印版式文件
        btnformula.printCebFormal = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn("打印版式文件") && (op.isCebStamped() || op.isCebed());
        }
        //查看版式文件
        btnformula.viewCebFormal = function () {
            return !op.isNew() && !op.isTrash() && op.isCebed();
        }
        //查看盖章文件
        btnformula.viewStamp = function () {
            return !op.isNew() && !op.isTrash() && op.isCebStamped();
        }
        //查看原稿
        btnformula.viewDraftWord = function () {
            return !op.isNew() && !op.isTrash() && op.hasMss("Draft") && op.isPrinted();
        }
        //盖章
        btnformula.makeStamp = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn("盖章") && op.isCebed();
        }
        //重新盖章
        btnformula.reMakeStamp = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn("盖章") && op.isCebStamped();
        }
        //附件管理
        btnformula.managerAttach = function () {
            return !op.isTrash() && op.isFlowBtn("附件管理");
        }
        //查看附件
        btnformula.viewAttach = function () {
            return !op.isNew() && !op.isFlowBtn("附件管理") && op.hasMss("Attach") && (op.isFlowBtn("查看附件") || !op.isTodoUser());
        }
        //填写意见
        btnformula.writeOpinion = function () {
            return !op.isNew() && op.isWriteOpinion() && (op.isTodoUser() || (op.isCreater() && op.isDraft()));
        }
        //发送
        btnformula.send = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //办理完毕
        btnformula.flowEnd = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //退回
        btnformula.flowBack = function () {
            return !op.isNew() && op.isFlowBtn("退回");
        }

        //撤办
        btnformula.cancel = function () {
            return !op.isNew() && op.isFlowRevoke();
        }

        //编号
        btnformula.docMark = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('编号') && !op.isDocMark();
        }
        //清号
        btnformula.clearDocMark = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('编号') && op.isDocMark();
        }
        //部门编号
        btnformula.deptDocMark = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('部门编号') && !op.isDocMark('D');
        }
        //清部门号
        btnformula.clearDeptMark = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('部门编号') && op.isDocMark('D');
        }
        //编号(非发文)
        btnformula.docMark2 = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('编号') && !op.isDocMark();
        }
        //部门编号(非发文)
        btnformula.deptMark2 = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('编号') && !op.isDocMark('D');
        }
        //联网分发
        btnformula.netDistri = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //联网重发
        btnformula.netDistriAgain = function () {
            return !op.isNew() && op.isFlowBtn()  && (jFormData.NETSENDFLAG=='1');
        }
        //签收情况查询
        btnformula.signList = function () {
            return !op.isNew() && op.isFlowBtn() && (jFormData.NETSENDFLAG=='1');
        }
        //联网发送
        btnformula.netSend = function () {
            return true;
        }
        //联网撤回
        btnformula.netRevoke = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn();
        }
        //联网退回
        btnformula.netBack = function () {
            return true;
        }
        //填写归档信息
        btnformula.archive = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowBtn('归档');
        }
        //其它操作/流程跟踪图
        btnformula.showGraphic = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //其它操作/催办
        btnformula.urgency = function () {
            return !op.isNew() && op.isFlowBtn();
        }
        //其它操作/知会
        btnformula.engineNotify = function () {
            return !op.isNew();
        }
        //其它操作/取消办毕
        btnformula.engineNotify = function () {
            return !op.isNew() && !op.isTrash() && op.isDone() && op.isDoneUser();
        }
        //其它操作/正文附件另存为
        btnformula.downLoadAll = function () {
            return !op.isNew() && !op.isTrash() && (op.hasMss("Attach") || op.hasMss("Body") || op.hasMss("ReceivalBody") || op.hasMss("JobBody") || op.hasMss("StampBody"));
        }
        //其它操作/CEB文件另存为
        btnformula.downLoadCEB = function () {
            return !op.isNew() && !op.isTrash() && (op.hasMss("JobBody") || op.hasMss("StampBody"));
        }
        //其它操作/查看意见
        btnformula.viewOpinion = function () {
            return !op.isNew() && !op.isTrash() && op.isFlowing();
        }
        //其它操作/打印
        btnformula.printForm = function () {
            return !op.isNew() && !op.isTrash();
        }
        //运维操作/取消办结
        btnformula.flowCancleColse = function () {
            return !op.isNew() && op.isDone();
        }
        //运维操作/特送
        btnformula.flowSpecialSubmit = function () {
            return !op.isNew();
        }

        //运维操作/结束处理
        btnformula.flowWorkClose = function () {
            return !op.isNew();
        }
        //运维操作/意见管理
        btnformula.managerOpinion = function () {
            return !op.isNew();
        }
        //运维操作/权限变更
        btnformula.managerAuth = function () {
            return !op.isNew();
        }
        //运维操作/附件管理
        btnformula.operationAttach = function () {
            return !op.isNew();
        }
        //运维操作/正文管理
        btnformula.operationBody = function () {
            return !op.isNew();
        }
        //运维操作/版式文件管理
        btnformula.operationJobBody = function () {
            return !op.isNew();
        }
        //运维操作/盖章文件管理
        btnformula.operationStampBody = function () {
            return !op.isNew();
        }
        //运维操作/原稿管理
        btnformula.operationDraft = function () {
            return !op.isNew();
        }
        //转办
        btnformula.transferFlow = function () {
            return !op.isNew();
        }
        //转发
        btnformula.transfer = function () {
            return true;
        }
        //补发
        btnformula.reSubmit = function () {
            return op.isReSubmit();
        }
        //手动知会
        btnformula.handlerNotify = function () {
            return op.isFlowBtn();
        }
    })()
     /*********************************公共按钮显示条件公式end***************************************/

     
    exports('flowBiz', flowBiz);
});
