import vm from '../../main.js'
import SM from '../libs/SM.js'
//请求头部签名类
var SignUtil = {
	
	//生成唯一ID
	guid:function(){
	   return Number(Math.random().toString().substr(3, 3) + Date.now()).toString(36);
	},

	//获取签名参数
	getSignJson:function(){
	   let nonce = SignUtil.guid();//唯一序号，保证请求唯一
	   let ct = new Date().getTime();
	   let signJson = {
		"nonce":nonce,
		"ct":ct
	   };
	   return signJson;
	},
   
 
	/**
	 * 获取签名，非token模式
	 */
	getSignHeadersByClient:function(clientId,clientSecret,ajaxParam){
		let signJson = SignUtil.getSignJson();
		let signParam =  vm.$u.Obj2Str(signJson);
		let signStr = clientId + "_" + signJson.nonce + "_" + signJson.ct + "_" + clientSecret;
		let ajaxParamsStr = "";
		if(ajaxParam){
			ajaxParamsStr = SignUtil.getAjaxParamsStr(ajaxParam.url, ajaxParam.data,ajaxParam.contentType);
		}
		if(null != ajaxParamsStr && "" != ajaxParamsStr){
			signStr = signStr + "_" + ajaxParamsStr;
		}
		//let sign = md5.hex_md5(signStr);
		let sign = SM.SG_sm3encrypt(signStr);
		let headers = [];
		headers.push({
			name:'SignParam',
			value:signParam
		},{
			name:'Sign',
			value:sign
		});
		return headers;
	},
	
	/**
	 * 获取签名，token模式
	 */
	getSignHeadersByToken:function(token,ajaxParam){
		let headers = [];
		let signJson = SignUtil.getSignJson();
		let signParam =  vm.$u.Obj2Str(signJson);
		let ajaxParamsStr = "";
		if(ajaxParam){
			ajaxParamsStr = SignUtil.getAjaxParamsStr(ajaxParam.url, ajaxParam.data,ajaxParam.header["Content-Type"]);
		}
		let signStr =  token.access_token + "_" + signJson.nonce + "_" + signJson.ct ;
		if(null != ajaxParamsStr && "" != ajaxParamsStr){
			signStr = signStr + "_" + ajaxParamsStr;
		}
		signStr = signStr + "_"+ token.access_token;
		// console.log(signStr);
		//var sign = md5.hex_md5(signStr);
		let sign = SM.SG_sm3encrypt(signStr);
		headers.push({
			name: 'SignParam',
			value:  signParam
		},{
			name: 'Sign',
			value: sign
		});
		return headers;
	},
	
	
	/**
	 * @param url 请求的url,应该包含请求参数(url的?后面的参数)
	 * @param requestParams 请求参数(POST的JSON参数)
	 * @returns {string} 获取请求参数合并字符串
	 */
	getAjaxParamsStr:function(url, requestParams,type){
		let urlParams = SignUtil.parseQueryString(url);
		var paramEncode = "";
		if (type && type.search('application/json') == 0){
			urlParams = SignUtil.sortAsc(urlParams);
			if (requestParams == null || requestParams==undefined){
				requestParams = '{}';
			}
			paramEncode = JSON.stringify(urlParams).toString() + requestParams;
		}else {
			var jsonObj = {};
			// #ifdef H5
			// #endif
			if (typeof FormData != "undefined" && requestParams instanceof FormData){
				jsonObj = SignUtil.mergeObject(urlParams, SignUtil.parseFormData(requestParams));
			}else {
				jsonObj = SignUtil.mergeObject(urlParams, SignUtil.toStringValue(requestParams));
			}
			jsonObj = SignUtil.sortAsc(jsonObj);
			for (var key in jsonObj) {
				if (jsonObj[key] === null){
					jsonObj[key] = "";
				}
				if (jsonObj[key] === undefined){
					delete jsonObj[key]
				}
			}
			paramEncode = JSON.stringify(jsonObj).toString() + '{}';//这个{}表示：requestBody为空对象
		}
		return paramEncode;
	},
	parseFormData:function(requestParams) {
		console.log('parseFormData',requestParams instanceof FormData )
		console.log('parseFormData - requestParams',requestParams)
		let obj = {};
		try{
			for (let key of requestParams.keys()) {
				console.log('key',key)
				console.log('key is file',(requestParams.get(key) instanceof File))
				//File 文件不加入请求fordata中
				if (!(requestParams.get(key) instanceof File)){
					obj[key] = requestParams.get(key);
				}
			}
		}catch(e){
			//TODO handle the exception
			console.log(e)
		}
		
		return obj;
	},
	/**
	 * json参数升序
	 * @param jsonObj 发送参数
	 */
	sortAsc:function(jsonObj){
		let arr = new Array();
		let num = 0;
		for (let i in jsonObj) {
			arr[num] = i;
			num++;
		}
		let sortArr = arr.sort();
		let sortObj = {};
		for (let i in sortArr) {
			sortObj[sortArr[i]] = jsonObj[sortArr[i]];
		}
		return sortObj;
	},
	/**
	将对象的数字值转为字符串
	*/
	toStringValue:function(obj) {
		if (obj instanceof Array) {
			var arr = [];
			for (var i = 0; i < obj.length; i++) {
				arr[i] = SignUtil.toStringValue(obj[i]);
			}
			return arr;
		} else if (typeof obj == 'object') {
			for (var p in obj) {
				obj[p] = SignUtil.toStringValue(obj[p]);
			}
		} else if (typeof obj == 'number') {
			obj = obj + '';
		} else if (typeof obj === 'boolean'){
			obj = obj.toString();
		}
		return obj;
	},

	
	/**
	 * @param url 请求的url
	 * @returns {{}} 将url中请求参数组装成json对象(url的?后面的参数)
	 */
	parseQueryString:function(url){
		var urlReg = /^[^\?]+\?([\w\W]+)$/,
		    paramReg = /([^&=]+)=([\w\W]*?)(&|$|#)/g,
		    urlArray = urlReg.exec(url),
		    result = {};
		if (urlArray && urlArray[1]) {
		    var paramString = urlArray[1], paramResult;
		    while ((paramResult = paramReg.exec(paramString)) != null) {
		        result[paramResult[1]] = paramResult[2];
		    }
		}
		return result;
	},

	/**
	 * @returns {*} 将两个对象合并成一个
	 */
	mergeObject:function(objectOne, objectTwo){
		if(null != objectTwo){
			if (Object.keys(objectTwo).length > 0) {
				for (let key in objectTwo) {
					if (objectTwo.hasOwnProperty(key) === true) {
						objectOne[key] = objectTwo[key];
					}
				}
			}
		}
		return objectOne;
	},
	
	urlEncode:function(param, key, encode){
		//if (param == null) return '';
		var paramStr = '';
		//修复参数为undifind时，签名异常问题
		if (typeof(param) == "undefined"){
		
		}
		//修复param为null，签名异常问题
		else if(param == null && null != key) {
			paramStr +=  key + '=' + '&' ;
		}else{
			var t = typeof (param);
		    if (t == 'string' || t == 'number' || t == 'boolean') {
		    	//特殊符号不处理,防止前后端签名不一致
		    	//paramStr += '&' + key + '=' + ((encode == null || encode) ? encodeURIComponent(param) : param);
		    	//encodeURI方法不会对下列字符编码 ASCII字母 数字 ~!@#$&*()=:/,;?+'
		        paramStr +=  key + '=' + ((encode == null || encode) ? encodeURI(param) : param) + '&' ;
		    } else {
		        for (var i in param) {
		        	var obj = param[i];
		        	//数组类型，直接转字符串进行签名。
		        	if(obj instanceof Array){
		        		obj = obj.toString();
		        	}
		        	var k = i ;
		            //var k = key == null ? i : key + (param instanceof Array ? '[' + i + ']' : '.' + i);
		            paramStr += SignUtil.urlEncode(obj, k, encode);
		        }
		    }
		}
		
		return paramStr;
	}
} 

module.exports = SignUtil;