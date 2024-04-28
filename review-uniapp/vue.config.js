module.exports = {
	// runtimeCompiler: true,
	// 配置路径别名
	//webpack-dev-server会默认检查hostname
	//有时候需要通过花生壳等工具，进行内网穿透，让外部的人可以访问到本地的调试网页
	//disableHostCheck改为false
	configureWebpack: {
		devServer: {
			disableHostCheck: true,
			proxy : {
			    "/api" : {
			        //target : "http://192.168.55.37:30010",
			        target : "http://192.168.50.79:19302",
			        changeOrigin : true,
			        secure : true,
			        pathRewrite : {
			            "^/api" : ""
			        }
			    }
			}
		}
	}
}
