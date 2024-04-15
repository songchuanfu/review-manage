package weibo4j;

import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;
import weibo4j.org.json.JSONObject;

public class Reminds extends Weibo{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 构造函数
	 * @param rmURL	微博提醒请求路径，如：https://rm.api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public Reminds(String rmURL,String accessToken) {
		super(rmURL, accessToken);
	}
	
	/**
	 * 构造函数
	 * @param rmURL	微博提醒请求路径，如：https://rm.api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 * @param maxConPerHost 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs	建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs	读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize       
	 */
	public Reminds(String rmURL,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(rmURL, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}

	/**
	 * 获取某个用户的各种消息未读数 
	 * 
	 */
	public JSONObject getUnreadCountOfRemind () throws WeiboException {
		return client.get(getBaseUrl() + "remind/unread_count.json").asJSONObject();
	}
	
	public JSONObject getUnreadCountOfRemind (String callback) throws WeiboException {
		return client.get(getBaseUrl() + "remind/unread_count.json",new PostParameter[] {
			new PostParameter("callback", callback)
		}).asJSONObject();
	}
	
}
