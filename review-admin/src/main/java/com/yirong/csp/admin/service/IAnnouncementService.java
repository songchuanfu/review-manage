//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.yirong.csp.admin.service;

import com.yirong.csp.common.entity.Announcement;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IAnnouncementService extends IBaseService<Announcement> {
    void saveAnnouncement(Announcement sysAnnouncement);

    Result saveOrUpdateAnnouncement(Announcement sysAnnouncement);

    void saveAnnouncement(String title, String msgContent);

    boolean upDateAnnouncement(Announcement sysAnnouncement);

    PageResult<Announcement> querySysCementPageByUserId(Map<String, Object> params);

    PageResult<Announcement> listData(Map<String, Object> params);

    Result sendAnnouncement(String fromUser, String toUser, String title, String msgContent);
    
    Result sendAnnouncement(String dataRecordId, String userId, String fromUser, String toUser, String title, String msgContent);

    List<Announcement> querySysCementListNotExistsInCementSendByUserId(Map<String, Object> params);

    Result sendAnnouncementToAudit(Set<String> userIds, Boolean isSendToAudit, String fromUser, String title, String msgContent);
}
