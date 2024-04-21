/** 流程引擎核心组件 */


layui.define(['layer','config','admin'], function (exports) {
    var $ = layui.jquery;
    var layer = layui.layer;
    var admin = layui.admin;
    var config = layui.config;
    
    var curUser = config.getUser();
    var PAGEINFO = {isMobile:false};

    var ms_engine_api = config.ms_engine_api;
    try {if(parent.ms_engine_api)ms_engine_api = parent.ms_engine_api; } catch (e) {}//提供外部微服务名修改

    /**
     * 流程交互后台action URL
     * @type {string}
     */
    var engineServletUrlHttp = ms_engine_api + "engine/engineRequest";//流程业务请求
    try {if(parent.engine_servlet_url_http)engineServletUrlHttp = parent.engine_servlet_url_http; } catch (e) {}//提供流程引擎核心业务请求修改

    var engineServletUrlCore = ms_engine_api +"engine/engineServlet";//流程引擎交互请求URL
    try {if(parent.engine_servlet_url_core)engineServletUrlCore = parent.engine_servlet_url_core; } catch (e) {}//提供流程引擎核心业务请求修改


    //查询我的意见
    var selfOpinonQuery = ms_engine_api + "engine/flowAction?method=getOpinion";
    var selfOpinionAdd = ms_engine_api + "engine/flowAction?method=addOpinion";
    //从我的意见中删除
    var selfOpinionDel = ms_engine_api + "engine/flowAction?method=deleteOpinion";
    //加载环节已经存在的意见
    var havedOpinionUrl = ms_engine_api + "engine/engineQuery/getHaveOpinion";

    /**
     * 流程交互全局请求
     * @type {{}}
     */
    var requestJson = {
        REQ_DRAFT: "draftrequest",// 流程起草与流程实例文档信息休息
        REQ_TRANSITION: "transitionrequest",//路径查询
        REQ_ASSIGNMENT: "assignmentrequest",//人员查询
        REQ_STATESUBMIT: "statesubmitrequest",//发送、办毕
        REQ_CANCELENDSUBMIT: "cancelendsubmitrequest",//取消办毕
        REQ_QUERY_CANCELSUBMIT: "querycancelsubmitrequest",//查询可以撤办的待办
        REQ_CANCELSUBMIT: "cancelstatesubmitrequest",//【撤办操作】第二步进行撤办操作
        REQ_QUERY_CLOSEWORKITEM: "querycloseworkitemrequest",//【结束处理】结束处理第一步请求查询哪些人员待办可以处理
        REQ_CLOSE_WORKITEM: "closeworkitemrequest",//【结束处理】根据选择的人员待办信息 结束待办处理
        REQ_QUERY_REEXECUTE_CANDIDATES: "queryreexecutecandidatesrequest",//【取消办结】第一步查询可以取消办结环节
        REQ_CANCELENDPROCESS: "cancelendprocessinstancerequest",//【取消办结】第二步与流程引擎交互
        REQ_SPECIAL_STATESUBMIT: "specialstatesubmitrequest",//【特送】
        REQ_SWITCHTEMPLATE: "switchtemplaterequest",//【流程切换】
        REQ_URGE: "urgerequest",//【手动催办】
        REQ_TODO: "todorequest",//【查询待办人员信息】
        REQ_REVOKE: "revokerequest",//【文件作废请求】
        REQ_RESUME: "resumerequest",//【取消作废】
        REQ_DELTE: "deleterequest",//删除
        REQ_FORCEEND: "forceendrequest",//强制办结
        REQ_CHECKIN: "checkinrequest",//签收
        REQ_RESUBMIT: "resubmitrequest",//补发
        REQ_HANDNOTIFY: "handnotifyrequest"//手动知会
    };

    /**
     * 全局流程交互对象
     * @type
     */
    var flowJson = {
        docid: "",//文档id
        ptlabel: "",//流程模板标签字段
        ptversion: "",//流程模板版本字段
        piid: "",//流程实例id
        ptname: "",//流程模板名称
        companyid: curUser.companyCode,//单位id
        aiid: "",//流程环节实例id
        wiid: "",//流程待办id
        stateid: "",//流程环节id
        statename: "",//流程环节名称
        formersid: "",//前一个环节id
        pstatus: "",//流程实例状态值
        username:curUser.fullName,//用户名称
        userinfo: "",//发送生成的用户信息
        wstatus: "",//待办状态
        todouser: "",//待办用户
        todostate: "",//待办环节
        passuser: "",//经办用户
        passstate: "",//经办环节
        viewed: "",//文是否已经已阅
        oriuserinfo:"",//原始人员信息
        oriusername:"",//原始人员名称
        pdeadline:""//流程实例办毕时限
    };

    /**
     * 初始化返回流程对象
     * @type {null}
     */
    var initResultJson = null;//包含流程环节信息与待办信息
    var stateJson = null;//选择的环节信息
    var processJson = null;//选择的待办信息
    var TransAndUser = [];//发送获取到的路径与人员信息
    var engineConfigJson = null;//流程引擎配置的参数对象
    //代理人员信息
    var agentWinArray = new Array();

    /*****************************************flowEngine封装函数begin************************************************/
    var flowEngine = {};

    //供外部调用常量
    flowEngine.ms_engine_api = ms_engine_api;
    flowEngine.requestJson = requestJson;
    flowEngine.TransAndUser = TransAndUser;
    flowEngine.flowJson = flowJson;
    flowEngine.engineServletUrlHttp = engineServletUrlHttp;
    flowEngine.engineServletUrlCore = engineServletUrlCore;

    flowEngine.todoBusinessType = "";//填写意见时 触发的会签、签发等特殊内容
    flowEngine.isEngine = false;
    flowEngine.bReload = false;//是否需要重载数据
    flowEngine.operType = '';//操作类型，主要用于区分发送、退回、办毕
    //供外部调用常量

    /**
     * 流程引擎初始化函数
     * @param FID 文档id
     * @param ptLabel 流程标签
     * @param ptVer 流程模板
     */
    flowEngine.init = function (FID, ptLabel, ptVer, companyId, piid, aiid, wiid, EType, EId) {
        if (admin.util.isNullOrEmpty(FID) && admin.util.isNullOrEmpty(ptLabel) && admin.util.isNullOrEmpty(ptVer)) {
            parent.layui.admin.error("流程交互参数异常，流程退出");
            return;
        }
        if (admin.util.isNotNullOrEmpty(FID))flowJson.docid = FID;
        if (admin.util.isNotNullOrEmpty(ptLabel))flowJson.ptlabel = ptLabel;
        if (admin.util.isNotNullOrEmpty(ptVer))flowJson.ptversion = ptVer;
        if (admin.util.isNotNullOrEmpty(piid))flowJson.piid = piid;
        if (admin.util.isNotNullOrEmpty(aiid))flowJson.aiid = aiid;
        if (admin.util.isNotNullOrEmpty(wiid))flowJson.wiid = wiid;

        var postData = {};
        postData.docId = flowJson.docid;
        postData.ptLabel = flowJson.ptlabel;
        postData.ptVersion = flowJson.ptversion;
        postData.piid = flowJson.piid;
        postData.aiid = flowJson.aiid;
        postData.wiid = flowJson.wiid;
        postJSON(engineServletUrlHttp, postData, function (json, e) {
            if (json && json.errorCode == "0" && json.data && json.data[0]) {
                initResultJson = json.data[0];
                flowEngine.isEngine = true;
                engineConfigJson = typeof (json.data_desc)=="object"?json.data_desc:admin.util.parseJSON(json.data_desc);
            }
            _initAfter(FID, ptLabel, ptVer, companyId, EType, EId);
        });
    }

    /**
     * 提供外界获取流程交互参数信息
     * @returns {{docid: string, ptlabel: string, ptversion: string, piid: string, ptname: string, companyid: *, aiid: string, wiid: string, stateid: string, statename: string, formersid: string, pstatus: string, userinfo: string, wstatus: string, todouser: string, todostate: string, passuser: string, passstate: string}}
     */
    flowEngine.getJSonParam = function () {
            return flowJson;
    }
    /**
     * 获取流程当前环节或者选择后的环节信息
     * @returns {*}
     */
    flowEngine.getStateJson = function () {
            return stateJson;
    }
    /**
     * 获取流程当前待办或者选择后的待办信息
     * @returns {*}
     */
    flowEngine.getProcessJson = function () {
            return processJson;
    }
    /**
     * 获取流程意见、领导等的参数配置
     * @returns {*}
     */
    flowEngine.getEngineConfigJson = function(){
            return engineConfigJson;
    }

    /**
     * 弹出窗口中获取发送路径与人员信息
     * sTransType类型: send:发送   reject:退回  sendOther:转办 all:所有
     * @returns {*}
     */
    flowEngine.getTransitionAndUser = function (sTransType) {
        sTransType=admin.util.def(sTransType,'send');
        if (sTransType=='all') return TransAndUser||[];
        var arr=[];
        $.each(TransAndUser,function(idx,item){
            if (item.transType==sTransType) arr.push(item);
        });
        return arr;
    }
    flowEngine.getTransitionAndUserItem = function (sTransTo,sTransReject,sTransType) {
        if (typeof(sTransTo)=='number') return TransAndUser[sTransTo]||null;
        return TransAndUser_FindItem(sTransTo,sTransReject,sTransType);
    }
    flowEngine.getTransitionAndUserItemByIdx = function (idx) {
        var arr= TransAndUser;
        for (var i=0;i<arr.length;i++){
            if (arr[i].idx==idx) return arr[i];
        }
        return null;
    }
    //清除路径人员
    flowEngine.cleanTransitionAndUser = function () {
        TransAndUser=[];
    }
    /**
     * 点击保存按钮触发
     1、业务方对表单数据进行维护保存
    2、调用流程引擎方法创建流程实例 此处为第二步
    * @param docJson
    */
    flowEngine.engineSaveFlow = function (docJson, callback) {
        //当流程实例ID为空说明还没有流程实例时创建流程实例
        //在文档保存后传递的文档参数json对象 在该对象上面添加参数
        if (admin.util.isNullOrEmpty(flowJson.docid))flowJson.docid = parent.FID;
        if (admin.util.isNotNullOrEmpty(docJson.piid) && admin.util.isNullOrEmpty(flowJson.piid)) flowJson.piid = docJson.piid; //shiah新增
        if (admin.util.isNotNullOrEmpty(docJson.wiid) && admin.util.isNullOrEmpty(flowJson.wiid)) flowJson.wiid = docJson.wiid; //shiah新增
        if (admin.util.isNotNullOrEmpty(docJson.aiid) && admin.util.isNullOrEmpty(flowJson.aiid)) flowJson.aiid = docJson.aiid; //shiah新增

        var draftRequest = {
            "piinfo": {
                "userinfo": curUser.userName + "/" + curUser.orgCode, //用户ID/用组织ID
                "username": curUser.fullName, //用户名称
                "companyid": curUser.companyCode, //单位ID
                "ptlabel": flowJson.ptlabel, //流程模板标签
                "ptversion": flowJson.ptversion,  //流程模板版本
                "piid":flowJson.piid, //流程实例
                "deptname":curUser.orgName,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "docinfo": docJson
        }

        var postData = {};
        postData.requesttype = "draftrequest";
        postData.requestmsg = admin.util.Obj2Str(draftRequest);

        postJSON(engineServletUrlCore, postData, function (json, e) {
            if (json.errorCode == '0') {
                flowJson.userinfo = curUser.userName + "/" + curUser.orgCode;
                var rsJson = json.resultMsg;
                if(rsJson.aiid && rsJson.aiid!=""){
                    flowJson.aiid = rsJson.aiid;
                }
                if(rsJson.wiid && rsJson.wiid!=''){
                    flowJson.wiid = rsJson.wiid;
                }
                flowJson.piid = rsJson.piid;
                callback(json);
            } else {
                parent.layui.admin.error(json.msg);
            }
        });
    }

    /**
     * 作废|还原|删除文档
     * @param {String} docJson 
     * @param {String} opeType 操作类型: 1(作废)、0(还原)、-1(删除)
     * @param {Function} callback callback(json,xhr)
     * @Tag biz view form
     */ 
    flowEngine.engineTrashOperateFlow = function (docJson,opeType, callback) {
        //当流程实例ID为空说明还没有流程实例时创建流程实例
        //在文档保存后传递的文档参数json对象 在该对象上面添加参数
        if (admin.util.isNotNullOrEmpty(docJson.piid) && admin.util.isNullOrEmpty(flowJson.piid)) flowJson.piid = docJson.piid; //shiah新增

        var trashRequest = {
            "piinfo": {
                "userinfo": curUser.userName + "/" + curUser.orgCode, //用户ID/用组织ID
                "username": curUser.fullName, //用户名称
                "companyid": curUser.companyCode, //单位ID
                "piid":flowJson.piid //流程实例
            }
        }
        var requesttype = requestJson.REQ_REVOKE;
        if(opeType==0)requesttype = requestJson.REQ_RESUME;
        if(opeType==-1)requesttype = requestJson.REQ_DELTE;

        var postData = {};
        postData.requesttype = requesttype;
        postData.requestmsg = admin.util.Obj2Str(trashRequest);

        postJSON(engineServletUrlCore, postData, function (json, e) {
            if (json.errorCode == '0') {
                
                callback(json);
            } else {
                parent.layui.admin.error(json.msg);
            }
        });
    }

    //发送前检测
    flowEngine.engineSubmitFlowFun_Check = function(){
        //文档保存并与流程关联后 发送方法生效
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            parent.layui.admin.alert("请先保存文档信息！");
            return false;
        }
        //发送前验证环节是否可用
        var validAction = stateJson.action;
        var ifValidPass = false;
        if (admin.util.isNotNullOrEmpty(validAction)) {
            if (typeof(parent.flow_Action_Before) == 'function') {
                var json = {};
                json.requestType = "stateAction";
                json.action = validAction;
                ifValidPass = parent.flow_Action_Before(json);
            }else{
                ifValidPass = true;
            }
        } else {
            if (typeof(parent.flow_Action_Before) == 'function') {
                ifValidPass = parent.flow_Action_Before(initResultJson);
            } else {
                ifValidPass = true;
            }
        }
        //验证不通过
        if (!ifValidPass) {
            parent.layui.admin.error("流程发送前业务端验证不通过，流程发送终止。");
            return false;
        }
        return true;
    }
    /**
     * 点击发送按钮调用该方法
     * @param isreject 是否退回
     * @param isHaveOpinon 是否已经填写意见
     * @param sCustomPage 自定义选择流程人员页面
     */
    flowEngine.engineSubmitFlowFun = function (isreject, ishaveOpinion, sCustomPage) {
        if (!flowEngine.engineSubmitFlowFun_Check()) return;
        // parent.layui.admin.showLoading();
        //查询路径与人员信息
        flowEngine.engieShowTransitionAndUser_query(isreject, function () {
            //TransAndUser = json;
            var bReject = admin.util.def(isreject,false);
            var arr=flowEngine.getTransitionAndUser(bReject?'reject':'send');

            //只有一个发送路径选择且只有一个候选人
            var bSingleUser = ((arr.length==1) && (arr[0].isSingleUser));
            //判断附言是否必填
            var bNeedNote = stateJson.stateDoc.notes == '1';
            //判断意见是否为必填
            var opinionAvailable = stateJson.stateNotion.availabel;
            //stateJson.stateNotion.availabel == '1'

            var ifShow = (!bSingleUser) || (bNeedNote); 
            if (!ifShow) {
                //判断意见是否为必填
                //如果意见为必填，查看意见是否已经填写
                if (opinionAvailable=='1') ifShow = !ishaveOpinion;
            }
            // parent.layui.admin.removeLoading();
            if (ifShow == true) {
                //弹出窗口前检查
                var func=parent.engineSubmitFlowFun_BeforeDialog;
                if (typeof(func)=='function'){
                    func(isreject,bSingleUser,opinionAvailable,bNeedNote,function (bShowDlg){
                        if (bShowDlg) flowEngine.engineSubmitFlowFun_ShowDialog(isreject, sCustomPage);
                    });
                }else{
                    flowEngine.engineSubmitFlowFun_ShowDialog(isreject, sCustomPage);
                }
            } else {
                //发送人员不需要选择
                parent.layui.admin.confirm('是否发送给 ['+arr[0].singleUser.text+'] ？', function (bYes) {
                    if (!bYes) return;
                    _sendSubmitNoWind(arr[0],isreject);
                });            
                
            }
        });
    }
    flowEngine.engineSubmitFlowFun_ShowDialog = function(isreject, sCustomPage) {
        sCustomPage = admin.util.def(sCustomPage, 'transitionUserSelect.html');
        var height = 445;
        if (stateJson.stateNotion.availabel!=0 && stateJson.stateNotion.dialog != '0') height = height + 215; //发送框是否可填写意见
        if (stateJson.stateDoc.notes != '0') height = height + 60; //附言
        var engineConfigJson = parent.frameEngine.getEngineConfigJson();
        if (engineConfigJson && engineConfigJson.IsMsgSenderEnable && engineConfigJson.IsMsgSenderEnable == '1') {
            height = height + 40; //消息提醒
        }
        var transition = parent.frameEngine.getStateJson().transition;
        var data = {isreject:isreject};
        // if (admin.util.isArray(transition)) height = height + 30; //多环节选择
        //showFlowDialog('路径人员发送', sCustomPage + '?isreject=' + isreject, 'WinEdit3', 540, height, false);
        showFlowDialog('路径人员发送', sCustomPage , 'WinEdit3', 540, height, false,data);
    }
    /**
     * 提供外界方法
     * 发送前获取路径以及当路径只有一个时包括该路径下人员
     * @param isreject
     * @param fun
     */
    flowEngine.engieShowTransitionAndUser_query = function (isreject, callback) {
        var bReject = admin.util.def(isreject,false);
        var sTransType = bReject?'reject':'send';
        var arr=flowEngine.getTransitionAndUser(sTransType);
        //检查是否已经查询过路径，已有路径，不再查询
        if (arr.length>0&&!flowEngine.bReload){
            if (typeof (callback) == "function") callback(arr);
            return;
        }
        var transitionJson = {
            "piinfo": {
                "userinfo": flowJson.userinfo, //用户ID/用组织ID
                "username": flowJson.username?flowJson.username:curUser.userName, //用户名称
                "companyid": flowJson.companyid?flowJson.companyid:curUser.companyCode, //单位ID
                "piid": flowJson.piid,//流程实例ID 多次调用为修改操作
                "stateid": flowJson.stateid,//当前环节ID
                "aiid": flowJson.aiid,//当前环节实例ID
                "formersid": flowJson.formersid//前一个环节ID
            },
            "context": { //关联文档信息
                "params": {
                    "key": "value" //流程引擎配置的流转参数等
                }
            },
            "rejectrequest":bReject,//是否退回
            "resubmitrequest":false//是否补发
        }

        transitionJson.context.params = admin.util.parseJSON(_getContextJson());
        //引擎请求的xml串
        var postData = {};
        postData.requesttype = requestJson.REQ_TRANSITION;
        postData.requestmsg = admin.util.Obj2Str(transitionJson);

        //发送请求，获取流程引擎返回结果
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (json.errorCode == 0) {
                var rsJson = json.resultMsg;
                TransAndUser_PushItem(rsJson.transitions, sTransType);
                if (typeof (callback) == "function") callback();
            } else {
                parent.layui.admin.removeLoading();
                parent.layui.admin.error(json.errorInfo||'查询失败');
            }
            
        });
    }
    /**
     * 发送窗口点击发送调用
     * @param postData
     */
    flowEngine.engineSubmitFlowFunAfter = function (postData, callback) {
            _engineSubmitFlowFunAfter(postData, callback);
    }

    /**
     * 撤办操作-1
     * @type {null}
     */
    flowEngine.xmlCancelSubmitObj = null;
    flowEngine.engineCancelSubmit = function (sCustomPage) {
        if (PAGEINFO.isMobile){
            sCustomPage = admin.util.def(sCustomPage,'showFlowCancelSubmit.html');
        }else{
            sCustomPage = admin.util.def(sCustomPage,'showFlowCancelSubmit.html');
        }
        var querycancelsubmitrequestJson = {
            "requesttype": "querycancelsubmitrequest",
            "piinfo": {
                "piid": flowJson.piid,
                "userinfo": flowJson.userinfo,
                "username": flowJson.username,
                "companyid": flowJson.companyid
            }
        }
        var postData = {};
        postData.requesttype = "querycancelsubmitrequest";
        postData.requestmsg = admin.util.Obj2Str(querycancelsubmitrequestJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (json.errorCode == 0) {
                flowEngine.xmlCancelSubmitObj = json.resultMsg.workitems;
                showFlowDialog('撤办选择', sCustomPage, 'flowcancelsubmit', 500, 420);
            }else{
                parent.layui.admin.error("撤办查询可撤办信息失败："+json.errorInfo);
            }
        });
    }
    /**
     * 撤办-2
     * @param arr 选择的操作的待办
     * @param txarr 提醒方式
     * @param cbtype 撤办的方式
     */
    flowEngine.engineCancelSubmitRequest = function (arr, txarr) {
        var jsonObj = {
            "requesttype": "cancelstatesubmitrequest",
            "piinfo": {
                "piid": flowJson.piid,
                "username": flowJson.username,
                "userinfo": flowJson.userinfo,
                "companyid": flowJson.companyid,
                "msgchannel": txarr,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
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
        var formeractivityArray = {};
        for (var i = 0, j = arr.length; i < j; i++) {
            var temp = arr[i];
            var tempS = arr[i].split("@");
            if (formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]]) {
                formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]].push(temp);
            } else {
                formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]] = new Array();
                formeractivityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2] + "@" + tempS[3] + "@" + tempS[4]].push(temp);
            }
        }
        for (var a in formeractivityArray) {
            var fact = {};
            fact.aiid =  a.split("@")[0];
            fact.statename =  a.split("@")[1];
            fact.sid = a.split("@")[2];
            fact.userid = a.split("@")[3];
            fact.userogrid = a.split("@")[4];
            fact.activities = new Array();

            var formeractivity = formeractivityArray[a];
            var activityArray = {};
            for (var o = 0, n = formeractivity.length; o < n; o++) {
                var tempf = formeractivity[o];
                var tempfs = formeractivity[o].split("@");
                if (activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]]) {
                    activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]].push(tempf);
                } else {
                    activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]] = new Array();
                    activityArray[tempfs[5] + "@" + tempfs[6] + "@" + tempfs[7]].push(tempf);
                }
            }

            for (var m in activityArray) {
                var act = {};
                act.aiid = m.split("@")[0];
                act.statename = m.split("@")[1];
                act.sid = m.split("@")[2];
                act.workitems = new Array();
                var activity = activityArray[m];
                for (var j = 0, k = activity.length; j < k; j++) {
                    var wis = activity[j].split("@");
                    var workitem = {};
                    workitem.wiid = wis[8];
                    var us = {};
                    us.value = wis[9];
                    us.text = wis[10];
                    workitem.user = us;
                    act.workitems.push(workitem);
                }
                fact.activities.push(act);
            }
            jsonObj.formerActivitys.push(fact);
        }

        var postData = {};
        postData.requesttype = "cancelstatesubmitrequest";
        postData.requestmsg = admin.util.Obj2Str(jsonObj);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            //根据交互结果弹出结束待办选择窗口
            //json.winType = true;
            json.winType = "win";
            _flowEngineOperateAfterInnerFun(json);
        });
    }

    /**
     * 提供外界方法
     * 根据选择路径查询发送人员
     * @param _to
     * @param _name
     * @param callback
     * @param _toNode 对于并发环节该值必须
     */
    flowEngine.engineCandicationQuery = function (_to, _name, _isreject, callback,_toNode) {
        var item=TransAndUser_FindItem(_to,_isreject);
        //检查是否已经查询过用户，已有用户，不再查询
        if (item && ((item.data||[]).length>0)){
            if (typeof (callback) == "function") callback(item);
            return;
        }

        _toNode = admin.util.def(_toNode,"");

        var assignmentJson  = {
            "piinfo": { //流程实例信息
                "userinfo": flowJson.userinfo, //该值需要与处理的待办中的人员信息匹配
                "username": flowJson.username, //用户名称
                "companyid": flowJson.companyid, //用户单位
                "piid": flowJson.piid, //流程实例ID
                "aiid":flowJson.aiid, //  环节实例ID
                "stateid":flowJson.stateid, //环节ID,
                "formersid":flowJson.formersid//前一个环节ID
            },
            "context": { //用户判断路径是否显示的变量条件
                "params": {
                    "C_CurUser": "zhangsan"
                }
            },
            "tinfo": { //路径信息
                "to":_to,//路径ID
                "name":_name,//路径名称
                "reject":admin.util.def(_isreject,false)? true : false,//是否退回
                "toNode":_toNode//环节实际ID 并发环节使用
            }
        };

        assignmentJson.context.params = admin.util.parseJSON(_getContextJson());

        var postData = {};
        postData.requesttype = requestJson.REQ_ASSIGNMENT;
        postData.requestmsg = admin.util.Obj2Str(assignmentJson);
        //发送请求，获取流程引擎返回结果
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (json.errorCode!=0){ parent.layui.admin.error(json.errorInfo||'加载路径人员失败','加载路径人员',5000); return; }
            var rsJson = json.resultMsg.candidates;
            item.data=rsJson;
            TransAndUser_CheckUser(item);
            if (typeof (callback) == "function") callback(item);
        });
    }

    /**
     * 提供外界方法
     * 不通过发送窗口发送流程
     */
    flowEngine.engineSendNoWind = function (_to, _name, _isreject, _userValue, _userText) {
        var xmlJson = {};
        xmlJson.tinfo_to = _to;
        xmlJson.tinfo_name = _name;
        xmlJson.rejectrequest = admin.util.def(_isreject,false)? "true" : "false";
        if(SYSCFG.Mobile_SmsSend) xmlJson.msgchannel = "SMS";

        var UserA = {};
        UserA[_to] = {};
        UserA[_to].state = {'id': _to};
        UserA[_to].user = new Array();
        if (typeof(_userValue) == "object") {
            for (var i = 0; i < _userValue.length; i++) {
                UserA[_to].user.push({'value': _userValue[i], 'text': _userText[i]});
            }
        } else {
            UserA[_to].user.push({'value': _userValue, 'text': _userText});
        }
        
        xmlJson.state = UserA;

        var postData = {};
        postData.xmlJson = xmlJson;
        if(SYSCFG.Mobile_SmsSend) postData.txfs = "SMS";//选择的消息发送方式
        postData.flowinfo = admin.util.Obj2Str(flowJson);
        if (typeof(_userValue) == "object") {
            postData.selUserId = _userValue.join(",");
        } else {
            postData.selUserId = _userValue;
        }

        _engineSubmitFlowFunAfter(postData);
    }
    flowEngine.agentWinArray = function () {
        return agentWinArray;
    }
    /**
     * 管理员操作-特送
     * 方法调用入口
     */
    flowEngine.flowSpecialSubmit = function () {
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            admin.alert("请先保存文档信息！");
            return;
        }
        showFlowDialog('特送处理', 'flowSpecialSubmit.html', 'WinEditSpecial', 550, 610);
    }
    /**
     * 管理员操作-特送
     * @param selectUser 选择人员
     * @param tinfo_to 环节
     * @param tx 提醒方式
     * @param wDeadLine 期限
     * 后台交互入口
     */
    flowEngine.flowSpecialSubmitSend = function (selectUser, tinfo_to, tx, wDeadLine) {
        var specialReqeustJson = {
            "requesttype": requestJson.REQ_SPECIAL_STATESUBMIT,
            "piinfo": {
                "piid": flowJson.piid,
                "username": curUser.fullName,
                "userinfo": curUser.userName + "/" + curUser.orgCode,
                "companyid": curUser.companyCode,
                "msgchannel": tx,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "nextstates": [
                {
                    "sid": tinfo_to,
                    "wdeadline": wDeadLine*24,
                    "grade": "",
                    "users": []
                }
            ]
        }
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
        * */
        // if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
        //     specialReqeustJson.piinfo.msgchannel = specialReqeustJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        // }

        for (var j = 0, k = selectUser.length; j < k; j++) {
            var user = selectUser[j];
            var us = {};
            us.value = user.split('@')[0];
            us.text = user.split('@')[1];
            specialReqeustJson.nextstates[0].users.push(us);
        }
        var postData = {};
        postData.requesttype = requestJson.REQ_SPECIAL_STATESUBMIT;
        postData.requestmsg = admin.util.Obj2Str(specialReqeustJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                if (json.errorCode == "0") {
                    parent.layui.admin.success("操作成功");
                }
                json.winType = "win";
                _flowEngineOperateAfterInnerFun(json)
            };
        });
    }

    /**
     * 强制办结、强制办结全部
     * @param flag
     */
    flowEngine.engineForceEnd = function (flag) {
        var prompt = "执行此操作，将强制办结此文件所有影响您发送的未办理的用户！是否继续？";
        if (flag == "0") {
            prompt = "执行此操作，将强制办结此文件除自己之外所有其他未办理的用户！是否继续？";
        }
        admin.confirm(prompt, function (bYes) {
            if (bYes == true) {

                var forceEndJson = {
                    "piinfo":{
                        "userinfo":flowJson.userinfo,
                        "username":flowJson.username,
                        "companyid":flowJson.companyid,
                        "piid":flowJson.piid,
                        "sendtype":PAGEINFO.isMobile?"app":"pc"
                    },
                    "createbyhandler":false
                }

                if(flag){
                    forceEndJson.createdbyhandler = true;
                }else{
                    forceEndJson.createdbyhandler = false;
                }

                var postData = {};
                postData.requestmsg = admin.util.Obj2Str(forceEndJson);
                postData.requesttype = "";
                postJSON(engineServletUrlCore, postData, function (json, o) {
                    if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                        json.winType = true;
                        _flowEngineOperateAfterInnerFun(json)
                    }
                });
            }
        })
    }

    /**
     * 展现 流程跟踪图
     */
    flowEngine.showFlowGraphicXml = function () {
            if (flowJson.piid && flowJson.aiid) {
                    showFlowDialog('流程跟踪图', 'show_flow_graphic.jsp', 'flowGraphicXml', null, null, true);
            }

    }
    /**
     * 填写意见
     * @param sCustomPage 自定义页面
     */
    flowEngine.writeOpinon = function (sCustomPage) {
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            admin.alert("请先保存文档信息！");
            return;
        }
        if (PAGEINFO.isMobile){
            sCustomPage = admin.util.def(sCustomPage,'transition_user_select.htm');
            showFlowDialog('意见填写', 'transition_user_select.htm', 'WinEdit3');
        }else{
            sCustomPage = admin.util.def(sCustomPage,'flowWriteOpinion.html');
            showFlowDialog('意见填写', sCustomPage, 'WinEdit2', 520, 400);
        }
    }

    /**
     * 填写拟办意见
     */
    flowEngine.writeDraftOpinion = function () {
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            admin.alert("请先保存文档信息！");
            return;
        }
        showFlowDialog('意见填写', 'opinion_writeDraftOpinion.jsp', 'WinEdit2', 740, 550);
    }
    /**
     * 退回操作
     */
    flowEngine.flowReturnBack = function () {
        flowEngine.engineSubmitFlowFun("yes");
    }
    /**
     * 按钮功能-催办
     */
    flowEngine.flowUrgency = function () {
        //第一步查询可以催办的环节和人员信息  调用结束处理请求
        flowEngine.engineCloseWorkitem('urgency');
    }
    /**
     * 结束处理 - 查询请求
     */
    flowEngine.queryCloseWorkitemResponseJson = null;
    flowEngine.engineCloseWorkitem = function (type) {
        var queryCloseWorkitemRequestJson = {
            "requesttype": "querycloseworkitemrequest",
            "piinfo": {
                "piid": flowJson.piid,
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "username":curUser.userName,
                "companyid":curUser.companyCode
            }
        }

        var postData = {};
        postData.requesttype = "querycloseworkitemrequest";
        postData.requestmsg  = admin.util.Obj2Str(queryCloseWorkitemRequestJson);

        postJSON(engineServletUrlCore, postData, function (json, o) {
            //根据交互结果弹出结束待办选择窗口
            if (json.errorCode == 0) {
                flowEngine.queryCloseWorkitemResponseJson = json.resultMsg;
                if (admin.util.isNotNullOrEmpty(type) && type == 'urgency') {
                    //类型为催办 则查询催办人员信息 跳转到催办集中办理界面
                    showFlowDialog('催办人员选择', 'show_flow_urgency.jsp', 'flowurgencty', 600, 400);
                } else {
                    showFlowDialog('结束待办选择', 'show_flow_workitem.jsp', 'flowworkitem', 600, 400);
                }
            } else {
                parent.layui.admin.error(json.errorInfo);
                return;
            }
        });
    }
    /**
     * 催办实际发送方法
     * @param selUserArray 选择的催办人员信息
     * @param selTxStr 选择的催办提醒方式
     * @param selMsg 催办提示内容
     */
    flowEngine.engineSendUrgencyRequest = function (selUserArray, selTxStr, selMsg) {
        var urgeJson = {
            "requesttype": "urgerequest",
            "piinfo": {
                "piid": flowJson.piid,
                "username":flowJson.username?flowJson.username:curUser.userName,
                "userinfo":flowJson.userinfo?flowJson.userinfo:(curUser.userName+"/"+curUser.orgCode),
                "companyid":flowJson.companyid?flowJson.companyid:curUser.companyCode,
                "msgchannel":selTxStr

            },
            "message":selMsg,
            "userList": []
        }
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
        * */
        if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
            urgeJson.piinfo.msgchannel = urgeJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        }
        //先遍历选择的催办人员，根据环节进行分组
        var stateArray = {};
        for (var i = 0, j = selUserArray.length; i < j; i++) {
            var temp = selUserArray[i];
            var tempS = selUserArray[i].split("@");
            if (stateArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]]) {
                stateArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]].push(temp);
            } else {
                stateArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]] = new Array();
                stateArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]].push(temp);
            }
        }
        //根据分组数据，拼接发送的人员列表
        for (var attr in stateArray) {
            var attrArray = attr.split("@");
            var stateJson = {};
            stateJson.sid = attrArray[1];
            stateJson.statename = attrArray[2];
            stateJson.aiid = attrArray[0];
            stateJson.users = new Array();
            var userArray = stateArray[attr];
            for (var i = 0, j = userArray.length; i < j; i++) {
                var user = userArray[i].split("@");
                var userJson = {};
                userJson.value = user[4];
                userJson.text = user[5].replace(/[\s]{1,}/, " ").split(" ")[0];
                stateJson.users.push(userJson);
            }
            urgeJson.userList.push(stateJson);
        }

        var postData = {};
        postData.requesttype = "urgerequest";
        postData.requestmsg = admin.util.Obj2Str(urgeJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (json.errorCode == 0) {
                parent.layui.admin.success("催办成功！");
            } else {
                parent.admin.error(json.errorInfo);
            }
            parent.closeDialog('flowurgencty');
        });
    }
    /**
     * 与流程引擎交互发送接触流程待办处理的请求
     * @param arr
     */
    flowEngine.engineCloseWorkitemRequest = function (arr, txarr) {
        var closeWorkitemRequestJson = {
            "requesttype": "closeworkitemrequest",
            "piinfo": {
                "piid": flowJson.piid,
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "username":curUser.userName,
                "companyid":curUser.companyCode,
                "msgchannel":txarr,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "activitys": [
            ]
        };
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
        * */
        if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
            closeWorkitemRequestJson.piinfo.msgchannel = closeWorkitemRequestJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        }
        //首先对数据进行判断，验证是否存在多个环节信息，采用对象数组形式处理
        var activityArray = {};
        for (var i = 0, j = arr.length; i < j; i++) {
            var temp = arr[i];
            var tempS = arr[i].split("@");
            if (activityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]]) {
                activityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]].push(temp);
            } else {
                activityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]] = new Array();
                activityArray[tempS[0] + "@" + tempS[1] + "@" + tempS[2]].push(temp);
            }
        }
        for (var m in activityArray) {
            var act = {};
            act.aiid =  m.split("@")[0];
            act.statename =  m.split("@")[1];
            act.sid = m.split("@")[2];
            act.workitems = new Array();
            var activity = activityArray[m];
            for (var j = 0, k = activity.length; j < k; j++) {
                var wis = activity[j].split("@");
                var workitem = {};
                workitem.wiid =  wis[3];
                act.workitems.push(workitem);
            }
            closeWorkitemRequestJson.activitys.push(act);
        }

        var postData = {};
        postData.requesttype = "closeworkitemrequest";
        postData.requestmsg = admin.util.Obj2Str(closeWorkitemRequestJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            //根据交互结果弹出结束待办选择窗口
            if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                _flowEngineOperateAfterInnerFun(json)
            }
        });
    }

    /**
     * 流程引擎流程办毕操作
     */
    flowEngine.engineEndSubmit = function () {
        function funDo(){
            flowEngine.engineEndSubmitdo();
        }
        parent.layui.admin.confirm('是否执行办理完毕? (友情提示：该操作将结束本人流程相关处理，不发送给任何人！)', function (bYes) {
            if (bYes) funDo();
        });
        
    }
    /**
     * 流程引擎流程办毕
     */
    flowEngine.engineEndSubmitdo = function () {
        var statesubmitrequestJson = {
            "requesttype": requestJson.REQ_STATESUBMIT,
            "piinfo": {
                "ptlabel":flowJson.ptlabel,
                "ptversion":flowJson.ptversion ,
                "stateid":flowJson.stateid,
                "aiid":flowJson.aiid,
                "userinfo":flowJson.userinfo,
                "piid":flowJson.piid ,
                "wiid":flowJson.wiid,
                "formersid":flowJson.formersid,
                "username":flowJson.username ,
                "companyid":flowJson.companyid,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "tinfo":{
                "to":"step0",
                "name":"流程结束"
            },
            "nextstates": [
                {
                    "sid":"step0"
                }
            ]
        }
        var postData = {};
        postData.requesttype = "statesubmitrequest";//请求类型
        postData.requestmsg  = admin.util.Obj2Str(statesubmitrequestJson);//流程流转核心对象
        // top.showLoading('正在发送...');
        postJSON(engineServletUrlCore, postData, function (json, o) {
            // top.showLoading(false);
            if (json.errorCode != 0) {
                parent.layui.admin.error(json.errorInfo);
                return false;
            }
            if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                json.winType = "win";
                _flowEngineOperateAfterInnerFun(json)
            };
        });
    }

    /**
     * 取消办毕操作
     */
    flowEngine.engineCancelEndSubmit = function () {
        flowEngine.engineCancelEndSubmitdo();
    }
    /**
     * 取消办毕操作
     */
    flowEngine.engineCancelEndSubmitdo = function () {
        var cancelendsubmitJson = {
            "requesttype": "cancelendsubmitrequest",
            "piinfo": {
                "piid": flowJson.piid,
                "username":flowJson.username,
                "userinfo":flowJson.userinfo?flowJson.userinfo:(curUser.userName+"/"+curUser.orgCode),
                "companyid":flowJson.companyid,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            }
        }
        var postData = {};
        postData.requesttype = "cancelendsubmitrequest";
        postData.requestmsg = admin.util.Obj2Str(cancelendsubmitJson);
        //发送请求，获取流程引擎返回结果
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                json.winType = "win";
                _flowEngineOperateAfterInnerFun(json)
            };
        });
    }

    /**
     * 查询可以取消办结的环节和人员信息
     */
    flowEngine.cancelStateAndUser = null;
    flowEngine.engineCancelcloseWorkitem = function () {
        var queryreexecutecandidatesrequestJson = {
            "piinfo":{
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "username":curUser.userName,
                "companyid":curUser.companyCode,
                "piid":flowJson.piid
            }
        }
        var postData = {};
        postData.requesttype = "queryreexecutecandidatesrequest";
        postData.requestmsg = admin.util.Obj2Str(queryreexecutecandidatesrequestJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (json.errorCode == 0) {
                //获取到返回的环节与人员信息后，下面我们要弹出界面进行操作
                flowEngine.cancelStateAndUser = json.resultMsg.candidates;
                showFlowDialog('取消办结操作', 'show_flow_cancelworkitem.jsp', 'flowworkitemcancel', 540, 400);
            }else{
                parent.layui.admin.error(json.errorInfo);
            }
        });
    }

    /**
     * 取消办结
     * @param nextstate
     * @param txfs
     * @param callback
     */
    flowEngine.cancelWorkItem = function (nextstate, txfs) {
        var cancelendprocessJson = {
            "requesttype": "cancelendprocessinstancerequest",
            "piinfo": {
                "piid": flowJson.piid,
                "username":curUser.userName,
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "companyid":curUser.companyCode,
                "msgchannel":txfs,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "nextstates": nextstate
        }
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
        * */
        if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
            cancelendprocessJson.piinfo.msgchannel = cancelendprocessJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        }
        var postData = {};
        postData.requesttype = "cancelendprocessinstancerequest";
        postData.requestmsg = admin.util.Obj2Str(cancelendprocessJson);
        postJSON(engineServletUrlCore, postData, function (json, o) {
            if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                json.winType = "win";
                _flowEngineOperateAfterInnerFun(json)
            }
        });
    }

    /**
     * 意见管理
     * @param sCustomPage 自定义页面
     */
    flowEngine.flowOpinionManager = function (sCustomPage) {
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            admin.alert("请先保存文档信息！");
            return;
        }
        sCustomPage = admin.util.def(sCustomPage,'opinion_managerOpinion.jsp');
        showFlowDialog('意见管理', sCustomPage, 'WinEditMangerOpinion', 768, 600);
    }

    /**
     * 流程切换
     * @param templatejson
     * @param fun
     */
    flowEngine.flowSwitch = function (templatejson, fun, draftUserJson) {
        var switchJson = {
            "piinfo": {
                "userinfo": flowJson.userinfo,
                "username": flowJson.username,
                "companyid": flowJson.companyid,
                "piid": flowJson.piid,
                "sendtype":PAGEINFO.isMobile?"app":"pc",
                "wiid": flowJson.wiid
            },
            "templateinfo": {
                "ptlabel": templatejson.ptlabel,
                "ptversion": templatejson.ptversion,
                "companyid": templatejson.companyid
            },
            "user": {
                "text": "",
                "value": ""
            }
        }
        if(draftUserJson){
            switchJson.user.text = draftUserJson.draftUserName;
            switchJson.user.value = draftUserJson.draftUserId+ "/" + draftUserJson.draftUserOrgId;
        }
        var postData = {};
        postData.requestmsg = admin.util.Obj2Str(switchJson);
        postData.requesttype = "switchtemplaterequest";

        postJSON(engineServletUrlCore, postData, function (json, o) {
            //根据交互结果弹出结束待办选择窗口
            if (json.errorCode == 0) {
                if (typeof (fun) == "function") {
                    fun(json.resultMsg.piid, json);
                }
            }else{
                parent.layui.admin.error("流程切换处理失败");
            }
            //切换流程放到业务自己回调，20170803
            //if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
            //	_flowEngineOperateAfterInnerFun(json)
            //}
        });
    }
    /**
     * 流程引擎提供的手动知会功能
     * --调用该方法弹出知会窗口
     * @param sCustomPage 自定义页面
     */
    flowEngine.handNotify = function(sCustomPage){
        if (admin.util.isNullOrEmpty(flowJson.docid)) {
            parent.layui.admin.alert("请先保存文档信息！", "提示", 5);
            return;
        }
        sCustomPage = admin.util.def(sCustomPage,'notify_handNotify.jsp');
        showFlowDialog('手动知会', sCustomPage, 'WinEditHandNotify', 700, 450);
    }

    /**
     * 生成知会记录
     * @param msg 知会消息
     * @param userId 知会人员ID 多个逗号分隔
     * @param userName 知会人员名称
     * @param callback 回调函数
     * @param txfs 提醒方式 SMS 等
     */
    flowEngine.handNotifyAfter = function (msg, userId, userName, callback,txfs) {
        var docJson = parent.getDocInfoJson();
        var handlerNotifyJson = {
            "requesttype": "handnotifyrequest",
            "piinfo":{
                "piid":flowJson.piid,
                "userinfo":curUser.userName+"/"+curUser.orgCode,
                "username":curUser.userName,
                "companyid":curUser.companyCode,
                "msgchannel":txfs
            },
            "document": {
                "docid": docJson.docid,
                "moduleid": docJson.moduleid,
                "modulename": docJson.modulename,
                "businessid": docJson.businessid,
                "businessname": docJson.businessname,
                "doctitle": docJson.doctitle
            },
            "msg": msg,
            "userid": userId,
            "username": userName
        };
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
        * */
        if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
            handlerNotifyJson.piinfo.msgchannel = handlerNotifyJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        }
        flowEngine.handNotifyAfter_Post( handlerNotifyJson, callback );
    }
    flowEngine.handNotifyAfter_Post = function ( handlerNotifyJson, callback) {
        var post = {};
        post.requesttype = "handnotifyrequest";
        post.requestmsg = admin.util.Obj2Str(handlerNotifyJson);

        postJSON(engineServletUrlCore, post, function (json) {
            if (typeof(callback) == "function") {
                callback(json);
            }else{
                if (json && json.errorCode == "0") {
                    parent.layui.admin.success("知会成功");
                }else{
                    parent.layui.admin.error(json.errorInfo);
                }
            }
        })
    }
    /**
     * 流程引擎转办功能按钮触发
     * 调用该方法，弹出转办人员选择窗口
     */
    flowEngine.sendToOtherHandler = function () {
        var isreject = false;
        var sTransType = "sendOtherFlow";
        /**
         * 文档保存并与流程关联后 发送方法生效
         */
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            parent.layui.admin.alert("请先保存文档信息！", "提示", 10);
            return;
        }
        //查询转办人员
        flowEngine.opeSendToOtherHandler(true, function (json) {
            //TransAndUser = json;
            var height = 610;
            if (stateJson.stateNotion.availabel == '0') {
                height = height - 200;
            }
            if (stateJson.stateDoc.notes == '0') {
                height = height - 20;
            }
            //showFlowDialog('路径人员发送', 'transition_user_select.jsp?isreject=' + isreject, 'WinEdit3', 540, height, false);
            showFlowDialog('路径人员发送', 'transition_user_select.jsp#isreject=' + isreject+"&sTransType="+sTransType, 'WinEdit3', 540, height, false);
        },sTransType);
    }


    /**
     * 流程引擎转办界面选择转办人员后，调用该方法，与后台交互，实现转办操作
     * @param useFlowHandler 是否使用流程查询用户
     * @param callback 回调函数
     */
    flowEngine.opeSendToOtherHandler = function (useFlowHandler, callback,sTransType) {
        var transferAssignmentJson = {
            "piinfo": {
                piid: flowJson.piid,
                aiid: flowJson.aiid,
                wiid: flowJson.wiid,
                userinfo: flowJson.userinfo,
                "username": flowJson.username,
                "companyid": flowJson.companyid,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "useflowflag": admin.util.def(useFlowHandler+"", "true")
        };
        var postJson = {};
        postJson.requesttype = "transferassignmentrequest";
        postJson.requestmsg = admin.util.Obj2Str(transferAssignmentJson);

        postJSON(engineServletUrlCore, postJson, function (json, e) {
            if (json && json.errorCode == "0") {
                TransAndUser_PushItem(json.resultMsg.transitions, sTransType);
                if (typeof (callback) == "function") {
                    callback();
                }
            } else {
                admin.alert("转办(转发)操作失败：" + json.errorInfo);
            }
        })
    }

    /**
     * 转发为单位组织内的用户
     */
    flowEngine.sendToWholeInstHandler = function () {
        var isreject = false;
        var sTransType = "sendOtherInst";

        /**
         * 文档保存并与流程关联后 发送方法生效
         */
        if (admin.util.isNullOrEmpty(flowJson.piid)) {
            admin.alert("请先保存文档信息！", "提示", 10);
            return;
        }
        //查询转办人员
        flowEngine.opeSendToOtherHandler(false, function (json) {
            //TransAndUser = json;
            var height = 610;
            if (stateJson.stateNotion.availabel == '0') {
                height = height - 200;
            }
            if (stateJson.stateDoc.notes == '0') {
                height = height - 20;
            }
            var selectType = 2;
            try {
                selectType = parent.document.getElementById("flowUserSelectType");
                if (selectType == null) {
                    selectType = 2;
                }
            } catch (e) {
                selectType = 2;
            }
            //showFlowDialog('路径人员发送', 'transition_user_select.jsp?isreject=' + isreject + "&useWholeInstFlag=1&flowUserSelectType=" + selectType, 'WinEdit3', 540, height, false);
            showFlowDialog('路径人员发送', 'transition_user_select.jsp#isreject=' + isreject +"&sTransType="+sTransType+ "&useWholeInstFlag=1&flowUserSelectType=" + selectType, 'WinEdit3', 540, height, false);
        },sTransType);
    }
    /**
     * 流程引擎控制的按钮展现
     * @param FID 文档ID
     * @param userId  用户ID
     * @param roleListStr  用户角色列表字符串
     * @param groupListStr 用户群组列表字符串
     */
    flowEngine.flowEngineInitButton = function (FID, userId, roleListStr, groupListStr, callback) {
        var result = {};
        result.errorCode = -1;
        if (admin.util.isNullOrEmpty(FID)) {
            callback(result);
            return;
        }
        ;//文档ID为空 直接返回为否
        if (admin.util.isNullOrEmpty(userId)) {
            callback(result);
            return;
        }
        ;//用户ID为空 直接返回
        if (admin.util.isNullOrEmpty(roleListStr) && admin.util.isNullOrEmpty(groupListStr)) {
            callback(result);
            return;
        }
        var initButtonRequestJson = {
            "piinfo":{
                "userinfo":admin.util.def(flowJson.userinfo,curUser.userName+"/"+curUser.orgCode),
                "username":admin.util.def(flowJson.username,curUser.userName),
                "companyid":admin.util.def(flowJson.companyid,curUser.companyCode),
                "docid":FID
            },
            "roleid":roleListStr,
            "groupid":groupListStr
        }
        //角色和群组信息都为空 直接返回
        var post = {};
        post.requesttype = "flowengineinitbuttonrequest";
        post.requestmsg = admin.util.JSON2Str(initButtonRequestJson);
        postJSON(engineServletUrlCore, post, function (json) {
            if(json && json.errorCode=="0"){
                json.addButton = json.resultMsg.addButton;
                json.delButton = json.resultMsg.delButton;
            }
            callback(json);
            return;
        });
    }

    /**
     * 签收操作
     */
    flowEngine.flowSignTodo = function (callback) {
        var signJson = {
            "piinfo":{
                "userinfo":admin.util.def(flowJson.userinfo,curUser.userName+"/"+curUser.orgCode),
                "username":admin.util.def(flowJson.username,curUser.userName),
                "companyid":admin.util.def(flowJson.companyid,curUser.companyCode),
                "docid":flowJson.docid,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "roleid":curUser.roleListStr,
            "groupid":curUser.groupListStr
        }
        var post = {};
        post.requesttype = "flowenginesigntodorequest";
        post.requestmsg = admin.util.Obj2Str(signJson);
        postJSON(engineServletUrlCore, post, function (json) {
            callback(json);
        })
    }

    /**
     * 同步请求
     * @param docJson
     */
    flowEngine.synFlowData = function(docJson){
        if(!docJson)docJson = parent.getDocInfoJson();
        var synJson = {
            "piinfo":{
                "userinfo":flowJson.userinfo,
                "username":flowJson.username,
                "companyid":flowJson.companyid
            },
            "docinfo":docJson
        }

        var postData = {};
        postData.requesttype = "synrequest";
        postData.requestmsg = admin.util.Obj2Str(synJson);
        postJSON(engineServletUrlCore,postData,function(json){
            if(json && json.errorCode!="0"){
                parent.layui.admin.error("同步操作失败：" + json.errorInfo);
            }else{
                parent.layui.admin.success("同步操作成功");
            }
        })

    }
    flowEngine.engineSubmitForAgentWin = function (agentJson) {
        _engineSubmitFlowSendFun(agentJson);
    }

    flowEngine.isFilterOpinion = function () {
        var isFilter = true;
        var stateNotion = stateJson.stateNotion;
        if (stateNotion.availabel != '0') {
            return "0";
        } else {
            return "1";
        }
    }

    flowEngine.setSelectProcessWorkitem = function(id){
        for(var i= 0;i<initResultJson.process.length;i++){
            var process = initResultJson.process[i];
            if(process.ID == id){
                processJson  = process;
                for(var m= 0;m<initResultJson.states.length;m++){
                    var state = initResultJson.states[m];
                    if(process.STATE_ID == state.sid){
                        stateJson = state;
                    }
                }
                _setJSonParam(process);
                break;
            }
        }
    }

    /**
     * 意见区域对象
     */
    flowEngine.opinionAreaObj = null;
    //已存在意见ID
    flowEngine.haveOpinionId = "";
    /**
     * 流程引擎意见对象
     * @type {{}}
     */
    flowEngine.flowOpinion = {
        selfOptionList:null,
        //公共意见
        getPublicOpinion: function () {
            return admin.util.parseJSONEx(engineConfigJson.cfg_engine_publicopinion);
        },
        //组合意见
        getComposeOpinion: function (callback) {
            return admin.util.parseJSONEx(engineConfigJson.cfg_engine_componseopinon);
        },
        //加载用户意见
        loadSelfOpinion: function (callback,bReload) {
            bReload = admin.util.def(bReload,false);
            if (flowEngine.flowOpinion.selfOptionList==null) bReload=true;
            if (bReload){
                postJSON(selfOpinonQuery, {"userId": curUser.userName}, function (json, o) {
                    if (json && json.errorCode == "0") {
                        initJsonArrTxtVal(json.data);
                        flowEngine.flowOpinion.selfOptionList = json.data;
                        if (typeof(callback) == "function") callback(flowEngine.flowOpinion.selfOptionList);
                    }
                });
            }else{
                if (typeof(callback) == "function") callback(flowEngine.flowOpinion.selfOptionList);
            }
        },
        /**
         * 将意见加入到我的意见中
         */
        addToSelfOpinion: function (callback) {
            function htmlEncode_Reg(str){
                if (str.length == 0) return '';
                //str = str.replace(/&/g,"&amp;");
                str = str.replace(/</g,"&lt;");
                str = str.replace(/>/g,"&gt;");
                str = str.replace(/ /g,"&nbsp;");
                //str = str.replace(/\'/g,"&#39;");
                //str = str.replace(/\"/g,"&quot;");
                str = str.replace(/\r\n/g,'\r').replace(/\n|\r/ig,'<br>');
                return str;
            }
            var sValue = htmlEncode_Reg(flowEngine.opinionAreaObj.value);
            if (checkOpinion(flowEngine.opinionAreaObj)) {
                postJSON(selfOpinionAdd, {
                    'userId': curUser.userName,
                    'value': sValue
                }, function (json, e) {
                    if (json && json.errorCode == "0") {
                        if (typeof(callback) == "function") callback(json);
                    }
                });
            }
        },
        /**
         * 将意见从我的意见中删除
         * @param userId
         * @param id
         * @param callback
         */
        delFromSelfOpinion: function (id, callback) {
            postJSON(selfOpinionDel, {'userId': curUser.userName, 'id': id}, function (json, e) {
                if (json && json.errorCode == "0") {
                    if (typeof(callback) == "function") callback(json);
                }
            });
        },
        /**
         * 添加选择的意见
         * @param value
         */
        addOpinion: function (value) {
                addTextAtCursorPos(value);
        },
        /**
         * 保存光标位置
         * @param obj
         */
         saveCursorPos: function (obj) {
            saveCursorPos(obj);
        },
        /**
         * 清空意见区域内容
         */
        removeCurOpinion: function () {
                flowEngine.opinionAreaObj.value = "";
                flowEngine.opinionAreaObj.focus();
        },
        /**
         * 加载已经存在意见
         * @param callback
         */
        // getHavedOpinion: function (callback) {
        //     var stateId = "";
        //     if (flowJson.statename.indexOf("退回") != -1 ||
        //         flowJson.statename.indexOf("收回重启") != -1||
        //         flowJson.statename.indexOf("取消办毕") != -1||
        //         flowJson.statename.indexOf("取消办结") != -1) {
        //         //当退回或者撤回操作，再次发送时获取上次的意见，根据stateid获取
        //         //todo 是否还有其他的情况后面再追加
        //         stateId = flowJson.stateid;
        //     }
        //     var postData = {};
        //     postData.wiid = flowJson.wiid;
        //     postData.stateid = stateId;
        //     postData.userid = curUser.userName;
        //     postData.piid =  flowJson.piid;

        //     postJSON(havedOpinionUrl,postData,function(json,e){
        //         if (typeof (callback) != "function") return;
        //         if(json && json.errorCode!=0){
        //             parent.layui.admin.error(json.errorInfo, "获取意见异常", 1000);
        //         }else{
        //             var item = ((json.data||[]).length>0)?json.data[0]:{ID:'',CONTENT:''};
        //             flowEngine.haveOpinionId = item.ID||'';
        //             callback(item.CONTENT||'');
        //         }
        //             // if(json && json.data && json.data.length==1){
        //             // 	callback(json.data[0]||'');
        //             // }else{
        //             // 	if(json && json.errorCode!=0){
        //             // 		top.showMsg(json.errorInfo, "获取意见异常", 1000);
        //             // 	}
        //             // }
        //     })
        // },
        getHavedOpinion: function (callback,isSelectUserPage) {
            var stateId = flowJson.stateid;
            // if (flowJson.statename.indexOf("退回") != -1 ||
            //     flowJson.statename.indexOf("收回重启") != -1||
            //     flowJson.statename.indexOf("取消办毕") != -1||
            //     flowJson.statename.indexOf("取消办结") != -1) {
            //     //当退回或者撤回操作，再次发送时获取上次的意见，根据stateid获取
            //     //todo 是否还有其他的情况后面再追加
            //     stateId = flowJson.stateid;
            // }
            var postData = {};
            postData.wiid = flowJson.wiid;
            postData.stateid = stateId;
            postData.userid = curUser.userName;
            postData.piid =  flowJson.piid;
            postData.ptlabel = flowJson.ptlabel
            postData.ptversion = flowJson.ptversion
            postData.companyid = flowJson.companyid

            postJSON(havedOpinionUrl,postData,function(json,e){
                if (typeof (callback) != "function") return;
                if(json && json.errorCode!=0){
                    parent.layui.admin.error(json.errorInfo, "获取意见异常", 1000);
                }else{
                    try {
						var item = json.opinion['办理意见'].length > 0 ?json.opinion['办理意见'][0]:{}
						flowEngine.haveOpinionId = item.ID||'';
						callback(item.CONTENT||'');
					} catch (error) {
						
					}
                    //信创版
                    //组装当前环节未提交和已提交的JSON对象
                    // function getOpinionInfo(json){
                    //     var opinionObj = {
                    //         "haveOpinionId":"",
                    //         "submitted": {
                    //             "ID": "",
                    //             "CONTENT": "",
                    //             "CREATETIME": ""
                    //         },
                    //         "uncommitted": {
                    //             "ID": "",
                    //             "CONTENT": "",
                    //             "CREATETIME": ""
                    //         }
                    //     };
                    //     var isGetSubmitted = false;
                    //     var isGetUncommitted = false;
                    //     if(((json.data||[]).length>0)){
                    //         var items = json.data;
                    //         for(var i=0;i<items.length;i++){
                    //             var data = items[i];
                    //             //当前环节已提交意见
                    //             if(!isGetSubmitted && data.SHOW_FLAG == 1){
                    //                 isGetSubmitted = true;
                    //                 opinionObj.submitted.ID = data.ID;
                    //                 opinionObj.submitted.CONTENT = data.CONTENT;
                    //                 opinionObj.submitted.CREATETIME = data.CREATETIME;
                    //             }
                    //             //当前环节未提交的意见
                    //             if(!isGetUncommitted && data.SHOW_FLAG == 0){
                    //                 isGetUncommitted = true;
                    //                 opinionObj.uncommitted.ID = data.ID;
                    //                 opinionObj.uncommitted.CONTENT = data.CONTENT;
                    //                 opinionObj.uncommitted.CREATETIME = data.CREATETIME;
                    //             }

                    //             if(isGetSubmitted && isGetUncommitted) break;
                    //         }
                    //     }

                    //     if(opinionObj.uncommitted.ID != ""){
                    //         opinionObj.haveOpinionId = opinionObj.uncommitted.ID;
                    //     }else if(opinionObj.submitted.ID !=""){
                    //         opinionObj.haveOpinionId = opinionObj.submitted.ID;
                    //     }
                    //     return opinionObj;
                    // }

                    // //获取覆盖方式信息
                    // function getOpinionCoverInfo(opinionObj,isSelectUserPage){
                    //     // var opinioncovertype = jt.Str2Json(parent.jEngineData.data_desc).cfg_engine_writeopiniondefault;
                    //     // opinioncovertype = opinioncovertype?opinioncovertype:"0"; //如果没设置，默认为覆盖
                    //     var opinioncovertype = 0;//默认覆盖

                    //     var isShow = true;
                    //     var opinionBody = "";
                    //     var opinionContent = "";
                    //     var opinionContent1 = "";
                    //     var opinionCoverObj = {};

                    //     //获取到本环节未提交和已提交的意见信息后，进行逻辑判断
                    //     opinionContent = opinionObj.uncommitted.CONTENT; //当前环节未提交的意见
                    //     opinionContent1 = opinionObj.submitted.CONTENT; //当前环节已提交的意见

                    //     //意见方式为自动计算
                    //     if(opinioncovertype == "2"){
                    //         //存在未提交的意见，则为覆盖
                    //         if(opinionContent !=""){
                    //             if(isSelectUserPage){
                    //                 isShow = false;
                    //             }else{
                    //                 isShow = true;
                    //             }
                    //             opinioncovertype = "0";
                    //             opinionBody = opinionContent;
                    //         }else if(opinionContent1 !=""){
                    //             isShow = true;
                    //             opinioncovertype = "1";
                    //             opinionBody = "";
                    //         }else{
                    //             isShow = false;
                    //             opinioncovertype = "1";
                    //             opinionBody = "";
                    //         }
                    //     }else if(opinioncovertype == "0"){
                    //         //不存在未提交和已提交的意见
                    //         if(opinionContent == "" && opinionContent1 ==""){
                    //             isShow = false;
                    //             opinioncovertype = "1";
                    //             opinionBody = "";
                    //         }else if(opinionContent !=""){
                    //             if(isSelectUserPage){
                    //                 isShow = false;
                    //             }else{
                    //                 isShow = true;
                    //             }
                    //             opinioncovertype = "0";
                    //             opinionBody = opinionContent;
                    //         }else if(opinionContent1 !=""){
                    //             isShow = true;
                    //             opinioncovertype = "0";
                    //             opinionBody = opinionContent1;
                    //         }
                    //     }else if(opinioncovertype == "1"){
                    //         if(opinionContent == "" && opinionContent1 ==""){
                    //             isShow = false;
                    //         }else{
                    //             isShow = true;
                    //             opinionBody = opinionContent;
                    //             if(opinionBody == ""){
                    //                 opinionBody = opinionContent1;
                    //             }
                    //         }
                    //     }

                    //     opinionCoverObj.isShow = isShow;
                    //     opinionCoverObj.opinioncovertype = opinioncovertype;
                    //     opinionCoverObj.opinionBody = opinionBody;
                    //     return opinionCoverObj;
                    // }

                    // var opinionObj = getOpinionInfo(json); //意见内容信息对象
					// var opinionCoverObj = getOpinionCoverInfo(opinionObj,isSelectUserPage); //覆盖方式对象

					// flowEngine.haveOpinionId = opinionObj.haveOpinionId;
					// callback(opinionCoverObj.opinionBody,opinionCoverObj.isShow,opinionCoverObj.opinioncovertype);
                }
                 
            })
        },
        saveOpinion: function (callback,opinionJson) {
            //信创版
            // if (!checkOpinion(flowEngine.opinionAreaObj)) return; //检查意见
			// if(null == opinionJson ) opinionJson = {};
			// opinionJson.content = flowEngine.opinionAreaObj.value.trim();//意见内容;
			// opinionJson.id = flowEngine.haveOpinionId;
			// var postData = {};
			// postData.flowinfo = admin.util.Obj2Str(flowJson);//流程实例对象
			// postData.content = admin.util.Obj2Str(opinionJson);
			// top.showLoading('正在保存...');




            var postData = {};
            postData.opinion = flowEngine.opinionAreaObj.value.trim();
            postData.flowinfo = admin.util.Obj2Str(flowJson)//流程实例对象
            postData.moduleId = parent.jFormData.moduleId
            postData.bizId = parent.jFormData.bizId
            postData.docId = flowJson.docid
            postData.opinionTime = opinionJson.createtime
			var sURL = ms_engine_api + "engine/engineQuery/writeOpinion";
           
            postJSON(sURL, postData, function (json, o) {
                // top.showLoading(false);
                if (json.errorCode == 0) {
                    if (typeof(callback) == 'function') callback();
                } else {
                    parent.layui.admin.error(json.errorInfo);
                }
            });
        },
        checkOpinion: function () {
                return checkOpinion(flowEngine.opinionAreaObj);
        }
    }
    //检查环节默认候选人
    flowEngine.checkTransDefUser = function (root, oneRoot, callback) {
        //console.log(root)
        //从表单获取默认选择用户 (多用户逗号隔开) //Add by Witson 2017-07-10
        function getDefaultField(defFld, defFldType, jsonTrans) {
            //从 parent 的Input中取值
            //var obj=parent.document.getElementById(defFld);
            if (/^(全部)|(所有人)|(全选)$/.test(defFld)) return defFld;
            var sVal = admin.util.def(parent.getFieldAttr(defFld));
            if (sVal != '') return sVal;
            //通过 JS 计算
            if (defFld.substr(0, 1) == '=') return eval(defFld.substr(1));
            //通过父及页面的函数处理
            if (typeof(parent.getTransDefUser) == 'function') return parent.getTransDefUser(defFld, defFldType, jsonTrans);
            return defFld;
        }

        function findAllUser(json) { //筛选所有用户
            $.each(json.children||[], function (idx, item) {
                if (item.nodeType == 'org_user') return allUser.push(item);
                if ((item.children || []).length > 0) findAllUser(item);
            })
        }

        function funSelectUser(sUser) {
            //root.assignmentType!='1';//1:限选一人 2:多人 3:每部门一人
            //oneRoot 非并发迁移
            sUser = admin.util.def(sUser);
            var arrRet = [];
            if (/^(全部)|(所有人)|(全选)$/.test(sUser)) {
                arrRet = allUser;
            } else {
                //只有一人
                //if ( (sUser=='') && (allUser.length==1) && (root.assignmentType==1) && oneRoot ){
                if ((sUser == '') && (allUser.length == 1) && oneRoot) {
                    sUser = allUser[0].id;
                    arrRet.push(allUser[0]);
                } else if (sUser != '') {
                    var arrUser = sUser.split(',');
                    $.each(arrUser, function (idx0, str) {
                        str = $.trim(str);
                        for (var i = 0; i < allUser.length; i++) {
                            if (admin.util.inArray(str, allUser[i].value.split('/')) > -1) {
                                arrRet.push(allUser[i]);
                            }
                        }
                    });
                }
            }
            if (typeof(callback) == 'function') callback(arrRet, sUser);
        }

        var allUser = [];
        findAllUser(root);
        var stateid = root.id;
        var statename = root.name;
        //默认字段
        var defaultField = root.defaultfield;
        //默认类型
        var defaultFieldType = root.defaultfieldtype;
        var defUser = '';

        var arrDefField = defaultField.split(";");
        var arrDefFieldType = defaultFieldType.split(";");
        $.each(arrDefField, function (idx) {
            try {
                defaultField = arrDefField[idx];
                defaultFieldType = arrDefFieldType[idx];
                //设置关联人员设置
                if (defaultFieldType == "50") {
                    if (AssociateUserset == "")
                        AssociateUserset = stateid + ":" + defaultFieldType;
                    else
                        AssociateUserset = AssociateUserset + ";" + stateid + ":" + defaultFieldType;
                }
                //按默认域值提取默认候选人
                if (defaultField != "" && defaultField != "null") {
                    try {
                        defUser = getDefaultField(defaultField, defaultFieldType, root, funSelectUser);
                    } catch (e) { }
                }
            } catch (e) { }
        });


        //defaultfieldtype=22 起草人处室的主管部门领导 21 起草人部门的主管公司领导 32 提交人处室的主管部门领导 31 提交人部门的主管公司领导
        var selectOrgId = '';
        if (defaultFieldType == '21') {
            selectOrgId = parent.jFormData.C_CreateDeptId;
        } else if (defaultFieldType == '22') {
            var arr = parent.jFormData.C_CreateOrgIdWhole.split("/");
            if (arr.length > 1) selectOrgId = arr[2];
        } else if (defaultFieldType == '31') {
            selectOrgId = parent.curUser.deptId;
        } else if (defaultFieldType == '32') {
            var arr = parent.curUser.wholeOrgId.split("/");
            if (arr.length > 1) selectOrgId = arr[2];
        }
        if (selectOrgId != '') {
            //查询对应的领导
            //todo 查询该部门或者处室的主管领导
            //todo 处理完成后回调函数
            //defUser='xxxx,yyy';
            funSelectUser(defUser);
            //initTreeNode(root);
        } else {
            funSelectUser(defUser);
            //initTreeNode(root);
        }
    }


    /*****************************************flowEngine封装函数end************************************************/


    /*****************************************flowEngine内部使用函数begin**********************************************/

    function postJSON(sURL, postData, callback){
        admin.req(sURL, postData,function(res){
            //转流程引擎数据格式
            if(res.code==0){callback(res.data);}else{parent.layui.admin.error('获取数据失败')};
        },'POST');
    }

    function _initAfter(docId, ptlabel, ptver, companyId, EType, EId) {
        if (flowEngine.isEngine == true) {
    
            //先临时赋值 保证初始化正常进行 如果大于一条 后续选择后再进行修改
            stateJson = initResultJson.states[0];
            processJson = initResultJson.process[0];
    
            if(initResultJson.process.length>1){
                parent.showSelectProcessWorkitemWin(initResultJson.process);
            }else{
                if(initResultJson.process.length==1){
                    _setJSonParam(initResultJson.process[0]);
                }
            }
            _setJsonPramWithNoProcess();
        }
        flowJson.docid = admin.util.def(flowJson.docid, docId);
        flowJson.ptlabel = admin.util.def(flowJson.ptlabel, ptlabel);
        flowJson.ptversion = admin.util.def(flowJson.ptversion, ptver);
        flowJson.companyid = admin.util.def(flowJson.companyid, companyId);
    
        if (typeof(parent.layui.flowBiz.funAfterEngineFrameLoad) == 'function') {
            parent.layui.flowBiz.funAfterEngineFrameLoad()
        };
        /**
         子页面调用父页面中的规约方法
         */
        //当显示附言的方法存在时，查询附言并返回
        if (typeof(parent.showEngineAppertain) == 'function') {
            _engineInitAppertainNew(parent.showEngineAppertain);
        }
    
        /**
         * 当打开记录时 修改状态操作
         */
            if (flowJson.docid && flowJson.piid) {
                var postData = {};
                postData.requesttype = "indexpageopenrequest";
                postData.requestmsg =  admin.util.Obj2Str({
                        "piinfo":{
                            "userinfo":admin.util.def(flowJson.userinfo,curUser.userName+"/"+curUser.orgCode),
                            "username":admin.util.def(flowJson.username,curUser.userName),
                            "companyid":admin.util.def(flowJson.companyid,curUser.companyCode),
                            "piid":flowJson.piid,
                            "docid":flowJson.docid
                        }
                    });
                postJSON(engineServletUrlCore, postData, function (json, e) {
                    if (json && json.errorCode == "0") {
                    } else {
                        parent.layui.admin.error("与流程交互更新状态失败");
                        return;
                    }
                });
            }
    }
    
    function _setJSonParam(todoWorkitemObject) {
        flowJson.piid = todoWorkitemObject.PROCESS_INSTANCEID||'';//流程实例ID
        flowJson.aiid = todoWorkitemObject.ACTIVITY_INSTANCEID||'';//流程环节实例ID
        flowJson.wiid = todoWorkitemObject.ID||'';//流程待办实例ID
        flowJson.stateid = todoWorkitemObject.STATE_ID||'';//流程环节ID
        flowJson.formersid = todoWorkitemObject.FORMERSID||'';//待办的前一个环节ID
        flowJson.pstatus = todoWorkitemObject.PSTATUS||'';//流程实例的状态 2001 结束 2002 在办
        flowJson.userinfo = todoWorkitemObject.USERINFO||'';//由流程引擎计算的待办人员的userinfo信息
        flowJson.ptlabel = todoWorkitemObject.PTLABEL||'';
        flowJson.ptversion = todoWorkitemObject.PTVERSION||'';
        flowJson.companyid = admin.util.def(todoWorkitemObject.PTCOMPANYID,curUser.companyCode)||''; //流程模板的单位ID
        flowJson.wstatus = todoWorkitemObject.STATUS||'';
        flowJson.ptname = todoWorkitemObject.PT_NAME||'';
        flowJson.statename = todoWorkitemObject.STATE_NAME||'';
        flowJson.todostate = todoWorkitemObject.TODOSTATE||'';
        flowJson.todouser = todoWorkitemObject.TODOUSER||'';
        flowJson.passuser = todoWorkitemObject.PASSUSER||'';
        flowJson.passstate = todoWorkitemObject.PASSSTATE||'';
        flowJson.viewed = todoWorkitemObject.VIEWED||'';
        flowJson.oriuserinfo = todoWorkitemObject.ORIUSERINFO||'';
        flowJson.oriusername = todoWorkitemObject.ORIG_HANDLER_NAME||'';
        flowJson.username = todoWorkitemObject.HANDLER_NAME?todoWorkitemObject.HANDLER_NAME:curUser.userName;
    
        _setJsonPramWithNoProcess();
    }
    
    function _setJsonPramWithNoProcess(){
        flowJson.stateid = admin.util.def(flowJson.stateid, stateJson.sid);
        flowJson.statename = admin.util.def(flowJson.statename, stateJson.name);
        flowJson.ptname = admin.util.def(flowJson.ptname, initResultJson.ptname);
    }
    /**
     * 查询附言信息
     * @returns {String}
     */
    function _engineInitAppertainNew(callback) {
        if (!(flowJson.piid && flowJson.aiid)) return '';
        var engineServletUrl = ms_engine_api + "engine/engineQuery/queryAppertain"; //流程引擎访问的地址
        postJSON(engineServletUrl, flowJson, function (json, o) {
            if (json.errorCode != '0') return;
            var innerHtml = "";
            for (var i = 0, j = json.data.length; i < j; i++) {
                innerHtml += json.data[0].USERNAME + "：" + json.data[0].CONTENT;
            }
            if (innerHtml != '') {
                innerHtml = '附言：<span>' + innerHtml + '</span>'
                callback(innerHtml);
            }
        });
        return '';
    }
    /**
     根据配置的应用接口参数，获取表单元素值
     */
    function _getContextJson(_tempFields) {
        var fields = "";
        if(_tempFields && _tempFields!=""){
            fields = _tempFields;
        }else{
            //应用接口中指定的参数名称列表 ;分隔
            var fields = stateJson.fields;
        }
        if ((fields == null) || (fields == '')) return '{}';
        var arrFld = fields.split(";");
        var result = {};
        for (var i = 0, j = arrFld.length; i < j; i++) {
            var value = admin.util.def(parent.getFieldAttr(arrFld[i]), "");
            if (value != "") {
                if (arrFld[i].substring(0, 4) == "FLD_") {
                    result[arrFld[i].substring(4)] = value;
                }
                result[arrFld[i]] = value;
            }
        }
        if (typeof(parent.engineGetContextJson) == 'function') result = parent.engineGetContextJson(result, fields, stateJson);
        return admin.util.Obj2Str(result);
    }
    
    /**
     * 当路径和人员唯一时 不需要用户选择直接发送
     * @param isreject
     */
    function _sendSubmitNoWind(oTrans,isreject) {
        var xmlJson = {};
        xmlJson.tinfo_to = oTrans.to;
        xmlJson.tinfo_name = oTrans.name;
        xmlJson.rejectrequest = (isreject == "yes" ? "true" : "false");
        // if(SYSCFG.Mobile_SmsSend) xmlJson.msgchannel = "SMS";
        var UserA = {};
        UserA[xmlJson.tinfo_to] = {};
        UserA[xmlJson.tinfo_to].state = {'id': oTrans.to};
        UserA[xmlJson.tinfo_to].user = new Array();
        var TempUser = oTrans.singleUser;
        UserA[xmlJson.tinfo_to].user.push({'value': TempUser.value, 'text': TempUser.text});
        xmlJson.state = UserA;
        var selUserId = TempUser.value;
        var postData = {};
        postData.xmlJson = xmlJson;
    //    if(SYSCFG.Mobile_SmsSend)  postData.txfs = "SMS";//选择的消息发送方式
        postData.flowinfo = admin.util.Obj2Str(flowJson);
        postData.selUserId = selUserId;
        _engineSubmitFlowFunAfter(postData);
    }
    
    /**
     * 发送调用该方法 查询发送人员的代理信息
     * @type {Array}
     */
    var sendJson = null;
    var agentJson = null;
    function _engineSubmitFlowFunAfter(json, callback) {
        var sendFlag = true;
        if (typeof(parent.flow_Action_Before) == 'function') {
            sendFlag = parent.flow_Action_Before(json)
        }
        if (sendFlag != true) {
            parent.layui.admin.error("流程发送前业务端验证不通过，流程发送终止。");
            return;
        }
        //判断是否存在代理情况
        //添加代理功能
        var agentUrl = ms_engine_api + "engine/engineOp?method=getAgentDataByUserIds";
        sendJson = json;
        var jPost = {ids: json.selUserId, module: parent.jFormData.moduleId};
    
        function procResult(rs) {
            if (rs.errorCode != 0) {
                parent.layui.admin.error(rs.errorInfo);
            } else {
                agentJson = rs;
                //个人代理 选择发送代理人还是只是代理人
                var peopleAgent = rs.people;
                if (peopleAgent && peopleAgent.length > 0) {
                    agentWinArray = []
                    for (var i = 0, j = peopleAgent.length; i < j; i++) {
                        var agentMap = peopleAgent[i];
                        //agentSendType  1:直接发送2:弹框选择
                        if (agentMap.agent.agentSendType == 2) {
                            agentWinArray.push(agentMap);
                        }
                    }
                }
                if (agentWinArray.length > 0) {
                    showFlowDialog('路径人员发送', 'showFlowAgentList.html', 'WinEditagent', 900, 400);
                } else {
                    _engineSubmitFlowSendFun(null);
                }
            }
        }
    
        postJSON(agentUrl, jPost, function (json0, o) {
            procResult(json0);
            if(callback)callback();
        });
    
    }
    
    /**
     * 流程发送方法
     * sendJson 全局发送对象 JSP界面或者后台直接拼装传递，完成到发送信息 包含了候选人信息 意见知会等内容
     * gentJson 根据候选人查询的代理配置情况
     * @param json 选择到代理人信息
     * @private
     */
    function _engineSubmitFlowSendFun(selAgentJson){
        if(typeof(parent.fnBeforeEngineFlowSend)=='function')parent.fnBeforeEngineFlowSend()
        var jPara = sendJson.xmlJson;
        var statesubmitrequestJson = {
            "requesttype": "statesubmitrequest",
            "piinfo": {
                "ptlabel":flowJson.ptlabel,
                "ptversion":flowJson.ptversion ,
                "stateid":flowJson.stateid,
                "aiid":flowJson.aiid,
                "userinfo":flowJson.userinfo,
                "piid":flowJson.piid ,
                "wiid":flowJson.wiid,
                "formersid":flowJson.formersid,
                "username":flowJson.username?flowJson.username:curUser.userName ,
                "msgchannel":jPara.msgchannel,
                "pdeadline":"",
                "maindept":"",
                "companyid":flowJson.companyid,
                "sendtype":PAGEINFO.isMobile?"app":"pc"
            },
            "tinfo":{
                "to":jPara.tinfo_to,
                "name":jPara.tinfo_name,
                "statetype":"",
                "reject":jPara.rejectrequest
            },
            "nextstates": [
    
            ],
            "msginfo":{
                "opinion":sendJson.opinion,
                "appertain":sendJson.appertain
            },
            //传递到后台到对象值
            "context":{
                "params":{}
            }
        }
        /**
         * 判断当前环节到知会内容 进行解析处理 主要针对表单域的配置
         */
        //判断是否存在知会配置结果
        // if(stateJson.stateNotify && stateJson.stateNotify.notifyCondition && stateJson.stateNotify.notifyCondition!="" ){
        //     var notifyConditions = stateJson.stateNotify.notifyCondition;
        //     //遍历知会配置结果，判断是否存在表单域配置
        //     var tempArray = notifyConditions.split("@");
        //     var tempFormFields = "";
        //     for(var i= 0,j=tempArray==null?0:tempArray.length;i<j;i++){
        //         var arr = tempArray[i].split("~");
        //         if(arr.length <= 6){
        //             //GAP平台修改为6个配置内容
        //             if(arr[2]=="0"){
        //                 //表单域配置
        //                 tempFormFields += arr[4]+";"
        //             }
        //         }else if(arr.length <= 8){
        //             //历史配置为8个配置内容
        //             if(arr[4] =="0"){
        //                 //表单域配置
        //                 tempFormFields += arr[6]+";"
        //             }
        //         }
        //     }
        //     if(tempFormFields!=""){
        //         //存在表单域配置
        //         statesubmitrequestJson.context.params = admin.util.parseJSON(_getContextJson(tempFormFields));
        //     }
    
        // }
        /**
         *判断全局默认的消息通道是否有值，有值的话添加
         * */
        // if(SYSCFG.Flow_DefaultMsgChannel && SYSCFG.Flow_DefaultMsgChannel!=""){
        //     statesubmitrequestJson.piinfo.msgchannel = statesubmitrequestJson.piinfo.msgchannel +","+SYSCFG.Flow_DefaultMsgChannel;
        // }
    
        /**
         * 获取到待办的缓急程度
         * 通过父界面的实现获取
         */
        // var gradeObj = null;
        // if (typeof (parent.funFlowEngineGetGrade) == "function") {
        //     gradeObj = parent.funFlowEngineGetGrade();
        // }
    
        // if(null != gradeObj && gradeObj !=""){
        //     //流程实例的待办时限和缓急程度
        //     statesubmitrequestJson.piinfo.pdeadline = gradeObj.pDeadLine;
        //     statesubmitrequestJson.piinfo.pgradename = gradeObj.pGradeName;
        // }
    
    
        //领导代理
        var majorAgent = agentJson.major;//[{'key':'','agent':''}]
        // //个人代理
        var peopleAgent = agentJson.people;//[{'key':'','agent':''}]
        // //个人代理情况
        var selPeopleAgent = selAgentJson;//{'key':'','key2':''}
    
        //兼容新的数据格式(EngineUserSelect返回的格式[数组])
        var arrState = [];
        if (admin.util.isArray(jPara.state)) {
            arrState = jPara.state;
        } else {
            for (var s in jPara.state) arrState.push(jPara.state[s]);
        }
        for (var i = 0; i < arrState.length; i++) {
            var obj = arrState[i];
            var oState = {};
            oState.sid = obj.state.id ;
            oState.execType = obj.state.execType;
            // if (null != gradeObj && gradeObj != "") {
            //     oState.grade = gradeObj.grade;
            //     oState.gradename = gradeObj.gradeName;
            //     oState.wdeadline = gradeObj.wDeadLine;
            // } else {
            oState.grade = 0;
            oState.gradename = "";
            oState.wdeadline = "";
            // }
            oState.users = new Array();
            for (var i1 = 0, j1 = obj.user.length; i1 < j1; i1++) {
                var oU = {};
                oU.value = obj.user[i1].value;
                oU.text = obj.user[i1].text.split("/")[0];
                //添加领导代理
                for (var m = 0, n = majorAgent.length; m < n; m++) {
                    var map = majorAgent[m];
                    if (map.key == obj.user[i1].value) {
                        oU.delegationinfo =  map.agent.agentUserId;
                        oU.delegationtext = map.agent.agentUserName;
                        oU.delegationtype = 3002;
                    }
                }
                //添加个人代理
                for (var o = 0, p = peopleAgent.length; o < p; o++) {
                    var map = peopleAgent[o];
                    if (map.key == obj.user[i1].value) {
                        //不是弹窗选择的
                        if (selPeopleAgent == null || selPeopleAgent == undefined || selPeopleAgent == 'undefined' || !selPeopleAgent || selPeopleAgent[map.key] == null) {
                            //==2 为仅待办 不等于2 则都添加
                            //仅待办 则判断一下当前处理环节是否为待办
                            if(map.agent.agentText && map.agent.agentText =="2"){
                                if(oState.execType=="4001"){
                                    oU.delegationinfo =  map.agent.agentUserId;
                                    oU.delegationtext = map.agent.agentUserName;
                                    oU.delegationtype = 3001;
                                }
                            }else{
                                oU.delegationinfo =  map.agent.agentUserId;
                                oU.delegationtext = map.agent.agentUserName;
                                oU.delegationtype = 3001;
                            }
                        } else {
                            var selType = selPeopleAgent[map.key];
                            if (selType == 'agent') {
                                //==2 为仅待办 不等于2 则都添加
                                //仅待办 则判断一下当前处理环节是否为待办
                                if(map.agent.agentText && map.agent.agentText =="2"){
                                    if(oState.execType=="4001"){
                                        oU.delegationinfo =  map.agent.agentUserId;
                                        oU.delegationtext = map.agent.agentUserName;
                                        oU.delegationtype = 3001;
                                    }
                                }else{
                                    oU.delegationinfo =  map.agent.agentUserId;
                                    oU.delegationtext = map.agent.agentUserName;
                                    oU.delegationtype = 3001;
                                }
                            }
                        }
                    }
                }
                oState.users.push(oU);
            }
            statesubmitrequestJson.nextstates.push(oState);
        }
    
        var postData = {};
        postData.requesttype = "statesubmitrequest";//请求类型
        postData.requestmsg  = admin.util.Obj2Str(statesubmitrequestJson);//流程流转核心对象
        // top.showLoading('正在发送...');
        postJSON(engineServletUrlCore, postData, function (json, o) {
            // top.showLoading(false);
            if (json.errorCode == '0') {
                if (flowEngine.todoBusinessType) {
                    if (json.todo) {
                        json.todo += ";" + flowEngine.todoBusinessType;
                    } else {
                        json.todo = flowEngine.todoBusinessType;
                    }
                }
                json.winType = true;
                json.sendJson = sendJson;
                if (typeof(_flowEngineOperateAfterInnerFun) == 'function') {
                    _flowEngineOperateAfterInnerFun(json)
                };
            }else{
                parent.layui.admin.error(json.errorInfo);
            }
        });
    
    
    }

    /**
     * 检查意见内容是否正确
     * @param oInputObj
     * @returns {boolean}
     */
    function checkOpinion(oInputObj) {
        var obj = oInputObj;
        var txt = "";
        if (typeof(oInputObj) == 'object') {
            txt = oInputObj.value;
        } else {
            parent.layui.admin.alert("非意见对象");
            return;
        }
        txt = txt.trim();
        if (txt == '') {
            parent.layui.admin.alert('请填入意见信息');
            try {
                obj.focus()
            } catch (e) {
            }
            ;
            return false;
        }
        re = /[ ,.,\,,\;,\\,\/,、,@,\!,#,	,\·,\n,\r,\……,\￥,\@,\#,\！,\~,\（,\）,\',\{,\},\$,\%,\^,\&,\*,(,),~,`,<,>,:,\",?,|,\[,\],\+,\-,0,1,2,3,4,5,6,7,8,9,\=,\《,\》,_,\——,\，,\。,\；,\‘,\【,\】,\？]/g;
        if (txt.replace(re, '') == '') {
            parent.layui.admin.alert('请勿用特殊字符做为意见，请填写正确意见');
            try {
                obj.focus()
            } catch (e) {
            }
            ;
            return false;
        }
        return true;
    }

    //在意见框内光标处插入文本
    var start, end;
    function addTextAtCursorPos(txt) {
        var fldDst = flowEngine.opinionAreaObj;
        var textLength = fldDst.value.length;
        if (start == undefined) start = textLength;
        if (end == undefined) end = textLength;
        var pre = fldDst.value.substr(0, start);
        var post = fldDst.value.substr(end);
        fldDst.value = pre + txt + post;

        start = start + txt.length;
        end = end + txt.length;

        //移动光标到特定位置
        if (fldDst.createTextRange) {
            var r = fldDst.createTextRange();
            r.moveStart("character", start); //前端向右移
            r.collapse(true); //光标偏向选择范围结尾处
            r.select();
        } else {
            fldDst.setSelectionRange(start, start);
            fldDst.focus();
        }
    }
    /**
     * 鼠标或者键盘输入后确认光标位置
     * @param textBox
     */
    function saveCursorPos(textBoxObj) {
        if (typeof(textBoxObj.selectionStart) == "number") {
            //如果浏览器是Firefox(1.5)
            start = textBoxObj.selectionStart;
            end = textBoxObj.selectionEnd;
        } else if (document.selection) {
            //下面是IE(6.0)的方法，需要计算上'\n'
            var range = document.selection.createRange();
            if (range.parentElement().id == textBoxObj.id) {
                //创建文本框范围对象
                var range_all = document.body.createTextRange();
                range_all.moveToElementText(textBoxObj);
                //两个range，一个是已经选择的text(range)，一个是整个textarea(range_all)
                //range_all.compareEndPoints()比较两个端点，如果range_all比range更往左(further to the left)，则
                //返回小于0的值，则range_all往右移一点，直到两个range的start相同。
                for (start = 0; range_all.compareEndPoints("StartToStart", range) < 0; start++)
                    range_all.moveStart('character', 1);
                // get number of line breaks from textarea start to selection start and add them to start
                // 计算一下\n
                for (var i = 0; i <= start; i++) {
                    if (textBoxObj.value.charAt(i) == '\n')
                        start++;
                }
                //创建文本框范围对象
                var range_all = document.body.createTextRange();
                range_all.moveToElementText(textBoxObj);
                //返回小于0的值，则range_all往右移一点，直到两个range的end相同。
                for (end = 0; range_all.compareEndPoints('StartToEnd', range) < 0; end++)
                    range_all.moveStart('character', 1);
                // 计算一下\n
                for (var i = 0; i <= end; i++) {
                    if (textBoxObj.value.charAt(i) == '\n')
                        end++;
                }
            }
        }
    }

    function TransAndUser_FindItem(sTransTo,sTransReject,sTransType){
        sTransType=admin.util.def(sTransType,'');
        var bReject = admin.util.def(sTransReject,false);
        for (var i=0;i<TransAndUser.length;i++){
            var item=TransAndUser[i];
            if ((item.to==sTransTo) && (item.isReject==bReject)){
                if (sTransType=='') return item;
                if (sTransType==item.transType) return item;
            }
        }
        return null;
    }
    //保存发送路径
    //sTransType类型: send:发送   reject:退回  sendOther:转办
    function TransAndUser_PushItem(json,sTransType){
        $.each(json,function(idx,item){
            var oTran = TransAndUser_FindItem( item.to, item.reject, sTransType );
            if (oTran!=null) return;
            item.isReject = admin.util.def(item.reject,false);
            item.transType= sTransType;
            item.idx=TransAndUser.length;
            item.toNode = admin.util.def(item.toNode,"");
            item.data = item.candidates;
            TransAndUser.push(item);
            TransAndUser_CheckUser(item);
        });
    }
    //检测路径人员是否单用户
    function TransAndUser_CheckUser(item){
        if ((item.data||[]).length==0) return;
        var singleUser=null;
        var userCount=0;
        function checkSingle(arr){
            if (userCount > 1) return userCount;
            for (var i=0; i<arr.length; i++){
                if (arr[i].nodeType == "org_user"){
                    singleUser=arr[i];
                    userCount++;
                }else{
                    if ((arr[i].children||[]).length>0) checkSingle(arr[i].children);
                }
                if (userCount > 1) return userCount;
            }
        }
        initJsonArrTxtVal(item.data);
        checkSingle(item.data);
        if (userCount==1){
            item.isSingleUser = true;
            item.singleUser = singleUser;
        }else{
            item.isSingleUser = false;
            item.singleUser = null;
        }
    }


    //处理 json 中的 Text 和 Value 属性, 反之安全测试软件傻傻分不清楚
    function initJsonArrTxtVal(arr){
        $.each(arr,function(idx,item){
            if (typeof(item.value)!='undefined') { item.itemVal = item.value; }
            if (typeof(item.text)!='undefined') { item.itemTxt = item.text; }
            if (admin.util.isArray(item.children)) initJsonArrTxtVal(item.children);
        });
    }


    //弹出对话框
    function showFlowDialog(sTitle, sURL, sID, iWidth, iHeight, bMax,data) {
        parent.layui.admin.open({
            id:sID,
            type: 1,
            title: sTitle,
            data:data,
            scrollbar: false,
            area: [iWidth+'px',iHeight+'px'],
            url: '/components/common/flowEngine/'+sURL,
            success: function (layero, dIndex) {
              

            }
        });
    }
    /**
     * 调用该方法控制意见框的显示和默认勾选情况
     * 配置的IsMsgSenderEnable是否发送消息为1
     * 配置的RegisteredMessageChannel 消息通道中包含界面展现的对象
     * 读取环节配置是否默认勾选
     * @param engineConfigJson
     * @param stateInfoJson
     */
    flowEngine.showMsgNotifyTypeAndCheckStatus = function(){
        var stateInfoJson = parent.frameEngine.getStateJson();
        var engineConfigJson  = parent.frameEngine.getEngineConfigJson();
        //流程引擎参数配置存在
        //配置的IsMsgSenderEnable是否发送消息为1
        //配置的RegisteredMessageChannel 消息通道中包含界面展现的对象
        //读取环节配置是否默认勾选
        if(engineConfigJson && engineConfigJson.IsMsgSenderEnable && engineConfigJson.IsMsgSenderEnable =='1'){
            if(engineConfigJson.RegisteredMessageChannel && engineConfigJson.RegisteredMessageChannel!=""){
                var documentIdArray = engineConfigJson.RegisteredMessageChannel.split(",");
                for(var i= 0,j=documentIdArray.length;i<j;i++){
                    try{
                        parent.$("#tr_"+documentIdArray[i]+"").show();
                    }catch(e){}
                }
                if(stateInfoJson && stateInfoJson.checkedMsg && stateInfoJson.checkedMsg !=''){
                    var idArray  = stateInfoJson.checkedMsg.split(";");
                    for(var i= 0,j=idArray.length;i<j;i++){
                        try{
                            parent.$("#"+idArray[i]+"").attr('checked','true');
                        }catch(e){}
                    }
                }
            }
        }

        //提供调用外部接口 根据返回内容 显示和是否默认勾选
        if(typeof (parent.flow_Action_Msg_Init) == "function"){
            try{
                parent.flow_Action_Msg_Init(function(arr){
                    if(admin.util.isArray(arr)){
                        for(var i= 0,j=arr.length;i<j;i++){
                            var type = admin.util.def(arr[i].type,'');
                            var check = admin.util.def(arr[i].check,false);
                            var show = admin.util.def(arr[i].show,false);
                            if(type!=""&&show){
                                parent.$("#tr_"+type+"").show();
                                parent.$("#"+type+"").attr('checked','true');
                            }else{
                                parent.$("#tr_"+type+"").hide();
                            }
                        }
                    }
                })
            }catch(e){}
        }
    }

    /**
     * 流程引擎发送等操作后续处理，流程引擎进行一些特殊处理
     * 该处理结束后，再调用业务端端后续方法
     */
    function _flowEngineOperateAfterInnerFun(json) {
        if(json && json.errorCode!="0"){
            parent.layui.admin.error("流程引擎处理失败："+json.errorInfo);
            return;
        }
        //调用业务端后续函数
        if (typeof (parent.flow_Action_After) == "function") {
            try {parent.flow_Action_After(json);} catch (e) {}
        }
    }


    var leaderJsonObj = null;
    function _flowSetOpinionUserInfo(value){
        if(leaderJsonObj==null){
            var engineConfigJson  = parent.frameEngine.getEngineConfigJson();
            if(engineConfigJson && engineConfigJson.LeaderJsonList && engineConfigJson.LeaderJsonList.length>0){
                leaderJsonObj = {};
                for(var i= 0,j=engineConfigJson.LeaderJsonList.length;i<j;i++){
                    leaderJsonObj[engineConfigJson.LeaderJsonList[i].id] =  engineConfigJson.LeaderJsonList[i].shortName;
                }
            }
        }
        if(value && value.indexOf("/")!=-1){
            var id = value.split("/")[0];
            var name = value.split("/")[1];
            if(leaderJsonObj && leaderJsonObj[id]){
                return leaderJsonObj[id];
            }else{
                return  name;
            }
        }
        return value;
    }

    /*****************************************flowEngine内部使用函数end************************************************/



    /** 
     * flowEngine工具类
     */
    flowEngine.util = {
        
    };


  

    exports('flowEngine', flowEngine);
});
