package wxmp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.apache.commons.lang3.StringUtils;
import wxmp.util.Constants;

import java.util.List;

/**
 *
 * @author
 * @version 2.0
 * @date 2018-04-17 10:54:58
 */
@JsonIgnoreProperties(value = {"handler"})
public class MsgNews extends MsgBase {

	private Integer multType;//'1单图文2多图文类',
    private String title;//标题
    private Long baseId;//消息主表id
    private String mediaId; //媒体id
    private Long msgId;   //提交群发后返回的msg_id，可用此操作群发后续功能（删除、查询状态等）
    private String account; //公众号账号
    private String status;  //0未同步 1同步中 2同步失败  3已同步 4等待群发 5群发中 6群发失败 7成功群发
    private String statusStr; //状态中文名称
    private String errorMsg;   //当错误时记录状态错误信息
    private String start;
	private String end;
	private String timing;  //定时群发日期（格式：yyyy-MM-dd HH:ss)
    private Integer auditStatus; //审核状态 审核状态0 待提审，1一审，2二审，3三审，4四审，5五审，8通过，9退回
    private String auditStatusStr;  //审核状态中文

	private boolean full;  //用于判断该图文信息是否完整

	//一对多
	private List<MsgArticle> articles;

    public Integer getMultType() {
        return multType;
    }

    public void setMultType(Integer multType) {
        this.multType = multType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public Long getBaseId() {
        return baseId;
    }

    public void setBaseId(Long baseId) {
        this.baseId = baseId;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public List<MsgArticle> getArticles() {
        return articles;
    }

    public void setArticles(List<MsgArticle> articles) {
        this.articles = articles;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Long getMsgId() {
        return msgId;
    }

    public void setMsgId(Long msgId) {
        this.msgId = msgId;
    }

    public String getStatusStr() {

        if(StringUtils.isEmpty(status)){
            statusStr = "";
        }else{
            int sts = Integer.valueOf(status);
            if (sts == Constants.STATUS_INIT) {
                statusStr = "未同步";
            } else if (sts == Constants.STATUS_SYNCING) {
                statusStr = "同步中";
            } else if (sts == Constants.STATUS_SYNC_ERROR) {
                statusStr = "同步失败";
            } else if (sts == Constants.STATUS_SYNC_SUCCESS) {
                statusStr = "已同步";
            } else if (sts == Constants.STATUS_WAIT) {
                statusStr = "等待群发";
            } else if (sts == Constants.STATUS_SENDING) {
                statusStr = "群发中";
            } else if (sts == Constants.STATUS_SEND_ERROR) {
                statusStr = "群发失败";
            } else if (sts == Constants.STATUS_SEND_SUCCESS) {
                statusStr = "成功群发";
            } else if (sts == Constants.STATUS_DELETE) {
                statusStr = "已删除";
            } else {
                statusStr = "";
            }
        }

        return statusStr;
    }

    public void setStatusStr(String statusStr) {
        this.statusStr = statusStr;
    }

    public String getAuditStatusStr() {
        return auditStatusStr;
    }

    public void setAuditStatusStr(String auditStatusStr) {
        this.auditStatusStr = auditStatusStr;
    }

    public String getTiming() {
        return timing;
    }

    public void setTiming(String timing) {
        this.timing = timing;
    }

    public boolean isFull() {
        full = true;
        if(articles != null && articles.size() > 0){
            for(MsgArticle article :articles){
                if(StringUtils.isEmpty(article.getTitle())
                        || StringUtils.isEmpty(article.getContent())
                        || StringUtils.isEmpty(article.getPicUrl())
                        || StringUtils.isEmpty(article.getAuthorIds())){
                    full = false;
                    break;
                }
            }
        }else{
            full = false;
        }
        return full;
    }

    public void setFull(boolean full) {
        this.full = full;
    }

    public Integer getAuditStatus() {
        if (articles != null && articles.size() > 0) {
            int wait = 0;
            int auditing = 0;
            int back = 0;
            for (MsgArticle article : articles) {
                if (article.getAuditStatus() == Constants.AUDIT_STS_WAIT) { //待提审
                    wait++;
                } else if (article.getAuditStatus() == Constants.AUDIT_STS_BACK) {  //存在退回
                    back++;
                } else if (article.getAuditStatus() == Constants.AUDIT_STS_PASS) {  //通过
                } else {  //审核中
                    auditing++;
                }
            }
            if(auditing > 0){
                auditStatus = Constants.AUDIT_STS_ONE;  //审核中
                setAuditStatusStr("审核中");
            }else if(back > 0){
                auditStatus = Constants.AUDIT_STS_BACK; //退回
                setAuditStatusStr("退回");
            }else if(wait > 0){
                auditStatus  = Constants.AUDIT_STS_WAIT;  //待提审
                setAuditStatusStr("未提审");
            }else {
                auditStatus = Constants.AUDIT_STS_PASS; //通过
                setAuditStatusStr("通过");
            }
        }
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }
}
