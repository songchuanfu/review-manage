
layui.define(['laypage', 'form'], function (exports) {
    "use strict";
    var iconfontJson = {
        "id": "1440511",
        "name": "layui-extend",
        "font_family": "iconfont",
        "css_prefix_text": "icon-",
        "description": "",
        "glyphs": [
            {
                "icon_id": "3868257",
                "name": "调试",
                "font_class": "tiaoshi",
                "unicode": "eb61",
                "unicode_decimal": 60257
            },
            {
                "icon_id": "3868258",
                "name": "场景管理",
                "font_class": "changjingguanli",
                "unicode": "eb63",
                "unicode_decimal": 60259
            },
            {
                "icon_id": "3868263",
                "name": "编辑",
                "font_class": "bianji",
                "unicode": "eb64",
                "unicode_decimal": 60260
            },
            {
                "icon_id": "3868264",
                "name": "关联设备",
                "font_class": "guanlianshebei",
                "unicode": "eb65",
                "unicode_decimal": 60261
            },
            {
                "icon_id": "3868265",
                "name": "官方版本",
                "font_class": "guanfangbanben",
                "unicode": "eb66",
                "unicode_decimal": 60262
            },
            {
                "icon_id": "3868266",
                "name": "功能定义",
                "font_class": "gongnengdingyi",
                "unicode": "eb67",
                "unicode_decimal": 60263
            },
            {
                "icon_id": "3868267",
                "name": "基础管理",
                "font_class": "jichuguanli",
                "unicode": "eb68",
                "unicode_decimal": 60264
            },
            {
                "icon_id": "3868269",
                "name": "技术服务",
                "font_class": "jishufuwu",
                "unicode": "eb69",
                "unicode_decimal": 60265
            },
            {
                "icon_id": "3868270",
                "name": "合作伙伴密钥管理",
                "font_class": "hezuohuobanmiyueguanli",
                "unicode": "eb6a",
                "unicode_decimal": 60266
            },
            {
                "icon_id": "3868271",
                "name": "测试申请",
                "font_class": "ceshishenqing",
                "unicode": "eb6b",
                "unicode_decimal": 60267
            },
            {
                "icon_id": "3868272",
                "name": "节点管理",
                "font_class": "jiedianguanli",
                "unicode": "eb6c",
                "unicode_decimal": 60268
            },
            {
                "icon_id": "3868273",
                "name": "警告",
                "font_class": "jinggao",
                "unicode": "eb6d",
                "unicode_decimal": 60269
            },
            {
                "icon_id": "3868274",
                "name": "配网引导",
                "font_class": "peiwangyindao",
                "unicode": "eb6e",
                "unicode_decimal": 60270
            },
            {
                "icon_id": "3868275",
                "name": "人机交互",
                "font_class": "renjijiaohu",
                "unicode": "eb6f",
                "unicode_decimal": 60271
            },
            {
                "icon_id": "3868276",
                "name": "使用文档",
                "font_class": "shiyongwendang",
                "unicode": "eb70",
                "unicode_decimal": 60272
            },
            {
                "icon_id": "3868278",
                "name": "权限审批",
                "font_class": "quanxianshenpi",
                "unicode": "eb71",
                "unicode_decimal": 60273
            },
            {
                "icon_id": "3868279",
                "name": "已授权",
                "font_class": "yishouquan",
                "unicode": "eb72",
                "unicode_decimal": 60274
            },
            {
                "icon_id": "3868280",
                "name": "提案审批",
                "font_class": "tianshenpi",
                "unicode": "eb73",
                "unicode_decimal": 60275
            },
            {
                "icon_id": "3868281",
                "name": "数据看板",
                "font_class": "shujukanban",
                "unicode": "eb74",
                "unicode_decimal": 60276
            },
            {
                "icon_id": "3868282",
                "name": "应用管理",
                "font_class": "yingyongguanli",
                "unicode": "eb75",
                "unicode_decimal": 60277
            },
            {
                "icon_id": "3868284",
                "name": "仪表盘",
                "font_class": "yibiaopan",
                "unicode": "eb76",
                "unicode_decimal": 60278
            },
            {
                "icon_id": "3868287",
                "name": "账号权限管理",
                "font_class": "zhanghaoquanxianguanli",
                "unicode": "eb77",
                "unicode_decimal": 60279
            },
            {
                "icon_id": "3868288",
                "name": "园区运维",
                "font_class": "yuanquyunwei",
                "unicode": "eb78",
                "unicode_decimal": 60280
            },
            {
                "icon_id": "3886487",
                "name": "基站管理",
                "font_class": "jizhanguanli",
                "unicode": "eb79",
                "unicode_decimal": 60281
            },
            {
                "icon_id": "4118038",
                "name": "关闭",
                "font_class": "guanbi",
                "unicode": "eb7a",
                "unicode_decimal": 60282
            },
            {
                "icon_id": "4118040",
                "name": "自定义",
                "font_class": "zidingyi",
                "unicode": "eb7b",
                "unicode_decimal": 60283
            },
            {
                "icon_id": "4175511",
                "name": "下箭头",
                "font_class": "xiajiantou",
                "unicode": "eb7c",
                "unicode_decimal": 60284
            },
            {
                "icon_id": "4175512",
                "name": "上箭头",
                "font_class": "shangjiantou",
                "unicode": "eb7d",
                "unicode_decimal": 60285
            },
            {
                "icon_id": "4325757",
                "name": "icon_loading",
                "font_class": "icon_loading",
                "unicode": "eb80",
                "unicode_decimal": 60288
            },
            {
                "icon_id": "4347512",
                "name": "icon_任务进程",
                "font_class": "icon_renwujincheng",
                "unicode": "eb88",
                "unicode_decimal": 60296
            },
            {
                "icon_id": "4347515",
                "name": "icon_入口",
                "font_class": "icon_rukou",
                "unicode": "eb89",
                "unicode_decimal": 60297
            },
            {
                "icon_id": "4347517",
                "name": "icon_疑问空心",
                "font_class": "icon_yiwenkongxin",
                "unicode": "eb8a",
                "unicode_decimal": 60298
            },
            {
                "icon_id": "4347518",
                "name": "icon_发布",
                "font_class": "icon_fabu",
                "unicode": "eb8b",
                "unicode_decimal": 60299
            },
            {
                "icon_id": "4347520",
                "name": "icon_添加",
                "font_class": "icon_tianjia",
                "unicode": "eb8c",
                "unicode_decimal": 60300
            },
            {
                "icon_id": "4347521",
                "name": "icon_预览",
                "font_class": "icon_yulan",
                "unicode": "eb8d",
                "unicode_decimal": 60301
            },
            {
                "icon_id": "4347522",
                "name": "icon_账号",
                "font_class": "icon_zhanghao",
                "unicode": "eb8e",
                "unicode_decimal": 60302
            },
            {
                "icon_id": "4347539",
                "name": "icon_网页",
                "font_class": "icon_wangye",
                "unicode": "ec46",
                "unicode_decimal": 60486
            },
            {
                "icon_id": "4347549",
                "name": "icon_设置",
                "font_class": "icon_shezhi",
                "unicode": "ec47",
                "unicode_decimal": 60487
            },
            {
                "icon_id": "4347578",
                "name": "icon_保存",
                "font_class": "icon_baocun",
                "unicode": "ec48",
                "unicode_decimal": 60488
            },
            {
                "icon_id": "4347582",
                "name": "icon_应用管理",
                "font_class": "icon_yingyongguanli",
                "unicode": "ec49",
                "unicode_decimal": 60489
            },
            {
                "icon_id": "4347599",
                "name": "icon_使用文档",
                "font_class": "icon_shiyongwendang",
                "unicode": "ec4a",
                "unicode_decimal": 60490
            },
            {
                "icon_id": "4347601",
                "name": "icon_帮助文档",
                "font_class": "icon_bangzhuwendang",
                "unicode": "ec4b",
                "unicode_decimal": 60491
            },
            {
                "icon_id": "4354240",
                "name": "表单组件-输入框",
                "font_class": "biaodanzujian-shurukuang",
                "unicode": "ec4c",
                "unicode_decimal": 60492
            },
            {
                "icon_id": "4354241",
                "name": "表单组件-表格",
                "font_class": "biaodanzujian-biaoge",
                "unicode": "ec4d",
                "unicode_decimal": 60493
            },
            {
                "icon_id": "4354242",
                "name": "表单组件-下拉框",
                "font_class": "biaodanzujian-xialakuang",
                "unicode": "ec4e",
                "unicode_decimal": 60494
            },
            {
                "icon_id": "4354243",
                "name": "图表-饼图",
                "font_class": "tubiao-bingtu",
                "unicode": "ec4f",
                "unicode_decimal": 60495
            },
            {
                "icon_id": "4354244",
                "name": "表单组件-按钮",
                "font_class": "biaodanzujian-anniu",
                "unicode": "ec50",
                "unicode_decimal": 60496
            },
            {
                "icon_id": "4354245",
                "name": "工业组件-仪表盘",
                "font_class": "gongyezujian-yibiaopan",
                "unicode": "ec51",
                "unicode_decimal": 60497
            },
            {
                "icon_id": "4354246",
                "name": "图表-卡片",
                "font_class": "tubiao-qiapian",
                "unicode": "ec52",
                "unicode_decimal": 60498
            },
            {
                "icon_id": "4354247",
                "name": "工业组件-指示灯",
                "font_class": "gongyezujian-zhishideng",
                "unicode": "ec53",
                "unicode_decimal": 60499
            },
            {
                "icon_id": "4354248",
                "name": "图表-折线图",
                "font_class": "tubiao-zhexiantu",
                "unicode": "ec54",
                "unicode_decimal": 60500
            },
            {
                "icon_id": "4354249",
                "name": "形状-矩形",
                "font_class": "xingzhuang-juxing",
                "unicode": "ec55",
                "unicode_decimal": 60501
            },
            {
                "icon_id": "4354250",
                "name": "形状-箭形",
                "font_class": "xingzhuang-jianxing",
                "unicode": "ec56",
                "unicode_decimal": 60502
            },
            {
                "icon_id": "4354251",
                "name": "工业组件-开关",
                "font_class": "gongyezujian-kaiguan",
                "unicode": "ec57",
                "unicode_decimal": 60503
            },
            {
                "icon_id": "4354252",
                "name": "图表-柱状图",
                "font_class": "tubiao-zhuzhuangtu",
                "unicode": "ec58",
                "unicode_decimal": 60504
            },
            {
                "icon_id": "4354253",
                "name": "形状-图片",
                "font_class": "xingzhuang-tupian",
                "unicode": "ec59",
                "unicode_decimal": 60505
            },
            {
                "icon_id": "4354254",
                "name": "形状-文字",
                "font_class": "xingzhuang-wenzi",
                "unicode": "ec5a",
                "unicode_decimal": 60506
            },
            {
                "icon_id": "4354255",
                "name": "形状-椭圆形",
                "font_class": "xingzhuang-tuoyuanxing",
                "unicode": "ec5b",
                "unicode_decimal": 60507
            },
            {
                "icon_id": "4354256",
                "name": "形状-三角形",
                "font_class": "xingzhuang-sanjiaoxing",
                "unicode": "ec5c",
                "unicode_decimal": 60508
            },
            {
                "icon_id": "4354257",
                "name": "形状-星形",
                "font_class": "xingzhuang-xingxing",
                "unicode": "ec5d",
                "unicode_decimal": 60509
            },
            {
                "icon_id": "4506835",
                "name": "规则",
                "font_class": "guize",
                "unicode": "ec5e",
                "unicode_decimal": 60510
            },
            {
                "icon_id": "4506836",
                "name": "设备管理",
                "font_class": "shebeiguanli",
                "unicode": "ec5f",
                "unicode_decimal": 60511
            },
            {
                "icon_id": "4506837",
                "name": "功能定义",
                "font_class": "gongnengdingyi1",
                "unicode": "ec60",
                "unicode_decimal": 60512
            },
            {
                "icon_id": "4518043",
                "name": "技术服务",
                "font_class": "jishufuwu1",
                "unicode": "ec61",
                "unicode_decimal": 60513
            },
            {
                "icon_id": "4518091",
                "name": "运营中心",
                "font_class": "yunyingzhongxin",
                "unicode": "ec62",
                "unicode_decimal": 60514
            },
            {
                "icon_id": "4518102",
                "name": "运营管理",
                "font_class": "yunyingguanli",
                "unicode": "ec63",
                "unicode_decimal": 60515
            },
            {
                "icon_id": "4521281",
                "name": "组织下辖",
                "font_class": "zuzhixiaxia",
                "unicode": "ec64",
                "unicode_decimal": 60516
            },
            {
                "icon_id": "4521282",
                "name": "组织展开",
                "font_class": "zuzhizhankai",
                "unicode": "ec65",
                "unicode_decimal": 60517
            },
            {
                "icon_id": "4521283",
                "name": "组织群组",
                "font_class": "zuzhiqunzu",
                "unicode": "ec66",
                "unicode_decimal": 60518
            },
            {
                "icon_id": "4570294",
                "name": "打开",
                "font_class": "dakai",
                "unicode": "ec67",
                "unicode_decimal": 60519
            },
            {
                "icon_id": "4570298",
                "name": "英文",
                "font_class": "yingwen",
                "unicode": "ec68",
                "unicode_decimal": 60520
            },
            {
                "icon_id": "4573742",
                "name": "中文",
                "font_class": "zhongwen",
                "unicode": "ec69",
                "unicode_decimal": 60521
            },
            {
                "icon_id": "4574594",
                "name": "密文",
                "font_class": "miwen",
                "unicode": "ec6a",
                "unicode_decimal": 60522
            },
            {
                "icon_id": "4574615",
                "name": "显号",
                "font_class": "xianhao",
                "unicode": "ec6b",
                "unicode_decimal": 60523
            },
            {
                "icon_id": "4583613",
                "name": "空心对勾",
                "font_class": "kongxinduigou",
                "unicode": "ec6c",
                "unicode_decimal": 60524
            },
            {
                "icon_id": "4611764",
                "name": "回形针",
                "font_class": "huixingzhen",
                "unicode": "ec6d",
                "unicode_decimal": 60525
            },
            {
                "icon_id": "4611765",
                "name": "对勾",
                "font_class": "duigou",
                "unicode": "ec6e",
                "unicode_decimal": 60526
            },
            {
                "icon_id": "4624184",
                "name": "下一步",
                "font_class": "xiayibu",
                "unicode": "ec6f",
                "unicode_decimal": 60527
            },
            {
                "icon_id": "4624185",
                "name": "上一步",
                "font_class": "shangyibu",
                "unicode": "ec70",
                "unicode_decimal": 60528
            },
            {
                "icon_id": "4624187",
                "name": "控件选中",
                "font_class": "kongjianxuanzhong",
                "unicode": "ec71",
                "unicode_decimal": 60529
            },
            {
                "icon_id": "4624217",
                "name": "控件未选",
                "font_class": "kongjianweixuan",
                "unicode": "ec72",
                "unicode_decimal": 60530
            },
            {
                "icon_id": "4624218",
                "name": "控件已选",
                "font_class": "kongjianyixuan",
                "unicode": "ec73",
                "unicode_decimal": 60531
            },
            {
                "icon_id": "4661015",
                "name": "0117- 电杆",
                "font_class": "-diangan",
                "unicode": "ec74",
                "unicode_decimal": 60532
            },
            {
                "icon_id": "4661016",
                "name": "0309融雪剂溶解池*",
                "font_class": "rongxuejirongjiechi",
                "unicode": "ec75",
                "unicode_decimal": 60533
            },
            {
                "icon_id": "4661017",
                "name": "0215路边停车场*",
                "font_class": "lubiantingchechang",
                "unicode": "ec76",
                "unicode_decimal": 60534
            },
            {
                "icon_id": "4661019",
                "name": "0213-路名牌",
                "font_class": "-lumingpai",
                "unicode": "ec77",
                "unicode_decimal": 60535
            },
            {
                "icon_id": "4661020",
                "name": "0407街头座椅",
                "font_class": "jietouzuoyi",
                "unicode": "ec78",
                "unicode_decimal": 60536
            },
            {
                "icon_id": "4661022",
                "name": "0601-重大危险",
                "font_class": "-zhongdaweixian",
                "unicode": "ec79",
                "unicode_decimal": 60537
            },
            {
                "icon_id": "4661130",
                "name": "0209-交通标志牌",
                "font_class": "-jiaotongbiaozhipai",
                "unicode": "ec7a",
                "unicode_decimal": 60538
            },
            {
                "icon_id": "4661132",
                "name": "0303公厕指示牌",
                "font_class": "gongcezhishipai",
                "unicode": "ec7b",
                "unicode_decimal": 60539
            },
            {
                "icon_id": "4682882",
                "name": "方块+",
                "font_class": "fangkuai",
                "unicode": "ec7c",
                "unicode_decimal": 60540
            },
            {
                "icon_id": "4682890",
                "name": "方块-",
                "font_class": "fangkuai-",
                "unicode": "ec7d",
                "unicode_decimal": 60541
            },
            {
                "icon_id": "4686545",
                "name": "刷新",
                "font_class": "shuaxin",
                "unicode": "ec7e",
                "unicode_decimal": 60542
            },
            {
                "icon_id": "4686546",
                "name": "保存",
                "font_class": "baocun",
                "unicode": "ec7f",
                "unicode_decimal": 60543
            },
            {
                "icon_id": "4686547",
                "name": "发布",
                "font_class": "fabu",
                "unicode": "ec80",
                "unicode_decimal": 60544
            },
            {
                "icon_id": "4686548",
                "name": "下一步",
                "font_class": "xiayibu1",
                "unicode": "ec81",
                "unicode_decimal": 60545
            },
            {
                "icon_id": "4686549",
                "name": "上一步",
                "font_class": "shangyibu1",
                "unicode": "ec82",
                "unicode_decimal": 60546
            },
            {
                "icon_id": "4694304",
                "name": "向下占行",
                "font_class": "xiangxiazhanhang",
                "unicode": "ec83",
                "unicode_decimal": 60547
            },
            {
                "icon_id": "4694305",
                "name": "向上占行",
                "font_class": "xiangshangzhanhang",
                "unicode": "ec84",
                "unicode_decimal": 60548
            },
            {
                "icon_id": "4723191",
                "name": "图片加载失败",
                "font_class": "tupianjiazaishibai",
                "unicode": "ec85",
                "unicode_decimal": 60549
            },
            {
                "icon_id": "4733921",
                "name": "服务地球",
                "font_class": "fuwudiqiu",
                "unicode": "ec86",
                "unicode_decimal": 60550
            },
            {
                "icon_id": "4777227",
                "name": "缩小",
                "font_class": "suoxiao",
                "unicode": "ec87",
                "unicode_decimal": 60551
            },
            {
                "icon_id": "4777229",
                "name": "放大",
                "font_class": "fangda",
                "unicode": "ec88",
                "unicode_decimal": 60552
            },
            {
                "icon_id": "4777231",
                "name": "还原画布",
                "font_class": "huanyuanhuabu",
                "unicode": "ec89",
                "unicode_decimal": 60553
            },
            {
                "icon_id": "4777232",
                "name": "全屏",
                "font_class": "quanping",
                "unicode": "ec8a",
                "unicode_decimal": 60554
            },
            {
                "icon_id": "4779612",
                "name": "表单组件-表格",
                "font_class": "biaodanzujian-biaoge1",
                "unicode": "ec8b",
                "unicode_decimal": 60555
            },
            {
                "icon_id": "4780412",
                "name": "API输出",
                "font_class": "APIshuchu",
                "unicode": "ec8c",
                "unicode_decimal": 60556
            },
            {
                "icon_id": "4780413",
                "name": "API接入",
                "font_class": "APIjieru",
                "unicode": "ec8d",
                "unicode_decimal": 60557
            },
            {
                "icon_id": "4893191",
                "name": "文件夹",
                "font_class": "wenjianjia",
                "unicode": "ec8e",
                "unicode_decimal": 60558
            },
            {
                "icon_id": "4893192",
                "name": "DOC",
                "font_class": "DOC",
                "unicode": "ec8f",
                "unicode_decimal": 60559
            },
            {
                "icon_id": "4893193",
                "name": "BMP",
                "font_class": "BMP",
                "unicode": "ec90",
                "unicode_decimal": 60560
            },
            {
                "icon_id": "4893194",
                "name": "GIF",
                "font_class": "GIF",
                "unicode": "ec91",
                "unicode_decimal": 60561
            },
            {
                "icon_id": "4893195",
                "name": "JPG",
                "font_class": "JPG",
                "unicode": "ec92",
                "unicode_decimal": 60562
            },
            {
                "icon_id": "4893196",
                "name": "PNG",
                "font_class": "PNG",
                "unicode": "ec93",
                "unicode_decimal": 60563
            },
            {
                "icon_id": "4893199",
                "name": "未知格式",
                "font_class": "weizhigeshi",
                "unicode": "ec94",
                "unicode_decimal": 60564
            },
            {
                "icon_id": "4896380",
                "name": "更多",
                "font_class": "gengduo",
                "unicode": "ec95",
                "unicode_decimal": 60565
            },
            {
                "icon_id": "4932635",
                "name": "云端下载",
                "font_class": "yunduanxiazai",
                "unicode": "ec96",
                "unicode_decimal": 60566
            },
            {
                "icon_id": "4932636",
                "name": "云端上传",
                "font_class": "yunduanshangchuan",
                "unicode": "ec97",
                "unicode_decimal": 60567
            },
            {
                "icon_id": "4933869",
                "name": "点",
                "font_class": "dian",
                "unicode": "ec98",
                "unicode_decimal": 60568
            },
            {
                "icon_id": "4933870",
                "name": "面",
                "font_class": "mian",
                "unicode": "ec99",
                "unicode_decimal": 60569
            },
            {
                "icon_id": "4933871",
                "name": "线",
                "font_class": "xian",
                "unicode": "ec9a",
                "unicode_decimal": 60570
            },
            {
                "icon_id": "5401578",
                "name": "设备状态",
                "font_class": "shebeizhuangtai",
                "unicode": "ec9b",
                "unicode_decimal": 60571
            },
            {
                "icon_id": "5401579",
                "name": "分组管理",
                "font_class": "fenzuguanli",
                "unicode": "ec9c",
                "unicode_decimal": 60572
            },
            {
                "icon_id": "5401580",
                "name": "快速编排",
                "font_class": "kuaisubianpai",
                "unicode": "ec9d",
                "unicode_decimal": 60573
            },
            {
                "icon_id": "5401581",
                "name": "APP开发",
                "font_class": "APPkaifa",
                "unicode": "ec9e",
                "unicode_decimal": 60574
            },
            {
                "icon_id": "5460559",
                "name": "问题解答",
                "font_class": "wentijieda",
                "unicode": "ec9f",
                "unicode_decimal": 60575
            },
            {
                "icon_id": "5460560",
                "name": "客服",
                "font_class": "kefu",
                "unicode": "eca0",
                "unicode_decimal": 60576
            },
            {
                "icon_id": "5460561",
                "name": "软件开发包",
                "font_class": "ruanjiankaifabao",
                "unicode": "eca1",
                "unicode_decimal": 60577
            },
            {
                "icon_id": "5732757",
                "name": "搜索变小",
                "font_class": "sousuobianxiao",
                "unicode": "eca2",
                "unicode_decimal": 60578
            },
            {
                "icon_id": "5732758",
                "name": "搜索放大",
                "font_class": "sousuofangda",
                "unicode": "eca3",
                "unicode_decimal": 60579
            },
            {
                "icon_id": "5732759",
                "name": "定位",
                "font_class": "dingwei",
                "unicode": "eca4",
                "unicode_decimal": 60580
            },
            {
                "icon_id": "5763920",
                "name": "物模型",
                "font_class": "wumoxing",
                "unicode": "eca5",
                "unicode_decimal": 60581
            },
            {
                "icon_id": "5764445",
                "name": "告警",
                "font_class": "gaojing",
                "unicode": "eca6",
                "unicode_decimal": 60582
            },
            {
                "icon_id": "5767874",
                "name": "任务进程",
                "font_class": "renwujincheng",
                "unicode": "eca7",
                "unicode_decimal": 60583
            },
            {
                "icon_id": "5767876",
                "name": "消息通知",
                "font_class": "xiaoxitongzhi",
                "unicode": "eca8",
                "unicode_decimal": 60584
            },
            {
                "icon_id": "5767877",
                "name": "优惠",
                "font_class": "youhui",
                "unicode": "eca9",
                "unicode_decimal": 60585
            },
            {
                "icon_id": "5767878",
                "name": "告警",
                "font_class": "gaojing1",
                "unicode": "ecaa",
                "unicode_decimal": 60586
            },
            {
                "icon_id": "5767879",
                "name": "执行反馈",
                "font_class": "zhihangfankui",
                "unicode": "ecab",
                "unicode_decimal": 60587
            },
            {
                "icon_id": "5769241",
                "name": "工单确认",
                "font_class": "gongdanqueren",
                "unicode": "ecac",
                "unicode_decimal": 60588
            },
            {
                "icon_id": "5769242",
                "name": "广播",
                "font_class": "guangbo",
                "unicode": "ecad",
                "unicode_decimal": 60589
            },
            {
                "icon_id": "5769243",
                "name": "工单",
                "font_class": "gongdan",
                "unicode": "ecae",
                "unicode_decimal": 60590
            },
            {
                "icon_id": "5882682",
                "name": "消息",
                "font_class": "xiaoxi",
                "unicode": "ecaf",
                "unicode_decimal": 60591
            },
            {
                "icon_id": "5896807",
                "name": "地图-旗",
                "font_class": "ditu-qi",
                "unicode": "ecb0",
                "unicode_decimal": 60592
            },
            {
                "icon_id": "5896808",
                "name": "地图-地标",
                "font_class": "ditu-dibiao",
                "unicode": "ecb1",
                "unicode_decimal": 60593
            },
            {
                "icon_id": "5896809",
                "name": "地图-叉",
                "font_class": "ditu-cha",
                "unicode": "ecb2",
                "unicode_decimal": 60594
            },
            {
                "icon_id": "5896810",
                "name": "地图-气泡",
                "font_class": "ditu-qipao",
                "unicode": "ecb3",
                "unicode_decimal": 60595
            },
            {
                "icon_id": "5896811",
                "name": "地图-图钉",
                "font_class": "ditu-tuding",
                "unicode": "ecb4",
                "unicode_decimal": 60596
            },
            {
                "icon_id": "5896812",
                "name": "地图-环",
                "font_class": "ditu-huan",
                "unicode": "ecb5",
                "unicode_decimal": 60597
            },
            {
                "icon_id": "5896813",
                "name": "地图-星",
                "font_class": "ditu-xing",
                "unicode": "ecb6",
                "unicode_decimal": 60598
            },
            {
                "icon_id": "5896814",
                "name": "地图-圆",
                "font_class": "ditu-yuan",
                "unicode": "ecb7",
                "unicode_decimal": 60599
            },
            {
                "icon_id": "5900851",
                "name": "撤回色块",
                "font_class": "chehuisekuai",
                "unicode": "ecb8",
                "unicode_decimal": 60600
            },
            {
                "icon_id": "5900852",
                "name": "删除色块",
                "font_class": "shanchusekuai",
                "unicode": "ecb9",
                "unicode_decimal": 60601
            },
            {
                "icon_id": "5900853",
                "name": "发布色块",
                "font_class": "fabusekuai",
                "unicode": "ecba",
                "unicode_decimal": 60602
            },
            {
                "icon_id": "5928197",
                "name": "信号",
                "font_class": "xinhao",
                "unicode": "ecbb",
                "unicode_decimal": 60603
            },
            {
                "icon_id": "5928198",
                "name": "蓝牙",
                "font_class": "lanya",
                "unicode": "ecbc",
                "unicode_decimal": 60604
            },
            {
                "icon_id": "5930292",
                "name": "Wi-Fi",
                "font_class": "Wi-Fi",
                "unicode": "ecbd",
                "unicode_decimal": 60605
            },
            {
                "icon_id": "5961297",
                "name": "查询",
                "font_class": "chaxun",
                "unicode": "ecbe",
                "unicode_decimal": 60606
            },
            {
                "icon_id": "5961298",
                "name": "电表",
                "font_class": "dianbiao",
                "unicode": "ecbf",
                "unicode_decimal": 60607
            },
            {
                "icon_id": "5961299",
                "name": "安全",
                "font_class": "anquan",
                "unicode": "ecc0",
                "unicode_decimal": 60608
            },
            {
                "icon_id": "5961300",
                "name": "待办事项",
                "font_class": "daibanshixiang",
                "unicode": "ecc1",
                "unicode_decimal": 60609
            },
            {
                "icon_id": "5961301",
                "name": "冰箱",
                "font_class": "bingxiang",
                "unicode": "ecc2",
                "unicode_decimal": 60610
            },
            {
                "icon_id": "5961302",
                "name": "反射",
                "font_class": "fanshe",
                "unicode": "ecc3",
                "unicode_decimal": 60611
            },
            {
                "icon_id": "5961303",
                "name": "风车",
                "font_class": "fengche",
                "unicode": "ecc4",
                "unicode_decimal": 60612
            },
            {
                "icon_id": "5961304",
                "name": "管道",
                "font_class": "guandao",
                "unicode": "ecc5",
                "unicode_decimal": 60613
            },
            {
                "icon_id": "5961305",
                "name": "规则",
                "font_class": "guize1",
                "unicode": "ecc6",
                "unicode_decimal": 60614
            },
            {
                "icon_id": "5961306",
                "name": "规则引擎",
                "font_class": "guizeyinqing",
                "unicode": "ecc7",
                "unicode_decimal": 60615
            },
            {
                "icon_id": "5961307",
                "name": "货物堆",
                "font_class": "huowudui",
                "unicode": "ecc8",
                "unicode_decimal": 60616
            },
            {
                "icon_id": "5961308",
                "name": "检测器",
                "font_class": "jianceqi",
                "unicode": "ecc9",
                "unicode_decimal": 60617
            },
            {
                "icon_id": "5961309",
                "name": "井盖",
                "font_class": "jinggai",
                "unicode": "ecca",
                "unicode_decimal": 60618
            },
            {
                "icon_id": "5961310",
                "name": "流计算",
                "font_class": "liujisuan",
                "unicode": "eccb",
                "unicode_decimal": 60619
            },
            {
                "icon_id": "5961311",
                "name": "函数",
                "font_class": "hanshu",
                "unicode": "eccc",
                "unicode_decimal": 60620
            },
            {
                "icon_id": "5961312",
                "name": "连接流",
                "font_class": "lianjieliu",
                "unicode": "eccd",
                "unicode_decimal": 60621
            },
            {
                "icon_id": "5961313",
                "name": "路灯",
                "font_class": "ludeng",
                "unicode": "ecce",
                "unicode_decimal": 60622
            },
            {
                "icon_id": "5961314",
                "name": "摄像机",
                "font_class": "shexiangji",
                "unicode": "eccf",
                "unicode_decimal": 60623
            },
            {
                "icon_id": "5961315",
                "name": "人体检测",
                "font_class": "rentijiance",
                "unicode": "ecd0",
                "unicode_decimal": 60624
            },
            {
                "icon_id": "5961316",
                "name": "魔术棒",
                "font_class": "moshubang",
                "unicode": "ecd1",
                "unicode_decimal": 60625
            },
            {
                "icon_id": "5961317",
                "name": "数据挖掘",
                "font_class": "shujuwajue",
                "unicode": "ecd2",
                "unicode_decimal": 60626
            },
            {
                "icon_id": "5961318",
                "name": "网关",
                "font_class": "wangguan",
                "unicode": "ecd3",
                "unicode_decimal": 60627
            },
            {
                "icon_id": "5961319",
                "name": "人脑",
                "font_class": "shenjing",
                "unicode": "ecd4",
                "unicode_decimal": 60628
            },
            {
                "icon_id": "5961320",
                "name": "储存",
                "font_class": "chucun",
                "unicode": "ecd5",
                "unicode_decimal": 60629
            },
            {
                "icon_id": "5961321",
                "name": "AI",
                "font_class": "wuguan",
                "unicode": "ecd6",
                "unicode_decimal": 60630
            },
            {
                "icon_id": "5961322",
                "name": "云端刷新",
                "font_class": "yunduanshuaxin",
                "unicode": "ecd7",
                "unicode_decimal": 60631
            },
            {
                "icon_id": "5961323",
                "name": "运行",
                "font_class": "yunhang",
                "unicode": "ecd8",
                "unicode_decimal": 60632
            },
            {
                "icon_id": "5961324",
                "name": "路由器",
                "font_class": "luyouqi",
                "unicode": "ecd9",
                "unicode_decimal": 60633
            },
            {
                "icon_id": "5961325",
                "name": "bug",
                "font_class": "bug",
                "unicode": "ecda",
                "unicode_decimal": 60634
            },
            {
                "icon_id": "5961326",
                "name": "get",
                "font_class": "get",
                "unicode": "ecdb",
                "unicode_decimal": 60635
            },
            {
                "icon_id": "5961327",
                "name": "PIR",
                "font_class": "PIR",
                "unicode": "ecdc",
                "unicode_decimal": 60636
            },
            {
                "icon_id": "5961328",
                "name": "折线图",
                "font_class": "zhexiantu",
                "unicode": "ecdd",
                "unicode_decimal": 60637
            },
            {
                "icon_id": "5961329",
                "name": "水表",
                "font_class": "shuibiao",
                "unicode": "ecde",
                "unicode_decimal": 60638
            },
            {
                "icon_id": "5961331",
                "name": "js",
                "font_class": "js",
                "unicode": "ecdf",
                "unicode_decimal": 60639
            },
            {
                "icon_id": "5961332",
                "name": "自行车",
                "font_class": "zihangche",
                "unicode": "ece0",
                "unicode_decimal": 60640
            },
            {
                "icon_id": "5961366",
                "name": "列表",
                "font_class": "liebiao",
                "unicode": "ece1",
                "unicode_decimal": 60641
            },
            {
                "icon_id": "5961390",
                "name": "汽车定位",
                "font_class": "qichedingwei",
                "unicode": "ece2",
                "unicode_decimal": 60642
            },
            {
                "icon_id": "5961391",
                "name": "地磁",
                "font_class": "dici",
                "unicode": "ece3",
                "unicode_decimal": 60643
            },
            {
                "icon_id": "5961392",
                "name": "mysql",
                "font_class": "mysql",
                "unicode": "ece4",
                "unicode_decimal": 60644
            },
            {
                "icon_id": "5961393",
                "name": "汽车",
                "font_class": "qiche",
                "unicode": "ece5",
                "unicode_decimal": 60645
            },
            {
                "icon_id": "5961430",
                "name": "神经",
                "font_class": "shenjing1",
                "unicode": "ece6",
                "unicode_decimal": 60646
            },
            {
                "icon_id": "5975445",
                "name": "城市",
                "font_class": "chengshi",
                "unicode": "ece7",
                "unicode_decimal": 60647
            },
            {
                "icon_id": "5982568",
                "name": "告警实心",
                "font_class": "tixingshixin",
                "unicode": "ece8",
                "unicode_decimal": 60648
            },
            {
                "icon_id": "5982851",
                "name": "门磁",
                "font_class": "menci",
                "unicode": "ece9",
                "unicode_decimal": 60649
            },
            {
                "icon_id": "5982852",
                "name": "插座",
                "font_class": "chazuo",
                "unicode": "ecea",
                "unicode_decimal": 60650
            },
            {
                "icon_id": "5982853",
                "name": "燃气监测器",
                "font_class": "ranqijianceqi",
                "unicode": "eceb",
                "unicode_decimal": 60651
            },
            {
                "icon_id": "5982854",
                "name": "开关",
                "font_class": "kaiguan",
                "unicode": "ecec",
                "unicode_decimal": 60652
            },
            {
                "icon_id": "5982855",
                "name": "插头",
                "font_class": "chatou",
                "unicode": "eced",
                "unicode_decimal": 60653
            },
            {
                "icon_id": "5982856",
                "name": "洗衣机",
                "font_class": "xiyiji",
                "unicode": "ecee",
                "unicode_decimal": 60654
            },
            {
                "icon_id": "5982858",
                "name": "一键开关",
                "font_class": "yijiankaiguan",
                "unicode": "ecef",
                "unicode_decimal": 60655
            },
            {
                "icon_id": "5982859",
                "name": "烟雾报警器",
                "font_class": "yanwubaojingqi",
                "unicode": "ecf0",
                "unicode_decimal": 60656
            },
            {
                "icon_id": "5983093",
                "name": "无线电波",
                "font_class": "wuxiandianbo",
                "unicode": "ecf1",
                "unicode_decimal": 60657
            },
            {
                "icon_id": "5993150",
                "name": "复制",
                "font_class": "fuzhi",
                "unicode": "ecf2",
                "unicode_decimal": 60658
            },
            {
                "icon_id": "6061533",
                "name": "删除",
                "font_class": "shanchu",
                "unicode": "ecf3",
                "unicode_decimal": 60659
            },
            {
                "icon_id": "6194670",
                "name": "编辑色块",
                "font_class": "bianjisekuai",
                "unicode": "ecf4",
                "unicode_decimal": 60660
            },
            {
                "icon_id": "6195942",
                "name": "i视频失效",
                "font_class": "ishipinshixiao",
                "unicode": "ecf5",
                "unicode_decimal": 60661
            },
            {
                "icon_id": "6195943",
                "name": "iframe添加",
                "font_class": "iframetianjia",
                "unicode": "ecf6",
                "unicode_decimal": 60662
            },
            {
                "icon_id": "6195944",
                "name": "图片添加",
                "font_class": "tupiantianjia",
                "unicode": "ecf7",
                "unicode_decimal": 60663
            },
            {
                "icon_id": "6237287",
                "name": "列表模式_块",
                "font_class": "liebiaomoshi_kuai",
                "unicode": "ecf8",
                "unicode_decimal": 60664
            },
            {
                "icon_id": "6237288",
                "name": "卡片模式_块",
                "font_class": "qiapianmoshi_kuai",
                "unicode": "ecf9",
                "unicode_decimal": 60665
            },
            {
                "icon_id": "6337453",
                "name": "分栏",
                "font_class": "fenlan",
                "unicode": "ecfa",
                "unicode_decimal": 60666
            },
            {
                "icon_id": "6337454",
                "name": "分割线",
                "font_class": "fengexian",
                "unicode": "ecfb",
                "unicode_decimal": 60667
            },
            {
                "icon_id": "6337455",
                "name": "点赞",
                "font_class": "dianzan",
                "unicode": "ecfc",
                "unicode_decimal": 60668
            },
            {
                "icon_id": "6337456",
                "name": "插入链接",
                "font_class": "charulianjie",
                "unicode": "ecfd",
                "unicode_decimal": 60669
            },
            {
                "icon_id": "6337457",
                "name": "插入图片",
                "font_class": "charutupian",
                "unicode": "ecfe",
                "unicode_decimal": 60670
            },
            {
                "icon_id": "6337458",
                "name": "取消链接",
                "font_class": "quxiaolianjie",
                "unicode": "ecff",
                "unicode_decimal": 60671
            },
            {
                "icon_id": "6337459",
                "name": "无序排列",
                "font_class": "wuxupailie",
                "unicode": "ed00",
                "unicode_decimal": 60672
            },
            {
                "icon_id": "6337460",
                "name": "居中对齐",
                "font_class": "juzhongduiqi",
                "unicode": "ed01",
                "unicode_decimal": 60673
            },
            {
                "icon_id": "6337461",
                "name": "引用",
                "font_class": "yinyong",
                "unicode": "ed02",
                "unicode_decimal": 60674
            },
            {
                "icon_id": "6337462",
                "name": "有序排列",
                "font_class": "youxupailie",
                "unicode": "ed03",
                "unicode_decimal": 60675
            },
            {
                "icon_id": "6337463",
                "name": "右对齐",
                "font_class": "youduiqi",
                "unicode": "ed04",
                "unicode_decimal": 60676
            },
            {
                "icon_id": "6337464",
                "name": "字体代码",
                "font_class": "zitidaima",
                "unicode": "ed05",
                "unicode_decimal": 60677
            },
            {
                "icon_id": "6337465",
                "name": "笑脸",
                "font_class": "xiaolian",
                "unicode": "ed06",
                "unicode_decimal": 60678
            },
            {
                "icon_id": "6337466",
                "name": "字体加粗",
                "font_class": "zitijiacu",
                "unicode": "ed07",
                "unicode_decimal": 60679
            },
            {
                "icon_id": "6337467",
                "name": "字体删除线",
                "font_class": "zitishanchuxian",
                "unicode": "ed08",
                "unicode_decimal": 60680
            },
            {
                "icon_id": "6337468",
                "name": "字体上标",
                "font_class": "zitishangbiao",
                "unicode": "ed09",
                "unicode_decimal": 60681
            },
            {
                "icon_id": "6337469",
                "name": "字体标题",
                "font_class": "zitibiaoti",
                "unicode": "ed0a",
                "unicode_decimal": 60682
            },
            {
                "icon_id": "6337470",
                "name": "字体下划线",
                "font_class": "zitixiahuaxian",
                "unicode": "ed0b",
                "unicode_decimal": 60683
            },
            {
                "icon_id": "6337471",
                "name": "字体斜体",
                "font_class": "zitixieti",
                "unicode": "ed0c",
                "unicode_decimal": 60684
            },
            {
                "icon_id": "6337472",
                "name": "字体颜色",
                "font_class": "zitiyanse",
                "unicode": "ed0d",
                "unicode_decimal": 60685
            },
            {
                "icon_id": "6337473",
                "name": "左对齐",
                "font_class": "zuoduiqi",
                "unicode": "ed0e",
                "unicode_decimal": 60686
            },
            {
                "icon_id": "6337474",
                "name": "字体预览",
                "font_class": "zitiyulan",
                "unicode": "ed0f",
                "unicode_decimal": 60687
            },
            {
                "icon_id": "6337475",
                "name": "字体下标",
                "font_class": "zitixiabiao",
                "unicode": "ed10",
                "unicode_decimal": 60688
            },
            {
                "icon_id": "6337476",
                "name": "左右对齐",
                "font_class": "zuoyouduiqi",
                "unicode": "ed11",
                "unicode_decimal": 60689
            },
            {
                "icon_id": "6337498",
                "name": "编辑",
                "font_class": "tianxie",
                "unicode": "ed12",
                "unicode_decimal": 60690
            },
            {
                "icon_id": "6348675",
                "name": "集成打包",
                "font_class": "huowudui1",
                "unicode": "ed13",
                "unicode_decimal": 60691
            },
            {
                "icon_id": "6348676",
                "name": "硬件",
                "font_class": "yingjian",
                "unicode": "ed14",
                "unicode_decimal": 60692
            },
            {
                "icon_id": "6348833",
                "name": "设备开发",
                "font_class": "shebeikaifa",
                "unicode": "ed15",
                "unicode_decimal": 60693
            },
            {
                "icon_id": "6380878",
                "name": "点赞_块",
                "font_class": "dianzan_kuai",
                "unicode": "ed16",
                "unicode_decimal": 60694
            },
            {
                "icon_id": "6476391",
                "name": "置换",
                "font_class": "zhihuan",
                "unicode": "ed17",
                "unicode_decimal": 60695
            },
            {
                "icon_id": "6482368",
                "name": "托管",
                "font_class": "tuoguan",
                "unicode": "ed18",
                "unicode_decimal": 60696
            },
            {
                "icon_id": "6616926",
                "name": "对勾",
                "font_class": "duigoux",
                "unicode": "ed19",
                "unicode_decimal": 60697
            },
            {
                "icon_id": "6616997",
                "name": "关闭",
                "font_class": "guanbi1",
                "unicode": "ed1a",
                "unicode_decimal": 60698
            },
            {
                "icon_id": "6775641",
                "name": "爱心 _实心",
                "font_class": "aixin_shixin",
                "unicode": "ed1b",
                "unicode_decimal": 60699
            },
            {
                "icon_id": "6775642",
                "name": "燃气泄漏报警器",
                "font_class": "ranqixieloubaojingqi",
                "unicode": "ed1c",
                "unicode_decimal": 60700
            },
            {
                "icon_id": "6775643",
                "name": "电表_实体",
                "font_class": "dianbiao_shiti",
                "unicode": "ed1d",
                "unicode_decimal": 60701
            },
            {
                "icon_id": "6775644",
                "name": "爱心",
                "font_class": "aixin",
                "unicode": "ed1e",
                "unicode_decimal": 60702
            },
            {
                "icon_id": "6775645",
                "name": "水表_实体",
                "font_class": "shuibiao_shiti",
                "unicode": "ed1f",
                "unicode_decimal": 60703
            },
            {
                "icon_id": "6775648",
                "name": "智能消防栓",
                "font_class": "zhinengxiaofangshuan",
                "unicode": "ed20",
                "unicode_decimal": 60704
            },
            {
                "icon_id": "6775689",
                "name": "燃气表_实体",
                "font_class": "ranqibiao_shiti",
                "unicode": "ed21",
                "unicode_decimal": 60705
            },
            {
                "icon_id": "6776381",
                "name": "摄像头_实体",
                "font_class": "shexiangtou_shiti",
                "unicode": "ed22",
                "unicode_decimal": 60706
            },
            {
                "icon_id": "6776383",
                "name": "摄像头_关闭",
                "font_class": "shexiangtou_guanbi",
                "unicode": "ed23",
                "unicode_decimal": 60707
            },
            {
                "icon_id": "6776384",
                "name": "摄像头",
                "font_class": "shexiangtou",
                "unicode": "ed24",
                "unicode_decimal": 60708
            },
            {
                "icon_id": "6776386",
                "name": "声音_实体",
                "font_class": "shengyin_shiti",
                "unicode": "ed25",
                "unicode_decimal": 60709
            },
            {
                "icon_id": "6776387",
                "name": "声音开",
                "font_class": "shengyinkai",
                "unicode": "ed26",
                "unicode_decimal": 60710
            },
            {
                "icon_id": "6776388",
                "name": "收藏_实心",
                "font_class": "shoucang_shixin",
                "unicode": "ed27",
                "unicode_decimal": 60711
            },
            {
                "icon_id": "6776389",
                "name": "收藏",
                "font_class": "shoucang",
                "unicode": "ed28",
                "unicode_decimal": 60712
            },
            {
                "icon_id": "6776390",
                "name": "声音无",
                "font_class": "shengyinwu",
                "unicode": "ed29",
                "unicode_decimal": 60713
            },
            {
                "icon_id": "6776437",
                "name": "声音静音",
                "font_class": "shengyinjingyin",
                "unicode": "ed2a",
                "unicode_decimal": 60714
            },
            {
                "icon_id": "6909426",
                "name": "准备量产",
                "font_class": "zhunbeiliangchan",
                "unicode": "ed2b",
                "unicode_decimal": 60715
            },
            {
                "icon_id": "6909428",
                "name": "设备开发",
                "font_class": "shebeikaifa1",
                "unicode": "ed2c",
                "unicode_decimal": 60716
            },
            {
                "icon_id": "7766709",
                "name": "icon_add",
                "font_class": "icon_add",
                "unicode": "eb8f",
                "unicode_decimal": 60303
            },
            {
                "icon_id": "7766710",
                "name": "icon_addmessage",
                "font_class": "icon_addmessage",
                "unicode": "eb90",
                "unicode_decimal": 60304
            },
            {
                "icon_id": "7766711",
                "name": "icon_addresslist",
                "font_class": "icon_addresslist",
                "unicode": "eb91",
                "unicode_decimal": 60305
            },
            {
                "icon_id": "7766712",
                "name": "icon_affiliations_li",
                "font_class": "icon_affiliations_li",
                "unicode": "eb92",
                "unicode_decimal": 60306
            },
            {
                "icon_id": "7766713",
                "name": "icon_addperson",
                "font_class": "icon_addperson",
                "unicode": "eb93",
                "unicode_decimal": 60307
            },
            {
                "icon_id": "7766714",
                "name": "icon_boss",
                "font_class": "icon_boss",
                "unicode": "eb94",
                "unicode_decimal": 60308
            },
            {
                "icon_id": "7766715",
                "name": "icon_alipay_line",
                "font_class": "icon_alipay_line",
                "unicode": "eb95",
                "unicode_decimal": 60309
            },
            {
                "icon_id": "7766716",
                "name": "icon_addressbook",
                "font_class": "icon_addressbook",
                "unicode": "eb96",
                "unicode_decimal": 60310
            },
            {
                "icon_id": "7766717",
                "name": "icon_at",
                "font_class": "icon_at",
                "unicode": "eb97",
                "unicode_decimal": 60311
            },
            {
                "icon_id": "7766718",
                "name": "icon_airplay",
                "font_class": "icon_airplay",
                "unicode": "eb98",
                "unicode_decimal": 60312
            },
            {
                "icon_id": "7766719",
                "name": "icon_calendar",
                "font_class": "icon_calendar",
                "unicode": "eb99",
                "unicode_decimal": 60313
            },
            {
                "icon_id": "7766720",
                "name": "icon_attestation",
                "font_class": "icon_attestation",
                "unicode": "eb9a",
                "unicode_decimal": 60314
            },
            {
                "icon_id": "7766721",
                "name": "icon_camera",
                "font_class": "icon_camera",
                "unicode": "eb9b",
                "unicode_decimal": 60315
            },
            {
                "icon_id": "7766722",
                "name": "icon_certificate_fil",
                "font_class": "icon_certificate_fil",
                "unicode": "eb9c",
                "unicode_decimal": 60316
            },
            {
                "icon_id": "7766723",
                "name": "icon_coinpurse_line",
                "font_class": "icon_coinpurse_line",
                "unicode": "eb9d",
                "unicode_decimal": 60317
            },
            {
                "icon_id": "7766724",
                "name": "icon_collect",
                "font_class": "icon_collect",
                "unicode": "eb9e",
                "unicode_decimal": 60318
            },
            {
                "icon_id": "7766725",
                "name": "icon_compile",
                "font_class": "icon_compile",
                "unicode": "eb9f",
                "unicode_decimal": 60319
            },
            {
                "icon_id": "7766726",
                "name": "icon_details",
                "font_class": "icon_details",
                "unicode": "eba0",
                "unicode_decimal": 60320
            },
            {
                "icon_id": "7766727",
                "name": "icon_circle_line",
                "font_class": "icon_circle_line",
                "unicode": "eba1",
                "unicode_decimal": 60321
            },
            {
                "icon_id": "7766728",
                "name": "icon_cloud_history",
                "font_class": "icon_cloud_history",
                "unicode": "eba2",
                "unicode_decimal": 60322
            },
            {
                "icon_id": "7766729",
                "name": "icon_community_line",
                "font_class": "icon_community_line",
                "unicode": "eba3",
                "unicode_decimal": 60323
            },
            {
                "icon_id": "7766730",
                "name": "icon_discovery",
                "font_class": "icon_discovery",
                "unicode": "eba4",
                "unicode_decimal": 60324
            },
            {
                "icon_id": "7766731",
                "name": "icon_delete",
                "font_class": "icon_delete",
                "unicode": "eba5",
                "unicode_decimal": 60325
            },
            {
                "icon_id": "7766732",
                "name": "icon_dispose",
                "font_class": "icon_dispose",
                "unicode": "eba6",
                "unicode_decimal": 60326
            },
            {
                "icon_id": "7766733",
                "name": "icon_doc",
                "font_class": "icon_doc",
                "unicode": "eba7",
                "unicode_decimal": 60327
            },
            {
                "icon_id": "7766734",
                "name": "icon_cspace",
                "font_class": "icon_cspace",
                "unicode": "eba8",
                "unicode_decimal": 60328
            },
            {
                "icon_id": "7766735",
                "name": "icon_exchange",
                "font_class": "icon_exchange",
                "unicode": "eba9",
                "unicode_decimal": 60329
            },
            {
                "icon_id": "7766736",
                "name": "icon_ding",
                "font_class": "icon_ding",
                "unicode": "ebaa",
                "unicode_decimal": 60330
            },
            {
                "icon_id": "7766737",
                "name": "icon_down",
                "font_class": "icon_down",
                "unicode": "ebab",
                "unicode_decimal": 60331
            },
            {
                "icon_id": "7766738",
                "name": "icon_dingtalk_line",
                "font_class": "icon_dingtalk_line",
                "unicode": "ebac",
                "unicode_decimal": 60332
            },
            {
                "icon_id": "7766739",
                "name": "icon_gift",
                "font_class": "icon_gift",
                "unicode": "ebad",
                "unicode_decimal": 60333
            },
            {
                "icon_id": "7766740",
                "name": "icon_glass",
                "font_class": "icon_glass",
                "unicode": "ebae",
                "unicode_decimal": 60334
            },
            {
                "icon_id": "7766741",
                "name": "icon_file",
                "font_class": "icon_file",
                "unicode": "ebaf",
                "unicode_decimal": 60335
            },
            {
                "icon_id": "7766742",
                "name": "icon_GPS",
                "font_class": "icon_GPS",
                "unicode": "ebb0",
                "unicode_decimal": 60336
            },
            {
                "icon_id": "7766743",
                "name": "icon_hardware_fill",
                "font_class": "icon_hardware_fill",
                "unicode": "ebb1",
                "unicode_decimal": 60337
            },
            {
                "icon_id": "7766744",
                "name": "icon_HRM",
                "font_class": "icon_HRM",
                "unicode": "ebb2",
                "unicode_decimal": 60338
            },
            {
                "icon_id": "7766745",
                "name": "icon_im_more",
                "font_class": "icon_im_more",
                "unicode": "ebb3",
                "unicode_decimal": 60339
            },
            {
                "icon_id": "7766746",
                "name": "icon_Eapp_line",
                "font_class": "icon_Eapp_line",
                "unicode": "ebb4",
                "unicode_decimal": 60340
            },
            {
                "icon_id": "7766747",
                "name": "icon_group",
                "font_class": "icon_group",
                "unicode": "ebb5",
                "unicode_decimal": 60341
            },
            {
                "icon_id": "7766748",
                "name": "icon_horn",
                "font_class": "icon_horn",
                "unicode": "ebb6",
                "unicode_decimal": 60342
            },
            {
                "icon_id": "7766749",
                "name": "icon_im_face",
                "font_class": "icon_im_face",
                "unicode": "ebb7",
                "unicode_decimal": 60343
            },
            {
                "icon_id": "7766750",
                "name": "icon_homepage",
                "font_class": "icon_homepage",
                "unicode": "ebb8",
                "unicode_decimal": 60344
            },
            {
                "icon_id": "7766751",
                "name": "icon_invite",
                "font_class": "icon_invite",
                "unicode": "ebb9",
                "unicode_decimal": 60345
            },
            {
                "icon_id": "7766752",
                "name": "icon_launch_page",
                "font_class": "icon_launch_page",
                "unicode": "ebba",
                "unicode_decimal": 60346
            },
            {
                "icon_id": "7766753",
                "name": "icon_likegood",
                "font_class": "icon_likegood",
                "unicode": "ebbb",
                "unicode_decimal": 60347
            },
            {
                "icon_id": "7766754",
                "name": "icon_index_line",
                "font_class": "icon_index_line",
                "unicode": "ebbc",
                "unicode_decimal": 60348
            },
            {
                "icon_id": "7766755",
                "name": "icon_live",
                "font_class": "icon_live",
                "unicode": "ebbd",
                "unicode_decimal": 60349
            },
            {
                "icon_id": "7766756",
                "name": "icon_link",
                "font_class": "icon_link",
                "unicode": "ebbe",
                "unicode_decimal": 60350
            },
            {
                "icon_id": "7766757",
                "name": "icon_im_voice",
                "font_class": "icon_im_voice",
                "unicode": "ebbf",
                "unicode_decimal": 60351
            },
            {
                "icon_id": "7766758",
                "name": "icon_mobilephone",
                "font_class": "icon_mobilephone",
                "unicode": "ebc0",
                "unicode_decimal": 60352
            },
            {
                "icon_id": "7766759",
                "name": "icon_dmail",
                "font_class": "icon_dmail",
                "unicode": "ebc1",
                "unicode_decimal": 60353
            },
            {
                "icon_id": "7766760",
                "name": "icon_message",
                "font_class": "icon_message",
                "unicode": "ebc2",
                "unicode_decimal": 60354
            },
            {
                "icon_id": "7766761",
                "name": "icon_new_recruit",
                "font_class": "icon_new_recruit",
                "unicode": "ebc3",
                "unicode_decimal": 60355
            },
            {
                "icon_id": "7766762",
                "name": "icon_little_taget",
                "font_class": "icon_little_taget",
                "unicode": "ebc4",
                "unicode_decimal": 60356
            },
            {
                "icon_id": "7766763",
                "name": "icon_more",
                "font_class": "icon_more",
                "unicode": "ebc5",
                "unicode_decimal": 60357
            },
            {
                "icon_id": "7766764",
                "name": "icon_left",
                "font_class": "icon_left",
                "unicode": "ebc6",
                "unicode_decimal": 60358
            },
            {
                "icon_id": "7766765",
                "name": "icon_next_arrow",
                "font_class": "icon_next_arrow",
                "unicode": "ebc7",
                "unicode_decimal": 60359
            },
            {
                "icon_id": "7766766",
                "name": "icon_notice",
                "font_class": "icon_notice",
                "unicode": "ebc8",
                "unicode_decimal": 60360
            },
            {
                "icon_id": "7766767",
                "name": "icon_nomemo",
                "font_class": "icon_nomemo",
                "unicode": "ebc9",
                "unicode_decimal": 60361
            },
            {
                "icon_id": "7766768",
                "name": "icon_newgroup",
                "font_class": "icon_newgroup",
                "unicode": "ebca",
                "unicode_decimal": 60362
            },
            {
                "icon_id": "7766769",
                "name": "icon_namecard",
                "font_class": "icon_namecard",
                "unicode": "ebcb",
                "unicode_decimal": 60363
            },
            {
                "icon_id": "7766770",
                "name": "icon_phone",
                "font_class": "icon_phone",
                "unicode": "ebcc",
                "unicode_decimal": 60364
            },
            {
                "icon_id": "7766771",
                "name": "icon_qq",
                "font_class": "icon_qq",
                "unicode": "ebcd",
                "unicode_decimal": 60365
            },
            {
                "icon_id": "7766772",
                "name": "icon_photo",
                "font_class": "icon_photo",
                "unicode": "ebce",
                "unicode_decimal": 60366
            },
            {
                "icon_id": "7766773",
                "name": "icon_medal",
                "font_class": "icon_medal",
                "unicode": "ebcf",
                "unicode_decimal": 60367
            },
            {
                "icon_id": "7766774",
                "name": "icon_redpacket",
                "font_class": "icon_redpacket",
                "unicode": "ebd0",
                "unicode_decimal": 60368
            },
            {
                "icon_id": "7766775",
                "name": "icon_patriarch",
                "font_class": "icon_patriarch",
                "unicode": "ebd1",
                "unicode_decimal": 60369
            },
            {
                "icon_id": "7766776",
                "name": "icon_roundclose",
                "font_class": "icon_roundclose",
                "unicode": "ebd2",
                "unicode_decimal": 60370
            },
            {
                "icon_id": "7766777",
                "name": "icon_im_keyboard",
                "font_class": "icon_im_keyboard",
                "unicode": "ebd3",
                "unicode_decimal": 60371
            },
            {
                "icon_id": "7766778",
                "name": "icon_roundreduce",
                "font_class": "icon_roundreduce",
                "unicode": "ebd4",
                "unicode_decimal": 60372
            },
            {
                "icon_id": "7766779",
                "name": "icon_railway",
                "font_class": "icon_railway",
                "unicode": "ebd5",
                "unicode_decimal": 60373
            },
            {
                "icon_id": "7766780",
                "name": "icon_QRcode",
                "font_class": "icon_QRcode",
                "unicode": "ebd6",
                "unicode_decimal": 60374
            },
            {
                "icon_id": "7766781",
                "name": "icon_savememo",
                "font_class": "icon_savememo",
                "unicode": "ebd7",
                "unicode_decimal": 60375
            },
            {
                "icon_id": "7766782",
                "name": "icon_roundadd",
                "font_class": "icon_roundadd",
                "unicode": "ebd8",
                "unicode_decimal": 60376
            },
            {
                "icon_id": "7766783",
                "name": "icon_refresh",
                "font_class": "icon_refresh",
                "unicode": "ebd9",
                "unicode_decimal": 60377
            },
            {
                "icon_id": "7766784",
                "name": "icon_search",
                "font_class": "icon_search",
                "unicode": "ebda",
                "unicode_decimal": 60378
            },
            {
                "icon_id": "7766785",
                "name": "icon_scan",
                "font_class": "icon_scan",
                "unicode": "ebdb",
                "unicode_decimal": 60379
            },
            {
                "icon_id": "7766786",
                "name": "icon_send",
                "font_class": "icon_send",
                "unicode": "ebdc",
                "unicode_decimal": 60380
            },
            {
                "icon_id": "7766787",
                "name": "icon_principal",
                "font_class": "icon_principal",
                "unicode": "ebdd",
                "unicode_decimal": 60381
            },
            {
                "icon_id": "7766788",
                "name": "icon_service",
                "font_class": "icon_service",
                "unicode": "ebde",
                "unicode_decimal": 60382
            },
            {
                "icon_id": "7766789",
                "name": "icon_scan_namecard",
                "font_class": "icon_scan_namecard",
                "unicode": "ebdf",
                "unicode_decimal": 60383
            },
            {
                "icon_id": "7766790",
                "name": "icon_secret",
                "font_class": "icon_secret",
                "unicode": "ebe0",
                "unicode_decimal": 60384
            },
            {
                "icon_id": "7766791",
                "name": "icon_share",
                "font_class": "icon_share",
                "unicode": "ebe1",
                "unicode_decimal": 60385
            },
            {
                "icon_id": "7766792",
                "name": "icon_signin_line",
                "font_class": "icon_signin_line",
                "unicode": "ebe2",
                "unicode_decimal": 60386
            },
            {
                "icon_id": "7766793",
                "name": "icon_sms",
                "font_class": "icon_sms",
                "unicode": "ebe3",
                "unicode_decimal": 60387
            },
            {
                "icon_id": "7766794",
                "name": "icon_sketch",
                "font_class": "icon_sketch",
                "unicode": "ebe4",
                "unicode_decimal": 60388
            },
            {
                "icon_id": "7766795",
                "name": "icon_setting",
                "font_class": "icon_setting",
                "unicode": "ebe5",
                "unicode_decimal": 60389
            },
            {
                "icon_id": "7766796",
                "name": "icon_signal",
                "font_class": "icon_signal",
                "unicode": "ebe6",
                "unicode_decimal": 60390
            },
            {
                "icon_id": "7766797",
                "name": "icon_skin",
                "font_class": "icon_skin",
                "unicode": "ebe7",
                "unicode_decimal": 60391
            },
            {
                "icon_id": "7766798",
                "name": "icon_star",
                "font_class": "icon_star",
                "unicode": "ebe8",
                "unicode_decimal": 60392
            },
            {
                "icon_id": "7766799",
                "name": "icon_subordinate",
                "font_class": "icon_subordinate",
                "unicode": "ebe9",
                "unicode_decimal": 60393
            },
            {
                "icon_id": "7766800",
                "name": "icon_task",
                "font_class": "icon_task",
                "unicode": "ebea",
                "unicode_decimal": 60394
            },
            {
                "icon_id": "7766801",
                "name": "icon_statistics",
                "font_class": "icon_statistics",
                "unicode": "ebeb",
                "unicode_decimal": 60395
            },
            {
                "icon_id": "7766802",
                "name": "icon_threeline_fill",
                "font_class": "icon_threeline_fill",
                "unicode": "ebec",
                "unicode_decimal": 60396
            },
            {
                "icon_id": "7766803",
                "name": "icon_study",
                "font_class": "icon_study",
                "unicode": "ebed",
                "unicode_decimal": 60397
            },
            {
                "icon_id": "7766804",
                "name": "icon_voice",
                "font_class": "icon_voice",
                "unicode": "ebee",
                "unicode_decimal": 60398
            },
            {
                "icon_id": "7766805",
                "name": "icon_square",
                "font_class": "icon_square",
                "unicode": "ebef",
                "unicode_decimal": 60399
            },
            {
                "icon_id": "7766806",
                "name": "icon_wechat",
                "font_class": "icon_wechat",
                "unicode": "ebf0",
                "unicode_decimal": 60400
            },
            {
                "icon_id": "7766807",
                "name": "icon_sport",
                "font_class": "icon_sport",
                "unicode": "ebf1",
                "unicode_decimal": 60401
            },
            {
                "icon_id": "7766808",
                "name": "icon_work",
                "font_class": "icon_work",
                "unicode": "ebf2",
                "unicode_decimal": 60402
            },
            {
                "icon_id": "7766809",
                "name": "icon_warn",
                "font_class": "icon_warn",
                "unicode": "ebf3",
                "unicode_decimal": 60403
            },
            {
                "icon_id": "7766810",
                "name": "icon_workmore",
                "font_class": "icon_workmore",
                "unicode": "ebf4",
                "unicode_decimal": 60404
            },
            {
                "icon_id": "7766811",
                "name": "icon_safety",
                "font_class": "icon_safety",
                "unicode": "ebf5",
                "unicode_decimal": 60405
            },
            {
                "icon_id": "7766812",
                "name": "icon_workset",
                "font_class": "icon_workset",
                "unicode": "ebf6",
                "unicode_decimal": 60406
            },
            {
                "icon_id": "7766813",
                "name": "icon_voipphone",
                "font_class": "icon_voipphone",
                "unicode": "ebf7",
                "unicode_decimal": 60407
            },
            {
                "icon_id": "7766814",
                "name": "icon_shield",
                "font_class": "icon_shield",
                "unicode": "ebf8",
                "unicode_decimal": 60408
            },
            {
                "icon_id": "7766815",
                "name": "icon_shakehands",
                "font_class": "icon_shakehands",
                "unicode": "ebf9",
                "unicode_decimal": 60409
            },
            {
                "icon_id": "7766816",
                "name": "icon_video",
                "font_class": "icon_video",
                "unicode": "ebfa",
                "unicode_decimal": 60410
            },
            {
                "icon_id": "7766817",
                "name": "icon_task_done",
                "font_class": "icon_task_done",
                "unicode": "ebfb",
                "unicode_decimal": 60411
            },
            {
                "icon_id": "7766818",
                "name": "icon_meeting",
                "font_class": "icon_meeting",
                "unicode": "ebfc",
                "unicode_decimal": 60412
            },
            {
                "icon_id": "7766819",
                "name": "icon_synergy",
                "font_class": "icon_synergy",
                "unicode": "ebfd",
                "unicode_decimal": 60413
            },
            {
                "icon_id": "7766820",
                "name": "icon_workfile_line",
                "font_class": "icon_workfile_line",
                "unicode": "ebfe",
                "unicode_decimal": 60414
            },
            {
                "icon_id": "7772174",
                "name": "icon_approval_fill",
                "font_class": "icon_approval_fill",
                "unicode": "ebff",
                "unicode_decimal": 60415
            },
            {
                "icon_id": "7772175",
                "name": "icon_addresslist_fil",
                "font_class": "icon_addresslist_fil",
                "unicode": "ec00",
                "unicode_decimal": 60416
            },
            {
                "icon_id": "7772176",
                "name": "icon_cmail",
                "font_class": "icon_cmail",
                "unicode": "ec01",
                "unicode_decimal": 60417
            },
            {
                "icon_id": "7772177",
                "name": "icon_collect_fill",
                "font_class": "icon_collect_fill",
                "unicode": "ec02",
                "unicode_decimal": 60418
            },
            {
                "icon_id": "7772178",
                "name": "icon_boss_fill",
                "font_class": "icon_boss_fill",
                "unicode": "ec03",
                "unicode_decimal": 60419
            },
            {
                "icon_id": "7772179",
                "name": "icon_addressbook_fil",
                "font_class": "icon_addressbook_fil",
                "unicode": "ec04",
                "unicode_decimal": 60420
            },
            {
                "icon_id": "7772180",
                "name": "icon_bizcall_fill",
                "font_class": "icon_bizcall_fill",
                "unicode": "ec05",
                "unicode_decimal": 60421
            },
            {
                "icon_id": "7772181",
                "name": "icon_calendar_fill",
                "font_class": "icon_calendar_fill",
                "unicode": "ec06",
                "unicode_decimal": 60422
            },
            {
                "icon_id": "7772182",
                "name": "icon_cspace_fill",
                "font_class": "icon_cspace_fill",
                "unicode": "ec07",
                "unicode_decimal": 60423
            },
            {
                "icon_id": "7772183",
                "name": "icon_delete_fill",
                "font_class": "icon_delete_fill",
                "unicode": "ec08",
                "unicode_decimal": 60424
            },
            {
                "icon_id": "7772184",
                "name": "icon_doc_fill",
                "font_class": "icon_doc_fill",
                "unicode": "ec09",
                "unicode_decimal": 60425
            },
            {
                "icon_id": "7772185",
                "name": "icon_camera_fill",
                "font_class": "icon_camera_fill",
                "unicode": "ec0a",
                "unicode_decimal": 60426
            },
            {
                "icon_id": "7772186",
                "name": "icon_copyto",
                "font_class": "icon_copyto",
                "unicode": "ec0b",
                "unicode_decimal": 60427
            },
            {
                "icon_id": "7772187",
                "name": "icon_dingtalk",
                "font_class": "icon_dingtalk",
                "unicode": "ec0c",
                "unicode_decimal": 60428
            },
            {
                "icon_id": "7772188",
                "name": "icon_Eapp",
                "font_class": "icon_Eapp",
                "unicode": "ec0d",
                "unicode_decimal": 60429
            },
            {
                "icon_id": "7772189",
                "name": "icon_ding_ding_fill",
                "font_class": "icon_ding_ding_fill",
                "unicode": "ec0e",
                "unicode_decimal": 60430
            },
            {
                "icon_id": "7772190",
                "name": "icon_file_fill",
                "font_class": "icon_file_fill",
                "unicode": "ec0f",
                "unicode_decimal": 60431
            },
            {
                "icon_id": "7772191",
                "name": "icon_dmail_fill",
                "font_class": "icon_dmail_fill",
                "unicode": "ec10",
                "unicode_decimal": 60432
            },
            {
                "icon_id": "7772192",
                "name": "icon_conf_video_fill",
                "font_class": "icon_conf_video_fill",
                "unicode": "ec11",
                "unicode_decimal": 60433
            },
            {
                "icon_id": "7772193",
                "name": "icon_gather_fill",
                "font_class": "icon_gather_fill",
                "unicode": "ec12",
                "unicode_decimal": 60434
            },
            {
                "icon_id": "7772194",
                "name": "icon_Inbox",
                "font_class": "icon_Inbox",
                "unicode": "ec13",
                "unicode_decimal": 60435
            },
            {
                "icon_id": "7772195",
                "name": "icon_coinpurse",
                "font_class": "icon_coinpurse",
                "unicode": "ec14",
                "unicode_decimal": 60436
            },
            {
                "icon_id": "7772196",
                "name": "icon_certification_f",
                "font_class": "icon_certification_f",
                "unicode": "ec15",
                "unicode_decimal": 60437
            },
            {
                "icon_id": "7772197",
                "name": "icon_exchange_fill",
                "font_class": "icon_exchange_fill",
                "unicode": "ec16",
                "unicode_decimal": 60438
            },
            {
                "icon_id": "7772198",
                "name": "icon_inform_fill",
                "font_class": "icon_inform_fill",
                "unicode": "ec17",
                "unicode_decimal": 60439
            },
            {
                "icon_id": "7772199",
                "name": "icon_discovery_fill",
                "font_class": "icon_discovery_fill",
                "unicode": "ec18",
                "unicode_decimal": 60440
            },
            {
                "icon_id": "7772200",
                "name": "icon_likegood_fill",
                "font_class": "icon_likegood_fill",
                "unicode": "ec19",
                "unicode_decimal": 60441
            },
            {
                "icon_id": "7772201",
                "name": "icon_gps_fill",
                "font_class": "icon_gps_fill",
                "unicode": "ec1a",
                "unicode_decimal": 60442
            },
            {
                "icon_id": "7772202",
                "name": "icon_dingtab",
                "font_class": "icon_dingtab",
                "unicode": "ec1b",
                "unicode_decimal": 60443
            },
            {
                "icon_id": "7772203",
                "name": "icon_invite_fill",
                "font_class": "icon_invite_fill",
                "unicode": "ec1c",
                "unicode_decimal": 60444
            },
            {
                "icon_id": "7772204",
                "name": "icon_launch_page_fil",
                "font_class": "icon_launch_page_fil",
                "unicode": "ec1d",
                "unicode_decimal": 60445
            },
            {
                "icon_id": "7772205",
                "name": "icon_homepage_fill",
                "font_class": "icon_homepage_fill",
                "unicode": "ec1e",
                "unicode_decimal": 60446
            },
            {
                "icon_id": "7772206",
                "name": "icon_gift_fill",
                "font_class": "icon_gift_fill",
                "unicode": "ec1f",
                "unicode_decimal": 60447
            },
            {
                "icon_id": "7772207",
                "name": "icon_medal_fill",
                "font_class": "icon_medal_fill",
                "unicode": "ec20",
                "unicode_decimal": 60448
            },
            {
                "icon_id": "7772208",
                "name": "icon_journal_fill",
                "font_class": "icon_journal_fill",
                "unicode": "ec21",
                "unicode_decimal": 60449
            },
            {
                "icon_id": "7772209",
                "name": "icon_memo",
                "font_class": "icon_memo",
                "unicode": "ec22",
                "unicode_decimal": 60450
            },
            {
                "icon_id": "7772210",
                "name": "icon_live_fill",
                "font_class": "icon_live_fill",
                "unicode": "ec23",
                "unicode_decimal": 60451
            },
            {
                "icon_id": "7772211",
                "name": "icon_message_fill",
                "font_class": "icon_message_fill",
                "unicode": "ec24",
                "unicode_decimal": 60452
            },
            {
                "icon_id": "7772212",
                "name": "icon_meeting_fill",
                "font_class": "icon_meeting_fill",
                "unicode": "ec25",
                "unicode_decimal": 60453
            },
            {
                "icon_id": "7772213",
                "name": "icon_newapplication_",
                "font_class": "icon_newapplication_",
                "unicode": "ec26",
                "unicode_decimal": 60454
            },
            {
                "icon_id": "7772214",
                "name": "icon_people_fill",
                "font_class": "icon_people_fill",
                "unicode": "ec27",
                "unicode_decimal": 60455
            },
            {
                "icon_id": "7772215",
                "name": "icon_photo_fill",
                "font_class": "icon_photo_fill",
                "unicode": "ec28",
                "unicode_decimal": 60456
            },
            {
                "icon_id": "7772216",
                "name": "icon_new_recruit_fil",
                "font_class": "icon_new_recruit_fil",
                "unicode": "ec29",
                "unicode_decimal": 60457
            },
            {
                "icon_id": "7772217",
                "name": "icon_phone_fill",
                "font_class": "icon_phone_fill",
                "unicode": "ec2a",
                "unicode_decimal": 60458
            },
            {
                "icon_id": "7772218",
                "name": "icon_ping",
                "font_class": "icon_ping",
                "unicode": "ec2b",
                "unicode_decimal": 60459
            },
            {
                "icon_id": "7772219",
                "name": "icon_qq_fill",
                "font_class": "icon_qq_fill",
                "unicode": "ec2c",
                "unicode_decimal": 60460
            },
            {
                "icon_id": "7772220",
                "name": "icon_report_fill",
                "font_class": "icon_report_fill",
                "unicode": "ec2d",
                "unicode_decimal": 60461
            },
            {
                "icon_id": "7772221",
                "name": "icon_roundreduce_fil",
                "font_class": "icon_roundreduce_fil",
                "unicode": "ec2e",
                "unicode_decimal": 60462
            },
            {
                "icon_id": "7772222",
                "name": "icon_namecard_fill",
                "font_class": "icon_namecard_fill",
                "unicode": "ec2f",
                "unicode_decimal": 60463
            },
            {
                "icon_id": "7772223",
                "name": "icon_safety_fill",
                "font_class": "icon_safety_fill",
                "unicode": "ec30",
                "unicode_decimal": 60464
            },
            {
                "icon_id": "7772224",
                "name": "icon_redpacket_fill",
                "font_class": "icon_redpacket_fill",
                "unicode": "ec31",
                "unicode_decimal": 60465
            },
            {
                "icon_id": "7772225",
                "name": "icon_replieslist",
                "font_class": "icon_replieslist",
                "unicode": "ec32",
                "unicode_decimal": 60466
            },
            {
                "icon_id": "7772226",
                "name": "icon_roundadd_fill",
                "font_class": "icon_roundadd_fill",
                "unicode": "ec33",
                "unicode_decimal": 60467
            },
            {
                "icon_id": "7772227",
                "name": "icon_service_fill",
                "font_class": "icon_service_fill",
                "unicode": "ec34",
                "unicode_decimal": 60468
            },
            {
                "icon_id": "7772228",
                "name": "icon_newgroup_fill",
                "font_class": "icon_newgroup_fill",
                "unicode": "ec35",
                "unicode_decimal": 60469
            },
            {
                "icon_id": "7772229",
                "name": "icon_study_fill",
                "font_class": "icon_study_fill",
                "unicode": "ec36",
                "unicode_decimal": 60470
            },
            {
                "icon_id": "7772230",
                "name": "icon_star_fill",
                "font_class": "icon_star_fill",
                "unicode": "ec37",
                "unicode_decimal": 60471
            },
            {
                "icon_id": "7772231",
                "name": "icon_signal_fill",
                "font_class": "icon_signal_fill",
                "unicode": "ec38",
                "unicode_decimal": 60472
            },
            {
                "icon_id": "7772232",
                "name": "icon_task_checkbox_d",
                "font_class": "icon_task_checkbox_d",
                "unicode": "ec39",
                "unicode_decimal": 60473
            },
            {
                "icon_id": "7772233",
                "name": "icon_setting_fill",
                "font_class": "icon_setting_fill",
                "unicode": "ec3a",
                "unicode_decimal": 60474
            },
            {
                "icon_id": "7772234",
                "name": "icon_signin",
                "font_class": "icon_signin",
                "unicode": "ec3b",
                "unicode_decimal": 60475
            },
            {
                "icon_id": "7772235",
                "name": "icon_skin_fill",
                "font_class": "icon_skin_fill",
                "unicode": "ec3c",
                "unicode_decimal": 60476
            },
            {
                "icon_id": "7772236",
                "name": "icon_shakehands_fill",
                "font_class": "icon_shakehands_fill",
                "unicode": "ec3d",
                "unicode_decimal": 60477
            },
            {
                "icon_id": "7772237",
                "name": "icon_sketch_fill",
                "font_class": "icon_sketch_fill",
                "unicode": "ec3e",
                "unicode_decimal": 60478
            },
            {
                "icon_id": "7772238",
                "name": "icon_work_fill",
                "font_class": "icon_work_fill",
                "unicode": "ec3f",
                "unicode_decimal": 60479
            },
            {
                "icon_id": "7772239",
                "name": "icon_statistics_fill",
                "font_class": "icon_statistics_fill",
                "unicode": "ec40",
                "unicode_decimal": 60480
            },
            {
                "icon_id": "7772240",
                "name": "icon_video_fill",
                "font_class": "icon_video_fill",
                "unicode": "ec41",
                "unicode_decimal": 60481
            },
            {
                "icon_id": "7772241",
                "name": "icon_trashcan",
                "font_class": "icon_trashcan",
                "unicode": "ec42",
                "unicode_decimal": 60482
            },
            {
                "icon_id": "7772242",
                "name": "icon_synergy_fill 2",
                "font_class": "icon_synergy_fill",
                "unicode": "ec43",
                "unicode_decimal": 60483
            },
            {
                "icon_id": "7772243",
                "name": "icon_warn_fill",
                "font_class": "icon_warn_fill",
                "unicode": "ec44",
                "unicode_decimal": 60484
            },
            {
                "icon_id": "7772244",
                "name": "icon_roundclose_fill",
                "font_class": "icon_roundclose_fill",
                "unicode": "ec45",
                "unicode_decimal": 60485
            },
            {
                "icon_id": "7947379",
                "name": "空心问号",
                "font_class": "kongxinwenhao",
                "unicode": "ed2d",
                "unicode_decimal": 60717
            },
            {
                "icon_id": "7947748",
                "name": "错误空心",
                "font_class": "cuowukongxin",
                "unicode": "ed2e",
                "unicode_decimal": 60718
            },
            {
                "icon_id": "7947749",
                "name": "方块",
                "font_class": "fangkuai1",
                "unicode": "ed2f",
                "unicode_decimal": 60719
            },
            {
                "icon_id": "7947750",
                "name": "方块+",
                "font_class": "fangkuai2",
                "unicode": "ed30",
                "unicode_decimal": 60720
            },
            {
                "icon_id": "7947751",
                "name": "控件选中",
                "font_class": "kongjianxuanzhong1",
                "unicode": "ed31",
                "unicode_decimal": 60721
            },
            {
                "icon_id": "7947752",
                "name": "空心对勾",
                "font_class": "kongxinduigou1",
                "unicode": "ed32",
                "unicode_decimal": 60722
            },
            {
                "icon_id": "7947753",
                "name": "信息空心",
                "font_class": "xinxikongxin",
                "unicode": "ed33",
                "unicode_decimal": 60723
            },
            {
                "icon_id": "7947754",
                "name": "控件",
                "font_class": "kongjian",
                "unicode": "ed34",
                "unicode_decimal": 60724
            },
            {
                "icon_id": "7947755",
                "name": "告警空心",
                "font_class": "gaojingkongxin",
                "unicode": "ed35",
                "unicode_decimal": 60725
            },
            {
                "icon_id": "7954334",
                "name": "对勾_块",
                "font_class": "duigou_kuai",
                "unicode": "ed36",
                "unicode_decimal": 60726
            },
            {
                "icon_id": "7954390",
                "name": "错叉_块",
                "font_class": "cuocha_kuai",
                "unicode": "ed37",
                "unicode_decimal": 60727
            },
            {
                "icon_id": "7956834",
                "name": "加_色块",
                "font_class": "jia_sekuai",
                "unicode": "ed38",
                "unicode_decimal": 60728
            },
            {
                "icon_id": "7956835",
                "name": "减_色块",
                "font_class": "jian_sekuai",
                "unicode": "ed39",
                "unicode_decimal": 60729
            },
            {
                "icon_id": "8481279",
                "name": "分享方式",
                "font_class": "fenxiangfangshi",
                "unicode": "ed3a",
                "unicode_decimal": 60730
            }
        ]
    };



    var IconPicker =function () {
        this.v = '0.1.beta';
    }, _MOD = 'iconPicker',
        _this = this,
        $ = layui.jquery,
        laypage = layui.laypage,
        form = layui.form,
        BODY = 'body',
        TIPS = '请选择图标';

    /**
     * 渲染组件
     */
    IconPicker.prototype.render = function(options){
        var opts = options,
            // DOM选择器
            elem = opts.elem,
            // 数据类型：fontClass/unicode
            type = opts.type == null ? 'fontClass' : opts.type,
            // 是否分页：true/false
            page = opts.page,
            // 每页显示数量
            limit = limit == null ? 12 : opts.limit,
            // 是否开启搜索：true/false
            search = opts.search == null ? true : opts.search,
            // 点击回调
            click = opts.click,
            // json数据
            data = {},
            // 唯一标识
            tmp = new Date().getTime(),
            // 是否使用的class数据
            isFontClass = opts.type === 'fontClass',
            TITLE = 'layui-select-title',
            TITLE_ID = 'layui-select-title-' + tmp,
            ICON_BODY = 'layui-iconpicker-' + tmp,
            PICKER_BODY = 'layui-iconpicker-body-' + tmp,
            PAGE_ID = 'layui-iconpicker-page-' + tmp,
            LIST_BOX = 'layui-iconpicker-list-box',
            selected = 'layui-form-selected',
            unselect = 'layui-unselect';

        var a = {
            init: function () {
                data = common.getData[type]();

                a.hideElem().createSelect().createBody().toggleSelect();
                common.loadCss();
                return a;
            },
            /**
             * 隐藏elem
             */
            hideElem: function () {
                $(elem).hide();
                return a;
            },
            /**
             * 绘制select下拉选择框
             */
            createSelect: function () {
                var selectHtml = '<div class="layui-iconpicker layui-unselect layui-form-select" id="'+ ICON_BODY +'">' +
                    '<div class="'+ TITLE +'" id="'+ TITLE_ID +'">' +
                        '<div class="layui-iconpicker-item">'+
                            '<span class="layui-iconpicker-icon layui-unselect">' +
                                '<i class="layui-icon">&#xe617;</i>' +
                            '</span>'+
                            '<i class="layui-edge"></i>' +
                        '</div>'+
                    '</div>' +
                    '<div class="layui-anim layui-anim-upbit" style="">' +
                        '123' +
                    '</div>';
                $(elem).after(selectHtml);
                return a;
            },
            /**
             * 展开/折叠下拉框
             */
            toggleSelect: function () {
                var item = '#' + TITLE_ID + ' .layui-iconpicker-item,#' + TITLE_ID + ' .layui-iconpicker-item .layui-edge';
                a.event('click', item, function (e) {
                    console.log('xxxx');
                    var $icon = $('#' + ICON_BODY);
                    if ($icon.hasClass(selected)) {
                        $icon.removeClass(selected).addClass(unselect);
                    } else {
                        $icon.addClass(selected).removeClass(unselect);
                    }
                    e.stopPropagation();
                });
                return a;
            },
            /**
             * 绘制主体部分
             */
            createBody: function () {
                // 获取数据
                var searchHtml = '';

                if (search) {
                    searchHtml = '<div class="layui-iconpicker-search">' +
                        '<input class="layui-input">' +
                        '<i class="layui-icon">&#xe615;</i>' +
                        '</div>';
                }

                // 组合dom
                var bodyHtml = '<div class="layui-iconpicker-body" id="'+ PICKER_BODY +'">' +
                    searchHtml +
                        '<div class="'+ LIST_BOX +'"></div> '+
                     '</div>';
                $('#' + ICON_BODY).find('.layui-anim').eq(0).html(bodyHtml);
                a.search().createList().check().page();

                return a;
            },
            /**
             * 绘制图标列表
             * @param text 模糊查询关键字
             * @returns {string}
             */
            createList: function (text) {
                var d = data,
                    l = d.length,
                    pageHtml = '',
                    listHtml = $('<div class="layui-iconpicker-list">')//'<div class="layui-iconpicker-list">';

                // 计算分页数据
                var _limit = limit, // 每页显示数量
                    _pages = l % _limit === 0 ? l / _limit : parseInt(l / _limit + 1), // 总计多少页
                    _id = PAGE_ID;

                // 图标列表
                var icons = [];

                for (var i = 0; i < l; i++) {
                    var obj = d[i];

                    // 判断是否模糊查询
                    if (text && obj.indexOf(text) === -1) {
                        continue;
                    }

                    // 每个图标dom
                    var icon = '<div class="layui-iconpicker-icon-item" title="'+ obj +'">';
                    if (isFontClass){
                        icon += '<i class="layui-icon  '+ obj +'"></i>';
                    } else {
                        icon += '<i class="layui-icon  ">'+ obj.replace('amp;', '') +'</i>';
                    }
                    icon += '</div>';

                    icons.push(icon);
                }

                // 查询出图标后再分页
                l = icons.length;
                _pages = l % _limit === 0 ? l / _limit : parseInt(l / _limit + 1);
                for (var i = 0; i < _pages; i++) {
                    // 按limit分块
                    var lm = $('<div class="layui-iconpicker-icon-limit" id="layui-iconpicker-icon-limit-'+ (i+1) +'">');

                    for (var j = i * _limit; j < (i+1) * _limit && j < l; j++) {
                        lm.append(icons[j]);
                    }

                    listHtml.append(lm);
                }

                // 无数据
                if (l === 0) {
                    listHtml.append('<p class="layui-iconpicker-tips">无数据</p>');
                }

                // 判断是否分页
                if (page){
                    $('#' + PICKER_BODY).addClass('layui-iconpicker-body-page');
                    pageHtml = '<div class="layui-iconpicker-page" id="'+ PAGE_ID +'">' +
                        '<div class="layui-iconpicker-page-count">' +
                        '<span id="'+ PAGE_ID +'-current">1</span>/' +
                        '<span id="'+ PAGE_ID +'-pages">'+ _pages +'</span>' +
                        ' (<span id="'+ PAGE_ID +'-length">'+ l +'</span>)' +
                        '</div>' +
                        '<div class="layui-iconpicker-page-operate">' +
                        '<i class="layui-icon" id="'+ PAGE_ID +'-prev" data-index="0" prev>&#xe603;</i> ' +
                        '<i class="layui-icon" id="'+ PAGE_ID +'-next" data-index="2" next>&#xe602;</i> ' +
                        '</div>' +
                        '</div>';
                }


                $('#' + ICON_BODY).find('.layui-anim').find('.' + LIST_BOX).html('').append(listHtml).append(pageHtml);
                return a;
            },
            // 分页
            page: function () {
                var icon = '#' + PAGE_ID + ' .layui-iconpicker-page-operate .layui-icon';

                $(icon).unbind('click');
                a.event('click', icon, function (e) {
                   var elem = e.currentTarget,
                       total = parseInt($('#' +PAGE_ID + '-pages').html()),
                       isPrev = $(elem).attr('prev') !== undefined,
                       // 按钮上标的页码
                       index = parseInt($(elem).attr('data-index')),
                       $cur = $('#' +PAGE_ID + '-current'),
                       // 点击时正在显示的页码
                       current = parseInt($cur.html());

                    // 分页数据
                    if (isPrev && current > 1) {
                        current=current-1;
                        $(icon + '[prev]').attr('data-index', current);
                    } else if (!isPrev && current < total){
                        current=current+1;
                        $(icon + '[next]').attr('data-index', current);
                    }
                    $cur.html(current);

                    // 图标数据
                    $('.layui-iconpicker-icon-limit').hide();
                    $('#layui-iconpicker-icon-limit-' + current).show();
                    e.stopPropagation();
                });
                return a;
            },
            /**
             * 搜索
             */
            search: function () {
                var item = '#' + PICKER_BODY + ' .layui-iconpicker-search .layui-input';
                a.event('input propertychange', item, function (e) {
                    var elem = e.target,
                        t = $(elem).val();
                    a.createList(t);
                });
                a.event('click', item, function (e) {
                    e.stopPropagation();
                });
                return a;
            },
            /**
             * 点击选中图标
             */
            check: function () {
                var item = '#' + PICKER_BODY + ' .layui-iconpicker-icon-item';
                a.event('click', item, function (e) {
                    var el = $(e.currentTarget).find('.layui-icon'),
                        icon = '';
                    if (isFontClass) {
                        var clsArr = el.attr('class').split(/[\s\n]/),
                            cls = el.attr('class'),//clsArr[1],
                            icon = cls;
                        $('#' + TITLE_ID).find('.layui-iconpicker-item .layui-icon').html('').attr('class', clsArr.join(' '));
                    } else {
                        var cls = el.html(),
                            icon = cls;
                        $('#' + TITLE_ID).find('.layui-iconpicker-item .layui-icon').html(icon);
                    }

                    $('#' + ICON_BODY).removeClass(selected).addClass(unselect);
                    $(elem).attr('value', icon);
                    // 回调
                    if (click) {
                        click({
                            icon: icon
                        });
                    }

                });
                return a;
            },
            event: function (evt, el, fn) {
                $(BODY).on(evt, el, fn);
            }
        };

        var common = {
            /**
             * 加载样式表
             */
            loadCss: function () {
                var css = '.layui-iconpicker {max-width: 280px;}.layui-iconpicker .layui-anim{display:none;position:absolute;left:0;top:42px;padding:5px 0;z-index:899;min-width:100%;border:1px solid #d2d2d2;max-height:300px;overflow-y:auto;background-color:#fff;border-radius:2px;box-shadow:0 2px 4px rgba(0,0,0,.12);box-sizing:border-box;}.layui-iconpicker-item{border:1px solid #e6e6e6;width:90px;height:38px;border-radius:4px;cursor:pointer;position:relative;}.layui-iconpicker-icon{border-right:1px solid #e6e6e6;-webkit-box-sizing:border-box;-moz-box-sizing:border-box;box-sizing:border-box;display:block;width:60px;height:100%;float:left;text-align:center;background:#fff;transition:all .3s;}.layui-iconpicker-icon i{line-height:38px;font-size:18px;}.layui-iconpicker-item > .layui-edge{left:70px;}.layui-iconpicker-item:hover{border-color:#D2D2D2!important;}.layui-iconpicker-item:hover .layui-iconpicker-icon{border-color:#D2D2D2!important;}.layui-iconpicker.layui-form-selected .layui-anim{display:block;}.layui-iconpicker-body{padding:6px;}.layui-iconpicker .layui-iconpicker-list{background-color:#fff;border:1px solid #ccc;border-radius:4px;}.layui-iconpicker .layui-iconpicker-icon-item{display:inline-block;width:21.1%;line-height:36px;text-align:center;cursor:pointer;vertical-align:top;height:36px;margin:4px;border:1px solid #ddd;border-radius:2px;transition:300ms;}.layui-iconpicker .layui-iconpicker-icon-item i.layui-icon{font-size:17px;}.layui-iconpicker .layui-iconpicker-icon-item:hover{background-color:#eee;border-color:#ccc;-webkit-box-shadow:0 0 2px #aaa,0 0 2px #fff inset;-moz-box-shadow:0 0 2px #aaa,0 0 2px #fff inset;box-shadow:0 0 2px #aaa,0 0 2px #fff inset;text-shadow:0 0 1px #fff;}.layui-iconpicker-search{position:relative;margin:0 0 6px 0;border:1px solid #e6e6e6;border-radius:2px;transition:300ms;}.layui-iconpicker-search:hover{border-color:#D2D2D2!important;}.layui-iconpicker-search .layui-input{cursor:text;display:inline-block;width:86%;border:none;padding-right:0;margin-top:1px;}.layui-iconpicker-search .layui-icon{position:absolute;top:11px;right:4%;}.layui-iconpicker-tips{text-align:center;padding:8px 0;cursor:not-allowed;}.layui-iconpicker-page{margin-top:6px;margin-bottom:-6px;font-size:12px;padding:0 2px;}.layui-iconpicker-page-count{display:inline-block;}.layui-iconpicker-page-operate{display:inline-block;float:right;cursor:default;}.layui-iconpicker-page-operate .layui-icon{font-size:12px;cursor:pointer;}.layui-iconpicker-body-page .layui-iconpicker-icon-limit{display:none;}.layui-iconpicker-body-page .layui-iconpicker-icon-limit:first-child{display:block;}';
                $('head').append('<style rel="stylesheet">'+css+'</style>');
            },
            /**
             * 获取数据
             */
            getData: {

                fontClass: function () {
                    var arr = ["layui-icon-rate-half","layui-icon-rate","layui-icon-rate-solid","layui-icon-cellphone","layui-icon-vercode","layui-icon-login-wechat","layui-icon-login-qq","layui-icon-login-weibo","layui-icon-password","layui-icon-username","layui-icon-refresh-3","layui-icon-auz","layui-icon-spread-left","layui-icon-shrink-right","layui-icon-snowflake","layui-icon-tips","layui-icon-note","layui-icon-home","layui-icon-senior","layui-icon-refresh","layui-icon-refresh-1","layui-icon-flag","layui-icon-theme","layui-icon-notice","layui-icon-website","layui-icon-console","layui-icon-face-surprised","layui-icon-set","layui-icon-template-1","layui-icon-app","layui-icon-template","layui-icon-praise","layui-icon-tread","layui-icon-male","layui-icon-female","layui-icon-camera","layui-icon-camera-fill","layui-icon-more","layui-icon-more-vertical","layui-icon-rmb","layui-icon-dollar","layui-icon-diamond","layui-icon-fire","layui-icon-return","layui-icon-location","layui-icon-read","layui-icon-survey","layui-icon-face-smile","layui-icon-face-cry","layui-icon-cart-simple","layui-icon-cart","layui-icon-next","layui-icon-prev","layui-icon-upload-drag","layui-icon-upload","layui-icon-download-circle","layui-icon-component","layui-icon-file-b","layui-icon-user","layui-icon-find-fill","layui-icon-loading","layui-icon-loading-1","layui-icon-add-1","layui-icon-play","layui-icon-pause","layui-icon-headset","layui-icon-video","layui-icon-voice","layui-icon-speaker","layui-icon-fonts-del","layui-icon-fonts-code","layui-icon-fonts-html","layui-icon-fonts-strong","layui-icon-unlink","layui-icon-picture","layui-icon-link","layui-icon-face-smile-b","layui-icon-align-left","layui-icon-align-right","layui-icon-align-center","layui-icon-fonts-u","layui-icon-fonts-i","layui-icon-tabs","layui-icon-radio","layui-icon-circle","layui-icon-edit","layui-icon-share","layui-icon-delete","layui-icon-form","layui-icon-cellphone-fine","layui-icon-dialogue","layui-icon-fonts-clear","layui-icon-layer","layui-icon-date","layui-icon-water","layui-icon-code-circle","layui-icon-carousel","layui-icon-prev-circle","layui-icon-layouts","layui-icon-util","layui-icon-templeate-1","layui-icon-upload-circle","layui-icon-tree","layui-icon-table","layui-icon-chart","layui-icon-chart-screen","layui-icon-engine","layui-icon-triangle-d","layui-icon-triangle-r","layui-icon-file","layui-icon-set-sm","layui-icon-add-circle","layui-icon-404","layui-icon-about","layui-icon-up","layui-icon-down","layui-icon-left","layui-icon-right","layui-icon-circle-dot","layui-icon-search","layui-icon-set-fill","layui-icon-group","layui-icon-friends","layui-icon-reply-fill","layui-icon-menu-fill","layui-icon-log","layui-icon-picture-fine","layui-icon-face-smile-fine","layui-icon-list","layui-icon-release","layui-icon-ok","layui-icon-help","layui-icon-chat","layui-icon-top","layui-icon-star","layui-icon-star-fill","layui-icon-close-fill","layui-icon-close","layui-icon-ok-circle","layui-icon-add-circle-fine"];
                    var glyphs  = iconfontJson.glyphs;
                    for(var k=0;k<glyphs.length;k++){
                        arr.push("iconfont layui-extend-"+glyphs[k].font_class);
                    }

                    return arr;
                },
                unicode: function () {
                    var arr = ["&amp;#xe6c9;","&amp;#xe67b;","&amp;#xe67a;","&amp;#xe678;","&amp;#xe679;","&amp;#xe677;","&amp;#xe676;","&amp;#xe675;","&amp;#xe673;","&amp;#xe66f;","&amp;#xe9aa;","&amp;#xe672;","&amp;#xe66b;","&amp;#xe668;","&amp;#xe6b1;","&amp;#xe702;","&amp;#xe66e;","&amp;#xe68e;","&amp;#xe674;","&amp;#xe669;","&amp;#xe666;","&amp;#xe66c;","&amp;#xe66a;","&amp;#xe667;","&amp;#xe7ae;","&amp;#xe665;","&amp;#xe664;","&amp;#xe716;","&amp;#xe656;","&amp;#xe653;","&amp;#xe663;","&amp;#xe6c6;","&amp;#xe6c5;","&amp;#xe662;","&amp;#xe661;","&amp;#xe660;","&amp;#xe65d;","&amp;#xe65f;","&amp;#xe671;","&amp;#xe65e;","&amp;#xe659;","&amp;#xe735;","&amp;#xe756;","&amp;#xe65c;","&amp;#xe715;","&amp;#xe705;","&amp;#xe6b2;","&amp;#xe6af;","&amp;#xe69c;","&amp;#xe698;","&amp;#xe657;","&amp;#xe65b;","&amp;#xe65a;","&amp;#xe681;","&amp;#xe67c;","&amp;#xe601;","&amp;#xe857;","&amp;#xe655;","&amp;#xe770;","&amp;#xe670;","&amp;#xe63d;","&amp;#xe63e;","&amp;#xe654;","&amp;#xe652;","&amp;#xe651;","&amp;#xe6fc;","&amp;#xe6ed;","&amp;#xe688;","&amp;#xe645;","&amp;#xe64f;","&amp;#xe64e;","&amp;#xe64b;","&amp;#xe62b;","&amp;#xe64d;","&amp;#xe64a;","&amp;#xe64c;","&amp;#xe650;","&amp;#xe649;","&amp;#xe648;","&amp;#xe647;","&amp;#xe646;","&amp;#xe644;","&amp;#xe62a;","&amp;#xe643;","&amp;#xe63f;","&amp;#xe642;","&amp;#xe641;","&amp;#xe640;","&amp;#xe63c;","&amp;#xe63b;","&amp;#xe63a;","&amp;#xe639;","&amp;#xe638;","&amp;#xe637;","&amp;#xe636;","&amp;#xe635;","&amp;#xe634;","&amp;#xe633;","&amp;#xe632;","&amp;#xe631;","&amp;#xe630;","&amp;#xe62f;","&amp;#xe62e;","&amp;#xe62d;","&amp;#xe62c;","&amp;#xe629;","&amp;#xe628;","&amp;#xe625;","&amp;#xe623;","&amp;#xe621;","&amp;#xe620;","&amp;#xe61f;","&amp;#xe61c;","&amp;#xe60b;","&amp;#xe619;","&amp;#xe61a;","&amp;#xe603;","&amp;#xe602;","&amp;#xe617;","&amp;#xe615;","&amp;#xe614;","&amp;#xe613;","&amp;#xe612;","&amp;#xe611;","&amp;#xe60f;","&amp;#xe60e;","&amp;#xe60d;","&amp;#xe60c;","&amp;#xe60a;","&amp;#xe609;","&amp;#xe605;","&amp;#xe607;","&amp;#xe606;","&amp;#xe604;","&amp;#xe600;","&amp;#xe658;","&amp;#x1007;","&amp;#x1006;","&amp;#x1005;","&amp;#xe608;"];
                    var glyphs  = iconfontJson.glyphs;
                    for(var k=0;k<glyphs.length;k++){
                        arr.push("&amp;#x"+glyphs[k].unicode);
                    }
                    return arr;
                }
            }
        };

        a.init();
        return new IconPicker();
    };

    /**
     * 选中图标
     * @param filter lay-filter
     * @param iconName 图标名称，自动识别fontClass/unicode
     */
    IconPicker.prototype.checkIcon = function (filter, iconName){
        var p = $('*[lay-filter='+ filter +']').next().find('.layui-iconpicker-item .layui-icon'),
            c = iconName;

        if (c.indexOf('#xe') > 0){
            p.html(c);
        } else {
            p.html('').attr('class', 'layui-icon ' + c);
        }
    };

    var iconPicker = new IconPicker();
    exports(_MOD, iconPicker);
});