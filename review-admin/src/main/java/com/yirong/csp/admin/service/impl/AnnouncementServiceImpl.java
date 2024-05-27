//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.yirong.csp.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.AnnouncementDao;
import com.yirong.csp.admin.dao.AnnouncementSendDao;
import com.yirong.csp.admin.dao.UserDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.entity.AnnouncementSend;
import com.yirong.csp.admin.service.IAnnouncementService;
import com.yirong.csp.admin.service.IParamService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.constant.SysParamConstant;
import com.yirong.csp.common.entity.Announcement;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Resource;

import com.yirong.review.entity.AnnocemRecord;
import com.yirong.review.service.IAnnocemRecordService;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnouncementServiceImpl extends BaseServiceImpl<AnnouncementDao, Announcement> implements IAnnouncementService {
	@Resource
	private AnnouncementDao announcementDao;
	@Resource
	private UserDao userDao;
	@Resource
	private AnnouncementSendDao announcementSendDao;
	@Autowired
	private IParamService paramService;
	@Autowired
	private UserRoleDao userRoleDao;

	@Autowired
	private IAnnocemRecordService annocemRecordService;

	public AnnouncementServiceImpl() {
	}

	@Transactional
	public Result saveOrUpdateAnnouncement(Announcement announcement) {
		if (StringUtils.isBlank(announcement.getId())) {
			announcement.setDelFlag(CommonConstant.DEL_FLAG_0.toString());
			if (StrUtil.isBlank(announcement.getSendStatus())) {
				announcement.setSendStatus("0");
			}

			this.saveAnnouncement(announcement);
		} else {
			this.upDateAnnouncement(announcement);
		}

		return Result.succeed("操作成功");
	}

	@Transactional
	@CspOperLog(description = "系统管理-系统通告-新增公告信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.ADD)
	public void saveAnnouncement(Announcement announcement) {
		if (announcement.getMsgType().equals("USER")) {
			this.announcementDao.insert(announcement);
			String userId = announcement.getUserIds();
			if (StringUtils.isBlank(userId)) {
				this.log.error("插入用户类型公告失败,userId为空!");
			} else {
				String[] userIds = userId.substring(0, userId.length() - 1).split(",");
				String anntId = announcement.getId();
				Date refDate = new Date();

				for (int i = 0; i < userIds.length; ++i) {
					AnnouncementSend announcementSend = new AnnouncementSend();
					announcementSend.setAnntId(anntId);
					announcementSend.setUserId(userIds[i]);
					announcementSend.setReadFlag("0");
					announcementSend.setReadTime(refDate);
					this.announcementSendDao.insert(announcementSend);
				}
			}
		} else {
			this.announcementDao.insert(announcement);
		}

	}

	@Transactional
	@CspOperLog(description = "系统管理-系统通告-修改公告信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
	public boolean upDateAnnouncement(Announcement announcement) {
		this.announcementDao.updateById(announcement);
		String userId = announcement.getUserIds();
		if (StrUtil.isNotEmpty(userId) && announcement.getMsgType().equals("USER")) {
			String[] userIds = userId.substring(0, userId.length() - 1).split(",");
			String anntId = announcement.getId();
			Date refDate = new Date();

			LambdaQueryWrapper<AnnouncementSend> queryWrapper;
			for (int i = 0; i < userIds.length; ++i) {
				queryWrapper = new LambdaQueryWrapper();
				queryWrapper.eq(AnnouncementSend::getAnntId, anntId);
				queryWrapper.eq(AnnouncementSend::getUserId, userIds[i]);
				List<AnnouncementSend> announcementSends = this.announcementSendDao.selectList(queryWrapper);
				if (announcementSends.size() <= 0) {
					AnnouncementSend announcementSend = new AnnouncementSend();
					announcementSend.setAnntId(anntId);
					announcementSend.setUserId(userIds[i]);
					announcementSend.setReadFlag("0");
					announcementSend.setReadTime(refDate);
					this.announcementSendDao.insert(announcementSend);
				}
			}

			Collection<String> delUserIds = Arrays.asList(userIds);
			queryWrapper = new LambdaQueryWrapper();
			queryWrapper.notIn(AnnouncementSend::getUserId, delUserIds);
			queryWrapper.eq(AnnouncementSend::getAnntId, anntId);
			this.announcementSendDao.delete(queryWrapper);
		}

		return true;
	}

	public void saveAnnouncement(String title, String msgContent) {
		Announcement announcement = new Announcement();
		announcement.setTitle(title);
		announcement.setMsgContent(msgContent);
		announcement.setSender("CSP BOOT");
		announcement.setPriority("L");
		announcement.setMsgType("ALL");
		announcement.setSendStatus("1");
		announcement.setSendTime(new Date());
		announcement.setDelFlag(CommonConstant.DEL_FLAG_0.toString());
		this.announcementDao.insert(announcement);
	}

	public PageResult<Announcement> querySysCementPageByUserId(Map<String, Object> params) {
		Integer curPage = MapUtils.getInteger(params, "page");
		Integer limit = MapUtils.getInteger(params, "limit");
		Page<Announcement> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
		List<Announcement> list = ((AnnouncementDao)this.baseMapper).querySysCementListByUserId(page, params);
		return PageResult.<Announcement>builder().data(list).code(0).count(page.getTotal()).build();
	}

	public PageResult<Announcement> listData(Map<String, Object> params) {
		Integer curPage = MapUtils.getInteger(params, "page");
		Integer limit = MapUtils.getInteger(params, "limit");
		String orderField = MapUtils.getString(params, "orderField");
		String orderType = MapUtils.getString(params, "orderType");
		Page<Announcement> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
		if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
			page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
		}

		if (!"createTime".equalsIgnoreCase(orderField)) {
			page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
		}
        
        // 查询系统消息
        params.put("msgCategory", "2");

		List<Announcement> list = ((AnnouncementDao)this.baseMapper).findList(page, params);
		return PageResult.<Announcement>builder().data(list).code(0).count(page.getTotal()).build();
	}

	@Transactional
	public Result sendAnnouncement(String fromUser, String toUser, String title, String msgContent) {
		getInsertAnnounCement(fromUser, toUser, title, msgContent);

		return Result.succeed("操作成功");
	}

	@Transactional
	public Result sendAnnouncement(String dataRecordId, String userId, String fromUser, String toUser, String title, String msgContent) {
		getInsertAnnounCement(fromUser, toUser, title, msgContent);

		// 记录发送消息记录
		AnnocemRecord annocemRecord = new AnnocemRecord();
		annocemRecord.setDataRecordId(dataRecordId);
		annocemRecord.setCreateBy(userId);
		annocemRecord.setCreateTime(new Date());
		// 发送消息成功,记录状态
		annocemRecordService.saveOrUpdateAnnocemRecord(annocemRecord);

		return Result.succeed("操作成功");
	}

	private void getInsertAnnounCement(String fromUser, String toUser, String title, String msgContent) {
		Announcement announcement = new Announcement();
		announcement.setTitle(title);
		announcement.setMsgContent(msgContent);
		announcement.setSender(fromUser);
		announcement.setPriority("H");
		announcement.setMsgType("USER");
		announcement.setSendStatus("1");
		announcement.setSendTime(new Date());
		announcement.setMsgCategory("2");
		announcement.setDelFlag(String.valueOf(CommonConstant.DEL_FLAG_0));
		announcement.setEndTime(new Date());
		announcement.setCreateTime(new Date());
		announcement.setUserIds(toUser);
		this.announcementDao.insert(announcement);
		String[] userIds = toUser.split(",");
		String anntId = announcement.getId();

		for (int i = 0; i < userIds.length; ++i) {
			if (StringUtils.isNotEmpty(userIds[i])) {
				User sysUser = (User)this.userDao.selectOne((Wrapper)(new QueryWrapper()).eq("id", userIds[i]));
				if (sysUser != null) {
					AnnouncementSend announcementSend = new AnnouncementSend();
					announcementSend.setAnntId(anntId);
					announcementSend.setUserId(sysUser.getId());
					announcementSend.setReadFlag("0");
					this.announcementSendDao.insert(announcementSend);
				}
			}
		}
	}

	public List<Announcement> querySysCementListNotExistsInCementSendByUserId(Map<String, Object> params) {
		return ((AnnouncementDao)this.baseMapper).querySysCementListNotExistsInCementSendByUserId(params);
	}

	public Result sendAnnouncementToAudit(Set<String> userIds, Boolean isSendToAudit, String fromUser, String title, String msgContent) {
		Set<String> userIdsSet = new HashSet();
		String toUser;
		if (isSendToAudit) {
			toUser = this.paramService.getValueByParamKey(SysParamConstant.ROLE_CODE_AUDIT_KEY);
			if (StrUtil.isNotBlank(toUser)) {
				String[] roleCodes = toUser.split(",");
				List<String> list = Arrays.asList(roleCodes);
				if (null != list && list.size() > 0) {
					List<User> userList = this.userRoleDao.findUsersByRoleCodes(list);
					if (null != userList && userList.size() > 0) {
						Iterator var11 = userList.iterator();

						while (var11.hasNext()) {
							User user = (User)var11.next();
							userIdsSet.add(user.getId());
						}
					}
				}
			}
		}

		if (null != userIds && userIds.size() > 0) {
			userIdsSet.addAll(userIds);
		}

		toUser = StrUtil.join(",", new Object[]{userIdsSet});
		return this.sendAnnouncement(fromUser, toUser, title, msgContent);
	}
}
