package com.yirong.review.job;

import com.yirong.csp.admin.job.BaseJob;
import com.yirong.csp.admin.service.IAnnouncementService;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.AnnocemRecord;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.service.IAnnocemRecordService;
import com.yirong.review.service.IUserPointsService;
import com.yirong.review.util.DateUtils;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScans;

import java.util.Date;
import java.util.List;

/**
 * 积分到期任务
 * 2024年5月17日16:02:07
 */
@DisallowConcurrentExecution
public class PointsExpirationJob extends BaseJob {
    private static final Logger log = LoggerFactory.getLogger(PointsExpirationJob.class);

    @Autowired
    private IUserPointsService userPointsService;
    @Autowired
    private IAnnouncementService announcementService;

    public PointsExpirationJob() {
    }

    public void exeuteJob(JobExecutionContext context) {
        log.info("开始定时任务查询用户积分到期数据");
        List<UserPoints> userPoints = userPointsService.listPointsExpiration();
        if(userPoints != null && userPoints.size() > 0) {
            for (int i = 0; i < userPoints.size(); i++) {
                log.info("第 " + (i+1) + " 个用户积分到期数据了...开始发送消息给用户");
                String fromUser = userPoints.get(i).getUserId();
                String toUser = userPoints.get(i).getUserId();
                String title = "积分即将到期清理";
                String msgContent = "您有" + (userPoints.get(i).getJfNum()-userPoints.get(i).getXfjfNum()) + "积分即将在" + DateUtils.formatDate(userPoints.get(i).getExpireTime(), "yyyy-MM-dd") + "到期";
                announcementService.sendAnnouncement(userPoints.get(i).getId(), userPoints.get(i).getUserId(), fromUser, toUser, title, msgContent);
            }

        }
        
    }
}
