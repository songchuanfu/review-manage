package weibo4j.examples.comment;

import weibo4j.Comments;
import weibo4j.examples.constants.GlobeConstants;
import weibo4j.examples.oauth2.Log;
import weibo4j.model.Comment;
import weibo4j.model.WeiboException;

public class CreateComment {

	public static void main(String[] args) {
//        String access_token = args[0];
//        String comments =args[1];
//        String id = args[2];
		String access_token = "2.00_3thNDyYQ8MDd1015bba94U3gPZE";
		String comments ="你好hello";
		String id = "4734916963864456";
		Comments cm = new Comments(GlobeConstants.BASE_URL,null);
		cm.client.setToken(access_token);
		try {
			Comment comment = cm.createComment(comments, id);
			Log.logInfo(comment.toString());
		} catch (WeiboException e) {
			e.printStackTrace();
		}
	}

}
