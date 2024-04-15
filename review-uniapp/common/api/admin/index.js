// vm为一个Vue的实例，也即每个页面的"this"
// import vm from '../../../main.js';
import setting from "@/common/js/setting.js";

//获取用户信息	
let getItemsByDictKey = (params = "") => uni.$u.get(setting.ms_user_api + 'admin/dictItem/getItemsByDictKey/'+params);

module.exports = {
	getItemsByDictKey
}