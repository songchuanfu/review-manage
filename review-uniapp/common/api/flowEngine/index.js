// vm为一个Vue的实例，也即每个页面的"this"
// import vm from '../../../main.js'
import setting from "@/common/js/setting.js";
/**
 * 获取流程待办、经办列表
 * @param {type}  'todo':待办  'pass':经办
 * @param {viewType}  
 * **/
let getFlowList = (params = {}) => uni.$u.post(setting.ms_engine_api + 'engine/engineQuery/queryEngineDataByIndexPage', params);

/**
 * 获取流程相关（模板、意见）列表
 * @param {method}  
 * @param {businessId}  
 * **/
let getTemplateList = (params = {}) => uni.$u.get(setting.ms_engine_api + 'engine/outterservice', params);

/**
 * 获取流程流转记录
 * @param {docid}  
 * @param {piid}  
 * **/
let getProcessLog = (params = {}) => uni.$u.post(setting.ms_engine_api + 'engine/engineQuery/getAllProcess?mayUrgent=1', params);


/**
 * 获取流程所有环节
 * 
 * **/
let getAllTransition = (params = {}) => uni.$u.post(setting.ms_engine_api + 'engine/engineQuery/getAllTransition', params);




module.exports = {
	getFlowList,
	getTemplateList,
	getProcessLog,
	getAllTransition
}

