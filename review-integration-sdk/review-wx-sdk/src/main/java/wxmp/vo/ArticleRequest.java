package wxmp.vo;



import wxmp.entity.MsgArticle;

import java.util.List;

public class ArticleRequest {

    private String wxaccount;
    private String accountId;
    private List<String> accountIds;  //微信账号列表
    private String flag;   //0保存,1保存并提审,2定时群发
    private String msgId;  //图文信息的Id,用于编辑时
    private String timing; //定时群发日期
    private List<MsgArticle> articleList;
    private List<Integer> delArt;  //需要删除的文章Id

    public String getWxaccount() {
        return wxaccount;
    }

    public void setWxaccount(String wxaccount) {
        this.wxaccount = wxaccount;
    }

    public List<MsgArticle> getArticleList() {
        return articleList;
    }

    public void setArticleList(List<MsgArticle> articleList) {
        this.articleList = articleList;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public List<String> getAccountIds() {
        return accountIds;
    }

    public void setAccountIds(List<String> accountIds) {
        this.accountIds = accountIds;
    }

    public String getTiming() {
        return timing;
    }

    public void setTiming(String timing) {
        this.timing = timing;
    }

    public List<Integer> getDelArt() {
        return delArt;
    }

    public void setDelArt(List<Integer> delArt) {
        this.delArt = delArt;
    }
}
