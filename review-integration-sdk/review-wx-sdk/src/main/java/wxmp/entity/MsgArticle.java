package wxmp.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author
 * @version 2.0
 * @date 2018-04-17 10:54:58
 */
@JsonIgnoreProperties(value = {"handler"})
public class MsgArticle implements Serializable {

    private static final long serialVersionUID = 5266649510168804524L;
    private Integer arId;
	private String title; //标题
	private String author;  //作者
    private String authorIds; //内部作者id
    private String authorNames; //内部作者名称
	private String content; //内容
	private String digest;  //摘要
	private Integer showCoverPic; //显示封面图
	private String picUrl;  //图片路径
	private String url;  //文章路径，对应微信图文库
	private String thumbMediaId;
	private String contentSourceUrl;  //原文路径
	private String mediaId;
	private Integer newsIndex;   //文章下标，起始0
	private Integer newsId;   //对应wxcms_msg_news表的id
    private Integer fromFlag; //来源标志0 取用，1新建
    private Integer auditStatus;   //审核状态
    private String auditUser;   //当前审核人
    private String nextAuditUser;  //下一审核人
    private String auditMsg; //审核信息
    private String wxName;   //微信名称
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date auditDate;//创建时间

    private Integer scoreStatus; //稿分申请状态

    public Integer getArId() {
        return arId;
    }

    public void setArId(Integer arId) {
        this.arId = arId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDigest() {
        return digest;
    }

    public void setDigest(String digest) {
        this.digest = digest;
    }

    public Integer getShowCoverPic() {
        return showCoverPic;
    }

    public void setShowCoverPic(Integer showCoverPic) {
        this.showCoverPic = showCoverPic;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getThumbMediaId() {
        return thumbMediaId;
    }

    public void setThumbMediaId(String thumbMediaId) {
        this.thumbMediaId = thumbMediaId;
    }

    public String getContentSourceUrl() {
        return contentSourceUrl;
    }

    public void setContentSourceUrl(String contentSourceUrl) {
        this.contentSourceUrl = contentSourceUrl;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public Integer getNewsIndex() {
        return newsIndex;
    }

    public void setNewsIndex(Integer newsIndex) {
        this.newsIndex = newsIndex;
    }

    public Integer getNewsId() {
        return newsId;
    }

    public void setNewsId(Integer newsId) {
        this.newsId = newsId;
    }

    public String getAuthorIds() {
        return authorIds;
    }

    public void setAuthorIds(String authorIds) {
        this.authorIds = authorIds;
    }

    public String getAuthorNames() {
        return authorNames;
    }

    public void setAuthorNames(String authorNames) {
        this.authorNames = authorNames;
    }

    public Integer getFromFlag() {
        return fromFlag;
    }

    public void setFromFlag(Integer fromFlag) {
        this.fromFlag = fromFlag;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditUser() {
        return auditUser;
    }

    public void setAuditUser(String auditUser) {
        this.auditUser = auditUser;
    }

    public String getNextAuditUser() {
        return nextAuditUser;
    }

    public void setNextAuditUser(String nextAuditUser) {
        this.nextAuditUser = nextAuditUser;
    }

    public String getAuditMsg() {
        return auditMsg;
    }

    public void setAuditMsg(String auditMsg) {
        this.auditMsg = auditMsg;
    }

    public String getWxName() {
        return wxName;
    }

    public void setWxName(String wxName) {
        this.wxName = wxName;
    }

    public Date getAuditDate() {
        return auditDate;
    }

    public void setAuditDate(Date auditDate) {
        this.auditDate = auditDate;
    }

    public Integer getScoreStatus() {
        return scoreStatus;
    }

    public void setScoreStatus(Integer scoreStatus) {
        this.scoreStatus = scoreStatus;
    }
}
