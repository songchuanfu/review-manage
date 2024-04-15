package com.yirong.review.constant;

public interface WeiboGlobeConstants {
	
	//认证信息配置
	public static final String CLIENT_ID="";
	public static final String CLIENT_SECRET="";
	public static final String REDIECT_URL="";
	
	//认证相关请求地址
	public static final String AUTHORIZE_URL="https://api.weibo.com/oauth2/authorize";
	public static final String ACCESS_TOKEN_URL="https://api.weibo.com/oauth2/access_token";
	
	//微博基础API请求URL
	public static final String BASE_URL="https://api.weibo.com/2/";
	//微博高级API视频请求URL
	public static final String VIDEO_URL="https://multimedia.api.weibo.com/2/";
	//微博头条文章请求URL
	public static final String TOUTIAO_URL="https://api.weibo.com/";
	//微博提醒请求路径，如：https://rm.api.weibo.com/2/
	public static final String REMINDS_URL="https://rm.api.weibo.com/2/";

}
