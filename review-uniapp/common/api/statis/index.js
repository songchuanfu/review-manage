import setting from "@/common/js/setting.js";

// 获取统计分析-任务情况
let getRwqkGroupByExecuteStatus = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getRwqkGroupByExecuteStatus', params);

// 获取统计分析-任务总量
let getRwzlGroupByDemand = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getRwzlGroupByDemand', params);

// 获取统计分析-各单位任务统计
let getUnitStatisList = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getUnitStatisList', params);

// 获取统计分析-任务发布情况统计
let getBackCountByTaskId = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskBack/getBackCountByTaskId', params);

// 获取统计分析-制作情况统计
let getBackCountByMakeId = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/getBackCountByMakeId', params);

// 获取统计分析-制作按单位统计
let getCountGroupByUnitId = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/getCountGroupByUnitId', params);

// 获取最新待办/更多跳转/任务统计-当前待办
let getHomepageNewData = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getHomepageNewData', params);

// 获取任务统计-当前进行中
let getHomeTodo = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getHomeTodo', params);

// 获取任务统计-累计办理
let getAllDoneBack = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getAllDoneBack', params);

// 获取任务统计-本周办理
let getCurWeekDoneBack = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getCurWeekDoneBack', params);

// 获取任务统计-累计发布
let getAllPublish = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getAllPublish', params);

// 获取任务统计-累计发布
let getCurWeekPublish = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getCurWeekPublish', params);

// 获取更多待办
let getHomeMoreTodo = (params = {}) => uni.$u.get(setting.ms_app_api + 'statis/getHomeMoreTodo', params);

module.exports = {
	getRwqkGroupByExecuteStatus,
	getRwzlGroupByDemand,
	getUnitStatisList,
	getBackCountByTaskId,
	getBackCountByMakeId,
	getCountGroupByUnitId,
	getHomepageNewData,
	getHomeTodo,
	getAllDoneBack,
	getCurWeekDoneBack,
	getAllPublish,
	getCurWeekPublish,
	getHomeMoreTodo
}