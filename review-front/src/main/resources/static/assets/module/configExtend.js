/** 业务系统扩展配置，相同参数则覆盖config.js中参数，否则追加 */

layui.define(['jquery','signUtils','sm'], function (exports) {
    var $ = layui.jquery;
    var SM = layui.sm;
    var bMs = false;//是否为微服务
    var configExtend = {
        contextPath:'/',//前端上下文
        bMs:bMs,//是否为微服务，供系统调用
        version: '313',  // 版本号，模块js和页面加版本号防止缓存
        isolationVersion: '', // 隔离版本
        // base_server: bMs?'http://127.0.0.1:9900/':'http://192.168.50.79:19027/review/',//上下文地址，生产环境下微服务模式需启用置方向代理 '/csp/'    测试环境地址192.168.18.156
        base_server: bMs?'http://127.0.0.1:9900/':'http://127.0.0.1:19302/',//上下文地址，生产环境下微服务模式需启用置方向代理 '/csp/'    测试环境地址192.168.18.156
        ossAddress: 'https://wanpinyuan.oss-cn-shanghai.aliyuncs.com/',//alliyun地址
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
        cacheTab: true,  // 是否记忆Tab
        appName:"网评管理系统",//系统名称。业务系统可自定义。
        appBootName:"Copyright ©2019 Powered By 网评管理系统",//系统底部描述。业务系统可自定义。
        appVersion:"Version 2.1.6",//系统版本号。业务系统可自定义。
        upType: true, //是否disk
		//获取缓存数据
		getLocalStorage: function(key){
            var cacheData = layui.data(configExtend.tableName);
            if (cacheData) {
                return cacheData[key];
            }
        },

         // 获取缓存的privateKey
         getPrivateKey: function () {
            var cacheData = layui.data(configExtend.tableName);
            if (cacheData) {
                return cacheData.priKi;
            }
        },
        reloadBizST: function (){
            var st = configExtend.getLocalStorage('st');
            try {
                //若为字符串，则是jm串，需jie
                if(typeof(st) == 'string')st = JSON.parse(SM.gm2jm(st,configExtend.getPrivateKey()))
            } catch (error) {
                st = {}
            }

            var configBiz = {}
            if(st){
                var extend = st.extend||{}
                //业务需要存在后端的配置项,如下自行定义,需注意key值’extend‘不可修改[begin]
                // configBiz = {
                //     age:extend.age,
                //     name:extend.name,
                // }
                //业务自定义需要存在后端的配置项[end]
            }


            $.extend(true,configExtend,configBiz);
        }
    }

    configExtend.reloadBizST();

    // 更新组件缓存
    layui.setting({
        version: configExtend.version
    });

    exports('configExtend', configExtend);
});
