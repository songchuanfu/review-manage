package com.yirong.review.constant;

/**
 * @author wangzhifa
 */
public class Constants {

    /**
     * es别名，指向最近两个索引，用于时间夸月份查询
     */
    public static final String ES_ALIAS_NAME = "wp_search";
    /**
     * es别名，指向最近索引
     */
    public static final String ES_NEW_ALIAS_NAME = "wp_search_new";

    /**
     * es别名，指向所有index，用与查询所有
     */
    public static final String ES_ALL_ALIAS_NAME = "wp_search_all";
    /**
     * es索引名称，用于实际数据维护（新增、修改、删除)
     */
    public static final String ES_INDEX = "wp_info";
    public static final String ES_TYPE = "type";
    /**
     * 分组统计结果字段
     */
    public static final String ES_GROUPBY_RESULT_KEY = "doc_count";

    /**
     * 默认电力热点主题ID
     */
    public static final String DEFAULT_ELECTRIC_TOPIC_ID = "111111";
    /**
     * 发送es负面消息对象角色code
     */
    public static final String SEND_ES_NEGATIVE_MSG_ROLE_CODE = "sys.sentiment.negative.msg.roleCode";



    public static class ES {
        public static final String TEXT = "text";
        public static final String CONTENT = "content";
        public static final String SUMMARY = "summary";
        public static final String TITLE = "title";
        public static final String HTML = "html";
        /**
         * 创建时间
         */
        public static final String CREATE_DATE = "create_date";
        /**
         * 发布时间
         */
        public static final String PUBLISH_TIME = "publish_time";
        /**
         * 主分类
         */
        public static final String MAINTAG = "maintag";
        /**
         * 议题
         */
        public static final String FIRST_THEME = "first_theme";
        /**
         * 议题id
         */
        public static final String FIRST_THEME_ID = "first_theme_id";
        /**
         * 议题
         */
        public static final String SECOND_THEME = "second_theme";
        /**
         * 议题
         */
        public static final String SECOND_THEME_ID = "second_theme_id";
        /**
         * 倾向性
         */
        public static final String SENTIMENT = "sentiment";
        /**
         * 倾向性
         */
        public static final String SENTIMENT_ID = "sentiment_id";
        /**
         * 电力相关性
         */
        public static final String ELETRIC = "eletric";
        /**
         * 电力相关性
         */
        public static final String ELETRIC_ID = "eletric_id";
        /**
         * 省
         */
        public static final String PROVINCE = "province";
        /**
         * 省
         */
        public static final String PROVINCE_ID = "province_id";
        /**
         * 市
         */
        public static final String CITY = "city";
        /**
         * 市
         */
        public static final String CITY_ID = "city_id";
        /**
         * 区县
         */
        public static final String COUNTRY_ID = "county_id";
        /**
         * 区县
         */
        public static final String COUNTRY = "county";
        /**
         * 发布源
         */
        public static final String PUBLISH_SOURCE = "publish_source";
        /**
         * 发布源
         */
        public static final String PUBLISH_SOURCE_ID = "publish_source_id";
        /**
         * 指向层级
         */
        public static final String PONINT_LEVEL = "point_level";
        /**
         * 指向层级名称
         */
        public static final String PONINT_NAME = "point_name";
        /**
         * 指向层级名称
         */
        public static final String PONINT_ID = "point_name_id";
        /**
         * 媒体类型
         */
        public static final String MEDIA_TYPE = "media_type";
        /**
         * 关涉群体
         */
        public static final String CONCERN_GROUPS = "concern_groups";
        /**
         * 关涉群体
         */
        public static final String CONCERN_GROUPS_ID = "concern_groups_id";
        /**
         * 主题
         */
        public static final String THEME = "theme";
        /**
         * 主题id
         */
        public static final String THEME_ID = "theme_id";
        /**
         * 关涉群体
         */
        public static final String SPECIAL = "special";
        /**
         * 关涉群体
         */
        public static final String SPECIAL_ID = "special_id";
        /**
         * 预警
         */
        public static final String WARNING_ID = "warning_id";
        public static final String MAIN_WEBSITE = "main_website";
        /**
         * 媒体人
         */
        public static final String AUTHORS = "authors";
        /**
         * 性别
         */
        public static final String GENDER = "gender";
        /**
         * 认证，是否加V false、 true
         */
        public static final String VERIFIED = "verified";
        /**
         * 来源
         */
        public static final String SOURCE = "source";
        /**
         * 终端来源 0-PC 1-移动端
         */
        public static final String TERMINAL_SOURCE = "terminal_source";
        /**
         * 终端来源 0-PC 1-移动端
         */
        public static final String TERMINAL_SOURCE_ID = "terminal_source_id";
    }

    public static final String ES_IK_SMART = "ik_smart";

    /**
     * 媒体源 新闻门户 、博客、贴吧、论坛    \微信 \微博  \移动客户端 \电子报刊
     */
    public static final String MAINTAG_NEW = "新闻门户";
    public static final String MAINTAG_BLOG = "博客";
    public static final String MAINTAG_BAR = "贴吧";
    public static final String MAINTAG_FORUM = "论坛";
    public static final String MAINTAG_WECHAT = "微信";
    public static final String MAINTAG_MAIHO = "微博";
    public static final String MAINTAG_MOBILECLIENT = "移动客户端";
    public static final String MAINTAG_PRESS = "电子报刊";
    /**
     * 热点榜单采集 taskid
     */
    public static final String IIAP_JOB_TASK_ID = "iiaphotjob";

    /**
     * 采集监测管理员主题code
     */
    public static final String TOPIC_ADMIN_CODE = "yqztgly";
    /**
     * 组织地域字典表key
     */
    public static final String ORG_AREA_DICT_KEY = "orgArea";

    /**
     * 采集监测全部主题标识 000000
     */
    public static final String ALL_TOPICAL_CONFIG_ID = "000000";


    /**
     * 协同处置上传业务标识
     */
    public final static String DEAL_UPLOAD_CODE = "sentimentCoordDeal";


    public final static class TIME_REPORT {
        /**
         * 生成热词云图url
         */
        public static final String HOT_IMG_URL_CODE = "sys.hot.img.url";

        /**
         * 生成热词云图生成地址
         */
        public static final String HOT_IMG_DIR_CODE = "sys.hot.img.dir";
        /**
         * 定时报告相关主题
         */
        public static final String TIMING_REPORT_TOPIC = "timingReportTopic";
        /**
         * 定时报告上传业务标识
         */
        public final static String TIMING_REPORT_UPLOAD_CODE = "timingReportFile";

        /**
         * 行业舆情主题
         */
        public final static String TOPIC_TRADE = "tradeTopic";

        /**
         * 企业预警信息
         */
        public final static String TOPIC_ENTERPRISE_WARNING = "enterpriseWarningTopic";

        /**
         * 企业要闻主题
         */
        public final static String TOPIC_CORPORATE_NEWS = "corporateNewsTopic";

        /**
         * 国家电网公司信息
         */
        public final static String TOPIC_SGCC = "SGCCTopic";

        /**
         * 行业聚焦主题
         */
        public final static String TOPIC_INDUSTRY_FOCUS = "industryFocusTopic";

    }
}
