//是否为微服务模式
const bMs = false;
//是否为开发模式
const bDev = (process.env.NODE_ENV == 'development');
//是否启用代理
let bAgent = false;
// try{if(navigator.userAgent)bAgent=true}catch(e){}

// #ifdef H5
bAgent = bDev;
// #endif

//配置项
export default {
	appName: '网评员管理系统',
	isForceLogin: true, //是否开启强制登录
	enableWater: true, //是否开启水印
	waterText: '福建亿榕信息', //水印内容,建议8位
	bMs: bMs,
	bDev: bDev,
	iGateway: {
		appcode: 'SGITGINTCSP', //应用编码
		comservercode: 'statics' //通用应用服务编码
	},
	ms_auth_api: bMs ? 'api-auth/' : '', //认证中心微服务
	ms_user_api: bMs ? 'api-user/' : '', //用户微服务
	ms_admin_api: bMs ? 'csp-admin/' : '', //admin微服务
	ms_engine_api: bMs ? 'api-engine/' : '', //流程引擎微服务
	ms_generator_api: bMs ? 'api-generator/' : '', //代码生成微服务
	ms_file_api: bMs ? 'api-file/' : '', //文件中心微服务
	ms_mobile_api: bMs ? 'api-mobile/' : '', //移动端微服务
	ms_app_api: bMs ? "review/" : "",
	clientId: 'webApp',
	clientSecret: 'b4b290b0e51eb068b7a7401f054db652',
	contextPath: '/',
	//baseURL:bAgent?'/api':'http://192.168.55.37:30010',//上下文
	//baseURL: bAgent ? '/api' : 'http://127.0.0.1:19027/review', //上下文192.168.15.208    192.168.15.114
	baseURL: bAgent ? '/api' : 'http://192.168.0.104:19302/', //上下文192.168.15.208    192.168.15.114
	//baseURL: bAgent ? '/api' : 'http://27.196.43.127:19302/', //上下文192.168.15.208    192.168.15.114
	wxAppid: '', //微信小程序appid
	taskType:[
	// 	{
	// 	domain:"weibo.com",
	// 	name:"微博",
	// 	domainCode:"weibo"
	// },
	// {
	// 	domain:"mp.weixin.qq.com",
	// 	name:"微信",
	// 	domainCode:"weixin"
	// },
	// {
	// 	domain:"163.com",
	// 	name:"网易",
	// 	domainCode:"wangyi"
	// },
	// {
	// 	domain:"weibo.cn",
	// 	name:"微博",
	// 	domainCode:"weibo"
	// },
	],

	// 编码表
	encodeTable: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
		'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o',
		'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
		'+', '/'
	],
	// 公钥前半段,对应sm2PublicKey(与isEnableBlur开关配套，isEnableBlur开启配置混淆秘钥，关闭配置明文私钥)
	pubKey: "DAEFGHHJHIILKKKJLQNLOOPQPPRTRRSTUTVUWYWYXUYaZYaYbhcaeceefjglihifklknllnkolpopoqorutstvu0wtxzyyy1cZdacbecefegfdfkghglhiigihiijljpki",
	// pubKey: "04EF46D28BDE3F34CCF5052191B378C0E63AAC216C59AFD6AA2BE5B8E8EBC3F9B",
	// 私钥前半段，对应sm2PrivateKeyB(与isEnableBlur开关配套，isEnableBlur开启配置混淆秘钥，关闭配置明文私钥)
	priKey: "GCHDFGJJKFIIJOKKLNPNNPOSPMTOUQVRWRUUYWZZaWYbZcaaeZcfdbefigglhjik",
	// priKey: "bb4fa3835d570abba3dfb663a614d855",
	isEnableBlur: true, // 是否启用秘钥混淆
	processKey: function(key) {
		var dest = new Array(key.length >> 1);
		for (var i = 0, s = 0; i < key.length;) {
			var resourceIndex = i >> 1;
			var x = resourceIndex;
			if (resourceIndex >= 0x30) x = resourceIndex % 2 == 1 ? (resourceIndex >> 1) + 1 : resourceIndex >> 1;

			var b1 = key.charAt(i++);
			var b2 = key.charAt(i++);
			var b1index;
			var b2index;
			for (var j = 0; j < this.encodeTable.length; j++) {
				var element = this.encodeTable[j];
				if (element == b1) b1index = j;
				if (element == b2) b2index = j;
			}

			var i1 = (((b1index - x) & 0xf)) << 4;
			var i2 = (b2index - x) & 0xf;

			dest[s++] = String.fromCharCode(i1 + i2);
		}
		return dest.join("");
	},
	isVideo(type) {
		var reg =
			/(avi|mp4|m2ts|mxf|mts|mov|3gp|divx|mpg|mpeg|ts|dat|vob|rmvb|rm|mkv|wmv|avi\+wav|gxf|m4v|f4v|flv|asf)$/;
		var bool = reg.test(type);
		// if (bool) {
		// 	this.taskForm.uploadType.push('video');
		// }
		return reg.test(type);
	},
	isAudio(type) {
		var reg = /(wav|mp3|wma|ac3|aac|dts|mid|midi|ogg|ape|flac|m4a|s48|dff)$/;
		var bool = reg.test(type);
		// if (bool) {
		// 	this.taskForm.uploadType.push('audio');
		// }
		return reg.test(type);
	},
	isPicture(type) {
		var reg =
			/(png|jpg|gif|bmp|dib|jpeg|jpe|jfif|tif|tiff|tga|ico|nef|nrw|cr2|crw|pef|ptx|arw|srf|sr2|orf|dcs|kdc|raw|rw2|dng|ai|emf|eps|pbm|pct|pcx|psd|sct|svg|svgz|wmf|dcr|raf|x3f|dcm|dpx|ps|ps2|ps3|psb|mat|mrw|pcd|pcds|pict|mef)$/;
		var bool = reg.test(type);
		// if (bool) {
		// 	this.taskForm.uploadType.push('picture');
		// }
		return reg.test(type);
	},
	isDocument(type) {
		var reg = /(txt|dps|et|wps|xls|xlsx|csv|ppt|pptx|doc|docx|rtf|pdf)$/;
		var bool = reg.test(type);
		// if (bool) {
		// 	this.taskForm.uploadType.push('document');
		// }
		return reg.test(type);
	},
}
