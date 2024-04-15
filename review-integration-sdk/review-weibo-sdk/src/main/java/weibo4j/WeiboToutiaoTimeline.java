package weibo4j;

import weibo4j.http.Response;
import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;

public class WeiboToutiaoTimeline extends Weibo{

	/*----------------------------读取接口----------------------------------------*/
	/**
	 * 
	 */
	private static final long serialVersionUID = -113215327106936197L;

	/**
	 * 构造函数
	 * @param toutiaoUrl	微博头条请求根路径，如：https://api.weibo.com/
	 * @param accessToken	获取的凭证Token
	 */
	public WeiboToutiaoTimeline(String toutiaoUrl,String accessToken) {
		super(toutiaoUrl, accessToken);
	}
	
	/**
	 * 构造函数
	 * @param toutiaoUrl	微博头条请求根路径，如：https://api.weibo.com/
	 * @param accessToken	获取的凭证Token
	 * @param maxConPerHost 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs	建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs	读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize       
	 * {@link} 详见https://open.weibo.com/wiki/Toutiao/api
	 */
	public WeiboToutiaoTimeline(String toutiaoUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(toutiaoUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}
	
	/**
	 * 发送微博头条文章
	 * @param title    文章标题，限定32个中英文字符以内
	 * @param content  正文内容，限制90000个中英文字符内，需要urlencode
	 * @param cover    文章封面图片地址url
	 * @param summary  文章导语,非必填
	 * @param text     与其绑定短微博内容，限制1900个中英文字符内
	 * @return
	 * @throws WeiboException
	 */
	public Response publishToutiao(String title,String content,String cover,String summary,String text) throws WeiboException{
		return client.post(getBaseUrl()+"proxy/article/publish.json",
				new PostParameter[] { 
						new PostParameter("title", title),
						new PostParameter("content",content),
						new PostParameter("cover",cover),
						new PostParameter("summary",summary),
						new PostParameter("text",text)});
	}
	
}
