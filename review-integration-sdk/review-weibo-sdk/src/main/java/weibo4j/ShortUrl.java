package weibo4j;

import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;
import weibo4j.org.json.JSONObject;

public class ShortUrl extends Weibo{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/**
	 * 构造函数
	 * @param baseUrl	基础路径，如：https://api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public ShortUrl(String baseUrl,String accessToken) {
		super(baseUrl, accessToken);
	}
	
	/**
	 * 构造函数
	 * @param baseUrl	基础路径，如：https://api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 * @param maxConPerHost 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs	建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs	读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize       
	 */
	public ShortUrl(String baseUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(baseUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}
	
	/**  
	 * 长链接转为短链接
	 *
	 *
	 */
	public JSONObject longToShortUrl (String url_long) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/shorten.json",new PostParameter[] {
			new PostParameter("url_long",url_long)
		}).asJSONObject();
	}
	
	/**
	 * 短链接转为长链接
	 * 
	 */
	public JSONObject shortToLongUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/expand.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	
	/**
	 * 获取短链接的总点击数
	 * 
	 * 
	 */
	public JSONObject clicksOfUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/clicks.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	
	/**
	 * 获取一个短链接点击的referer来源和数量 
	 * 
	 * 
	 */
	public JSONObject referersOfUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/referers.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	
	/**
	 * 
	 * 获取一个短链接点击的地区来源和数量 
	 * 
	 */
	public JSONObject locationsOfUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/locations.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	
	/**
	 * 获取短链接在微博上的微博分享数 
	 * 
	 * 
	 * 
	 */
	public JSONObject shareCountsOfUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/share/counts.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	/**
	 * 获取包含指定单个短链接的最新微博内容 
	 * 
	 * 
	 */
	public JSONObject statusesContentUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/share/statuses.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	/**
	 * 获取短链接在微博上的微博评论数 
	 * 
	 * 
	 */
	public JSONObject commentCountOfUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/comment/counts.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
	/**
	 * 获取包含指定单个短链接的最新微博评论 
	 * 
	 */
	public JSONObject commentsContentUrl (String url_short) throws WeiboException {
		return client.get(getBaseUrl() + "short_url/comment/comments.json",new PostParameter[] {
			new PostParameter("url_short",url_short)
		}).asJSONObject();
	}
}
