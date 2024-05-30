package com.yirong.review.controller;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.MakeBack;
import com.yirong.review.entity.MakeExecute;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.rocketmq.enums.MessageCodeEnum;
import com.yirong.review.rocketmq.producer.MessageProducer;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.IMakeBackService;
import com.yirong.review.service.IMakeExecuteService;
import com.yirong.review.service.IMakeManageService;
import com.yirong.review.service.ITaskBackFileService;
import com.yirong.review.service.ITaskExecuteService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.*;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Api(tags = "任务发布相关接口")
@Slf4j
@RestController
@RequestMapping("/taskManage")
public class TaskManageController {

	@Autowired
	private ITaskManageService taskManageService;

//    @Autowired
//    private RedisRepository redisRepository;

	@Autowired
	private AbstractAdminService adminService;

	@Autowired
	private IUserService userService;

	@Autowired
	private ITaskFileService taskFileService;
	@Autowired
	private ITaskExecuteService taskExecuteService;
	@Autowired
	private IKafkaService kafkaService;

	@Autowired
	private IMakeBackService makeBackService;

	@Autowired
	private IMakeManageService makeManageService;
	@Autowired
	private IMakeExecuteService makeExecuteService;

	@ApiOperation(value = "查询列表", notes = "参数参照实体models rm_task_manage")
	@RequestMapping(value = "/findTaskManageList", method = RequestMethod.GET)
	@CspOperLog(description = "任务发布-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public PageResult findTaskManageList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
		//查询当前用户信息
		user = adminService.findByUserName(user.getUserName());
		try {
			return taskManageService.findTaskManageList(params, user);
		} catch (Exception e) {
			log.error("查询异常", e);
			return PageResult.failed("查询异常");
		}
	}

	@ApiOperation(value = "新增或修改任务发布", notes = "参数参照实体models rm_task_manage")
	@PostMapping("/saveOrUpdateTaskManage")
	@CspOperLog(description = "新增或修改任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
	@Transactional
	public Result<TaskManage> saveOrUpdateTaskManage(@LoginUser(isFull = true) User user, @RequestBody TaskManage taskManage) {
		//查询当前用户信息
		user = adminService.findByUserName(user.getUserName());

		// 发布id
		String publishId = taskManage.getPublishId();
		TaskManage entity;
		TaskManage entityPraise;
		if (StringUtil.isNotNullOrEmpty(publishId)) {
			// 根据发布id查询 发布内容，列表页面操作发布按钮
			entity = taskManageService.getById(publishId);
			// 列表发布按钮操作时，需要校验是否审核通过
			String auditStatus = entity.getAuditStatus();
			if (!"1".equals(auditStatus)) {
				// 审核不通过，不能再次发布
				return Result.failed("该任务未审核，不能发布");
			}

			QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<>();
			fileQueryWrapper.eq("task_id", entity.getId());
			List<TaskFile> list = taskFileService.list(fileQueryWrapper);
			if (list != null && list.size() > 0) {
				entity.setTaskFiles(list);

				List<String> uploadType = new ArrayList<>();
				for (TaskFile taskFile : list) {
					uploadType.add(taskFile.getGroupType());
				}
				entity.setUploadType(uploadType);
			}

			QueryWrapper<TaskExecute> executeQueryWrapper = new QueryWrapper<>();
			executeQueryWrapper.eq("task_id", entity.getId());
			List<TaskExecute> taskExecuteList = taskExecuteService.list(executeQueryWrapper);
			if (taskExecuteList != null && taskExecuteList.size() > 0) {
				entity.setTaskExecutes(taskExecuteList);
			}

			// 列表页操作发布按钮时
			entityPraise = entity;
			entityPraise.setPublishStatus("1");
		} else {
			// 编辑或者新增页面，点击发布
			entityPraise = taskManage;

			/*entityPraise.setAuditBy(user.getId());
			entityPraise.setAuditStatus("1");
			entityPraise.setAuditTime(new Date());*/
		}

		entity = taskManageService.saveOrUpdateTaskManage(entityPraise, user, taskFileService);

		//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
		if (entity.getPublishStatus().equals("1")) {
			// 发布成功，生成反馈表
			/*Map map = new HashMap(16);
			map.put("type", "addTaskBack");
			map.put("taskManage", entity);
			kafkaService.sendMsg(null, map);*/

			MessageProducer messageProducer = new MessageProducer();
			// 调用MessageProducer配置好的消息方法
			SendResult sendResult = messageProducer.sendAsyncProducerMessage(MessageCodeEnum.TASK_MANAGE_MESSAGE_TOPTC.getCode(),
					MessageCodeEnum.TASK_MANAGE_MESSAGE_TAG.getCode(), "addTaskBack", JSON.toJSONString(entity));
			Map<String,Object> result = new HashMap<>();
			result.put("data",sendResult);
			log.info("消息发送成功！");

		}
		return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "发布成功");
	}

