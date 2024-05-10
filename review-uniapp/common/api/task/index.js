// import vm from '../../../main.js'
import setting from "@/common/js/setting.js";
let getTaskManageList = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskManage/findTaskManageList', params);

// 保存任务
let saveOrUpdateTaskManage = (params = {}) => uni.$u.post(setting.ms_app_api + 'taskManage/saveOrUpdateTaskManage', params,{'Content-Type':"application/json"});

// 查询任务详情
let getTaskManageById = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskManage/selectById', params);

// 任务办理列表
let getFindTaskBackList = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskBack/findTaskBackList', params);

// 任务办理单任务详情
let getSelectByTaskId = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskBack/selectById', params);

// 任务办理保存 || 确认执行
let saveOrUpdateBack = (params = {}) => uni.$u.post(setting.ms_app_api + 'taskBack/saveOrUpdateBack', JSON.stringify(params),{'Content-Type':"application/json"});

// 任务发布获取完成情况
// taskBack/selectByTaskId
// makeBack/selectByMakeId
let getPublishTaskDoneSituation = (params = {},url) => uni.$u.get(setting.ms_app_api + url, params);

/**
 * 网评制作
 */
// 获取网评制作列表
let getMakeManageList = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeManage/findMakeManageList', params);

// 获取网评制作反馈列表
let getMakeBackList = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/findMakeBackList', params);

// 保存更新网评制作
let makeSaveOrUpdate = (params = {}) => uni.$u.post(setting.ms_app_api + 'makeManage/saveOrUpdateMakeManage', params,{'Content-Type':"application/json"});

// 获取网评制作详情
let makeManageSelectById = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeManage/selectById', params);

// 获取网评制作反馈详情
let makeBackSelectByMakeId = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/selectByMakeId', params);

// 保存反馈
let makeBackSaveOrUpdateBack = (params = {}) => uni.$u.post(setting.ms_app_api + 'makeBack/saveOrUpdateBack', JSON.stringify(params),{'Content-Type':"application/json"});

// 获取任务处理-单个数据查询
let makeBackSelectById = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/selectById', params);

// // 网评制作任务发布获取完成情况
// let getMakeBackPublishTaskDoneSituation = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/selectByMakeId', params);

// 网评制作任务处理-根据makeid查询当前用户的单个数据
let makeBackMakeByUserId = (params = {}) => uni.$u.get(setting.ms_app_api + 'makeBack/selectByMakeAndUserId', params);

// 网评任务处理-根据taskid查询当前用户的单个数据
let taskBackMakeByUserId = (params = {}) => uni.$u.get(setting.ms_app_api + 'taskBack/selectByTaskAndUserId', params);

//获取轮播图
let getCarouselImage = (params = {}) => uni.$u.get(setting.ms_app_api + 'carousel_image/list', params);


// 用户认证
let userAuth = (params = {}) => uni.$u.post(setting.ms_app_api + 'user_auth/saveOrUpdate', params,{'Content-Type':"application/json"});
let getAuth = (params = {}) => uni.$u.get(setting.ms_app_api + 'user_auth/queryById', params );


module.exports = {
	getTaskManageList,
	saveOrUpdateTaskManage,
	getTaskManageById,
	getFindTaskBackList,
	getSelectByTaskId,
	saveOrUpdateBack,
	getMakeManageList,
	getMakeBackList,
	makeSaveOrUpdate,
	makeManageSelectById,
	makeBackSelectByMakeId,
	makeBackSaveOrUpdateBack,
	getPublishTaskDoneSituation,
	makeBackSelectById,
	makeBackMakeByUserId,
	taskBackMakeByUserId,
	userAuth,
	getAuth,
	getCarouselImage
	// getMakeBackPublishTaskDoneSituation
}
