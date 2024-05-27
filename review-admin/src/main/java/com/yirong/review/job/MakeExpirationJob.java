package com.yirong.review.job;

import com.yirong.csp.admin.job.BaseJob;
import com.yirong.csp.admin.service.IAnnouncementService;
import com.yirong.csp.common.entity.LoginAppUser;
import com.yirong.csp.common.service.SecurityService;
import com.yirong.review.dao.MakeBackDao;
import com.yirong.review.dao.TaskBackDao;
import com.yirong.review.entity.MakeBack;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.entity.TaskBack;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 制作任务到期提醒
 * 2024年5月17日16:02:07
 */
@DisallowConcurrentExecution
public class MakeExpirationJob extends BaseJob {
    private static final Logger log = LoggerFactory.getLogger(MakeExpirationJob.class);
    @Autowired
    private MakeBackDao makeBackDao;
    @Autowired
    private IAnnouncementService announcementService;
    
    public MakeExpirationJob() {
    }

    public void exeuteJob(JobExecutionContext context) {
        log.info("开始查询制作任务到期数据");
        Map<String, Object> params = new HashMap<>(16);
        params.put("expireStatus", "1");
        List<MakeManage> list = makeBackDao.findMakeBackList(null, params);
        if(list != null && list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                log.info("第 " + (i+1) + " 个制作任务到期数据了...开始发送消息给用户");
                String fromUser = list.get(i).getUserId();
                String toUser = list.get(i).getUserId();
                String title = "任务【" + list.get(i).getTitle() + "】即将到期";
                String msgContent = title + ", 请及时完成任务。";
                announcementService.sendAnnouncement(list.get(i).getBackId(), list.get(i).getUserId(), fromUser, toUser, title, msgContent);
            }
        }
    }
}
