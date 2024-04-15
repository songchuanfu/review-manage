
const sign = require("@/common/js/sign.js");
//扩展工具类
const install = (Vue, vm) => {
	
	//根据分隔符，获取参数值，例如id=1&name=a,键值默认以=分割{id:1,name:a}
	const getParamsFromStr = (str,sSplit) =>{
		if(vm.$u.test.isEmpty(str))return [];
		sSplit = sSplit || '&';
		let arr_orgin = str.split(sSplit);
		let jo = {};
		if(arr_orgin){
			for(let i=0;i<arr_orgin.length;i++){
				let arr_0 = arr_orgin[i].split('=');
				if(arr_0&&arr_0.length>1){
					jo[arr_0[0]] = arr_0[1];
				}
			}
		}
		return jo;
	}
	
	//json对象转字符串
	const Obj2Str = (o) => {
		return JSON.stringify(o);
		/**
		if (o == undefined) { return null; };
		var r = [];
		if (typeof o == "string") return "\"" + o.replace(/([\"\\])/g, "\\$1").replace(/(\n)/g, "\\n").replace(/(\r)/g, "\\r").replace(/(\t)/g, "\\t") + "\"";
		if (typeof o == "object") {
			if (!o.sort) {
				for (var i in o)
					r.push("\"" + i + "\":" + Obj2Str(o[i]));
				if (!!document.all && !/^\n?function\s*toString\(\)\s*\{\n?\s*\[native code\]\n?\s*\}\n?\s*$/.test(o.toString)) {
					r.push("toString:" + o.toString.toString());
				};
				r = "{" + r.join() + "}";
			} else {
				for (var i = 0; i < o.length; i++)
					r.push(Obj2Str(o[i]));
				r = "[" + r.join() + "]";
			};
			return r;
		};
		return o.toString().replace(/\"\:/g, '":""');
		**/
	}
	
	//将字符串转为JSON对象
	const parseJSON = ( data ) =>{
		try{
			let __TEMP_json; eval('__TEMP_json='+data); return __TEMP_json; 
		}catch(e){};
	}
	
	//判断是否为空
	const isNullOrEmpty = (obj) =>{
		if (null == obj || undefined == obj || obj.length == 0) {
			return true;
		} else {
			return false;
		}
	}
	
	//是否不为空（true否，false是
	const isNotNullOrEmpty = (obj) =>{
		return !vm.$u.isNullOrEmpty(obj);
	}
	
	//替代默认值（当value的类型为undefined时，返回def）
	const def = (val,def) =>{
		if (typeof(def)=='undefined') { def=''; } if (typeof(val)=='undefined') { return def; }
		var sVal; try{ sVal=val.toString(); }catch(e){};
		if (typeof(def)=='boolean'){
			if (/(^true$)|(^yes$)|(^1$)|(^-1$)/i.test(sVal)) { return true; }
			if (/(^false$)|(^no$)|(^0$)/i.test(sVal)) { return false; }
			return def;
		};
		if (typeof(def)=='number'){
			if (typeof(sVal)=='string') sVal=sVal.replace(/[A-Za-z]/g,'');
			if (/(^(\+|\-)?\d+$)/i.test(sVal)) { return parseInt(sVal); }
			if (/(^(\+|\-)?\d+\.\d+$)/i.test(sVal)) { return parseFloat(sVal); }
			return def;
		};
		if (typeof(val)=='number') return val.toString();
		return val || def;
	}
	
	//格式化日期 format('yyyy-MM-dd hh:mm:ss:SS 星期w 第q季度')
	const dateFormat = (format, date) =>{
		if (!date) {
			date = new Date();
		} else if (typeof (date) == 'string') {
			date = new Date(date);
		}
		var Week = ['日', '一', '二', '三', '四', '五', '六'];
		var o = {
			'y+': date.getYear(), //year
			'M+': date.getMonth() + 1, //month 
			'd+': date.getDate(), //day 
			'h+': date.getHours(), //hour 
			'H+': date.getHours(), //hour
			'm+': date.getMinutes(), //minute 
			's+': date.getSeconds(), //second 
			'q+': Math.floor((date.getMonth() + 3) / 3), //quarter 
			'S': date.getMilliseconds(), //millisecond 
			'w': Week[date.getDay()]
		}
		if (/(y+)/.test(format)) {
			format = format.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length));
		}
		for (var k in o) {
			if (new RegExp('(' + k + ')').test(format)) {
				format = format.replace(RegExp.$1, RegExp.$1.length == 1 ? o[k] : ('00' + o[k]).substr(('' + o[k]).length));
			}
		}
		return format;
	}
	
	// 计算总页数
	const getTotalPageCount = (totalnum, limit) => {
		return totalnum > 0 ? ((totalnum < limit) ? 1 : ((totalnum % limit) ? (parseInt(totalnum / limit) + 1) :
			(totalnum /
				limit))) : 0;
	}
	
	// 截取字符串作为头像
	const stringIntercept = (txt,len=1,type="end") => {
		let str = ''
		str = txt.length > 1 ? txt.substring(type=='end'?txt.length - len:0, type=='end'?txt.length:len) : txt;
		return str
	}
	
	const str62keys = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	/**
	 * 10进制值转换为62进制
	 * @param {String} int10 10进制值
	 * @return {String} 62进制值
	 */
	const int10to62 = (int10) => {
		var s62 = '';
		var r = 0;
		while (int10 != 0) {
			r = int10 % 62;
			s62 = str62keys.charAt(r) + s62;
			int10 = Math.floor(int10 / 62);
		}
		return s62;
	}
	
	/**
	 * 62进制值转换为10进制
	 * @param {String} str62 62进制值
	 * @return {String} 10进制值
	 */
	const str62to10 = (str62) => {
		var i10 = 0;
		for (var i = 0; i < str62.length; i++) {
			var n = str62.length - i - 1;
			var s = str62.substr(i, 1); // str62[i]; 字符串用数组方式获取，IE下不支持为“undefined”
			i10 += parseInt(str62keys.indexOf(s)) * Math.pow(62, n);
		}
		return i10;
	}
	
	/**
	 * id转换为mid
	 * @param {String} id 微博id，如 "201110410216293360"
	 * @return {String} 微博mid，如 "wr4mOFqpbO"
	 */
	const id2mid = (id) => {
		if (typeof(id) != 'string') {
			return false; // id数值较大，必须为字符串！
		}
		var mid = '';
		for (var i = id.length - 7; i > -7; i = i - 7) //从最后往前以7字节为一组读取mid
		{
			var offset1 = i < 0 ? 0 : i;
			var offset2 = i + 7;
			var num = id.substring(offset1, offset2);
			num = int10to62(num);
			mid = num + mid;
		}
		return mid;
	}
	
	/**
	 * mid转换为id
	 * @param {String} mid 微博mid，如 "wr4mOFqpbO"
	 * @return {String} 微博id，如 "201110410216293360"
	 */
	
	const mid2id = (mid) => {
		var id = '';
		for (var i = mid.length - 4; i > -4; i = i - 4) //从最后往前以4字节为一组读取mid字符
		{
			var offset1 = i < 0 ? 0 : i;
			var len = i < 0 ? parseInt(mid.length % 4) : 4;
			var str = mid.substr(offset1, len);
			str = str62to10(str).toString();
			if (offset1 > 0) //若不是第一组，则不足7位补0
			{
				while (str.length < 7) {
					str = '0' + str;
				}
			}
			id = str + id;
		}
		return id;
	}
	
	const weiboId2Mblogid = (url) =>{
		let i = 0;
		// https://weibo.com/1062623637/LeElGgdjW?pagetype=hot
		// https://m.weibo.cn/5878659096/4735305447376749
		// https://share.api.weibo.cn/share/281571769.html?weibo_id=4734922712942418&source=weibolite
		let p = "";
		if (url.indexOf("weibolite") == -1) {
			i = url.lastIndexOf("\/");
			console.log(i)
			p = url.substring(i + 1, url.length);
			if (p.indexOf("?") > -1 || p.indexOf("#") > -1) {
				let cidx = p.lastIndexOf("?") > -1 ? p.lastIndexOf("?") : p.lastIndexOf("#");
				p = p.substring(0, cidx);
				// 将id转换为小写，转换后不相等则为mid
			}
		} else {
			// 微博极速版获取id
			let jo = vm.$u.getParamsFromStr(url.substring(url.lastIndexOf("?") + 1, url.length), "&");
			p = jo.weibo_id;
		}
		//截取最后一个/后的值
		if (p == p.toLocaleLowerCase()) {
			p = vm.$u.id2mid(p);
		}
		return p;
	}
	/**
	 * 获取微博链接中的id
	 * */
	const getWeiBoURLId = (url)=> {
		let i = 0;
		// https://weibo.com/1062623637/LeElGgdjW?pagetype=hot
		// https://m.weibo.cn/5878659096/4735305447376749
		// https://share.api.weibo.cn/share/281571769.html?weibo_id=4734922712942418&source=weibolite
		let p = "";
		if (url.indexOf("weibolite") == -1) {
			i = url.lastIndexOf("\/");
			console.log(i)
			p = url.substring(i + 1, url.length);
			if (p.indexOf("?") > -1 || p.indexOf("#") > -1) {
				let cidx = p.lastIndexOf("?") > -1 ? p.lastIndexOf("?") : p.lastIndexOf("#");
				p = p.substring(0, cidx);
				// 将id转换为小写，转换后不相等则为mid
				if (p != p.toLocaleLowerCase()) {
					p = vm.$u.mid2id(p);
				}
			}
		} else {
			// 微博极速版获取id
			let jo = vm.$u.getParamsFromStr(url.substring(url.lastIndexOf("?") + 1, url.length), "&");
			p = jo.weibo_id;
		}
		//截取最后一个/后的值
		return p;
	}
	
	const uploadModuleParams = (moduleType)=>{
		let params = {
			action:"",
			uploadHeader:{}
		};
		params.action = `${vm.$setting.baseURL}/taskFile/upload?fileBizName=${moduleType}&access_token=${vm.vuex_token.access_token}`;
		let headers = sign.getSignHeadersByToken(vm.vuex_token, {
			url: params.action,
			data: {},
			responseType: "blob",
			header: {
				"Contnet-Type": 'multipart/form-data'
			}
		});
		for (var i = 0; i < headers.length; i++) {
			params.uploadHeader[headers[i].name] = headers[i].value;
		}
		params.uploadHeader.Authorization = 'Bearer ' + vm.vuex_token.access_token;
		return params;
		// this.action =`${this.$setting.baseURL}/taskFile/upload?fileBizName=makeFile&access_token=${this.vuex_token.access_token}`;
		
	}
	
	const previewImage = (imagesArr,idx)=>{
		uni.previewImage({
			urls: imagesArr,
			current: idx,
			fail: (err) => {
				console.log(err)
			}
		})
	}
	
	
	const isPermissShow =(str)=>{
		// 按钮权限控制
		// let userInfo = JSON.parse(JSON.stringify(store.state.vuex_user)); 
		let userInfo = vm.vuex_user;
		if (!userInfo.permissions) {
			return false
		}
		// console.log(userInfo.permissions)
		// console.log(userInfo.permissions.indexOf(str))
		// console.log(str)
		return userInfo.permissions.indexOf(str) == -1 ? false : true;
	}
	
	const openURLOROpenApp = (url)=>{
		// 打开网页或唤醒app
		// https://m.weibo.cn/6456594777/4735367460686491
		let schemeURL = "";
		let i = url.lastIndexOf("\/");
		let questionIdx = url.indexOf("?");
		let articleId = url.substring(i + 1, questionIdx > -1 ? questionIdx : url.length);
		if (url.indexOf("weibo") > -1) {
			schemeURL = "sinaweibo://detail?mblogid=" + weiboId2Mblogid(url)
		} else if (url.indexOf("weixin") > -1) {
			schemeURL = ""
		} else if (url.indexOf("163.com") > -1) {
			schemeURL = "newsapp://doc/" + url.substring(i + 1, url.indexOf("html") - 1);
		} else if (url.indexOf("toutiao") > -1) {
			// 仅支持PC端复制的链接，app复制的链接不知道长短链接转换方法无法跳转
			// schemeURL ="snssdk141://detail?groupid=7064486269967090208"
			let u = url.split("/?");
			i = u[0].lastIndexOf("\/");
			articleId = u[0].substring(i + 1, u[0].length);
			console.log(u)
			schemeURL = `snssdk141://detail?groupid=${articleId}`
		} else if (url.indexOf("douyin") > -1) {
			// snssdk1128://aweme/detail/6850749343767596296
			schemeURL = ""
		} else if (url.indexOf("kwai") > -1) {
			// kwai://work/5221923782104138503
			schemeURL = ""
		} else if (url.indexOf("app.people.cn") > -1) {
			// peopleplus://firstTest?articleId=4638982066324480&type=common&sysCode=article&mw_cp_sysCode=article&mw_cp_type=common&mw_cp_articleId=4638982066324480
			// let articleId = url.substring(i + 1,url.length);
			// "newsapp://doc/"+url.substring(i + 1,url.indexOf("html")-1);
			schemeURL =
				`peopleplus://firstTest?articleId=${articleId}&type=common&sysCode=article&mw_cp_sysCode=article&mw_cp_type=common&mw_cp_articleId=${articleId}`
		} else if (url.indexOf("ifeng.com") > -1) {
			// let articleId = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
			schemeURL = `comifengnewsclient://call?type=doc&id=https://nine.ifeng.com/GetNewsDocs?aid=${articleId}`
		} else if (url.indexOf("sohu.com") > -1) {
			// https://3g.k.sohu.com/h5apps/t/feed?snstype=1&action=903&uid=930110937-6713701847661983275-U&commentId=null
			let serialId = url.substring(i + 2, questionIdx > -1 ? questionIdx : url.length);
			schemeURL = `sohunews://pr/news://newsId=${serialId}`;
		} else if (url.indexOf("qq.com") > -1) {
			// qqnews://article_9527?nm=TWF2022031400290605&chlid=news_news_top&articletype=0&startextras={"path":"a","shareinfo":"a|normal_top_fixed_bar|normal|J|"}&from=unknown&pagetype=unknown&extinfo=
			console.log(questionIdx)
			// let nm = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
			schemeURL = `qqnews://article_9527?nm=${articleId.replace(".html","")}`;
		} else if (url.indexOf("yidianzixun.com") > -1) {
			console.log(questionIdx)
			// let nm = url.substring(i + 1,questionIdx>-1?questionIdx:url.length);
			let pramsArr = url.split("?");
			i = pramsArr[0].lastIndexOf("\/");
			articleId = pramsArr[0].substring(i + 1, pramsArr[0].length);
			schemeURL =
				`yidian://deeplink?deep_data={"deep_message":{"action_method":"CLICK_DOC","docid":${articleId},"source_appid":"yidian"}}`;
		} else if (url.indexOf("tieba.baidu") > -1) {
			schemeURL = `com.baidu.tieba://`
			// com.baidu.tieba://unidispatch/pb?obj_locate=pb_footer_client_down&obj_source=wise&obj_name=pb&obj_param2=safari&has_token=1&bdid=D6A628266EF43B1A31F5E50DC6503876&qd=scheme&refer=pb&extdata=%7B%7D&fr=bpush&tid=7773842297
		} else if (url.indexOf("bbs.tianya.cn") > -1) {
			let categoryId = "";
			let noteId = "";
			if(url.indexOf("?")>-1){
				let obj = getParamsFromStr(url.substring(url.lastIndexOf("?") + 1, url.length), "&");
				categoryId = obj.item;
				noteId = obj.id;
			}else{
				let pramsArr = url.split("-");
				categoryId = pramsArr[1];
				noteId = pramsArr[2];
			}
			schemeURL = `tianyaqing://noteDetail?categoryId=${categoryId}&noteId=${noteId}`
			//tianyaqing://noteDetail?categoryId=funinfo&noteId=7940744
		}
		console.log(schemeURL)
		// #ifdef APP-PLUS
		plus.runtime.openURL(schemeURL, (err) => {
			console.log(err)
			// plus.runtime.openURL(url)
			uni.navigateTo({
			    url: '/pages/setting/webViewLink/webViewLink?link='+url,
				fail(err) {
					console.log(err)
				}
			});
		})
		// #endif
		// #ifdef H5
		// alert(schemeURL)
		window.location.href = schemeURL;
		// #endif
	}
	
	let util = {
		getParamsFromStr,
		Obj2Str,
		parseJSON,
		isNullOrEmpty,
		isNotNullOrEmpty,
		def,
		dateFormat,
		getTotalPageCount,
		stringIntercept,
		mid2id,
		id2mid,
		weiboId2Mblogid,
		getWeiBoURLId,
		uploadModuleParams,
		previewImage,
		isPermissShow,
		openURLOROpenApp
	};
  

  Object.assign(Vue.prototype.$u, util);
} 

export default {
 	install
}