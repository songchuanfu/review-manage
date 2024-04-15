package wxmp.wxapi;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * 缓存工具类；
 * 目前使用 服务器内存的方式；
 * 缓存的规则的key值是前缀加secret
 * 1、开发者可以根据自己的需求使用不同的缓存方式,比如memcached
 *
 */
public class WxMemoryCacheClient {


	/**
	 * 普通token的缓存的前缀
	 */
	private final static String TOKEN_CACHE_KEY = "medium_weixin_appId:";

	/**
	 * 获取票据的token
	 */
	private final static String TICKET_TOKEN_CACHE_KEY = "wx_ticket_token:";

	/**
	 * 缓存公众号用于调用微信JS接口的临时票据的前缀
	 */
	private final static String TICKET_CACHE_KEY = "wx_ticket:";

	private final static String USER_TOKEN_CACHE_KEY = "wx_user_token:";

	private final static String OPENID_CACHE_KEY = "wx_openid:";

	public static String getTokenCacheKey(String appSecret) {
		return TOKEN_CACHE_KEY + appSecret;
	}

	public static String getTicketTokenCacheKey(String appSecret) {
		return TICKET_TOKEN_CACHE_KEY + appSecret;
	}

	public static String getTicketCacheKey(String appSecret) {
		return TICKET_CACHE_KEY + appSecret;
	}

	public static String getUserTokenCacheKey(String appSecret){
		return USER_TOKEN_CACHE_KEY + appSecret;
	}

	public static String getOpenidCacheKey(String appSecret){
		return OPENID_CACHE_KEY + appSecret;
	}

	public static AccessToken addAccessToken(String appSecret , AccessToken token,IWxMemoryCache memoryCache){
		// -- FIXME <GAORENYAO> 这个先临时处理山西的
		memoryCache.setExpire(getTokenCacheKey(appSecret),JSONObject.toJSONString(token),6000);
		return token;
	}

	/**
	 * accessToken的获取，绝对不要从缓存中直接获取，请从WxApiClient中获取；
	 * @return
	 */
	public static AccessToken getAccessToken(String appsecret,IWxMemoryCache wxMemoryCache){
		String accessTokenStr = wxMemoryCache.get(getTokenCacheKey(appsecret));
		if(StringUtils.isBlank(accessTokenStr)){
			return null;
		}
		return JSONObject.parseObject(accessTokenStr, AccessToken.class);
	}



	public static AccessToken addTicketAccessToken(String appSecret , AccessToken token,IWxMemoryCache memoryCache){
		memoryCache.set(getTicketTokenCacheKey(appSecret),JSONObject.toJSONString(token));
		return token;
	}

	/**
	 * accessToken的获取，绝对不要从缓存中直接获取，请从WxApiClient中获取；
	 * @return
	 */
	public static AccessToken getTicketAccessToken(String appsecret,IWxMemoryCache wxMemoryCache){
		String accessTokenStr = wxMemoryCache.get(getTicketTokenCacheKey(appsecret));
		if(StringUtils.isBlank(accessTokenStr)){
			return null;
		}
		return JSONObject.parseObject(accessTokenStr, AccessToken.class);
	}

	/**
	 * 添加JSTicket到缓存
	 * @param appSecret
	 * @param jsTicket
	 * @return
	 */
	public static JSTicket addJSTicket(String appSecret , JSTicket jsTicket,IWxMemoryCache wxMemoryCache){
		wxMemoryCache.set(getTicketCacheKey(appSecret),JSONObject.toJSONString(jsTicket));
		return jsTicket;
	}

	/**
	 * JSTicket的获取，绝对不要从缓存中直接获取，请从JSTicket中获取；
	 * @return
	 */
	public static JSTicket getJSTicket(String appSecret,IWxMemoryCache wxMemoryCache){
		String jsTicketStr = wxMemoryCache.get(getTicketCacheKey(appSecret));
		if(StringUtils.isBlank(jsTicketStr)){
			return null;
		}
		return JSONObject.parseObject(jsTicketStr,JSTicket.class);
	}


	//处理OAuth的Token
	public static AccessToken addOAuthAccessToken(String appSecret , OAuthAccessToken token,IWxMemoryCache wxMemoryCache){
		wxMemoryCache.set(getUserTokenCacheKey(appSecret),JSONObject.toJSONString(token));
		return token;
	}

	/**
	 * OAuthAccessToken的获取，绝对不要从缓存中直接获取，请从WxApiClient中获取；
	 * @return
	 */
	public static OAuthAccessToken getOAuthAccessToken(String appSecret,IWxMemoryCache wxMemoryCache){
		String oAuthAccessToken = wxMemoryCache.get(getUserTokenCacheKey(appSecret));
		if(StringUtils.isBlank(oAuthAccessToken)){
			return null;
		}
		return JSONObject.parseObject(oAuthAccessToken,OAuthAccessToken.class);
	}

}
