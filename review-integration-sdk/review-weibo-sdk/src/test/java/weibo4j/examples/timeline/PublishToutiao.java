package weibo4j.examples.timeline;

import weibo4j.WeiboToutiaoTimeline;
import weibo4j.examples.constants.GlobeConstants;
import weibo4j.examples.oauth2.Log;
import weibo4j.http.Response;
import weibo4j.model.WeiboException;

public class PublishToutiao {

	public static void main(String[] args) {
		String access_token = args[0];
		
		String title="";
		String content="";
		String cover="";
		String summary="";
		String text="";
		WeiboToutiaoTimeline tm = new WeiboToutiaoTimeline(GlobeConstants.TOUTIAO_URL,null);
		tm.client.setToken(access_token);
		try {
			Response status = tm.publishToutiao(title, content, cover, summary, text);
			Log.logInfo(status.toString());
		} catch (WeiboException e) {
			e.printStackTrace();
		}

	}

}
