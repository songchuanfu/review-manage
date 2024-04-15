package weibo4j.examples.suggestions;

import weibo4j.Suggestion;
import weibo4j.examples.constants.GlobeConstants;
import weibo4j.model.WeiboException;

public class SuggestionsStatusesHot {

	public static void main(String[] args) {
		String access_token=args[0];
		Suggestion suggestion = new Suggestion(GlobeConstants.BASE_URL,null);
		suggestion.client.setToken(access_token);
		try {
			suggestion.suggestionsStatusesHot(1, 1);
		} catch (WeiboException e) {
			e.printStackTrace();
		}


	}

}
