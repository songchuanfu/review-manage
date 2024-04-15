// vm为一个Vue的实例，也即每个页面的"this"
// import vm from '../../../main.js';
import setting from "@/common/js/setting.js";

//获取组织用户树
let getOrgUserTree = (params = {}) => uni.$u.get(setting.ms_app_api + 'org/orgUserTreeDataByNode', params);

//获取组织树
let getOrgTree = (params = {}) => uni.$u.get(setting.ms_app_api + 'org/treeDataByNode', params);

module.exports = {
	getOrgUserTree,
	getOrgTree
}