	@ApiOperation("根据id查询任务发布")
	@GetMapping("/selectById")
	@CspOperLog(description = "根据id查询任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public Result<TaskManage> selectById(String id, String makeId, String userId) {
		TaskManage entity = taskManageService.getById(id);
		if (entity == null) {
			entity = new TaskManage();

			// 获取发布任务信息
			MakeManage makeManage = makeManageService.getById(makeId);
			if (makeManage != null) {
				BeanUtils.copyProperties(makeManage, entity);

				// 查询范围
				List<MakeExecute> makeExecuteList = makeExecuteService.list(new LambdaQueryWrapper<MakeExecute>().eq(MakeExecute::getMakeId, makeManage.getId()));
				if (makeExecuteList != null && makeExecuteList.size() > 0) {
					List<TaskExecute> taskExecutes = new ArrayList<>();
					for (MakeExecute makeExecute : makeExecuteList) {
						TaskExecute taskExecute = new TaskExecute();
						BeanUtils.copyProperties(makeExecute, taskExecute);
						taskExecutes.add(taskExecute);
					}
					entity.setTaskExecutes(taskExecutes);
				}
			}

			// 获取反馈任务信息
			MakeBack makeBack = makeBackService.selectByMakeAndUserId(makeId, userId);
			if (makeBack != null) {
				entity.setTaskUrl(makeBack.getTaskUrl());
				// 查询附件
				List<TaskFile> taskFileList = taskFileService.list(new LambdaQueryWrapper<TaskFile>().eq(TaskFile::getTaskId, makeBack.getId()));
				if (taskFileList != null && taskFileList.size() > 0) {
					entity.setTaskFiles(taskFileList);
				}
			}

			// 满足新增条件，置空或者草稿状态
			entity.setPublishStatus("0");
			entity.setId("");
			entity.setOrganizeType("0");

		} else {
			QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
			fileQueryWrapper.eq("task_id", entity.getId());
			List<TaskFile> list = taskFileService.list(fileQueryWrapper);
			if (list != null && list.size() > 0) {
				entity.setTaskFiles(list);
			}

			QueryWrapper<TaskExecute> executeQueryWrapper = new QueryWrapper<TaskExecute>();
			executeQueryWrapper.eq("task_id", entity.getId());
			List<TaskExecute> taskExecuteList = taskExecuteService.list(executeQueryWrapper);
			if (taskExecuteList != null && taskExecuteList.size() > 0) {
				entity.setTaskExecutes(taskExecuteList);
			}
		}

		return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
	}

	/**
	 * 根据ID删除选题（逻辑删除）
	 * @param id
	 * @return
	 */
	@ApiOperation("根据id删除任务发布")
	@PostMapping("/deleteById")
	@CspOperLog(description = "根据id删除任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
	public Result<TaskManage> deleteById(String id, @LoginUser(isFull = true) User user) {
		try {
			if (StringUtils.isBlank(id)) {
				return Result.failed("操作失败，参数id不能为空");
			}
			user = adminService.findByUserName(user.getUserName());
			TaskManage taskManage = taskManageService.getById(id);
			if (taskManage != null) {
				taskManage.setDelFlag("1");
				taskManage.setUpdateTime(new Date());
				taskManage.setUpdateBy(user.getId());
				taskManageService.updateById(taskManage);
			}
			return Result.succeed("删除成功");
		} catch (Exception e) {
			log.error("删除异常（" + id + "）", e);
			return Result.failed("删除异常");
		}
	}

	@ApiOperation("组织用户节点 ")
	@RequestMapping(
		value = {"/orgUserTreeDataByNode"},
		method = {RequestMethod.GET}
	)
	@CspOperLog(
		description = "机构管理-组织用户节点",
		eventType = EventTypeEnum.SYS,
		operEvent = OperEventEnum.QUERY
	)
	public Result orgUserTreeDataByNode(@RequestParam Map<String, Object> params) {
//        String pid,String roleCode
		String pid = MapUtils.getString(params, "pid");
		if (StringUtil.isNullOrEmpty(pid)) {
			return Result.failed("参数pid不能为空");
		}
		String roleCode = MapUtils.getString(params, "roleCode");
		if (StringUtil.isNullOrEmpty(roleCode)) {
			roleCode = "";
		}
		String roleFlag = MapUtils.getString(params, "roleFlag");

		List<Object> objects;
		if (StringUtil.isNotNullOrEmpty(roleFlag) && roleFlag.equals("1")) {
			objects = this.taskManageService.userCountByRoleCode(pid);
		} else {
			objects = this.taskManageService.orgUserTreeDataByNode(pid, roleCode, true);
		}

		return Result.succeed(objects);
	}


	// 网评管理-网评任务
	@ApiOperation("网评管理-网评任务-审核")
	@PostMapping({"/auditTaskManage"})
	public Result auditTaskManage(@RequestParam @NotNull(message = "网评管理id不能为空！") String makeManageId, @LoginUser User user) {
		TaskManage TaskManage = taskManageService.getById(makeManageId);
		if (TaskManage == null) {
			return Result.failed("未找到对制作任务信息");
		}
		if ("1".equals(TaskManage.getAuditStatus())) {
			return Result.failed("该条记录已经审核");
		}
		TaskManage.setAuditStatus("1");
		TaskManage.setAuditTime(new Date());
		TaskManage.setAuditBy(user.getId());
		taskManageService.updateById(TaskManage);
		return Result.succeed("审核成功");
	}


}
