/** EasyWeb spa v3.1.4 date:2019-08-05 License By http://easyweb.vip */

layui.define(['jquery','signUtils','sm','configExtend'], function (exports) {
    var $ = layui.jquery;
    var bMs = true;//是否为微服务
    var signUtils = layui.signUtils;
    var SM = layui.sm;
    var configExtend = layui.configExtend;
    // 编码表
    var encodeTable = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '+', '/'];
    var config = {
        contextPath:'/',//前端上下文
        bMs:bMs,//是否为微服务，供系统调用
        version: '313',  // 版本号，模块js和页面加版本号防止缓存
        isolationVersion: '', // 隔离版本
        base_server: bMs?'http://127.0.0.1:19900/':'/',//上下文地址，生产环境下微服务模式需启用置方向代理 '/csp/'
        ms_auth_api: bMs?'api-auth/':'',//认证中心微服务
        ms_user_api: bMs?'api-user/':'',//用户微服务
        ms_admin_api:bMs?'csp-admin/':'',//admin微服务
        ms_engine_api:bMs?'api-engine/':'',//流程引擎微服务
        ms_generator_api:bMs?'api-generator/':'',//代码生成微服务
        ms_file_api:bMs?'api-file/':'',//文件中心微服务
        ms_mobile_api:bMs?'api-mobile/':'',//移动端微服务
        ms_Interface_api:bMs?'api-integration/':'',//Api服务中心微服务
		ms_external_api:bMs?'api-externalService/':'',//外部服务微服务
		ms_kg_api:bMs?'api-kg/':'',//知识图谱微服务
        tableName: 'csp_portal',  // 存储表名
        ci:'webApp',
        cs:'b4b290b0e51eb068b7a7401f054db652',
        showSettings:true, // 是否开启右上角配置功能
        pageTabs: false,   // 是否开启多标签
        openTabCtxMenu: true,   // 是否开启Tab右键菜单
        maxTabNum: 20,  // 最多打开多少个tab
        viewPath: 'components', // 视图位置
        viewSuffix: '.html',  // 视图后缀
        defaultTheme: 'theme-admin',  // 默认主题
        defaultLayout: 'side', // 默认布局
        reqPutToPost: true,  // req请求put方法变成post
        cacheTab: true,  // 是否记忆Tab
        stripScript:false,//是否开启数据脚本过滤
        specialChar:"[`~!@#$^&*()=|{}':;',\\[\\].<>/?~！@#￥……&*（）——|{}【】‘；：”“'。，、？]",//特殊字符，配合xss脚本过滤
        appName:"统一应用开发平台",//系统名称。业务系统可自定义。
        appBootName:"Copyright ©2019 Powered By 统一应用开发平台",//系统底部描述。业务系统可自定义。
        appVersion:"Version 2.1.6",//系统版本号。业务系统可自定义。
        isEnableInputSpace:false,//是否允许input输入空格
		appIsSecurityModel:true,//应用管理是否开启安全模式
		isEnableBodyEncrypt:false,//是否开启application/json请求body加密
		isEnableResponseSign:false,//是否开启响应摘要解析
        isEnableBase64:false,//是否使用base64加密client
        isEnableUserSelectRoleRadio:true,//是否开启用户页面选择角色只能单选
        isEnableInternalRoleOperation: false,//角色管理-是否开启内置角色操作权限
        isEnablePermissionJiLian:false,//是否开启角色权限级联分配
		isHideChaPwd : false,//是否开启首页修改密码标签,默认false开启
		isEnableSelLogin: true,//是否开启切换账号提示框，默认
		isEnableSecurityPassword: true,//是否安全模式输入密码,默认true开启
        noRepeatExcList: ['/iscLogin'],//签名白名单，配置url请求头部Authorization调用getBasicAuthHeader的方式
        app_client_id: '20002', //isc系统中isc_application表client_id字段值 （iscAuthType为1必填）
        //----------ISC集成配置------
        // 公钥前半段,对应sm2PublicKey(与isEnableBlur开关配套，isEnableBlur开启配置混淆秘钥，关闭配置明文私钥)
        pubKi: "DAEFGHHJHIILKKKJLQNLOOPQPPRTRRSTUTVUWYWYXUYaZYaYbhcaeceefjglihifklknllnkolpopoqorutstvu0wtxzyyy1cZdacbecefegfdfkghglhiigihiijljpki",
        // pubKey: "04EF46D28BDE3F34CCF5052191B378C0E63AAC216C59AFD6AA2BE5B8E8EBC3F9B",
        // 私钥前半段，对应sm2PrivateKeyB(与isEnableBlur开关配套，isEnableBlur开启配置混淆秘钥，关闭配置明文私钥)
        priKi: "GCHDFGJJKFIIJOKKLNPNNPOSPMTOUQVRWRUUYWZZaWYbZcaaeZcfdbefigglhjik",
        // priKey: "bb4fa3835d570abba3dfb663a614d855",
        isEnableBlur:true,// 是否启用秘钥混淆
        isEnableDev:false,// 是否开启开发模式，开启则可以分配系统角色
        constantRoutes:[
            {
                hidden: true,
                id: "const_router_01",
                resName: "我的消息",
                url: "#/personal/userMsg"
            },{
                hidden: true,
                id: "const_router_02",
                resName: "个人信息",
                url: "#/personal/userInfo"
            }
        ],//静态路由
        //----------ISC集成配置end------
        //获取ISC登录页跳转地址
        // getIscServerLoginUrl:function(){
        // 	//isc集成认证模式0-默认票据模式（跳转isc登录页） 1-Oauth2模式(跳转isc登录页) 2-自定义登录页模式
        // 	//内网oauth2模式
        // 	if(config.getNetType() == 0 && config.iscAuthType == 1){
        // 		return config.iscServerUrl + 'isc_sso/oauth2.0/authorize?response_type=token&client_id='+config.app_client_id+'&redirect_uri='+config.redirect_uri + "&state=7308cad2-aeae-4959-8e9d-df2f6a0b111f";
        // 	}
        // 	//内网票据模式
        // 	else if(config.getNetType() == 0 && config.iscAuthType == 0){
        // 		return config.iscServerUrl + 'isc_sso/login?service='+ config.redirect_uri;// 统一认证地址
        // 	}
        // 	//外网sgid-Oauth2模式(跳转isc登录页),这里的sgid-ssoj巨坑，与isc文档sgid_sso不一样
        // 	else if (config.getNetType() == 1 && config.iscAuthType == 1){
        //         return config.iscServerUrl + 'sgid-sso/oauth2.0/authorize?response_type=token&client_id='+config.app_client_id+'&redirect_uri='+config.redirect_uri + "&state=7308cad2-aeae-4959-8e9d-df2f6a0b444f";
        //     }
        // 	//自定义登录页
        // 	else{
        // 		return config.contextPath+config.getLoginPage();
        // 	}
        // },
        //获取ISC退出页跳转地址；updateTime:2022/08/05 摈弃掉无意义的getIscServerLoginUrl()
        getIscServerLogoutUrl:function(){
            //isc集成认证模式0-默认票据模式（跳转isc登录页） 1-Oauth2模式(跳转isc登录页) 2-自定义登录页模式
            //oauth2模式
            if(config.getNetType() == 0 && config.iscAuthType == 1){
                var loginUrl = config.iscServerUrl + 'oauth2.0/authorize?response_type=token&client_id='+config.app_client_id+'&redirect_uri='+config.redirect_uri + "&state=7308cad2-aeae-4959-8e9d-df2f6a0b111f";
                return config.iscServerUrl + 'logout?service=' + loginUrl;
            }
            //票据模式
            else if(config.getNetType() == 0 && config.iscAuthType == 0){
                //退出跳转原来登陆地址，间接清空了isc的登陆token；
                var loginUrl = config.iscServerUrl + 'login?service='+ config.redirect_uri;// 统一认证地址
                return config.iscServerUrl + 'logout?service=' + loginUrl;
            }
            //外网sgid-Oauth2模式(跳转isc登录页)，isc会自动实现会话注销
            else if (config.getNetType() == 1 && config.iscAuthType == 1){
                var loginUrl = config.iscServerUrl + 'oauth2.0/authorize?response_type=token&client_id='+config.app_client_id+'&redirect_uri='+config.redirect_uri + "&state=7308cad2-aeae-4959-8e9d-df2f6a0b444f";
                //原来是：config.iscServerUrl + 'sgid-sso/logout?service='+ config.redirect_uri + '?reset=1'; reset含义待确定；
                return config.iscServerUrl + 'logout?service='+ loginUrl;
            }
            //自定义登录页
            else{
                return config.contextPath+config.getLoginPage();
            }
        },
        //当前内外网类型 0：内网 1：外网
        getNetType: function(){
            if (config.netType == null || config.netType == undefined || config.netType == 0){
                return 0;
            }
            return 1;
        },
        getOrign: function(){
            var ref = '';
            if (document.referrer.length > 0) {
                ref = document.referrer;
            }
            try {
                if (ref.length == 0 && opener.location.href.length > 0) {
                    ref = opener.location.href;
                }
            } catch (e) {}
            return ref;
        },
        //获取登录页
        getLoginPage:function(){
            var cacheSetting = layui.data(config.tableName);
            var loginPage = 'login.html';
            if (cacheSetting && cacheSetting.loginPage) {
                loginPage = cacheSetting.loginPage;
            }
            return loginPage;
        },
        //保存登录页
        putLoginPage: function (loginPageType) {
            var loginPage = 'login'+(loginPageType?loginPageType:'')+'.html';
            layui.data(config.tableName, {
                key: 'loginPage',
                value: loginPage
            });
        },
        //获取布局
        getLayout:function(){
            var layoutType = config.defaultLayout;
            var cacheSetting = layui.data(config.tableName);
            if (cacheSetting && cacheSetting.layoutType) {
                layoutType = cacheSetting.layoutType;
            }
            return layoutType;
        },
         //获取当前主题
         getTheme:function(){
            var theme = config.defaultTheme;
            var cacheSetting = layui.data(config.tableName);
            if (cacheSetting && cacheSetting.theme) {
                theme = cacheSetting.theme;
            }
            return theme;
        },
        //保存当前主题
        putTheme:function(theme){
            layui.data(config.tableName, {
                key: 'theme',
                value: theme
            });
        },
        //保存模式切换状态
        putChangeMode:function(modeChange){
            layui.data(config.tableName, {
                key: 'modeChange',
                value: modeChange
            });
        },
        //是否模式切换（包括布局或者多标签,1:代表切换；0：代表未切换）
        getChangeMode:function(){
            var cacheSetting = layui.data(config.tableName);
            var modeChange = 0;
            if (cacheSetting && cacheSetting.modeChange) {
                modeChange = cacheSetting.modeChange;
            }
            return modeChange;
        },
        //保存资源
        putResource:function(resource){
            layui.data(config.tableName, {
                key: 'resource',
                value: resource
            });
        },
        //获取资源
        getResource:function(){
            var cacheSetting = layui.data(config.tableName);
            var resource = [];
            if (cacheSetting && cacheSetting.resource) {
                resource = cacheSetting.resource;
            }
            return resource;
        },
        //缓存布局
        putLayout:function(layoutType){
            layui.data(config.tableName, {
                key: 'layoutType',
                value: layoutType
            });
        },
        // 获取缓存的publicKey
        getPublicKey: function () {
            var cacheData = layui.data(config.tableName);
            if (cacheData) {
                return cacheData.pubKi;
            }
        },
        // 缓存publicKey
        putPublicKey: function (publicKey) {
            layui.data(config.tableName, {
                key: 'pubKi',
                value: publicKey
            });
        },
        // 获取缓存的privateKey
        getPrivateKey: function () {
            var cacheData = layui.data(config.tableName);
            if (cacheData) {
                return cacheData.priKi;
            }
        },
        // 缓存PrivateKey
        putPrivateKey: function (privateKey) {
            layui.data(config.tableName, {
                key: 'priKi',
                value: privateKey
            });
        },

        //设置cookie (本项目cookie仅应用于判断浏览器是否关闭，利用cookie不设置生命周期，随浏览器关闭而销毁)
        setCookie:function(name, value, seconds) {
            seconds = seconds || 0;   //seconds有值就直接赋值，没有为0
            var expires = "";
            if (seconds != 0 ) {     //设置cookie生存时间
                var date = new Date();
                date.setTime(date.getTime()+(seconds*1000));
                expires = "; expires="+date.toGMTString();
            }
            document.cookie = name+"="+escape(value)+expires+"; path=/";   //转码并赋值
        },
        //取得cookie
        getCookie:function(name) {
            var nameEQ = name + "=";
            var ca = document.cookie.split(';');    //把cookie分割成组
            for(var i=0;i < ca.length;i++) {
                var c = ca[i];                      //取得字符串
                while (c.charAt(0)==' ') {          //判断一下字符串有没有前导空格
                    c = c.substring(1,c.length);      //有的话，从第二位开始取
                }
                if (c.indexOf(nameEQ) == 0) {       //如果含有我们要的name
                    return unescape(c.substring(nameEQ.length,c.length));    //解码并截取我们要值
                }
            }
            return false;
        },
        // 获取缓存的token
        getToken: function () {
            var cacheData = layui.data(config.tableName);
            if (cacheData) {
                return cacheData.token;
            }
        },
        // 清除token
        removeToken: function () {
            layui.data(config.tableName, {
                key: 'token',
                remove: true
            });
        },
        // 缓存token
        putToken: function (token) {
            layui.data(config.tableName, {
                key: 'token',
                value: token
            });
        },
		//缓存数据
        putLocalStorage: function(key, value){
            layui.data(config.tableName, {
                key: key,
                value: value
            });
        },
		//获取缓存数据
		getLocalStorage: function(key){
            var cacheData = layui.data(config.tableName);
            if (cacheData) {
                return cacheData[key];
            }
        },

        //判断token是否有效
        isEffectiveToken:function(){
            var isEffective = false;
            try {
                var token = config.getToken();
                if(token&&token.expires_in){
                    isEffective = (new Date().getTime() - token.token_createTime)/1000 < token.expires_in-5;
                }
            } catch (e) {}

            return isEffective;
        },
        //token过期处理
        delTokenTimeout:function(param,callback){
                var token = config.getToken();
                try {
                layui.jquery.ajax({
                    url: config.base_server+config.ms_auth_api+'oauth/user/refresh_token',
                    xhrFields: {
                        withCredentials: true
                    },
                    asyn:false,
                    data: {refresh_token:token.refresh_token},
                    type: 'POST',
                    dataType: 'JSON',
                    crossDomain: true == !(document.all),
                    beforeSend: function (xhr) {
                        //var loginHeaders = SM.SG_sm2Encrypt(config.ci + ":" + config.cs,config.getPublicKey());
                        //xhr.setRequestHeader('Authorization', 'Basic ' +  loginHeaders);
                        // xhr.setRequestHeader('Authorization', config.getBasicAuthHeader());
                        // //获取签名头部
                        // var headers = signUtils.geSignHeadersByClient(config.ci, config.cs,{data: {refresh_token:token.refresh_token}});
                        // for (var i = 0; i < headers.length; i++) {
                        //     xhr.setRequestHeader(headers[i].name, headers[i].value);
                        // }
                    },
                    success: function (res) {
                        //刷新token成功后取消请求阻塞
                        config.putReqStatus(false)
                        // res.data.expires_in = 60;
                        res.data.token_createTime = new Date().getTime();
                        config.putToken(res.data);
                        var headers =  config.doGetAjaxHeaders(param);
                        callback(headers);
                    },
                    error:function(xhr,state,errorThrown){
                        config.putReqStatus(false)
                        var errmsg = '刷新token失败';
                        if(xhr.responseJSON){
                            errmsg = xhr.responseJSON.msg;
                        }
                        layer.msg(errmsg, {icon: 2, time: 1500}, function () {
                            config.jumpToLoginPage();
                        });
                    }
                })
            } catch (error) {
                layer.msg('刷新token失败', {icon: 2, time: 1500}, function () {
                    config.jumpToLoginPage();
                });
            }

        },
        //跳转登录页(iscLogout是否调用isc注销地址)
        jumpToLoginPage:function(isDelay){
            config.removeToken();
            //退出时删除req_await
            config.removeTempData('req_await');
            config.removeTempData('indexTabs');
            //延迟退出，系统显示提示信息
            if(isDelay){
              setTimeout(function(){
                location.replace(config.isEnableIsc?config.getIscServerLogoutUrl():config.contextPath+config.getLoginPage());
              },1500)
            }else{
            	location.replace(config.isEnableIsc?config.getIscServerLogoutUrl():config.contextPath+config.getLoginPage());
            }
        },
        // 缓存最后请求时间
        putLastReqTime: function (lastReqTime) {
            config.putTempData('lastReqTime',lastReqTime);
        },
        // 获取最后请求时间
        getLastReqTime: function () {
            return config.getTempData('lastReqTime');
        },

        /* 缓存临时数据 仅config内部调用*/
        putTempData: function (key, value) {
            var tableName = config.tableName + '_tempData';
            if (value != undefined && value != null) {
                layui.sessionData(tableName, {key: key, value: value});
            } else {
                layui.sessionData(tableName, {key: key, remove: true});
            }
        },
        /* 获取缓存临时数据 仅config内部调用*/
        getTempData: function (key) {
            var tableName = config.tableName + '_tempData';
            var tempData = layui.sessionData(tableName);
            if (tempData) {
                return tempData[key];
            } else {
                return false;
            }
        },
        removeTempData:function(sKey){
            var tableName = config.tableName + '_tempData';
            layui.sessionData(tableName, {
                key: sKey,
                remove: true
            });
        },
        // 当前登录的用户
        getUser: function () {
            //缓存存在的是uname、uName,为了不影响业务这里取出的时候转换成username、userName
            var cacheData = layui.data(config.tableName);
            if (cacheData) {
                if (cacheData.login_user){
                    cacheData.login_user.userName = cacheData.login_user.uName;
                    cacheData.login_user.username = cacheData.login_user.uname;
                }
                return cacheData.login_user;
            }
        },
        // 缓存user
        putUser: function (user) {
            //缓存不能存在userName、username字段，这里放入的时候转换成uName、uname
            user.uName = user.userName;
            user.uname = user.username;
            delete user.userName;
            delete user.username;
            layui.data(config.tableName, {
                key: 'login_user',
                value: user
            });
        },
        // 获取用户所有权限
        getUserAuths: function () {
            var auths = [];
            var permissions = config.getUser().permissions;
            if(permissions&&permissions.length>0){
                for (var i = 0; i < permissions.length; i++) {
                    auths.push(permissions[i]);
                }
            }
            return auths;
        },
        // 缓存请求阻塞状态
        putReqStatus: function (reqAwait) {
            config.putTempData('req_await',reqAwait);
        },
        // 获取请求阻塞状态
        getReqStatus: function () {
            return config.getTempData('req_await') || false;
        },
        //获取登陆所需认证Header
        getBasicAuthHeader:function(){
        	var plaintext = config.ci + ":" + config.cs;
        	var result = "";
        	//开启base64加密
        	if(config.isEnableBase64){
        		result = 'Basic ' + window.btoa(plaintext);
        	}
        	//默认sm2加密
        	else{
        	    //规避获取公钥请求时需要使用公钥问题,不进行空判断；
        		var publicKey = config.getPublicKey();
        		// if(null == publicKey || '' == publicKey){
        		// 	layer.msg('获取Header失败,公钥为空！',{icon: 2});
                //     return null;
        		// }
        		result = 'Basic ' + SM.SG_sm2Encrypt(plaintext,publicKey);
        	}
        	return result;
        },
        // ajax请求的header（对象形式）
        /**
         * param 为请求体，包括
         * 格式如下：
         * { "url" :"" ,"data": {} }
         */
        getAjaxHeadersJo: function (param) {
            var jo = {};
            config.getAjaxHeaders(param,function(headers){
                for(var i=0;i<headers.length;i++){
                    jo[headers[i].name] = headers[i].value;
                }
                return jo;
            });
            return jo;
        },

        // ajax请求的header（数组形式）
        /**
         * param 为请求体，包括
         * 格式如下：
         * { "url" :"" ,"data": {} }
         */
        getAjaxHeaders: function (param,callback) {
            var headers = [];
            if(!config.isEffectiveToken()){
                config.delTokenTimeout(param,callback);
            }else{
                headers =  config.doGetAjaxHeaders(param);
                callback(headers);
            }
        },

        doGetAjaxHeaders:function(param){
            var headers = [];
            var token = config.getToken();
            if (token) {
                var publicKey = config.getPublicKey();
                headers = signUtils.geSignHeadersByToken(token,param);
                headers.push({
                  name: 'Authorization',
                  value: 'Bearer ' + token.access_token
                });
            }
            return headers;
        },
        //过滤请求回来的数据中包含的脚本
        fnStripScript:function(obj){
            var reg = new RegExp(config.specialChar,'ig')
            try {
                if(typeof(obj)=='string'){
                    try {
                        obj = obj.replaceAll(reg,'');
                        // obj = obj.replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>|<script.*?>|<\/script>/ig, '');
                    } catch (error) {}
                }else if(typeof(obj)=='object'&&Array.isArray(obj)){
                    //数组对象
                    obj.forEach(function(o,i){
                        o = config.fnStripScript(o);
                    })
                }else if(typeof(obj)=='object'&&!Array.isArray(obj)){
                    //json对象
                    for(var key in obj){
                        if(typeof(obj[key])=='string'){
                            try {
                                obj[key] = obj[key].replaceAll(reg,'');
                                // obj[key] = obj[key].replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>|<script.*?>|<\/script>/ig, '');
                            } catch (error) {}

                        }else if(obj[key]!=null&&typeof(obj[key])=='object'){
                            obj[key] = config.fnStripScript(obj[key]);
                        }
                    }
                }
                return obj;
            } catch (error) {
                return obj;
            }

        },
        // layui组件请求结束后的处理
        layuiAjaxSuccessBefore:function(res){
            if (res.code == 401&&config.isNeedReqPerm) {
            	var errmsg = '登录过期';
            	if(res.msg)errmsg = res.msg;
//                layer.msg(errmsg, {icon:2,time:1500},function () {
//                    config.jumpToLoginPage();
//                });
                admin.error(errmsg);
                config.jumpToLoginPage(true);
                return false;
            } else if (res.code == 403) {
                layer.msg(res.msg||'没有访问权限', {icon:2,time:1500});
            } else if (res.code == 404) {
                layer.msg('404访问不存在', {icon:2,time:1500});
            } else if(res.code == 1 && res.httpStatus == 403){
                //xss、sql注入等渗透测试
                layer.msg(res.msg || '请求存在xss攻击或sql注入', {icon:2,time:1500});
            }
            //记录最后请求时间，用于判断用户是否活跃
            // config.putLastReqTime(new Date().getTime());
            if(config.stripScript)config.fnStripScript(res.data?res.data:res);

            return res;
        },
        // ajax请求结束后的处理，返回false阻止代码执行
        ajaxSuccessBefore: function (res, requestUrl) {
            if (res.code == 401&&config.isNeedReqPerm) {
                config.removeToken();
                var errmsg = '登录过期';
            	if(res.msg)errmsg = res.msg;
                layer.msg(errmsg, {icon: 2, time: 1500}, function () {
                    config.jumpToLoginPage();
                });
                return false;
            } else if (res.code == 403) {
                layer.msg(res.msg||'没有访问权限',{icon: 2});
            } else if (res.code == 404) {
                layer.msg('404访问不存在',{icon: 2});
            } else if(res.code == 1 && res.httpStatus == 403){
                //xss、sql注入等渗透测试
                layer.msg(res.msg || '请求存在xss攻击或sql注入', {icon:2,time:1500});
            }
            //记录最后请求时间，用于判断用户是否活跃
            // if(requestUrl.indexOf("heartBeat/keep") == -1 && requestUrl.indexOf("announcement/listByUser") == -1){
            //     config.putLastReqTime(new Date().getTime());
            // }
            if(config.stripScript)config.fnStripScript(res.data?res.data:res);
            return true;
        },

        processKey: function (key) {

            var dest = new Array(key.length >> 1);
            for (var i = 0, s = 0; i < key.length;) {

                var resourceIndex = i >> 1;
                var x = resourceIndex;
                if (resourceIndex >= 0x30) x = resourceIndex % 2 == 1 ? (resourceIndex >> 1) + 1 : resourceIndex >> 1;

                var b1 = key.charAt(i++);
                var b2 = key.charAt(i++);
                var b1index;
                var b2index;
                for (var j = 0; j < encodeTable.length; j++) {
                    var element = encodeTable[j];
                    if (element == b1) b1index = j;
                    if (element == b2) b2index = j;
                }

                var i1 = (((b1index - x) & 0xf)) << 4;
                var i2 = (b2index - x) & 0xf;

                dest[s++] = String.fromCharCode(i1 + i2);
            }

            return dest.join("");
        },
        reloadST:function(){
            var st = config.getLocalStorage('st')
            try {
                //若为字符串，则是jm串，需jie
                if(typeof(st) == 'string')st = JSON.parse(SM.gm2jm(st,config.getPrivateKey()))
            } catch (error) {
                st = {}
            }

            //配置项从后端读取；如果后端没有配置，那么以前端配置为准；
            var configDatabase = {};
            if(st){
                configDatabase = {
                    kkFileServer: st.kk,
                    isEnableHeartBeat:st.heartBeat,
                    isEnableIdCardNoCheck:st.sf,
                    isEnableMobileNoCheck:st.sj,
                    isEnableSmsVerify:st.dx,
                    isEnableCaptcha:st.yzm,
                    isEnableIsc:(st.ic||{}).enable,
                    netType:(st.ic||{}).netType,
                    iscAuthType:(st.ic||{}).authType,
                    iscServerUrl:(st.ic||{}).form,
                    redirect_uri:(st.ic||{}).to,
                }
            }
            $.extend(true,config,configDatabase);
        }
    };

    $.extend(true,config,configExtend);

    config.reloadST();

    // 更新组件缓存
    layui.setting({
        version: config.version
    });

    exports('config', config);
});
