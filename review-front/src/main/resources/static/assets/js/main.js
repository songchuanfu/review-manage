/** EasyWeb spa v3.1.4 date:2019-07-12 License By http://easyweb.vip */
/*setTimeout(function(){*/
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
    treeView:'treeView/treeView',
    flowEngine: 'flowEngine/flowEngine',
    flowBiz: 'flowEngine/flowBiz',
    flowForm: 'flowEngine/flowForm',
    treeView:'treeView/treeView',
}).use([ 'layer','config', 'element', 'index', 'admin', 'laytpl'], function () {
var $ = layui.jquery;
    var layer = layui.layer;
    var element = layui.element;
    var config = layui.config;
    var index = layui.index;
    var admin = layui.admin;
    var laytpl = layui.laytpl;
    //解决点击按钮后，继续按回车键会重复执行问题
    $('body').off('click').on('click','button',function () {
        $(this).blur();
    });

    var homeItem = {},defOpenItem = {};

    var innerFun = {
        //获取默认主页项
        getHomeItem:function (menus){
            $.each(menus, function (i, data) {
                if (data.url && data.url.indexOf('#') == 0) {
                    homeItem = data;
                    return false;
                }else if(data.subRes) {
                    innerFun.getHomeItem(data.subRes);
                    return false;
                }
            });
        },
        //获取默认跳转页
        getDefItem:function(menus){
            var defHash = location.hash;
            $.each(menus, function (i, data) {
                if (data.url && data.url.indexOf('#') == 0 && defHash == data.url) {
                    defOpenItem = data;
                    return false;
                }else if(data.subRes) {
                    innerFun.getDefItem(data.subRes);
                }
            });
        },
        filterTreeData:function(arr){
            for(var i=0;i<arr.length;i++){
                if(arr[i].hidden){
                    arr.splice(i,1);
                    i--;
                }else if(arr[i].subRes&&arr[i].subRes.length){
                    innerFun.filterTreeData(arr[i].subRes);
                }
            }

            // arr.forEach(x => x.subRes && (x.subRes = innerFun.filterTreeData(x.subRes)));
        },
        //渲染导航组件
        initNav:function(sHTML,elem,jo){
            laytpl(sHTML).render(jo, function (html) {
                elem.html(html);
                element.render('nav');
            });
        },
        //根据窗口大小处理顶部导航所需的数据格式
        delTopNavData:function(arr_top){
            var arr_temp = $.extend(true, [], arr_top);;
            //计算导航菜单项可放置个数
            var itemCnt = parseInt(($(window).width()-$('.layui-logo').width()-$('.layui-layout-right').width())/120);

            if(itemCnt&&itemCnt<arr_top.length){
                var arr_close = [];
                for(var k=itemCnt-1;k<arr_top.length;k++){
                    arr_close.push(arr_top[k]);
                }
                arr_temp.length = itemCnt;
                arr_temp[itemCnt-1] = {
                    "resName": "更多",
                    "url": "javascript:;",
                    "icon": "layui-icon layui-icon-home",
                    "subRes":arr_close
                }
            }
            return arr_temp;
        },
        //隐藏或展开侧边菜单
        optSideMenu:function(sideMenu){
            //过滤隐藏的菜单
            var arr = [];
            $(sideMenu).each(function(i,d){
                if(!d.hidden)arr.push(d);
            })
            setTimeout(function(){
                if(arr.length>0){
                    var iW = $('.layui-side').width();
                    $('.layui-side').show();
                    $('.layui-body').css('left',iW+'px');
                    $('.layui-footer').css('left',iW+'px');
                }else{
                    $('.layui-side').hide();
                    $('.layui-body').css('left','0px');
                    $('.layui-footer').css('left','0px');
                }
                admin.resizeTable(200);
            }, 300);

        },
        //侧边导航数据增加对应顶部导航id
        dealSideMenusData:function(sideMenus,topMenuId){
            if(sideMenus.length>0){
                for(var i=0;i<sideMenus.length;i++){
                    sideMenus[i].topMenuId = topMenuId;
                    if(sideMenus[i].subRes&&sideMenus[i].subRes.length>0)innerFun.dealSideMenusData(sideMenus[i].subRes,topMenuId);
                }
            }
        },
        //越权消息提醒
        initMsgTips:function(){
            admin.req(config.ms_admin_api+'announcement/listByUser', {}, function (res) {
                if(res.code==0){
                    if(res.data.anntMsgTotal||res.data.sysMsgTotal){
                        $('.layui-header .layui-badge-dot').show();
                    }else{
                        $('.layui-header .layui-badge-dot').hide();
                    }
                    if (res.data.sysMsgTotal) {
                        admin.alert('您有'+res.data.sysMsgTotal+'条未读告警信息，点击确认前往查看详情！',{time:3000,btn:['确认'],offset:'rb'},function(idx){
                            index.go('/personal/userMsg');
                            layer.close(idx);
                        })
                    }
                }
            },'get')
        },
        //心跳监控
        heartBeat:function(){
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
    }


    init();

    function init(){
        //动态加载ajaxHook，保证执行顺序
        admin.util.loadJS('/assets/js/ajaxHook.js')
    }

    //ajaxHook.js初始化完成后执行
    window.funAfterAjaxHookInit = function(){
        initFun();
    };

    function initFun() {
        //加载私钥
        loadPrivateKey();

        //加载主题布局
        loadTheme();

        //加载用户登录状态
        loadLogin();

        //越权消息提醒
        innerFun.initMsgTips();

        setInterval(function(){
            innerFun.initMsgTips();
        },60000);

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

    function loadPrivateKey() {
        //获取国密2私钥(B)
        var privateKey = config.getPrivateKey();
        if (null == privateKey) {
            var uri;
            if (config.isEnableBlur) uri = "users/getSm2PrivateKey?isBlur=true";
            else uri = "users/getSm2PrivateKey";
            admin.req(config.ms_admin_api + uri, {}, function (res) {

                if (0 == res.code) {
                    if (config.isEnableBlur) {
                        privateKey = config.processKey(config.priKi) + config.processKey(res.data);
                    } else {
                        privateKey = config.priKi + res.data;
                    }
                    config.putPrivateKey(privateKey);
                } else {
                    admin.error('获取解密信息出错');
                }
            })
        }
    }

    function loadTheme(){
        // 加载缓存的主题
        if (config.getTheme()) {
            (config.getTheme() == admin.getThemeAdmin()) || layui.link(admin.getThemeDir() + config.getTheme() + admin.getCssSuffix(), config.getTheme());
        } else if (admin.getThemeAdmin() != config.defaultTheme) {
            layui.link(admin.getThemeDir() + config.defaultTheme + admin.getCssSuffix(), config.defaultTheme);
        }

        //加载系统名称等
        $('#appName').html(config.appName);
        $('#appBootDiv').html(config.appBootName + '<span class="pull-right">'+ config.appVersion+'</span>') ;
    }

    function loadLogin(){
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

        }else{
            //防止重置密码页面点击返回按钮进入系统
            if(config.getLocalStorage('isChangePwd') && config.getToken().access_token == config.getLocalStorage('isChangePwd')){
                location.replace('./index-pwd.html');
            }
            var user = config.getUser();
            $('#huName').text(user.fullName);

            //页面重载
            config.putChangeMode(1);
            // 加载导航
            admin.req(config.ms_user_api+'res/current', {}, function (res) {
                //这两个资源菜单写死内置；如果菜单管理中没有配置该资源，左侧没有菜单列表，但是以然可以通过header进入；所涉及的接口后端统一不做权限校验；
                var objList = config.constantRoutes;
                $.each(objList,function (i,obj) {
                    res.push(obj);
                });
                //1.路由注册
                index.regRouter(res);
                //2.保存资源
                config.putResource(res);
                //3.获取默认主页、默认展开的页面
                innerFun.getDefItem(res);
                innerFun.getHomeItem(res);
                //4.过滤隐藏路由
                // innerFun.filterTreeData(res);
                //5.处理厂字型顶部菜单、菜单过多伸缩问题
                var arr_top = [],arr_side = res||[];
                if($('#topNav').html()){
                    arr_side = res[0].subRes;
                    //厂字型布局,一级菜单顶部横向放置，对应的二级菜单左边垂直放置
                    for(var i=0;i<res.length;i++){
                        if(res[i].hidden)continue;
                        if(!$.isEmptyObject(defOpenItem)&&res[i].id==(admin.util.getParent(res,defOpenItem.id,'','','subRes')[0]||{}).id)arr_side = res[i].subRes;
                        var jo = {};
                        jo.resName = res[i].resName;
                        jo.url = res[i].url;
                        jo.icon = res[i].icon;
                        jo.id = res[i].id;
                        jo.hidden = res[i].hidden;
                        arr_top.push(jo);
                        //侧边导航数据增加对应顶部导航id，便于选项卡切换时，顶部导航菜单的切换
                        if (res[i].subRes&&res[i].subRes.length>0) {innerFun.dealSideMenusData(res[i].subRes,res[i].id)}
                    }

                    var arr_top_fact = [];
                    $(window).resize(function() {
                        arr_top_fact = innerFun.delTopNavData(arr_top);
                        innerFun.initNav(topNav.innerHTML,$('.layui-header .layui-layout-left'),arr_top_fact);
                    });

                    arr_top_fact = innerFun.delTopNavData(arr_top);
                    innerFun.optSideMenu(arr_side);
                    innerFun.initNav(topNav.innerHTML,$('.layui-header .layui-layout-left'),arr_top_fact);

                    element.on('nav(admin-top-nav)', function (elem) {
                        for(var j=0;j<res.length;j++){
                            if(res[j].resName == elem.attr('sName')){
                                var sideMenus = [];
                                if(res[j].subRes&&res[j].subRes.length>0){
                                    sideMenus = res[j].subRes;
                                }
                                innerFun.filterTreeData(sideMenus);
                                innerFun.optSideMenu(sideMenus);
                                //当侧边栏为空或者所选顶部菜单与当前菜单不一致时触发重新加载侧边栏
                                if((!$('.layui-layout-admin .layui-side .layui-nav li').length)||res[j].id!=$('.layui-layout-admin .layui-side .layui-nav li').attr('pid'))innerFun.initNav(sideNav.innerHTML,$('.layui-layout-admin .layui-side .layui-nav'),sideMenus);
                                innerFun.getHomeItem(sideMenus.length?sideMenus:res);
                                var defItem = homeItem;
                                var mTabList = config.getTempData('indexTabs');
                                if(mTabList&&mTabList.length>0&&config.getChangeMode()){
                                    for(var k=0;k<mTabList.length;k++){
                                        if(!mTabList[k].noChange){
                                            defItem = {url:'#'+mTabList[k].menuId,resName:mTabList[k].menuName}
                                            break;
                                        }
                                    }
                                }
                                defItem.topMenuId = res[j].id;
                                index.go(defItem.url.substring(1));
                                defOpenItem = {};
                                break;
                            }
                        }
                    })

                }else{
                    for(var i=0;i<arr_side.length;i++){
                        if(arr_side[i].subRes)innerFun.dealSideMenusData(arr_side[i].subRes,arr_side[i].id);
                    }
                }

                //6.渲染侧边菜单
                if(arr_side.length>0){
                    innerFun.filterTreeData(arr_side);
                    innerFun.initNav(sideNav.innerHTML,$('.layui-layout-admin .layui-side .layui-nav'),arr_side);
                }


                var param  = {
                    url: homeItem.url,//'#/console/console',
                    topMenuId:(admin.util.getParent(res,homeItem.id,'','','subRes')[0]||{}).id,
                    resName:homeItem.resName,
                    name: '<i class="layui-icon layui-icon-home"></i>'
                }

                var defOpenParam  = {
                    url: defOpenItem.url,
                    topMenuId:(admin.util.getParent(res,defOpenItem.id,'','','subRes')[0]||{}).id,
                    resName:defOpenItem.resName,
                    name: defOpenItem.resName
                }

                //加载主页
                index.loadHome(config.pageTabs?param:$.extend(true,param,defOpenParam));
                //多标签页
                if(config.pageTabs&&defOpenItem.url&&defOpenItem.url!=homeItem.url)index.openNewTab(defOpenParam);


            }, 'get');
        }
    }
    //页面大小变化时重置表格尺寸
    window.onresize = function(){
        var curTabId;
        if(config.pageTabs){
            var bodyDOM = '.layui-layout-admin>.layui-body';
            var tabDOM = bodyDOM + '>.layui-tab';
            $(tabDOM + '>.layui-tab-title>li').each(function (i) {
                var str = location.hash.substring(1);
                if(str.indexOf($(this).attr('lay-id'))!=-1)curTabId = $(this).attr('lay-id');
            });
        }
        admin.resizeContentDom(curTabId);
        admin.resizeTable(360);
    }


    // 移除loading动画
    setTimeout(function () {
        admin.removeLoading();
    }, 300);



    // window._beforeUnload_time=0,window._gap_time=0;
    // window.onbeforeunload = function(e) {
    //     _beforeUnload_time=new Date().getTime();
    // }
    // window.onunload = function(){
    //     _gap_time = new Date().getTime() - _beforeUnload_time;
    //     //判断是窗口关闭还是刷新
    //     if(this._gap_time<=5){
    //         debugger
    //     //   config.jumpToLoginPage()
    //     }
    // }


    // 提示
    if (!config.pageTabs) {
        return;
        layer.confirm('SPA版本默认关闭多标签功能，你可以在设置界面开启', {
            skin: 'layui-layer-admin',
            area: '280px',
            title: '温馨提示',
            shade: 0,
            btn: ['打开设置', '知道了']
        }, function (i) {
            layer.close(i);
            $('a[ew-event="theme"]').trigger('click');
        });
    }



});
/*},3000)
*/
