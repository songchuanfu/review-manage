/** EasyWeb spa v3.1.4 date:2019-07-12 License By http://easyweb.vip */
layui.setting({
    version: true,   // 更新组件缓存，设为true不缓存，也可以设一个固定值
    base: '/assets/module/'
}).extend({
    formSelects: 'formSelects/formSelects-v4',
    iconPicker: 'iconPicker/iconPicker',
    treetableLite: 'treetable/treetableLite',
    treetable: 'treetable-lay/treetable',
    treeSelect: 'treeSelect/treeSelect',
    dropdown: 'dropdown/dropdown',
    notice: 'notice/notice',
    step: 'step-lay/step',
    dtree: 'dtree/dtree',
    citypicker: 'city-picker/city-picker',
    tableSelect: 'tableSelect/tableSelect',
    Cropper: 'Cropper/Cropper',
    zTree: 'zTree/zTree',
    introJs: 'introJs/introJs',
    fileChoose: 'fileChoose/fileChoose',
    tagsInput: 'tagsInput/tagsInput',
    CKEDITOR: 'ckeditor/ckeditor',
    Split: 'Split/Split',
    cascader: 'cascader/cascader',
    flowEngine: 'flowEngine/flowEngine',
    flowBiz: 'flowEngine/flowBiz',
    flowForm: 'flowEngine/flowForm',
    treeView:'treeView/treeView',
}).use(['admin','config'], function () {
    window.$ = layui.jquery;
    var admin = layui.admin;
    var config = layui.config;

    init();

    function init(){
        //动态加载ajaxHook，保证执行顺序
        admin.util.loadJS('/assets/js/ajaxHook.js')
    }

    //ajaxHook.js初始化完成后执行
    window.funAfterAjaxHookInit = function(){
        initFun();
    };

    //心跳监控
    function heartBeat(){
        var token = config.getToken();
        if(token){
            admin.req(config.ms_auth_api+'heartBeat/keep', {}, function (res) {
                //获取第三方系统从后台发送的活跃请求，存在则更新请求的为当前时间
                if(res && res.code == 0 && res.data){
                    config.putLastReqTime(new Date().getTime());
                }
                else{
                    // var isActive = false;
                    // isActive = (new Date().getTime() - config.getLastReqTime())/1000 < token.expires_in;
                    if(res.code == 401){
                        admin.error(res.data||'登录过期！');
                        config.jumpToLoginPage(true);
                    }
                }
            }, 'post');

        }else{
            //admin.error('token失效');
            config.jumpToLoginPage();
        }
    }

    function initFun() {
         // 检查是否登录
        if (!config.getToken()) {
            try {
                var token = config.getToken();
                if(token&&token.access_token){
                    var removeTokenUrl = config.base_server + config.ms_auth_api + "oauth/remove/token";
                    if(config.isEnableIsc){
                        removeTokenUrl = config.base_server+"iscLoginOut";//+ config.getTempData('ticket')
                    }
                    admin.ajax({
                        url: removeTokenUrl,
                        xhrFields: {
                            withCredentials: true
                        },
                        data: {"access_token":token.access_token},
                        type: 'POST',
                        async:false,
                        dataType: 'JSON'
                    });
                }
                config.jumpToLoginPage();
            } catch (error) {
                config.jumpToLoginPage();
            }
        }

        //心跳监控，循环请求
        if(config.isEnableHeartBeat){
            var chromeVersion = /Chrome\/([0-9.]+)/
                .exec(window?.navigator?.userAgent)?.[1]
                ?.split('.')[0];

            if (chromeVersion && parseInt(chromeVersion, 10) >= 88 ) {
                var videoDom = document.createElement('video');
                var hiddenCanvas = document.createElement('canvas');

                videoDom.setAttribute('style', 'display:none');
                videoDom.setAttribute('muted', '');
                videoDom.muted = true;
                videoDom.setAttribute('autoplay', '');
                videoDom.autoplay = true;
                videoDom.setAttribute('playsinline', '');
                hiddenCanvas.setAttribute('style', 'display:none');
                hiddenCanvas.setAttribute('width', '1');
                hiddenCanvas.setAttribute('height', '1');
                hiddenCanvas.getContext('2d')?.fillRect(0, 0, 1, 1);
                videoDom.srcObject = hiddenCanvas?.captureStream();
            }
            //心跳监控，循环请求
            setInterval(function() {
                innerFun.heartBeat();
            },3000);
        }
    }

   

    //流程引擎数据请求转接
    window.postJSON = function(sURL, postData, callback){
        admin.req(sURL, postData,function(res){
            //转流程引擎数据格式
            if(res.code==0){callback(res.data);}else{admin.error('获取数据失败')};
        },'POST');
    }

    //流程引擎数据请求转接
    window.getJSON = function(sURL, postData, callback){
        admin.req(sURL, postData,function(res){
            //转流程引擎数据格式
            if(res.code==0){callback(res.data);}else{admin.error('获取数据失败')};
        },'get');
    }

});

   
