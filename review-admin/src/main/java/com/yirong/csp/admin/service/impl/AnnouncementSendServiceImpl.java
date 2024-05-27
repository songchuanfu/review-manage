//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.yirong.csp.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.AnnouncementSendDao;
import com.yirong.csp.admin.entity.AnnouncementSend;
import com.yirong.csp.admin.service.IAnnouncementSendService;
import com.yirong.csp.common.entity.Announcement;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.PageResult;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Resource;

import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementSendServiceImpl extends BaseServiceImpl<AnnouncementSendDao, AnnouncementSend> implements IAnnouncementSendService {
	@Resource
	private AnnouncementSendDao announcementSendDao;

	public AnnouncementSendServiceImpl() {
	}

	public List<String> queryByUserId(String userId) {
		List<AnnouncementSend> announcementSends = this.announcementSendDao.selectList((Wrapper)(new QueryWrapper()).eq("annt_id", userId));
		return (List)announcementSends.stream().map((item) -> {
			return item.getAnntId();
		}).collect(Collectors.toList());
	}

	public PageResult<AnnouncementSend> getMyAnnouncementSendPage(Map<String, Object> params) {
		Integer curPage = MapUtils.getInteger(params, "page");
		Integer limit = MapUtils.getInteger(params, "limit");
		Page<AnnouncementSend> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
		List<AnnouncementSend> list = ((AnnouncementSendDao)this.baseMapper).getMyAnnouncementSendList(page, params);
		return PageResult.<AnnouncementSend>builder().data(list).code(0).count(page.getTotal()).build();
	}

	public void readAll(Map<String, Object> params) {
		((AnnouncementSendDao)this.baseMapper).readAll(params);
	}
}
