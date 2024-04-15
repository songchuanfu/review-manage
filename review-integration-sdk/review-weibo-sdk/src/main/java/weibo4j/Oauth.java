package weibo4j;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import weibo4j.http.AccessToken;
import weibo4j.http.BASE64Encoder;
import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;
import weibo4j.org.json.JSONException;
import weibo4j.org.json.JSONObject;

public class Oauth extends Weibo{
	/**
	 * 
	 */
	private static final long serialVersionUID = 7003420545330439247L;
	
	/**
	 * 构造函数
	 * @param accessTokenUrl	 认证请求地址，如：https://api.weibo.com/oauth2/access_token
	 * @param authorizeUrl		 认证地址: https://api.weibo.com/oauth2/authorize
	 * @param clientId           客户端ID
	 * @param clientSecret		 客户端密钥
	 * @param redirectUri        回调地址
	 * 
	 */
	public Oauth(String accessTokenUrl,String authorizeUrl,String clientId,String clientSecret,String redirectUri) {
		super(accessTokenUrl, null);
		this.authorizeUrl=authorizeUrl;
		this.clientId=clientId;
		this.clientSecret=clientSecret;
		this.redirectUri=redirectUri;		
	}
	
	/**
	 * 构造函数
	 * @param accessTokenUrl	 认证请求地址，如：https://api.weibo.com/oauth2/access_token
	 * @param maxConPerHost 	 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs		 建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs		 读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize
	 * @param authorizeUrl		 认证地址: https://api.weibo.com/oauth2/authorize
	 * @param clientId           客户端ID
	 * @param clientSecret		 客户端密钥
	 * @param redirectUri        回调地址
	 * 
	 */
	public Oauth(String accessTokenUrl,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize,String authorizeUrl,String clientId,String clientSecret,String redirectUri) {
		super(accessTokenUrl, null, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
		this.authorizeUrl=authorizeUrl;
		this.clientId=clientId;
		this.clientSecret=clientSecret;
		this.redirectUri=redirectUri;		
	}
	
	private String authorizeUrl;
	private String clientId;
	private String clientSecret;
	private String redirectUri;
	
	// ----------------------------针对站内应用处理SignedRequest获取accesstoken----------------------------------------
	public String access_token;
	public String user_id;

	public String getToken() {
		return access_token;
	}

	/*
	 * 解析站内应用post的SignedRequest split为part1和part2两部分
	 */
	public String parseSignedRequest(String signed_request) throws IOException,
			InvalidKeyException, NoSuchAlgorithmException {
		String[] t = signed_request.split("\\.", 2);
		// 为了和 url encode/decode 不冲突，base64url 编码方式会将
		// '+'，'/'转换成'-'，'_'，并且去掉结尾的'='。 因此解码之前需要还原到默认的base64编码，结尾的'='可以用以下算法还原
		int padding = (4 - t[0].length() % 4);
		for (int i = 0; i < padding; i++)
			t[0] += "=";
		String part1 = t[0].replace("-", "+").replace("_", "/");

		SecretKey key = new SecretKeySpec(clientSecret.getBytes(), "hmacSHA256");
		Mac m;
		m = Mac.getInstance("hmacSHA256");
		m.init(key);
		m.update(t[1].getBytes());
		String part1Expect = BASE64Encoder.encode(m.doFinal());

		sun.misc.BASE64Decoder decode = new sun.misc.BASE64Decoder();
		String s = new String(decode.decodeBuffer(t[1]));
		if (part1.equals(part1Expect)) {
			return ts(s);
		} else {
			return null;
		}
	}

	/*
	 * 处理解析后的json解析
	 */
	public String ts(String json) {
		try {
			JSONObject jsonObject = new JSONObject(json);
			access_token = jsonObject.getString("oauth_token");
			user_id = jsonObject.getString("user_id");
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return access_token;

	}

	/*----------------------------Oauth接口--------------------------------------*/

	public AccessToken getAccessTokenByCode(String code) throws WeiboException {
		return new AccessToken(client.post(
				getBaseUrl(),
				new PostParameter[] {
						new PostParameter("client_id", clientId),
						new PostParameter("client_secret", clientSecret),
						new PostParameter("grant_type", "authorization_code"),
						new PostParameter("code", code),
						new PostParameter("redirect_uri", redirectUri) }, false));
	}

	public String authorize(String response_type,String state) throws WeiboException {
		return authorizeUrl.trim() + "?client_id="
				+ clientId.trim() + "&redirect_uri="
				+ redirectUri.trim()
				+ "&response_type=" + response_type
				+ "&state="+state;
	}
	public String authorize(String response_type,String state,String scope) throws WeiboException {
		return authorizeUrl.trim() + "?client_id="
				+ clientId.trim() + "&redirect_uri="
				+ redirectUri.trim()
				+ "&response_type=" + response_type
				+ "&state="+state
				+ "&scope="+scope;
	}
}
