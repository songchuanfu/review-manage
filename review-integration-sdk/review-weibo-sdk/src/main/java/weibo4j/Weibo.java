package weibo4j;

import weibo4j.http.HttpClient;

public class Weibo implements java.io.Serializable {

	private static final long serialVersionUID = 4282616848978535016L;
	
	protected String baseUrl;
	
	protected String accessToken;

	public HttpClient client;
	
	/**
	 * 构造函数
	 * @param baseUrl	api请求根路径
	 * @param accessToken	获取的凭证Token
	 * @param maxSize       
	 */
	public Weibo(String baseUrl,String accessToken) {
		this.baseUrl = baseUrl == null ? "https://c.api.weibo.com/2/": baseUrl;
		this.accessToken = accessToken;
		client = new HttpClient();
		client.setToken(accessToken);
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
	public Weibo(String baseUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		this.baseUrl = baseUrl;
		this.accessToken = accessToken;
		client = new HttpClient(maxConPerHost,conTimeOutMs,soTimeOutMs,maxSize);
		client.setToken(accessToken);
	}

	public  void setToken(String token) {
		client.setToken(token);
	}
	
	public String getAccessToken() {
		return accessToken;
	}
	
	public String getBaseUrl() {
		return baseUrl;
	}

}