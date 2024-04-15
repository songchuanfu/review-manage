package weibo4j;

import weibo4j.http.ImageItem;
import weibo4j.model.PostParameter;
import weibo4j.model.Status;
import weibo4j.model.WeiboException;

public class WeiboTimeline extends Weibo{

	/*----------------------------读取接口----------------------------------------*/
	/**
	 * 
	 */
	private static final long serialVersionUID = -113215327106936197L;

	/**
	 * 构造函数
	 * @param baseUrl	微博发布请求根路径，如：https://c.api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 */
	public WeiboTimeline(String weiboUrl,String accessToken) {
		super(weiboUrl, accessToken);
	}
	
	/**
	 * 构造函数
	 * @param baseUrl	基础路径，如：https://api.weibo.com/2/
	 * @param accessToken	获取的凭证Token
	 * @param maxConPerHost 每个host路由的默认最大连接,默认值是2，建议设置150
	 * @param conTimeOutMs	建立连接的超时时间，单位:毫秒。建议值30000
	 * @param soTimeOutMs	读取数据的响应超时时间，单位:毫秒。建议值30000
	 * @param maxSize       
	 * {@link} 详见https://open.weibo.com/wiki/Toutiao/api
	 */
	public WeiboTimeline(String weiboUrl,String accessToken,int maxConPerHost, int conTimeOutMs, int soTimeOutMs,int maxSize) {
		super(weiboUrl, accessToken, maxConPerHost, conTimeOutMs, soTimeOutMs, maxSize);
	}

	/**
	 * 发布一条微博信息。
	 * @param status 要发布的微博文本内容，必须做URLencode，内容不超过140个汉字
	 * @param is_longtext 是否发送超过140字微博，0：不超过140字，1：超过140字但在2000字以内，默认为0。操作用户需满足发送超过140字微博资格
	 * @retur
	 * @see https://open.weibo.com/wiki/C/2/statuses/update/biz
	 * @throws WeiboException
	 */
	public Status publish(String status,int isLongText) throws WeiboException {
		return new Status(client.post(getBaseUrl()+"statuses/update/biz.json",
			new PostParameter[] { 
					new PostParameter("status", status),
					new PostParameter("is_longtext",isLongText) 
			}));
	}

	/**
	 *
	 * @param status 要发布的微博文本内容，必须做URLencode，内容不超过140个汉字
	 * @param pic 上传图片
	 * @see https://open.weibo.com/wiki/C/2/statuses/upload/biz
	 * @return
	 * @throws WeiboException
	 */
	public Status publish(String status,byte pic) throws WeiboException{
		return new Status(client.post(getBaseUrl() + "statuses/upload/biz.json",
				new PostParameter[] { 
						new PostParameter("status", status),
						new PostParameter("pic",1) }));
	}

	/**
	 *
	 * @param status 要发布的微博文本内容，必须做URLencode，内容不超过140个汉字
	 * @param picId 已经上传的图片pid，多个时使用英文半角逗号符分隔，最多不超过9个
	 * @param url 图片的URL地址，必须以http开头
	 * @param isLongText 是否发送超过140字微博，0：不超过140字，1：超过140字但在2000字以内，默认为0。操作用户需满足发送超过140字微博资格。
	 * @return
	 * @throws WeiboException
	 * @see https://open.weibo.com/wiki/C/2/statuses/upload_url_text/biz
	 *
	 *
	 * 注意事项:
	 *      picid或url必选一个，两个参数都存在时，取picid参数的值为准；
	 */
	public Status publish(String status,String picId,int isLongText) throws WeiboException{
		return new Status(client.post(getBaseUrl()+"statuses/upload_url_text/biz.json",
				new PostParameter[] { 
						new PostParameter("status", status),
						new PostParameter("pic_id",picId),
						new PostParameter("is_longtext",isLongText) }));
	}
	
	/**
	 *
	 * @param imageItem  需要上传的图片路径
	 * @see https://open.weibo.com/wiki/C/2/statuses/upload_pic/biz
	 * @return
	 * @throws WeiboException
	 *
	 * 注意事项：
	 *     上传成功后获得的pic_id仅用于发多图行为，请勿用于保存或拼凑图片链接，否则今后pic_id升级无法保证拼凑链接的兼容性；
	 *     目前上传图片大小限制为<5M；
	 *     如果没有登录或超过发布上限，将返回403错误
	 */
	public Status uploadPic(ImageItem imageItem) throws WeiboException{
		return	new Status(client.multPartURL(getBaseUrl()+"statuses/upload_pic/biz.json",
				new PostParameter[] { new PostParameter("status", "") },imageItem));
	}

}
