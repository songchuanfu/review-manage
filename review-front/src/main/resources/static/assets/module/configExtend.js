/** 业务系统扩展配置，相同参数则覆盖config.js中参数，否则追加 */

layui.define(['jquery'], function (exports) {
    var $ = layui.jquery;
    var bMs = false;//是否为微服务
    var configExtend = {
        bMs:bMs,//是否为微服务，供系统调用
        version: '1.0.0.0',  // 版本号，模块js和页面加版本号防止缓存
        isolationVersion: '', // 隔离版本
        // base_server: bMs?'http://127.0.0.1:9900/':'http://192.168.50.79:19027/review/',//上下文地址，生产环境下微服务模式需启用置方向代理 '/csp/'    测试环境地址192.168.18.156
        base_server: bMs?'http://127.0.0.1:9900/':'http://127.0.0.1:19302/',//上下文地址，生产环境下微服务模式需启用置方向代理 '/csp/'    测试环境地址192.168.18.156
        ms_auth_api: bMs?'api-auth/':'',//认证中心微服务
        ms_user_api: bMs?'api-user/':'',//用户微服务
        ms_admin_api:bMs?'csp-admin/':'',//admin微服务
        ms_engine_api:bMs?'api-engine/':'',//流程引擎微服务
        ms_generator_api:bMs?'api-generator/':'',//代码生成微服务
        ms_file_api:bMs?'api-file/':'',//文件中心微服务
        ms_Interface_api:bMs?'api-interface/':'',//Api服务中心微服务
        ms_external_api:bMs?'api-externalService/':'',//外部服务微服务
        ms_kg_api:bMs?'api-kg/':'',//知识图谱微服务
        isEnableIsc: false,//是否启用isc
        ticket:"",
        netType: 1, //0：内网 1：外网
        iscAuthType: 1,
        iscServerUrl:'http://id.sgcc.com.cn:31001/',//统一权限服务地址,根据生产环境配置（iscAuthType为0和1必填）
        redirect_uri:'http://192.168.49.71:30001/index.html',//统一权限配置的CSP服务地址,根据生产环境配置（iscAuthType为0和1必填）
        app_client_id:'20002',//isc系统中isc_application表client_id字段值 （iscAuthType为1必填）
        iscServerLoginUrl:'http://sgcc.isc.com:22001/isc_sso/login?service=https://192.168.49.71:30001/index.html',// 统一认证地址
        iscServerLogoutUrl:'http://sgcc.isc.com:22001/isc_sso/logout?service=https://192.168.49.71:30001/index.html',// 注销地址
        tableName: 'csp_portal',  // 存储表名
        clientId:'webApp',
        clientSecret:'b4b290b0e51eb068b7a7401f054db652',
        pageTabs: false,   // 是否开启多标签
        openTabCtxMenu: true,   // 是否开启Tab右键菜单
        maxTabNum: 20,  // 最多打开多少个tab
        viewPath: 'components', // 视图位置
        viewSuffix: '.html',  // 视图后缀
        defaultTheme: 'theme-dark-blue',  // 默认主题
        defaultLayout: 'factory', // 默认布局
        defaultMainPage: 'slices.html', //默认主页
        defaultFontSize: '12', //默认字体大小
        appLogo: "/assets/css/login/logo.png", //系统logo //logo-xinjiang.png
        reqPutToPost: true,  // req请求put方法变成post
        cacheTab: true,  // 是否记忆Tab
        stripScript:false,//是否开启数据脚本过滤
        isNeedReqPerm:true,//请求是否需要权限判断,默认为true
        appName:"",//系统名称。业务系统可自定义。
        isEnableHeartBeat: false, //是否开启前端心跳检测
        appBootName:"Copyright ©2022 Powered By 网评管理系统",//系统底部描述。业务系统可自定义。
        appVersion:"Version 1.0.0.0",//系统版本号。业务系统可自定义。
        isEnableInit:true,//是否开启重新加密按钮
        isHideChaPwd : false,//是否开启首页修改密码标签,默认false开启
        isEnableUserSelectRoleRadio:false,//是否开启用户页面选择角色只能单选
        //获取table的自适应高度
        getTableAutoHeight: function () {
            //195 = 60（菜单栏高度）+ 40（导航栏高度）+ 90（查询行高度，一般为45，个别为90） + 5（边距高度）
            var openFooter = $('.layui-footer').is(':hidden');
            if (!openFooter) {//开启页脚
                return document.body.clientHeight - 195 - 45;
            } else {
                return document.body.clientHeight - 195;
            }
        },
    }

    // 更新组件缓存
    layui.setting({
        version: configExtend.version
    });

    exports('configExtend', configExtend);
});
