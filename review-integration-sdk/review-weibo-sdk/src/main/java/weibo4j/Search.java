package weibo4j;

import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;
import weibo4j.org.json.JSONArray;

public class Search extends Weibo{
	//---------------------------------搜索接口-----------------------------------------------
	
	/**
	 * 构造函数
	 * @param baseUrl	基础路径，如：https://api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public Search(String baseUrl,String accessToken) {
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
	public Search(String baseUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(baseUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1060145395982699914L;
	public JSONArray searchSuggestionsUsers(String q) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/users.json",new PostParameter[]{
			new PostParameter("q", q)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsUsers(String q,int count) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/users.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsStatuses(String q) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/statuses.json",new PostParameter[]{
			new PostParameter("q", q)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsStatuses(String q,int count) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/statuses.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsCompanies(String q) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/companies.json",new PostParameter[]{
			new PostParameter("q", q)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsCompanies(String q,int count) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/companies.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsApps(String q) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/apps.json",new PostParameter[]{
			new PostParameter("q", q)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsApps(String q,int count) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/apps.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsSchools(String q) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/schools.json",new PostParameter[]{
			new PostParameter("q", q)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsSchools(String q,int count,int type) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/schools.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count),
			new PostParameter("type", type)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsAt_users(String q,int type) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/at_users.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("type", type)
		}).asJSONArray();
	}
	public JSONArray searchSuggestionsAt_users(String q,int count,int type,int range) throws WeiboException{
		return client.get(getBaseUrl()+"search/suggestions/at_users.json",new PostParameter[]{
			new PostParameter("q", q),
			new PostParameter("count", count),
			new PostParameter("type", type),
			new PostParameter("range",range)
		}).asJSONArray();
	}
}
