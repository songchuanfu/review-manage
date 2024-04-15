package weibo4j;

import weibo4j.model.PostParameter;
import weibo4j.model.Status;
import weibo4j.model.StatusWapper;
import weibo4j.model.User;
import weibo4j.model.WeiboException;
import weibo4j.org.json.JSONObject;

public class Place extends Weibo{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/**
	 * 构造函数
	 * @param baseUrl	基础路径，如：https://api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public Place(String baseUrl,String accessToken) {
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
	public Place(String baseUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(baseUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}

	/****************动态读取************************/
	/**
	 * 注：没有写完
	 * 
	 * 获取当前登录用户与其好友的位置动态 
	 */
	public StatusWapper friendsTimeLine () throws WeiboException {
		return Status.constructWapperStatus(client.get(getBaseUrl() + "place/friends_timeline.json"));
	}
	
	
	/****************用户读取************************/
	/**
	 * 获取LBS位置服务内的用户信息 
	 * 
	 * 
	 */
	public JSONObject userInfoInLBS (String uid) throws WeiboException {
		return client.get(getBaseUrl() + "place/users/show.json",new PostParameter[] {
			new PostParameter("uid", uid)
		}).asJSONObject();
	}
	
	public JSONObject userInfoInLBS (String uid,int base_app) throws WeiboException {
		return client.get(getBaseUrl() + "place/users/show.json",new PostParameter[] {
			new PostParameter("uid", uid),
			new PostParameter("base_app", base_app)
		}).asJSONObject();
	}
	
	/**
	 * 获取用户签到过的地点列表
	 * 
	 *   注：没有写完
	 */
	public JSONObject checkinsList (String uid) throws WeiboException {
		return client.get(getBaseUrl() + "place/users/checkins.json",new PostParameter[] {
			new PostParameter("uid", uid)
		}).asJSONObject();
	}
	
	/**
	 * 获取用户的照片列表 
	 * 
	 * 注：没有写完
	 */
	
	public JSONObject photoList (String uid) throws WeiboException {
		return client.get(getBaseUrl() + "place/users/photos.json",new PostParameter[] {
			new PostParameter("uid", uid)
		}).asJSONObject();
	}
	
	/**
	 * 获取用户的点评列表 
	 * 
	 * 注：没有写完
	 */
	
	public JSONObject tipsList (String uid) throws WeiboException {
		return client.get(getBaseUrl() + "place/users/tips.json",new PostParameter[] {
			new PostParameter("uid", uid)
		}).asJSONObject();
	}
	
	/****************地点读取************************/
	/**
	 * 获取地点详情 
	 * 
	 * 
	 */
	public JSONObject poisShow (String poiid) throws WeiboException {
		return client.get(getBaseUrl() + "place/pois/show.json",new PostParameter[] {
			new PostParameter("poiid", poiid)
		}).asJSONObject();
	}
	
	public JSONObject poisShow (String poiid,int base_app) throws WeiboException {
		return client.get(getBaseUrl() + "place/pois/show.json",new PostParameter[] {
			new PostParameter("poiid", poiid),
			new PostParameter("base_app",base_app)
		}).asJSONObject();
	}
	
	/**
	 * 获取在某个地点签到的人的列表 
	 * 
	 * 注：没写完
	 */
	public JSONObject poisUsersList (String poiid) throws WeiboException {
		return client.get(getBaseUrl() + "place/pois/show.json",new PostParameter[] { 
			new PostParameter("poiid", poiid) }).asJSONObject();
	}
	
	/**
	 * 获取在某个地点点评的列表 
	 * 
	 * 注：没写完
	 */
	public User poisTipsList (String poiid) throws WeiboException {
		return new User(client.get(getBaseUrl() + "place/pois/tips.json",new PostParameter[] { 
			new PostParameter("poiid", poiid) }).asJSONObject());
	}
	
}
