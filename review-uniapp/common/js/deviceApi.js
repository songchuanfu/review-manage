// 调用设备通用接口

let type = 'app' // 全局控制
let isIgw = typeof mam === 'object' // 是否i国网

// 兼容H5端操作剪切板
import uniCopy from '@/js_sdk/xb-copy/uni-copy.js'
// let mam = {
// 	navigator: navigator
// }
var ua = ""
var u = null
try {
	u = navigator.userAgent;
	ua = u.toLowerCase();
} catch (e) {
	//TODO handle the exception
}

// 相机，水印，二维码，网关接入，消息推送，本地文件，定位，文件上传，网络状态，设备信息，文件下载，
const install = (Vue, vm) => {

	/**
	 * 获取登录的账号以及token信息
	 * @returns {Object} res
	 * @returns 
	 * 	 res.nameCode:统一框架(ISC)登录名
		 res.areaId:区域编号
		 res.userId: 用户编号
		 res.name:登录用户姓名 
		 res.baseOrgId:用户所属基准组织结构
		 res.baseOrgName:用户所属组织机构名称
	 */
	function getUserInfo(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				mam.navigator.loadconfig.getUserInfo((res) => {
					resolve(res)
				});
			}
		})
	}

	/**
	 * 相机camera（原生接口）
	 * i国网
	 * quality  存储图像的质量，范围是[0,100]。（数字类型）
	 * 
	 * h5
	filename: (String 类型 )拍照或摄像文件保存的路径,可设置具体文件名（如"_doc/camera/a.jpg"）；也可只设置路径，以"/"结尾则表明是路径（如"_doc/camera/"）。如未设置文件名称或设置的文件名冲突则文件名由程序程序自动生成。
	format: (String 类型 )拍照或摄像的文件格式,可通过Camera对象的supportedImageFormats或supportedVideoFormats获取，如果设置的参数无效则使用系统默认值。
	index: (String 类型 )拍照或摄像默认使用的摄像头, 拍照或摄像界面默认使用的摄像头编号，1表示主摄像头，2表示辅摄像头。
	videoMaximumDuration: (Number 类型 )视频长度,单位为秒（s），小于等于0表示不限定视频长度。 默认值为0（不限定视频长度）。 注意：仅在调用拍摄视频（startVideoCapture）时有效。
	iOS - ALL (支持)
	optimize: (Boolean 类型 )是否优化图片,自动调整图片的方向，在部分设备上可能出现图片方向不正确的问题，此参数将配置是否自动调整图片方向。 可取值： true - 自动调整图片方向； false - 不调整。 默认值为true。 注意：自动调整图片方向将消耗部分系统资源，可能会导致拍照后回调触发时机延迟，将此值设置为false则可避免延迟问题。
	平台支持
	Android - ALL (支持)
	iOS - ALL (不支持) :
	resolution: (String 类型 )拍照或摄像使用的分辨率,可通过Camera对象的supportedImageResolutions或supportedVideoResolutions获取，如果设置的参数无效则使用系统默认值。
	平台支持
	Android - 2.2+ (不支持) :
	iOS - 4.3+ (支持) :
	设置摄像的分辨率，分辨率越高越清晰，文件也越大。
	popover: (PopPosition 类型 )拍照或摄像界面弹出指示区域,对于大屏幕设备如iPad，拍照或摄像界面为弹出窗口，此时可通过此参数设置弹出窗口位置，其为JSON对象，格式如{top:"10px",left:"10px",width:"200px",height:"200px"}，默认弹出位置为屏幕居中。
	平台支持
	Android - ALL (不支持) :
	iOS - 5.0+ (支持) :
	仅iPad设备支持此属性，iPhone/iTouch上忽略此属性值
	 */
	function takePhoto(obj = {}) {
		return new Promise((resolve, reject) => {
			if (isIgw) {
				let query = {}
				query.quality = obj.quality || 40
				query.destinationType = obj.destinationType || navigator.camera.DestinationType.FILE_URL
				query.sourceType = obj.sourceType || navigator.camera.PictureSourceType.CAMERA
				mam.navigator.camera.getPicture((res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					},
					query
				)
				return
			}
			obj.type = obj.type ? obj.type : type
			if (obj.type === 'h5') {
				if (obj.multiple) { // 相册选择
					let query = {
						animation: obj.animation || true,
						maximum: obj.maximum || 9,
						multiple: true
					}
					plus.gallery.pick((res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					}, query);
				} else {
					let cmr = plus.camera.getCamera();
					let query = {}
					obj.index ? query.index = obj.index : null
					obj.filename ? query.filename = obj.filename : null
					obj.format ? query.format = obj.format : query.format = cmr.supportedImageFormats[0]
					obj.videoMaximumDuration ? query.videoMaximumDuration = obj.videoMaximumDuration : null
					obj.optimize ? query.optimize = obj.optimize : null
					obj.resolution ? query.resolution = obj.resolution : query.resolution = cmr.supportedImageResolutions[0]
					obj.popover ? query.popover = obj.popover : null

					cmr.captureImage((path) => {
							//返回图片或视频文件的路径。
							resolve(path)
						},
						(error) => {
							reject(error)
						},
						query
					);
				}
			} else { // app
				uni.chooseImage({
					count: obj.count || 9, //默认9
					sizeType: obj.sizeType || ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
					sourceType: obj.sourceType || ['camera', 'album'], //从相册选择
					success: function(res) {
						resolve(res.tempFilePaths)
					}
				});
			}
		})
	}

	/**
	 * 增加水印
	 * i国网
	 * content 水印文字
	 */
	function addWatermark(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				let content = obj.content || '这是水印'
				navigator.watermark.add((res) => {
					resolve(res)
				}, (err) => {
					reject(err)
				}, content);
				return
			}
			if (obj.type === 'h5') {
				let {
					str,
					fontColor,
					fontSize,
					rowNum,
					columnNum,
					elClass
				} = obj
				var cpyName = str || '测试水印';
				let bWidth = document.body.clientWidth
				if (str && str.length > 16) {
					cpyName = str.substring(0, 16);
				}
				var can = document.createElement('canvas');
				var report = document.querySelector(elClass || '.content');
				report.appendChild(can);
				can.width = rowNum ? (bWidth / rowNum) : 125;
				can.height = 100;
				can.style.display = 'none';
				can.style.zIndex = '999'

				var cans = can.getContext('2d');
				cans.rotate(-25 * Math.PI / 180);
				cans.font = (fontSize || '15px') + " Microsoft";
				cans.fillStyle = fontColor || 'rgba(0,0,0,.2)';
				cans.textAlign = 'center';
				cans.textBaseline = 'Middle';
				if (cans.measureText(cpyName).width > 180) {
					var size = 180 / cpyName.length
					console.log(size)
					cans.font = '800 ' + size + 'px ' + ' Microsoft JhengHei'
				}
				cans.fillText(cpyName, 30, 60);
				report.style.backgroundImage = "url(" + can.toDataURL("image/png") + ")";
			} else {

			}
		})
	}

	/**
	 * 删除水印
	 */
	function removeWatermark(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				navigator.watermark.remove((res) => {
					resolve(res)
				}, (err) => {
					reject(err)
				});
				return
			}
			if (obj.type === 'h5') {
				var report = document.querySelector(obj.elClass || '.content');
				report.style.backgroundImage = null
			} else {

			}
		})
	}

	/**
	 * 二维码扫描
	 * H5
	id: ( String ) 必选 扫码识别控件的标识
	可用于通过plus.barcode.getBarcodeById()方法查找已经创建的扫码识别控件对象。

	filters: ( Array[ Number ] ) 可选 条码类型过滤器
	条码类型常量数组，默认情况支持QR、EAN13、EAN8类型。 通过此参数可设置扫码识别支持的条码类型（注意：设置支持的条码类型越多，扫描识别速度可能将会降低）。

	styles: ( BarcodeStyles ) 可选 扫码识别控件样式
	用于设置扫码控件在页面中显示的样式，如扫码框、扫码条的颜色等。
	 */
	function executeGoToScanPager(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				mam.navigator.forward.goToScanTwoDiemCode((res) => {
					resolve(res)
				}, (err) => {
					reject(err)
				});
				return
			}
			if (obj.type === 'h5') {
				let barcode = null;
				let id = obj.id || 'barcode'
				let filters = obj.filters || [plus.barcode.QR, plus.barcode.CODE39, plus.barcode.CODE128]
				let styles = obj.styles || {
					// background: (String 类型 )条码识别控件背景颜色
					// 颜色值支持(参考CSS颜色规范)：颜色名称(参考CSS Color Names)/十六进制值/rgb值，默认值为红色。
					// frameColor: (String 类型 )扫码框颜色
					// 颜色值支持(参考CSS颜色规范)：颜色名称(参考CSS Color Names)/十六进制值/rgb值/rgba值，默认值为红色。
					// scanbarColor: (String 类型 )扫码条颜色
					// 颜色值支持(参考CSS颜色规范)：颜色名称(参考CSS Color Names)/十六进制值/rgb值/rgba值，默认值为红色。
					top: '0',
					left: '0',
					width: '100%',
					height: '100%',
					position: 'static',
					frameColor: '#7CFC00',
					scanbarColor: '#7CFC00'
				}
				// 创建扫码控件
				barcode = plus.barcode.create(id, filters, styles);
				barcode.onmarked = function(type, code, file) {
					// barcode.cancel()
					barcode.close()
					resolve({
						type,
						code,
						file
					})
					// barcode.cancel()
				};
				barcode.onerror = function(err) {
					// barcode.cancel()
					barcode.close()
					reject(err)
				}
				plus.webview.currentWebview().append(barcode);
				barcode.start();
			} else {
				setTimeout(() => {
					uni.scanCode({
						onlyFromCamera: true,
						scanType: ['qrCode'],
						success: function(res) {
							resolve(res)
						},
						fail: function(err) {
							reject(err)
						}
					});
				}, 1)
			}
		})
	}

	/**
	 * 网关接入
	 * 插件：obj.id
	 * 应用编码：obj.appCode 
	 * 服务编码：obj.appServerCode 
	 * 参数：obj.params
	 */

	function execute(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				obj.appCode ? null : obj.appCode = 'NEPLATNODE',
					obj.appServerCode ? null : obj.appServerCode = 'getNode'
				if (obj.id == "getJSON") {
					mam.navigator.ajax.getJSON(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "postJSON") {
					mam.navigator.ajax.postJSON(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "get") {
					mam.navigator.ajax.get(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "post") {
					mam.navigator.ajax.post(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "getJSON2") {
					mam.navigator.ajax.getJSONISCP(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "postJSON2") {
					mam.navigator.ajax.postJSONISCP(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "get2") {
					mam.navigator.ajax.getISCP(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				} else if (obj.id == "post2") {
					mam.navigator.ajax.postISCP(obj.appCode, obj.params, obj.appServerCode, (res) => {
						resolve(res)
					}, (err) => {
						reject(err)
					});
				}
			}
		})
	}

	/**
	 * 消息推送 (未调通)
	 * h5
	send_type
	TYPE_SMS: 简单短信类型常量 1
	TYPE_MMS: 彩信类型常量 2
	TYPE_EMAIL: 邮件类型常量 3

	msg 消息对象
	to: 收件人信息
	cc: 抄送人信息
	bcc: 暗送人信息
	from: 发件人信息
	subject: 发送消息主题
	body: 发送消息内容
	bodyType: 发送消息内容类型
	silent: 是否采用静默方式发送消息
	 */
	function getMessage(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				// appType:  应用程序类型
				//     {0： 公众用户，
				//      1： 内部用户，
				//      2:  特定用户};
				// getMsgCallback： 获取消息内容后的回调函数，参数是MSG结构。
				//    MSG{
				//      消息头： messageHeader;
				//      消息正文:  messageBody;
				// 消息链接: URI
				// }
				let appType = obj.appType || 0
				mam.navigator.loadconfig.messageInfo(appType, (res) => {
					resolve(res)
				});
				return
			}
			if (obj.type === 'h5') {
				let send_type = obj.send_type || plus.messaging.TYPE_SMS
				// 发送短信
				// to array phone
				// body  message
				let msg = plus.messaging.createMessage(send_type);
				msg.to = obj.to || ['test@163.com', 'test@173.com'];
				msg.body = obj.body || 'This is Pandora example test message';

				obj.cc ? msg.cc = ['test@163.com', 'test@173.com'] : null;
				obj.bcc ? msg.bcc = ['test@163.com', 'test@173.com'] : null;
				obj.subject ? msg.subject = '测试邮件' : null;
				plus.messaging.sendMessage(msg, (res) => {
						resolve(res)
					},
					(err) => {
						reject(err)
					});
			} else {

			}
		})
	}

	// 打开本地文件(未调通)
	function operateFile(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				let type = LocalFileSystem.PERSISTENT;
				let size = obj.size || 5 * 1024 * 1024;
				window.requestFileSystem(type, size, successCallback, errorCallback)

				function successCallback(fs) {
					fs.root.getFile('createFile.txt', {}, function(fileEntry) {
						fileEntry.file(function(file) {
							let reader = new FileReader();
							reader.onloadend = function(e) {
								// let txtArea = document.getElementById('textarea');
								// txtArea.value = this.result;
								resolve(e)
							};
							reader.readAsText(file);
							alert('文件读取成功！')
						}, errorCallback);
					}, errorCallback);
				}

				function errorCallback(err) {
					resolve(err)
				}
				return
			}
			if (obj.type === 'h5') {
				plus.io.requestFileSystem(plus.io.PRIVATE_WWW, function(fs) {
					plus.io.resolveLocalFileSystemURL('/Library/Pandora/documents', (res) => {
						alert('success1')
					}, (err) => {
						alert('err')
					});
					// 可通过fs操作PRIVATE_WWW文件系统 
					resolve(fs)
				}, function(e) {
					reject(e.message);
				});
			} else {
				uni.chooseImage({
					success: (chooseImageRes) => {
						const tempFilePaths = chooseImageRes.tempFilePaths;
						uni.uploadFile({
							fileType: obj.fileType || 'audio',
							url: obj.url || 'https://www.example.com/upload', //仅为示例，非真实的接口地址
							filePath: tempFilePaths[0],
							name: obj.name || 'file',
							formData: {
								'user': 'test'
							},
							success: (uploadFileRes) => {
								resolve(uploadFileRes.data)
							}
						});
					}
				});
			}
		})
	}

	// 定位 
	function getLocation(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (isIgw) {
				// 获取当前位置
				let query = obj.query || 'bd0911'
				mam.navigator.gps.getLocation(function(res) {
					console.log(res)
					resolve(res)
				}, function(err) {
					alert(err)
				}, query); // 测试结果第三个参数必须是字符串 'gps','bd0911','gcj02'
				return
			}
			if (obj.type === 'h5') {
				// enableHighAccuracy: (Boolean 类型 )是否高精确度获取位置信息
				// 高精度获取表示需要使用更多的系统资源，默认值为false。

				// timeout: (Number 类型 )获取位置信息的超时时间
				// 单位为毫秒（ms），默认值为不超时。如果在指定的时间内没有获取到位置信息则触发错误回调函数。

				// maximumAge: (Number 类型 )获取位置信息的间隔时间
				// 单位为毫秒（ms），默认值为5000（即5秒）。调用plus.geolocation.watchPosition时为更新位置信息的间隔时间。 注意：在不同定位模块下支持范围值可能不同，如百度定位模块的间隔范围为大于等于1秒，如果设置的值小于最小值则使用最小值。

				// provider: (String 类型 )优先使用的定位模块
				// 可取以下供应者： "system"：表示系统定位模块，支持wgs84坐标系； "baidu"：表示百度定位模块，
				// 支持gcj02/bd09/bd09ll坐标系； "amap"：表示高德定位模块，支持gcj02坐标系。 
				// 默认值按以下优先顺序获取（amap>baidu>system），若指定的provider不存在或无效则返回错误回调。 
				// 注意：百度/高德定位模块需要配置百度/高德地图相关参数才能正常使用。
				let query = {}
				obj.enableHighAccuracy ? query.enableHighAccuracy = obj.enableHighAccuracy : null
				obj.timeout ? query.timeout = obj.timeout : null
				obj.maximumAge ? query.maximumAge : null
				obj.provider ? query.provider = obj.provider : null
				plus.geolocation.getCurrentPosition(function(res) {
					// coords: (Coordinates 类型 )地理坐标信息，包括经纬度、海拔、速度等信息
					// coordsType: (String 类型 )获取到地理坐标信息的坐标系类型
					// 可取以下坐标系类型： "wgs84"：表示WGS-84坐标系； "gcj02"：表示国测局经纬度坐标系； "bd09"：表示百度墨卡托坐标系，仅百度定位支持； "bd09ll"：表示百度经纬度坐标系，仅百度定位支持。

					// timestamp: (Number 类型 )获取到地理坐标的时间戳信息
					// 时间戳值为从1970年1月1日至今的毫秒数。

					// address: (Address 类型 )获取到地理位置对应的地址信息
					// 获取地址信息需要连接到服务器进行解析，所以会消耗更多的资源，如果不需要获取地址信息可通过设置PositionOptions参数的geocode属性值为false避免获取地址信息。 如果没有获取到地址信息则返回undefined。

					// 平台支持
					// Android - 2.3+ (支持) :
					// 使用系统定位模块无法获取位置信息。

					// iOS - 5.1+ (支持) :
					// 系统定位模块也支持获取位置信息。

					// addresses: (String 类型 )获取完整地址描述信息
					// 如果没有获取到地址信息则返回undefined。
					resolve(res)
				}, function(err) {
					reject(err)
				}, query);
			} else {
				uni.getLocation({
					type: obj.type || 'wgs84',
					success: function(res) {
						resolve(res)
					}
				});
			}
		})
	}

	/**
	 * 文件上传 (未调通)
	 * 
	 * 参数说明：
	 * 	successCallback		成功回调
	 * 	errorCallback		失败回调
	 * 	appCode				应用编码
	 * appServerCode		应用服务编码
	 * path				本地文件路径	字符串
	 * params				上传参数  key:value,
	 */
	function uploadFile(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.type = obj.type ? obj.type : type
			if (obj.type === 'h5') {
				plus.uploader.createUpload(obj.url, obj.options, (res) => {
					resolve(res)
				});
			} else {
				mam.navigator.appupload.appServerUpload((res) => {
					resolve(res)
				}, (err) => {
					reject(err)
				}, obj.appcode, obj.appservercode, obj.path, obj.params);
			}
		})
	}


	/**
	 * 设备信息/网络状态 (未调通)
	 */
	function getInfo(obj = {}) {
		return new Promise((resolve, reject) => {
			if (isIgw) {
				mam.navigator.devicemanage.getDevice((res) => {
					// 回调字段说明：
					// model	   设备型号
					// platform    设备系统类型（例如：IOS、Android）
					// version     设备系统版本（例如：9.2.1）
					// deviceID    设备唯一不变ID（或设备Mac地址）
					// portalType  门户类型（0 门户 1一点通）
					// interStatus 当前网络状态
					resolve(res)
				}, (err) => {
					reject(err)
				});
				return
			}
			obj.type = obj.type ? obj.type : type

			if (obj.type === 'h5') {
				let networkType = getNetworkType()
				plus.device.getInfo({
					success: (res) => {
						res.networkType = networkType
						resolve(res)
					}
				});

				function getNetworkType() {
					let types = {};
					types[plus.networkinfo.CONNECTION_UNKNOW] = "Unknown connection";
					types[plus.networkinfo.CONNECTION_NONE] = "None connection";
					types[plus.networkinfo.CONNECTION_ETHERNET] = "Ethernet connection";
					types[plus.networkinfo.CONNECTION_WIFI] = "WiFi connection";
					types[plus.networkinfo.CONNECTION_CELL2G] = "Cellular 2G connection";
					types[plus.networkinfo.CONNECTION_CELL3G] = "Cellular 3G connection";
					types[plus.networkinfo.CONNECTION_CELL4G] = "Cellular 4G connection";
					return types[plus.networkinfo.getCurrentType()];
				}
			} else {
				let sysInfo = uni.getSystemInfoSync()
				uni.getNetworkType({
					success: function(res) {
						sysInfo.networkType = res
						resolve(sysInfo)
					}
				});
			}
		})
	}

	/**
	 * 文件下载 (未调通)
	 * 
	 * h5
	 * method   支持http协议的“GET”、“POST”，默认为“GET”请求。
	 * data  仅在网络请求类型method设置为"POST"时有效，"GET"请求时忽略此数据。
	 */
	function downloadFile(obj = {}) {
		return new Promise((resolve, reject) => {
			if (isIgw) {
				mam.navigator.appfilemanage.fileDownload(fileDownloadCallback, appcode, '', '0', downloadUrl, saveUrl, filename,
					appname, '2097152', fileStatus);
				return
			}
			obj.type = obj.type ? obj.type : type
			if (obj.type === 'h5') {
				// method: (String 类型 )网络请求类型
				// 支持http协议的“GET”、“POST”，默认为“GET”请求。

				// data: (String 类型 )POST请求时提交的数据
				// 仅在网络请求类型method设置为"POST"时有效，"GET"请求时忽略此数据。

				// filename: (String 类型 )下载文件保存的路径
				// 保存文件路径仅支持以"_downloads/"、"_doc/"、"_documents/"开头的字符串。 文件路径以文件后缀名结尾（如"_doc/download/a.doc"）表明指定保存文件目录及名称，以“/”结尾则认为指定保存文件的目录（此时程序自动生成文件名）。 如果指定的文件已经存在，则自动在文件名后面加"(i)"，其中i为数字，如果文件名称后面已经是此格式，则数字i递增，如"download(1).doc"。 默认保存目录为（"_downloads"），并自动生成文件名称。

				// priority: (Number 类型 )下载任务的优先级
				// 数值类型，数值越大优先级越高，默认优先级值为0。

				// timeout: (Number 类型 )下载任务超时时间
				// 数值类型，单位为s(秒)，默认值为120s。 超时时间为服务器响应请求的时间（不是下载任务完成的总时间），如果设置为0则表示永远不超时。

				// retry: (Number 类型 )下载任务重试次数
				// 数值类型，默认为重试3次。

				// retryInterval: (Number 类型 )下载任务重试间隔时间
				// 数值类型，单位为s(秒)，默认值为30s。
				let url = obj.url ||
					'https://ss3.bdstatic.com/70cFv8Sh_Q1YnxGkpoWK1HF6hhy/it/u=3051877730,1684840355&fm=15&gp=0.jpg'
				let query = {}
				query.method = obj.method || 'GET'
				obj.data ? query.data = obj.data : null
				obj.filename ? query.filename = obj.filename : null
				obj.priority ? query.priority = obj.priority : null
				obj.timeout ? query.timeout = obj.timeout : null
				plus.downloader.createDownload(url, query, (download, status) => {
					// download : ( Download ) 必选 下载任务对象
					// status: ( Number ) 必选 下载结果状态码
					// HTTP传输协议状态码，如果未获取传输状态则其值则为0，如下载成功其值通常为200。
					if (status === 200) {
						resolve({
							download,
							status
						})
					}
				});

			} else {
				uni.downloadFile({
					url: 'https://ss3.bdstatic.com/70cFv8Sh_Q1YnxGkpoWK1HF6hhy/it/u=3051877730,1684840355&fm=15&gp=0.jpg', //仅为示例，并非真实的资源
					success: (res) => {
						if (res.statusCode === 200) {
							resolve(res)
						}
					}
				});

			}
		})
	}
	/**
	 * @description 拨打电话 
	 * @param {String} phoneNumber 需要拨打的电话号码 
	 * @return {Promise} code 0为调用成功 1为调用失败 Promise返回内容包含接口调用成功提示|调用失败提示
	 * */
	function phoneCall(phoneNumber = "") {
		return new Promise((resolve, reject) => {
			uni.makePhoneCall({
				phoneNumber: phoneNumber,
				success: (res) => {
					resolve({
						...res,
						code: 0
					})
				},
				fail: (err) => {
					reject({
						...err,
						code: 1
					})
				}
			})
		})
	}

	let androidWiFi = function() {
		var Context = plus.android.importClass("android.content.Context");
		var WifiManager = plus.android.importClass("android.net.wifi.WifiManager")
		var wifiManager = plus.android.runtimeMainActivity().getSystemService(Context.WIFI_SERVICE);
		var List = plus.android.importClass("java.util.List");
		var ArrayList = plus.android.importClass("java.util.ArrayList");
		var ScanResult = plus.android.importClass("android.net.wifi.ScanResult");
		var wifis = new ArrayList();
		wifis = wifiManager.getScanResults();
		// console.log(wifiManager.getScanResults())
		// console.log('运行Android上')
		return wifis
	}
	let iosWiFi = function() {
		var UIApplication = plus.ios.import("UIApplication");
		var NSURL = plus.ios.import("NSURL");
		var setting = NSURL.URLWithString("app-settings:");
		var application = UIApplication.sharedApplication();
		application.openURL(setting);
		plus.ios.deleteObject(setting);
		plus.ios.deleteObject(application);
	}
	/**
	 * @description Wi-Fi
	 * @param {String} type  android | ios  在h5端不支持  Wi-Fi操作
	 * */
	function getWiFi(obj = {}) {
		return new Promise((resolve, reject) => {
			if (ua) {
				if (/iphone|ipad|ipod/.test(ua)) {
					// ios端只能打开系统设置页面
					iosWiFi()
				} else if (/android/.test(ua)) {
					// 安卓端返回WiFi列表
					let wifis = androidWiFi()
					resolve(wifis);
				}
				return
			}

			switch (obj.type) {
				case 'android':
					// 安卓端返回WiFi列表
					let wifis = androidWiFi()
					resolve(wifis);
					break;
				case 'ios':
					// ios端只能打开系统设置页面
					iosWiFi()
					console.log('运行iOS上')
					break;
				default:
					console.log(obj.type)
					break;
			}

		})
	}

	/**
	 * @description 设置剪切板
	 * @param {type} 可选值 h5 | app  
	 * */
	function setClipboardData(obj = {}) {
		return new Promise((resolve, reject) => {
			if (obj.type === 'h5') {
				uniCopy({
					content: obj.content,
					success: (res) => {
						resolve({
							msg: res,
							code: 0
						});
					},
					error: (e) => {
						reject({
							msg: e,
							code: 1
						});
					}
				})
				return
			}
			uni.setClipboardData({
				data: obj.content,
				success: function() {
					resolve({
						msg: "success",
						code: 0
					});
				},
				fail: function() {
					reject({
						msg: "error",
						code: 1
					});
				}
			});
		})
	}
	/**
	 * @description 获取剪切板内容 | H端不支持读取剪切板内容
	 * */
	function getClipboardData(obj = {}) {
		return new Promise((resolve, reject) => {
			uni.getClipboardData({
				success: function(res) {
					resolve(res.data);
				},
				fail: function() {
					reject('error');
				}
			});
		})
	}

	/**
	 * @description 手机震动 
	 * 注意：
	 * iOS上只有长震动，没有短震动
	 * iOS上需要手机设置“打开响铃时震动”或“静音时震动”，否则无法震动
	 * @param {Number}  time  以毫秒为单位的设备震动时长，1000毫秒为1秒。（数字类型）iPhone的特异情况：time：忽略时长参数，震动时长为预先设定值。
	 * */
	function vibrate(obj = {}) {
		return new Promise((resolve, reject) => {
			obj.milliseconds = obj.milliseconds || 1000
			// console.log(obj.milliseconds)
			if (isIgw) {
				mam.navigator.notification.vibrate(obj.milliseconds);
				return
			}
			// #ifdef MP-ALIPAY 
			uni.vibrate({
				success: function() {
					resolve("success")
				},
				fail: function() {
					reject("error")
				}
			});
			// #endif
			if (obj.vibrateType === "long" || /iphone|ipad|ipod/.test(ua)) {
				// 长震动
				uni.vibrateLong({
					success: function() {
						resolve("success")
					},
					fail: function() {
						reject("error")
					}
				});
				return
			}
			if (obj.vibrateType === "short") {
				// 短震动
				uni.vibrateShort({
					success: function() {
						resolve("success")
					},
					fail: function() {
						reject("error")
					}
				});
				return
			}
		})
	}

	/**
	 * @description 用户主动截图.
	 * @param {Object}   page       当前页	
	 * @param {String}   fileName 	文件名 不需后缀名  					默认值:当前时间戳
	 * @param {String}   imgID    	原生图片ID							默认值：当前时间戳	
	 * @param {Boolean}  overwrite 	是否覆盖 							默认值：true
	 * @param {String}   format 	保存的格式	 						默认值：PNG
	 * @param {Number}   quality 	保存质量，1-100，1最低，100最高  	默认值：50	
	 * @param {Object}   clip  		指定截屏区域 						默认值：{top:’0px’,left:’0px’,width:’100%’,height:’100%’}	
	 * */
	function userCaptureScreen(obj = {}) {
		return new Promise((resolve, reject) => {
			let fileName = obj.fileName || Date.parse(new Date());
			let imgID = obj.imgID || String(Date.parse(new Date()));
			let overwrite = obj.overwrite || true;
			let format = obj.format || 'png';
			let quality = obj.quality || 50;
			let clip = obj.clip || {
				top: '0px',
				left: '0px',
				width: '100%',
				height: '100%'
			};
			var self = obj.page.$getAppWebview();
			var bitmap = new plus.nativeObj.Bitmap(imgID);
			//绘制截图
			self.draw(bitmap, function() {
				// 保存Bitmap图片
				bitmap.save('_doc/' + fileName + '.' + format, {
					overwrite: overwrite,
					format: format,
					quality: quality,
					clip: clip
				}, function(i) {
					//保存到系统相册
					plus.gallery.save(i.target, function(d) {
						//销毁Bitmap图片
						bitmap.clear();
						resolve({
							success: 'success',
							details: d
						})
					}, function(e) {
						//销毁Bitmap图片
						bitmap.clear();
						reject({
							error: '图片保存至相册失败',
							details: e
						})
					});
				}, function(e) {
					bitmap.clear();
					reject({
						error: '图片保存失败',
						details: e
					})
				});

			}, function(e) {
				reject({
					error: '截屏绘制失败',
					details: e
				})
			});
		})
	}

	/**
	 * @description 设置屏幕亮度	
	 * @param {Number}  obj.value 屏幕亮度值，范围 0~1，0 最暗，1 最亮
	 * @param {Promise}   返回结果为一个Promise
	 * */
	function setScreenBrightness(obj = {}) {
		return new Promise((resolve, reject) => {
			if (obj.type === "h5") {
				// 设置屏幕亮度
				plus.screen.setBrightness(obj.value);
				resolve('success');
				return
			}
			uni.setScreenBrightness({
				value: obj.value,
				success: function() {
					resolve('success');
				},
				fail: () => {
					reject("error")
				}
			});

		})
	}

	/**
	 * @description 设置是否保持常亮状态。仅在当前应用生效，离开应用后设置失效
	 * @param {String}   obj.type  可选值h5 || app
	 * @param {Boolean}  obj.isKeepScreenOn  true||false  屏幕是否常亮。仅在当前应用生效，离开应用后设置失效
	 * */
	function setKeepScreenOn(obj = {}) {
		return new Promise((resolve, reject) => {
			if (obj.type === "h5") {
				// 设置屏幕亮度
				plus.device.setWakelock(obj.isKeepScreenOn || false);
				resolve({
					errMsg: 'setKeepScreenOn:ok'
				});
				return
			}
			// 保持屏幕常亮
			uni.setKeepScreenOn({
				keepScreenOn: obj.isKeepScreenOn || false,
				success: () => {
					resolve({
						errMsg: 'setKeepScreenOn:ok'
					});
				}
			});
		})
	}

	/**
	 * @description 获取屏幕亮度。
	 * @param {String}  obj.type  可选值h5 || app
	 * */
	function getScreenBrightness(obj = {}) {
		return new Promise((resolve, reject) => {
			if (obj.type === "h5") {
				// 设置屏幕亮度
				let val = plus.screen.getBrightness();
				resolve({
					value: val,
					errMsg: 'getScreenBrightness:ok'
				});
				return
			}
			uni.getScreenBrightness({
				success: function(res) {
					resolve(res);
				},
				fail: () => {
					reject('error')
				}
			});

		})
	}

	/**
	 * @description 蓝牙，提供蓝牙开启关闭、蓝牙设备发现、蓝牙列表方法调用。
	 * @param {String}  obj.type  可选值h5 || app
	 * */
	// function openBluetoothAdapter() {
	// 	uni.openBluetoothAdapter({
	// 		success(res) {
	// 			console.log(res)
	// 		}
	// 	})
	// }

	/**
	 * @description 文件存储，提供本地文件存储
	 * @param {String}  obj.type  可选值h5 || app
	 * */

	/**
	 * @description 通讯录，提供通讯录调用功能，提取通讯录联系人
	 * @param {String}  obj.type  可选值h5 || app
	 * @param {Number}	obj.size  I国网下获取联系人需要传入size
	 * */
	function getAddressBook(obj = {}) {
		return new Promise((resolve, reject) => {
			if (isIgw) {
				mam.navigator.openSwitch.addExtra(function(res) {
					resolve(res)
				}, function(err) {
					reject(err);
				}, obj.size || 10);
				return
			}
			plus.contacts.getAddressBook(plus.contacts.ADDRESSBOOK_PHONE, function(addressbook) {
				// resolve(addressbook);
				addressbook.find(["displayName", "phoneNumbers"], function(contacts) {
					resolve(contacts)
				}, function(err) {
					reject(err);
				}, {
					multiple: true
				});
			}, function(e) {
				reject(e);
			});
		})
	}

	/**
	 * @description 手机联系人，提供将号码以新增联系人||添加到已有联系人
	 * @param {String}  obj.type  						可选值h5 || app
	 * @param {String}  obj.nickName					昵称
	 * @param {String}  obj.lastName					姓氏
	 * @param {String}  obj.middleName					中间名
	 * @param {String}  obj.firstName					名字（必填）
	 * @param {String}  obj.remark						备注
	 * @param {String}  obj.mobilePhoneNumber			手机号
	 * @param {String}  obj.weChatNumber				微信号
	 * @param {String}  obj.addressCountry				联系地址国家
	 * @param {String}  obj.addressState				联系地址省份
	 * @param {String}  obj.addressCity					联系地址城市
	 * @param {String}  obj.addressStreet				联系地址街道
	 * @param {String}  obj.addressPostalCode			联系地址邮政编码
	 * @param {String}  obj.organization				公司
	 * @param {String}  obj.title						职位
	 * @param {String}  obj.workFaxNumber				工作传真
	 * @param {String}  obj.workPhoneNumber				工作电话
	 * @param {String}  obj.hostNumber					公司电话
	 * @param {String}  obj.email						电子邮件
	 * @param {String}  obj.url							网站
	 * @param {String}  obj.workAddressCountry			工作地址国家
	 * @param {String}  obj.workAddressState			工作地址省份
	 * @param {String}  obj.workAddressCity				工作地址城市
	 * @param {String}  obj.workAddressStreet			工作地址街道
	 * @param {String}  obj.workAddressPostalCode		工作地址邮政编码
	 * @param {String}  obj.homeFaxNumber				住宅传真
	 * @param {String}  obj.homePhoneNumber				住宅电话
	 * @param {String}  obj.homeAddressCountry			住宅地址国家
	 * @param {String}  obj.homeAddressState			住宅地址省份
	 * @param {String}  obj.homeAddressCity				住宅地址城市
	 * @param {String}  obj.homeAddressStreet			住宅地址街道
	 * @param {String}  obj.homeAddressPostalCode		住宅地址邮政编码
	 * */
	function addPhoneContact(obj) {
		return new Promise((resolve, reject) => {
			// I国网内时执行I国网的api
			if (isIgw) {
				mam.navigator.contactUtils.add(function(res) {
					resolve(res)
				}, function(err) {
					reject(err)
				}, obj.contact);
				return
			}
			// 使用app内嵌webview时执行
			if (obj.type == "h5") {
				plus.contacts.getAddressBook(plus.contacts.ADDRESSBOOK_PHONE, function(addressbook) {
					// 向通讯录中添加联系人
					var contact = addressbook.create();
					contact.name = {
						givenName: obj.firstName || "昵称",
						familyName: obj.lastName || "",
						middleName: obj.middleName || "",
					};
					contact.phoneNumbers = [{
						type: "手机",
						value: obj.mobilePhoneNumber || "",
						preferred: true
					}];
					contact.save(function() {
						resolve({
							code: 0,
							errMsg: "addPhoneContact:ok"
						})
					}, function(e) {
						reject({
							code: 1001,
							...e
						})
						// alert("保存联系人失败：" + e.message);
					});
				}, function(e) {
					reject({
						code: 1001,
						...e
					})
					// alert("Get address book failed: " + e.message);
				});
				return
			}
			uni.addPhoneContact({
				nickName: obj.nickName || '',
				lastName: obj.lastName || '',
				firstName: obj.firstName || "昵称",
				remark: obj.remark || '',
				mobilePhoneNumber: obj.mobilePhoneNumber || '',
				weChatNumber: obj.weChatNumber || '',
				addressCountry: obj.addressCountry || '',
				addressState: obj.addressState || '',
				addressCity: obj.addressCity || '',
				addressStreet: obj.addressStreet || '',
				addressPostalCode: obj.addressPostalCode || '',
				organization: obj.organization || '',
				title: obj.title || '',
				workFaxNumber: obj.workFaxNumber || '',
				workPhoneNumber: obj.workPhoneNumber || '',
				hostNumber: obj.hostNumber || '',
				email: obj.email || '',
				url: obj.url || '',
				workAddressCountry: obj.workAddressCountry || '',
				workAddressState: obj.workAddressState || '',
				workAddressCity: obj.workAddressCity || '',
				workAddressStreet: obj.workAddressStreet || '',
				workAddressPostalCode: obj.workAddressPostalCode || '',
				homeFaxNumber: obj.homeFaxNumber || '',
				homePhoneNumber: obj.homePhoneNumber || '',
				homeAddressCountry: obj.homeAddressCountry || '',
				homeAddressState: obj.homeAddressState || '',
				homeAddressCity: obj.homeAddressCity || '',
				homeAddressStreet: obj.homeAddressStreet || '',
				homeAddressPostalCode: obj.homeAddressPostalCode || '',
				success: function(res) {
					resolve({
						code: 0,
						...res
					})
				},
				fail: function(err) {
					reject({
						code: 1001,
						...err
					})
				},
				cancel: function(err) {
					reject({
						code: 1002,
						...err
					})
				}
			});
		})

	}
	/**
	 * @description 删除联系人
	 * @param {type}  
	 * */
	function deleteContact(obj = {}) {
		return new Promise((resolve, reject) => {
			if (isIgw) {
				mam.navigator.contactUtils.deleteContact(function() {
					resolve({
						code: 0,
						errMsg: "deleteContact:ok"
					})
				}, function() {
					reject({
						code: 1001,
						errMsg: "error"
					})
				}, obj.contact);
				return
			}
			plus.contacts.getAddressBook(plus.contacts.ADDRESSBOOK_PHONE, function(addressbook) {
				// resolve(addressbook);
				addressbook.find(null, function(contacts) {
					if (contacts.length > 0) {
						var dc = contacts[0];
						dc.remove(function() {
							// resolve, reject
							resolve({
								code: 0,
								displayName: dc.displayName,
								errMsg: "Remove " + dc.displayName + " success!"
							})
							// plus.nativeUI.alert( "Remove "+dc.displayName+" success!" );
						}, function(e) {
							reject({
								code: 1001,
								...e
							})
							// plus.nativeUI.alert(JSON.stringify(e))
						})
					} else {
						reject({
							code: 1002,
							errMsg: "未找到联系人"
						})
						// plus.nativeUI.alert("未找到联系人")
					}
					// plus.nativeUI.alert(JSON.stringify(contacts[0]))
				}, function(err) {
					reject({
						code: 1003,
						...err
					})
					// plus.nativeUI.alert(err)
				}, {
					filter: [{
						logic: "or",
						field: "phoneNumbers",
						value: obj.value
					}],
					multiple: false
				});
			}, function(e) {
				reject(e);
			});
		})
	}

	/**
	 * @description 陀螺仪，提供陀螺仪设备监听功能
	 * @param {String}  obj.type  可选值h5 || app
	 * */

	/**
	 * @description 指纹识别，提供移动设备指纹识别功能
	 * @param {String}  obj.type  		可选值h5 || app
	 * @param {String}  challenge 		挑战因子。挑战因子为调用者为此次生物鉴权准备的用于签名的字符串关键识别信息，将作为 resultJSON 的一部分，供调用者识别本次请求。例如：如果场景为请求用户对某订单进行授权确认，则可以将订单号填入此参数。
	 * @param {String}  authContent 	验证描述，即识别过程中显示在界面上的对话框提示内容
	 * */
	function fingerPrint(obj = {}) {
		let resultObj = {
			errMsg: "",
			code: 1001
		}
		return new Promise((resolve, reject) => {
			if (obj.type === "h5") {
				// if (!plus) {
				// 	resultObj.errMsg = "当前环境不支持指纹识别"
				// 	resultObj.code = -1
				// 	// vm.$u.toast("当前环境不支持指纹识别")
				// 	reject(resultObj)
				// 	return
				// }
				// 检查是否支持指纹识别
				if (plus.fingerprint) {
					if (!plus.fingerprint.isSupport()) {
						resultObj.errMsg = "此设备不支持指纹识别"
						resultObj.code = 1001
						resolve(resultObj)
						// plus.nativeUI.alert('此设备不支持指纹识别');
						return;
					}
					if (!plus.fingerprint.isKeyguardSecure()) {
						// plus.nativeUI.alert('此设备未设置密码锁屏，无法使用指纹识别');
						resultObj.errMsg = "此设备未设置密码锁屏，无法使用指纹识别"
						resultObj.code = 1002
						resolve(resultObj)
						return;
					}
					if (!plus.fingerprint.isEnrolledFingerprints()) {
						// plus.nativeUI.alert('此设备未录入指纹，请到设置中开启');
						resultObj.errMsg = "此设备未录入指纹，请到设置中开启"
						resultObj.code = 1003
						resolve(resultObj)
						return;
					}
					plus.fingerprint.authenticate(function() {
						resultObj.errMsg = "指纹识别成功"
						resultObj.code = 0
						resolve(resultObj)
						// plus.nativeUI.alert('指纹识别成功');
						// _this.zhiwen = true
						// _this.showFinger = false;
					}, function(e) {
						switch (e.code) {
							case e.AUTHENTICATE_MISMATCH:
								resultObj.errMsg = "指纹匹配失败，请重新输入"
								resultObj.code = 1004
								// plus.nativeUI.toast('指纹匹配失败，请重新输入');
								break;
							case e.AUTHENTICATE_OVERLIMIT:
								resultObj.errMsg = "指纹识别失败次数超出限制，请使用其它方式进行认证"
								resultObj.code = 1005
								// plus.nativeUI.alert('指纹识别失败次数超出限制，请使用其它方式进行认证');
								break;
							default:
								resultObj.errMsg = '指纹识别失败(' + e.code + ')，请重试'
								resultObj.code = 1006
								// plus.nativeUI.alert('指纹识别失败(' + e.code + ')，请重试');
								break;
						}

						resolve(resultObj)
					})
				} else {
					resultObj.errMsg = '当前环境不支持指纹识别API，请更新到最新版本'
					resultObj.code = 1007
					// plus.nativeUI.alert('当前环境不支持指纹识别API，请更新到最新版本');
					reject(resultObj)
				}
				return
			}
			uni.checkIsSoterEnrolledInDevice({
				checkAuthMode: 'fingerPrint',
				success(res) {
					// plus.nativeUI.alert(JSON.stringify(res));
					if (res.isEnrolled) {
						uni.startSoterAuthentication({
							requestAuthModes: ['fingerPrint'],
							challenge: obj.challenge || '123456',
							authContent: obj.authContent || '请验证当前已录入的指纹',
							success(res) {
								resolve(res)
								// plus.nativeUI.alert(JSON.stringify(res));
							},
							fail(err) {
								reject(err)
								// plus.nativeUI.alert(JSON.stringify(err));
							}
							// complete(res) {
							// 	// plus.nativeUI.alert(JSON.stringify(res));
							// }
						})
					}
				},
				fail(err) {
					reject(err)
					// plus.nativeUI.alert(err);
				}
				// ,
				// complete(res) {
				// 	console.log(res);
				// }
			})
		})

	}

	/**
	 * @description 取消当前正在处理的指纹识别认证操作
	 * @param {String}  obj.type  可选值h5 || app
	 * */
	function cancelFingerPrint() {
		plus.fingerprint.cancel();
	}
	/**
	 * @description 麦克风，提供麦克风调用功能，包括音量控制等
	 * @param {String}  obj.type  可选值h5 || app
	 * */
	/**
	 * @description 内存，提供内存警告功能调用
	 * @param {String}  obj.type  可选值h5 || app
	 * */
	let deviceApi = {
		getUserInfo,
		takePhoto,
		addWatermark,
		removeWatermark,
		executeGoToScanPager,
		execute,
		getMessage,
		operateFile,
		getLocation,
		uploadFile,
		getInfo,
		downloadFile,
		phoneCall,
		getWiFi,
		setClipboardData,
		getClipboardData,
		vibrate,
		userCaptureScreen,
		setScreenBrightness,
		getScreenBrightness,
		setKeepScreenOn,
		fingerPrint,
		cancelFingerPrint,
		getAddressBook,
		addPhoneContact,
		deleteContact
	};

	Vue.prototype.$u.deviceApi = deviceApi;
}

export default {
	install
}
