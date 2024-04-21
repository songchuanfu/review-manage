
layui.define(['sm'], function (exports) {
	var $ = layui.jquery;
	var config = layui.config;
	//var md5 = layui.md5;
	var SM = layui.sm;
	var obj = {


	   //生成唯一ID
	   guid:function(){
		   return Number(Math.random().toString().substr(3, 3) + Date.now()).toString(36);
	   },

   		//获取签名参数
	   getSignJson: function () {
		   var nonce = this.guid();//唯一序号，保证请求唯一
	       var ct = new Date().getTime();
	       var signJson = {
	    	"nonce":nonce,
	       	"ct":ct
	       };
	       return signJson;
	   },


       /**
		 * 获取签名，非token模式
		 */
		geSignHeadersByClient: function(clientId,clientSecret,ajaxParam){
			var signJson = this.getSignJson();
			var signParam =  JSON.stringify(signJson);
			var signStr = clientId + "_" + signJson.nonce + "_" + signJson.ct + "_" + clientSecret;
			 var ajaxParamsStr = "";
			 if(ajaxParam){
				ajaxParamsStr = this.getAjaxParamsStr(ajaxParam.url, ajaxParam.data,ajaxParam.contentType,ajaxParam.body);
			 }
			if(null != ajaxParamsStr && "" != ajaxParamsStr){
        		signStr = signStr + "_" + ajaxParamsStr;
			 }
			//var sign = md5.hex_md5(signStr);
			var sign = SM.SG_sm3encrypt(signStr);
			var headers = {
				'SignParam' :   signParam,
				'Sign':   sign
			};
			return headers;
		},

		/**
		 * 获取签名，token模式
		 */
		geSignHeadersByToken: function(token,ajaxParam){
			 var headers = [];
			 var signJson = this.getSignJson();
			 var signParam =  JSON.stringify(signJson);
			 var ajaxParamsStr = "";
			 if(ajaxParam){
				ajaxParamsStr = this.getAjaxParamsStr(ajaxParam.url, ajaxParam.data,ajaxParam.contentType,ajaxParam.body);
			 }

			 var signStr =  token.access_token + "_" + signJson.nonce + "_" + signJson.ct ;
			 if(null != ajaxParamsStr && "" != ajaxParamsStr){
        		signStr = signStr + "_" + ajaxParamsStr;
			 }
			 signStr = signStr + "_"+ token.access_token;
         	 console.log(signStr);
			 //var sign = md5.hex_md5(signStr);
			 var sign = SM.SG_sm3encrypt(signStr);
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
	    getAjaxParamsStr:function(url, requestParams,type,body) {
			var jo={},urlParams = {};
			// try {
			// 	urlParams = admin.util.parseJSONEx(decodeURIComponent(/\?/.test(url) && url.split('?')[1].replace(/\+/g,' ')),'&','=');
			// } catch (errors) {
			// 	console.log('url参数解析失败！！！')
			// }


			// try {
			// 	if(/^application\/json/gi.test(type)){
			// 		//以json方式提交
			// 		params = JSON.parse(body)
			// 	}else if(/^application\/x-www-form-urlencoded/gi.test(type)){
			// 		//以表单方式提交
			// 		params = admin.util.parseJSONEx(decodeURIComponent(body.replace(/\+/g,' ')),'&','=')
			// 	}
			// } catch (error) {
			// 	params = body;
			// 	console.log('data参数解析失败！！！')
			// }
			urlParams = this.parseQueryString(url);

			if (type && type.search('application/json') == -1) {
				try {
					if (typeof (requestParams) == 'object') {
						for (var key in requestParams) {
							requestParams[key] = decodeURIComponent(requestParams[key].replace(/\+/g, ' '));
						}
					}
				} catch (e) {}
			}

			if (typeof FormData != "undefined" && requestParams instanceof FormData){
				jo = this.mergeObject(urlParams, this.parseFormData(requestParams));
			}else {
				jo = this.mergeObject(urlParams, requestParams);
			}
			jo = this.sortAsc(jo);
			//调试打开
			//console.log(JSON.stringify(jo));
			//debugger
			return JSON.stringify(jo);

	        // var urlParams = this.parseQueryString(url);
			// var paramEncode = "";
			// if (type && type.search('application/json') == 0){
			// 	urlParams = this.sortAsc(urlParams);
			// 	if (requestParams == null || requestParams==undefined){
			// 		requestParams = '{}';
			// 	}
			// 	paramEncode = JSON.stringify(urlParams).toString() + (typeof(requestParams)=='string'?requestParams:JSON.stringify(requestParams));
			// }else {
			// 	try {
			// 		if(typeof(requestParams) == 'object'){
			// 			for(var key in requestParams){
			// 				requestParams[key] = decodeURIComponent(requestParams[key].replace(/\+/g,' ').replace(/%/g,'%25').replace(/\"/g,'"'));
			// 			}
			// 		}
			// 	} catch (e) {}
			// 	var jsonObj = {};
			// 	if (typeof FormData != "undefined" && requestParams instanceof FormData){
			// 		jsonObj = this.mergeObject(urlParams, this.parseFormData(requestParams));
			// 	}else {
			// 		jsonObj = this.mergeObject(urlParams, this.toStringValue(requestParams));
			// 	}
			// 	jsonObj = this.sortAsc(jsonObj);
			// 	for (var key in jsonObj) {
			// 		if (jsonObj[key] === null){
			// 			jsonObj[key] = "";
			// 		}else if (jsonObj[key] === undefined){
			// 			delete jsonObj[key]
			// 		}
			// 	}
			// 	paramEncode = JSON.stringify(jsonObj) + '{}';//这个{}表示：requestBody为空对象
			// }
			// try {
			// 	//这里decodeURIComponent(paramEncode) 解决key解码问题
			// 	//添加replace('\n','\\n') 解决前端输入换行时，整个加密串被转义成多行；与后端识别的\n字符串不一致；
			// 	paramEncode = decodeURIComponent(paramEncode).replace('\n','\\n');
			// }catch (e) {
			// }
			// return paramEncode;
	    },

		parseFormData:function(requestParams) {
	    		    	var obj = {};
			var et = requestParams.entries();
			var next = et.next();
			while(!next.done){
				//File 文件不加入请求fordata中
				if (!(next.value[1] instanceof File)){
					obj[next.value[0]] = next.value[1];
				}
				next = et.next();
			}
			return obj;
		},
		//将对象的数字值转为字符串
		toStringValue:function(obj) {
		if (obj instanceof Array) {
			var arr = [];
			for (var i = 0; i < obj.length; i++) {
				arr[i] = this.toStringValue(obj[i]);
			}
			return arr;
		} else if (typeof obj == 'object') {
			for (var p in obj) {
				obj[p] = this.toStringValue(obj[p]);
			}
		} else if (typeof obj == 'number') {
			obj = obj + '';
		} else if (typeof obj === 'boolean'){
			obj = obj.toString();
		}
		return obj;
		},
		/**
	     * json参数升序
	     * @param jsonObj 发送参数
	     */
	    sortAsc:function(jsonObj) {
	        var arr = new Array();
	        var num = 0;
	        for (var i in jsonObj) {
	            arr[num] = i;
	            num++;
	        }
	        var sortArr = arr.sort();
	        var sortObj = {};
	        for (var i in sortArr) {
	            sortObj[sortArr[i]] = jsonObj[sortArr[i]];
	        }
	        return sortObj;
	    },



	    /**
	     * @param url 请求的url
	     * @returns {{}} 将url中请求参数组装成json对象(url的?后面的参数)
	     */
	    parseQueryString:function(url) {
	        // var urlReg = /^[^\?]+\?([\w\W]+)$/,
	        //     paramReg = /([^&=]+)=([\w\W]*?)(&|$|#)/g,
	        //     urlArray = urlReg.exec(url),
	        //     result = {};
	        // if (urlArray && urlArray[1]) {
	        //     var paramString = urlArray[1], paramResult;
	        //     while ((paramResult = paramReg.exec(paramString)) != null) {
			// 		//解决参数带空格，被序列化时空格被转为+ 号问题，导致加密异常；统一处理
			// 		// result[paramResult[1]] = decodeURIComponent(paramResult[2].replace(/\+/g,' '));
	        //         result[paramResult[1]] = paramResult[2];
	        //     }
	        // }



            // url = decodeURIComponent(/\?/.test(url) && url.split('?')[1].replace(/\+/g,' '));
			url = /\?/.test(url) && url.split('?')[1].replace(/\+/g,' ')
            var searchs = /\&/.test(url) ? url.split('&') : [url];
            var result = {};
            for(var i=0;i<searchs.length;i++){
                if(/\=/.test(searchs[i])){
                    var item = searchs[i].split('=');
                    result[item[0]] = decodeURIComponent(item[1]);
                }
            }
	        return result;
	    },

	    /**
	     * @returns {*} 将两个对象合并成一个
	     */
	    mergeObject:function(target, source) {
			// if(null != objectTwo){
			// 	if (Object.keys(objectTwo).length > 0) {
		    //         for (var key in objectTwo) {
		    //             if (objectTwo.hasOwnProperty(key) === true) {
		    //                 objectOne[key] = objectTwo[key];
		    //             }
		    //         }
		    //     }
			// }
	        // return objectOne;
			for (var obj in source) {
				target[obj] = source[obj];
			}
			return target;
	    },

	    urlEncode:function(param, key, encode) {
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
		                paramStr += this.urlEncode(obj, k, encode);
		            }
		        }
	    	}

	        return paramStr;
		}

   };
   exports('signUtils', obj);
});
