package weibo4j;

import weibo4j.http.Response;
import weibo4j.model.PostParameter;
import weibo4j.model.WeiboException;

public class WeiboVideoTimeline extends Weibo{

	/*----------------------------读取接口----------------------------------------*/
	/**
	 * 
	 */
	private static final long serialVersionUID = -113215327106936197L;

	/**
	 * 构造函数
	 * @param videoUrl	微博高级API视频请求路径，如：https://multimedia.api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public WeiboVideoTimeline(String videoUrl,String accessToken) {
		super(videoUrl, accessToken);
	}

	/**
	 * 构造函数
	 * @param videoUrl	微博高级API视频请求路径，如：https://multimedia.api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 * @param maxConPerHost 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs	建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs	读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize       
	 */
	public WeiboVideoTimeline(String videoUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(videoUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}

	public Response openInit(long length,String check,String name,String client1,String type,String statusText,String statusVisible,String callback,String mediaprops,String uid)  throws WeiboException{
		return client.post(getBaseUrl()+"multimedia/open_init.json",
				new PostParameter[] { 
						new PostParameter("length", length),
						new PostParameter("check",check),
						new PostParameter("name",name),
						new PostParameter("client", client1),
						new PostParameter("type",type),
						new PostParameter("status_text",statusText),
						new PostParameter("status_visible", statusVisible),
						new PostParameter("callback",callback),
						new PostParameter("mediaprops",mediaprops),
						new PostParameter("uid",uid)});
	}

	public Response openUload(String filetToken,String md5file,int j,String client1,long filelength,String uid)  throws WeiboException{
		return client.post(getBaseUrl()+"multimedia/open_upload.json",
				new PostParameter[] { 
						new PostParameter("filetoken", filetToken),
						new PostParameter("sectioncheck",md5file),
						new PostParameter("startloc",j),
						new PostParameter("client",client1)
						,new PostParameter("filelength",filelength),
						new PostParameter("uid",uid)});
	}
	
	public Response uploadCInitVedio(long length,String check,String name,String client1,String type,String statusText,String statusVisible,String callback,String mediaprops,String uid)  throws WeiboException{
		return client.post(getBaseUrl()+"multimedia/init.json",
				new PostParameter[] { 
					new PostParameter("check", check),
					new PostParameter("name", name),
					new PostParameter("type", type),
					new PostParameter("length", length)});
	}
	
}
