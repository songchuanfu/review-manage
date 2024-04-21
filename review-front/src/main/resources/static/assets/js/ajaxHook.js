layui.setting({
    base: '/assets/module/'
}).use(['config','form','carousel','admin', 'sm','signUtils'], function () {
    var config = layui.config;
    var admin = layui.admin;
    var SM = layui.sm;
    var signUtils = layui.signUtils;

    function fnOnRequest(cg,data,handler){
        var headers;

        var bWhite = false;
        if(config.noRepeatExcList && config.noRepeatExcList.length){
            for(var i=0;i<config.noRepeatExcList.length;i++){
                if(cg.url.indexOf(config.noRepeatExcList[i])!=-1){
                    bWhite = true;
                    break;
                }
            }
        }
        //为了兼容旧版本，为合并白名单跟oauth/user特殊判断
        if(/oauth\/user/i.test(cg.url) || bWhite || !config.getToken()){
            headers = signUtils.geSignHeadersByClient(config.ci,config.cs, {data: data,url:cg.url});
            headers.Authorization = config.getBasicAuthHeader();
            for(var key in headers){handler.xhrProxy.setRequestHeader(key, headers[key]);}
            handler.next(cg);
        }else{
            var param = {url:cg.url,contentType:cg.headers['content-type'],data:data};
            config.getAjaxHeaders(param,function(res){
                headers = res;
                for (var i = 0; i < headers.length; i++)handler.xhrProxy.setRequestHeader(headers[i].name, headers[i].value);
                if (config.isolationVersion)handler.xhrProxy.setRequestHeader('c-s-p-version', config.isolationVersion);
                handler.next(cg);
            });
        }
        console.log('headers==>>>: ' + headers)
    }

    try {
        window.ah.proxy({
            //请求发起前进入
            onRequest: (cg, handler) => {
                // console.log(cg.url)

                var data = {};//请求参数
                if(admin.util.isNotNullOrEmpty(cg.body)){
                    try {
                        if(cg.headers['content-type'].indexOf('application/x-www-form-urlencoded')!=-1){
                            var arr = admin.util.parseJSONEx(cg.body,'&','=');
                            if(arr&&arr.length)for(var i=0;i<arr.length;i++){
                                if(data[arr[i].id]){
                                    data[arr[i].id] = typeof(data[arr[i].id])=='object'?data[arr[i].id].push(arr[i].text):[data[arr[i].id],arr[i].text]
                                }else{
                                    data[arr[i].id] = arr[i].text;
                                }
                            }
                        }else if(cg.headers['content-type'].indexOf('application/json')!=-1){
                            data = admin.util.parseJSON(cg.body);
                            //application/json请求body加密
                            if (config.isEnableBodyEncrypt){
                                var encryptStr = SM.SG_sm2Encrypt(cg.body,config.getPublicKey());
                                cg.body = JSON.stringify({data:encryptStr})
                            }
                        }else{
                            data = cg.body;
                        }
                    } catch (error) {
                        data = cg.body;
                    }
                }
                if(admin.util.isNullOrEmpty(cg.headers['content-type']) && !(cg.body instanceof FormData))cg.headers['content-type']='application/x-www-form-urlencoded'

                //js、css、html等静态资源无需加时间戳
                var reg=new RegExp('((\\?|\\&)t=[^&]*|.js|.css|.html)','ig');

                if(!reg.test(cg.url))cg.url = admin.util.addURLParam(cg.url,'t',(new Date()).getTime().toString());
                //根据请求是否阻塞进行处理
                if (!config.getReqStatus()) {
                    //开始刷新token设置请求阻塞
                    if(cg.url.indexOf('refresh_token')>-1)config.putReqStatus(true, new Date().getTime());
                    fnOnRequest(cg, data, handler)
                } else {
                    var timer = setInterval(function () {
                        if (!config.getReqStatus()) {
                            clearInterval(timer);
                            //放开阻塞后所有refreshToken的请求采用新的refreshToken值
                            if (cg.url.indexOf('oauth/user/refresh_token') > -1) {
                                //开始刷新token设置请求阻塞
                                var token = config.getToken();
                                var isEffective = true;
                                if(token&&token.expires_in){
                                    isEffective = (new Date().getTime() - token.token_createTime)/1000 >= token.expires_in-5;
                                }
                                console.log("isEffective", isEffective);
                                if(isEffective) {
                                    config.putReqStatus(true, new Date().getTime());
                                    try {
                                        data.refresh_token = token.refresh_token
                                        cg.body = 'refresh_token=' + config.getToken().refresh_token
                                        fnOnRequest(cg, data, handler)
                                    } catch (error) {
                                    }
                                }
                            } else {
                                fnOnRequest(cg, data, handler)
                            }
                        }
                    }, 200)
                }
            },
            //请求发生错误时进入，比如超时；注意，不包括http状态码错误，如404仍然会认为请求成功
            onError: (err, handler) => {
                // debugger
                // console.log(err.type)
                handler.next(err)
                //刷新token成功后取消请求阻塞
                if(err.config.url.indexOf('refresh_token')>-1)config.putReqStatus(false)
            },
            //请求成功后进入
            onResponse: (response, handler) => {
                // console.log(response.response)
                // var requestUrl = response.config.url;
                // if(requestUrl.indexOf("heartBeat/keep") == -1 && requestUrl.indexOf("announcement/listByUser") == -1 && requestUrl.indexOf("oauth/user/refresh_token") == -1)config.putLastReqTime(new Date().getTime());
                try {
                    if(response.status != 200){
                        var res = JSON.parse(response.response);
                        if (response.status == 401) {
                            config.removeToken();
                            if(typeof(funAfterResponse)=='function'){
                                funAfterResponse(response);
                                return false;
                            }else{
                                var errmsg = '登录过期';
                                admin.error(errmsg);
                                config.jumpToLoginPage(true);
                                return false;
                            }

                        } else if (response.status == 403) {
                            layer.closeAll('loading');
                            // xss、sql注入等渗透测试http 403 body code=1
                            layer.msg(res.msg||(res.code==1?'请求存在xss攻击或sql注入':'没有访问权限'), {icon:2,time:2000});
                            // 越权http 403 ； body code=403
                            return false;
                        } else if (response.status == 404) {
                            layer.msg('404访问不存在', {icon:2,time:2000});
                        }
                    }
                } catch (error) {}

                handler.next(response);
                //刷新token成功后取消请求阻塞
                if(response.config.url.indexOf('refresh_token')>-1)config.putReqStatus(false)


            }
        })
    } catch (error) {}

    //代理初始化完成回调函数，供外部使用
    if(typeof(funAfterAjaxHookInit)=='function')funAfterAjaxHookInit();

})
