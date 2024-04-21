/**
 * 树模块
 * date:2020-06-05   howie lee
 */
layui.define(['jquery','admin','form'], function (exports) {
    var $ = layui.jquery;
    var admin = layui.admin;
    var form = layui.form;
	layui.link(layui.cache.base + 'treeView/treeView.css');

    var treeView = {
        //[Attr:param] 参数对象
        param:{},
        //[Attr:pidKey] 父id参数键
        pidKey:'pid',
        //[Attr:idKey] id参数键
        idKey:'id',
        //[Attr:isFolderKey] id参数键
        isFolderKey:'isFolder',
        //[Attr:elem] 树dom对象
        elem:null,
        //[Attr:elem] 数据请求地址或静态数据对象
        URLData:'',
		//[Attr:elem.IconPath] 树节点图标路径
		sIconPath:'',
		//[Attr:elem.sTreeStyle] 树样式
		sTreeStyle:'',
		//[Attr:elem.NodeIcon] 节点默认图标, 支持{}表达式
		sNodeIcon:'',
		//[Attr:elem.ExpandLevel] 自动展开节点（级数）
		iExpandLevel:0,
		//[Attr:elem.TextField] 节点显示内容 (默认值 'text',表示json的text属性)
		sTextField:'text',
		//[Attr:elem.CheckBoxName] CheckBox 的 Name (当为空或不设置时, 不显示 CheckBox)
		sCheckBoxName:'',
		//[Attr:elem.CheckBoxValue] CheckBox 的 value (默认值 'id',表示json的id属性)
		sCheckBoxValue:'id',
		//[Attr:elem.CheckBoxChecked] CheckBox 的 checked (默认值 为空, 表示可用,  可以用JS, 返回true或false)
		sCheckBoxChecked:'',
		//[Attr:elem.CheckBoxDisabled] CheckBox 的 disabled (默认值 为空, 表示可用,  可以用JS, 返回true或false)
		sCheckBoxDisabled:'',
		//[Attr:elem.CheckBoxOnClick] CheckBox 的 onclick
		sCheckBoxOnClick:'',
		//[Attr:elem.CheckChildren] 勾选CheckBox时自动勾选子节点 (默认值 false), 与CheckParent不能同时为true
		bCheckChildren:false,
		//[Attr:elem.CheckParent] 勾选CheckBox时自动勾选父节点 (默认值 false), 与CheckChildren不能同时为true
        bCheckParent:false,
        //[Attr]当前选中节点
        ActiveNode:null,
        //[Attr]当前选中节点路径
        strFocusNodePath:'',
        //[Attr]是否允许清除节点
        NotCleanNodes:false,
        //[FUN]数据加载后触发
        afterTreeViewLiteLoadData:null,
        //[FUN]数据显示后后触发
        afterTreeViewLiteShowData:null,
        //[FUN]节点点击时触发
        afterTreeViewLiteNodeClick:null,
        //[FUN]节点双击时触发
        afterTreeViewLiteNodeDblClick:null,
        //[FUN]节点移动时触发
        afterTreeViewLiteMoveNode:null,
        //[FUN]节点勾选后时触发
        afterTreeViewLiteCheckNode:null,
        //[FUN]节点展开时触发
        afterTreeViewLiteNodeExpand:null,
        //[FUN]节点选中时触发
        afterTreeViewLiteNodeFocus:null,
        //[FUN]树初始化完触发
        afterTreeViewLiteInit:null,

        loadData:function (sURL, oNode){
			oNode = oNode || treeView.elem;
			//[Event] 数据加载前触发 @param {Element} elem 树组件
			// jUI.evalExtendFunction('<AppPre>TreeViewLite_BeforeLoadData', elem);
			if(typeof(beforeTreeViewLiteLoadData)=='function') beforeTreeViewLiteLoadData(oNode,sURL);
			treeView.cleanNodeSub(oNode,'<font color="gray" style="padding-left:'+(oNode.jsonItem.level*18)+'px">正在加载，请稍候……</font>');
		    if(admin.util.isNullOrEmpty(sURL))sURL = treeView.URLData;
			if(admin.util.isNotNullOrEmpty(sURL)&&typeof(sURL)=='string'){
                admin.req(sURL,{}, function (res){
                    if(res.code == 0 && res.data){
                        //[Event] 数据加载后触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {JSON} json JSON数据 @param {String} sURL 数据URL
                        if(typeof(treeView.afterTreeViewLiteLoadData)=='function')  res.data = treeView.afterTreeViewLiteLoadData(oNode,res.data,sURL);
                        treeView.showData(res.data, oNode);
                    }
                });
            }else if((typeof(sURL)!='string')){
                treeView.showData(treeView.URLData, oNode);
            }

        },

        //显示数据
		showData:function (json, oNode){
			var oNodeSub = (oNode==treeView.elem)?oNode:oNode.nextSibling;
			var iLevel=oNode.jsonItem.level+1;
			var arr = admin.util.isArray(json.data)?json.data:json;
			var sHTML='';
			oNode.jsonItem.isLoaded=true;
			if (oNode.jsonItem.isFolder != (arr.length>0)){ oNode.jsonItem.isFolder = arr.length>0; treeView.nodeInit(oNode);};
			for (var i=0;i<arr.length;i++){
				if (typeof(arr[i])=='undefined') continue; //JSON格式容错（多了,）
				arr[i].isFolder = arr[i][treeView.isFolderKey]||((arr[i].children) && (arr[i].children.length>0));
				if (!arr[i].isFolder) arr[i].isFolder=(arr[i].childUrl||'')!='';
				arr[i].level = iLevel;
				arr[i].isLoaded = false;
				arr[i].isEnd = i==arr.length-1;
				sHTML+='<div class="jTreeNode"></div>';
				sHTML+='<div class="jTreeSub" style="display:none;"></div>';
			};
			//if (arr.length==0) alert(sHTML);
			sHTML+='';
			oNodeSub.innerHTML = sHTML;
			var objs=oNodeSub.childNodes;
			for (var i=0;i<arr.length;i++) {
				if (typeof(arr[i])=='undefined') continue; //JSON格式容错（多了,）
				objs[i*2].jsonItem = arr[i];
				treeView.nodeInit(objs[i*2]);
				if ((arr[i].children) && (arr[i].children.length>0)) {
					if (/msie [678]\./i.test(navigator.userAgent)){
						treeView.showData(arr[i].children,objs[i*2]); //解决IE8及以下树太多级时导致JS引擎崩溃
					}else{
						treeView.showData(arr[i].children,objs[i*2]);
					}
				};
				if (arr[i].isFolder){
					//var bAutoExpand=false;
					//[Attr:Item.expanded] <em>JSON节点属性</em>，当设置为true时，节点加载完后自动展开
					var bAutoExpand=objs[i*2].jsonItem.expanded;
					if (!bAutoExpand) bAutoExpand=iLevel<=treeView.iExpandLevel;
					if (bAutoExpand) treeView.nodeExpand(objs[i*2],true);
				};
			};
			//[Event] 数据显示后后触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {JSON} arrData JSON数据
			if(typeof(treeView.afterTreeViewLiteShowData)=='function') treeView.afterTreeViewLiteShowData(oNode,json);

			//[Attr:elem.AutoFocusFirst] 自动选中第一个节点
			if (treeView.elem==oNode) {
				if (treeView.AutoFocusFirst){
					var objs=treeView.getChildNodes();
					if (objs.length>0) treeView.nodeFocus(objs[0]);
				};
			};

			treeView.focusNodePathEx();
        },

        //[Func] 初始化节点 (包含：设置Node DIV的innerHTML 及 onclick)
		nodeInit:function(oNode){
			if (oNode==treeView.elem) return;
			//[Event] 下拉列表数据加载(显示)后后触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV
			if(typeof(beforeTreeViewLiteNodeInit)=='function') beforeTreeViewLiteNodeInit(oNode);
			treeView.updateNode(oNode)
			//alert('yyy');
			oNode.onclick = function(event) {
				var e = event||window.event; var obj=e.srcElement?e.srcElement:e.target;
				if (this.jsonItem.isFolder){
					if (/tnPreExpCol/i.test(obj.className)) { treeView.nodeExpand(this); return; } //点击展开收起按钮
					if (/tnCheckBox_Input/i.test(obj.className)) return;
					//[Attr] ClickExpand###点击节点自动展开 'true'、'false'
					if (treeView.ClickExpand=='true') treeView.nodeExpand(this);
				};
				treeView.nodeFocus(this);
				//[Attr:Item.action] <em>JSON节点属性</em>,节点点击时执行脚本
				var sAction=this.jsonItem.action||'';
				if (sAction!='') eval(sAction);
				//[Event] 节点点击时触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {Element} oSrcElement 当前鼠标点击到的对象
				if(typeof(treeView.afterTreeViewLiteNodeClick)=='function') treeView.afterTreeViewLiteNodeClick(oNode,obj);
			};
			oNode.ondblclick = function() {
				if (this.jsonItem.isFolder) treeView.nodeExpand(this);
				//[Event] 节点双击时触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV
				if(typeof(treeView.afterTreeViewLiteNodeDblClick)=='function') treeView.afterTreeViewLiteNodeDblClick(oNode);
			};
			oNode.onmouseover = function() { $(this).addClass('NodeOver'); };
			oNode.onmouseout = function() { $(this).removeClass('NodeOver'); };
		},

		//[Func] 更新节点(不包含子节点)
		updateNode:function(oNode){
			//if (typeof(jsonItem)=='object') oNode.jsonItem=jsonItem;
			var sHTML='';
			var oPar=oNode.parentNode;
			//前端空白
			while (oPar!=treeView.elem){
				var isEnd = oPar.previousSibling.jsonItem.isEnd;
				var iLev =  oPar.previousSibling.jsonItem.level;
				sHTML='<div class="tnPreBlank'+(isEnd?'':' tnPreLineI tnPreLineI'+iLev)+'"></div>'+sHTML; //tnPreLineI tnPreLineL tnPreLineT
				oPar=oPar.parentNode;
			};
			//展开收起按钮
			sHTML+='<div class="tnPreExpCol'+ (oNode.jsonItem.isFolder?' tnPreExp':'') + (oNode.jsonItem.isEnd?' tnPreLineL':'') +'"></div>';
			if (!oNode.jsonItem.isFolder) oNode.nextSibling.style.display='none';
			if (treeView.sCheckBoxName!=''){
				sHTML+='<div class="tnCheckBox">';
				sHTML+='<input type=checkbox class="tnCheckBox_Input" lay-skin="primary" lay-filter="tnCheckBox_Input"';
				sHTML+='name="'+treeView.sCheckBoxName+'" ';
				sHTML+='value="'+oNode.jsonItem[treeView.sCheckBoxValue]+'" ';
				sHTML+='onclick="treeView.checkNode(this);'+treeView.sCheckBoxOnClick+'" ';
				if (treeView.sCheckBoxChecked!='') {
                    try{ if (eval(treeView.parseField(treeView.sCheckBoxChecked,oNode.jsonItem))) sHTML+='checked="true" '; }catch(e){};
				}else{
					//解决异步加载父子节点关联问题(前提是没有默认值)
					try{if (treeView.bCheckChildren&&$(treeView.getParentNode(oNode)).find('.tnCheckBox_Input')[0].checked) sHTML+='checked="true" ';}catch(e){};
				}
				if (treeView.sCheckBoxDisabled!='') {
                    try{ if (eval(treeView.parseField(treeView.sCheckBoxDisabled,oNode.jsonItem))) sHTML+='disabled="true" '; }catch(e){};
				};
				sHTML+='>';
				sHTML+='</div>';
			}

			//[Attr] icon###<em>JSON节点属性</em>,节点图标<br>当为空时,取 TreeViewLite 的 NodeIcon 属性<br>可包含 <code>{XXX}</code>(节点JS的XXX属性，如{text}代表本节点的text属性)
			if ( (oNode.jsonItem.icon||treeView.sNodeIcon||'')!='' ) {
				var src = treeView.sIconPath + admin.util.def(oNode.jsonItem.icon,treeView.sNodeIcon);
				// src=jUI.parseField(src,oNode.jsonItem);
				var iW=(oNode.jsonItem.iconWidth||'16');
				//if ((jUI.bIE6) && (/\.png/i.test(src))){
				//	sHTML+='<div class="tnIconBlank" style="padding-top:4px;"><img src="'+jUI.FixImgPngSrc(src)+'" width="'+iW+'" height="'+iW+'"></div>';
				//}else{
					sHTML+='<div class="tnIconBlank" style="background: no-repeat url(\''+src+'\') 0% 50%;"></div>';
				//};
			}else{
				var iconCss=oNode.jsonItem.iconCss||'';
				if (iconCss=='') iconCss=oNode.jsonItem.isFolder?'tnFolder':'tnLeaf';
				sHTML+='<div class="'+ iconCss +'"></div>';
			};
			sHTML+='<span class="tnText">'+oNode.jsonItem[treeView.sTextField]+'</span>';
			// if(typeof(elem.beforeSetNodeHTML)=='function') sHTML=elem.beforeSetNodeHTML(oNode,sHTML); //调用控件追加函数

			window.ii=(window.ii||0)+1;
			if (window.ii==5) {
				//alert(1)
			}
			try{
				oNode.innerHTML = sHTML;
				form.render();//美化复选框
				form.on('checkbox(tnCheckBox_Input)', function(data){
					treeView.checkNode(data.elem);
				})
			}catch(e){
				//alert(e.number)
			}
			//alert('ddd')
		},
		//[Func] 获取下一个节点
		nextNode:function(oNode){
			if (oNode==null) oNode=treeView.ActiveNode;
			if ((oNode==null) || (oNode==treeView.elem)) return null;
			var parNode=treeView.getParentNode(oNode);
			var objs = treeView.getChildNodes(parNode);
			var idx=1;
			for (var i=0;i<objs.length;i++) {
				if (objs[i]==oNode) {idx=i;break;};
			};
			var tagNode = objs[idx+1];
			if(tagNode) return tagNode;
			else return null;
		},
		//[Func] 获取上一个节点
		preNode:function(oNode){
			if (oNode==null) oNode=treeView.ActiveNode;
			if ((oNode==null) || (oNode==treeView.elem)) return null;
			var parNode=treeView.getParentNode(oNode);
			var objs = treeView.getChildNodes(parNode);
			var idx=1;
			for (var i=0;i<objs.length;i++) {
				if (objs[i]==oNode) {idx=i;break;};
			};
			var tagNode = objs[idx-1];
			if(tagNode) return tagNode;
			else return null;
		},
		//[Func] 移动节点(将oNode移动到tagNode之前) (当tagNode为整型时,-1代表上移1代表下移)(目前只支持上下移)
	    moveNode:function(oNode, tagNode){
			//TODO  当前只支持同级节点上下移
			if (oNode==null) oNode=treeView.ActiveNode;
			if ((oNode==null) || (oNode==treeView.elem)) return;
			var parNode=treeView.getParentNode(oNode);
			var objs = treeView.getChildNodes(parNode);
			var idx=1;
			for (var i=0;i<objs.length;i++) {
				if (objs[i]==oNode) {idx=i;break;};
			};
			if (typeof(tagNode)=='number'){
				if (objs.length<2) return;
				if (tagNode>0){//转成上移
					if (idx>=objs.length-1) return;
					return treeView.moveNode(objs[idx+1],-1);
				}
				//上移
				if (idx<=0) return;
				tagNode = objs[idx-1];
				var oNodeSub=oNode.nextSibling;
				tagNode.parentNode.insertBefore(oNode,tagNode);
				tagNode.parentNode.insertBefore(oNodeSub,tagNode);
				//var arr=parNode.jsonItem.children;
				//arr[idx-1] = arr.splice(idx, 1, arr[idx-1])[0];
				//TODO  未处理isEnd
				if (typeof(treeView.afterTreeViewLiteMoveNode)=='function') treeView.afterTreeViewLiteMoveNode(oNode, tagNode);
			};
		},
		//[Func] 勾选节点
		checkNode:function (oNode,bCheck){
			var oCheck=oNode;
			if (oNode.nodeName=='INPUT') {
				oNode = $(oNode).parents('div.jTreeNode')[0];
				bCheck=oCheck.checked;
			}else{
				oCheck=$('input.tnCheckBox_Input',oNode)[0];
			}
			//[Event] 节点勾选前触发, 当返回值为boolean型时, 则改变CheckBox的勾选状态 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {Element} oCheck CheckBox对象 @param {Boolean} bCheck 是否选中
			// var fun = jUI.getExtendFunction('<AppPre>TreeViewLite_BeforeCheckNode');
			// if (fun){
			// 	var ret=fun(treeView.elem, oNode, oCheck, bCheck);
			// 	if (typeof(ret)=='boolean') oCheck.checked=bCheck=ret;
			// }
			//if (typeof(jtBeforeTreeViewLiteCheckNode)=='function') {
			//	var ret=jtBeforeTreeViewLiteCheckNode(oDiv, oNode, oCheck, bCheck);
			//	if (typeof(ret)=='boolean') oCheck.checked=bCheck=ret;
			//}
			if (typeof(bCheck)!='boolean') bCheck=oCheck.checked;
			oCheck.checked = bCheck;
			if (treeView.bCheckParent && bCheck){
				var objs=treeView.getAllParentNodes(oNode);
				for (var i=0;i<objs.length;i++){
					if ((objs[i]!=treeView.elem) && (objs[i]!=oNode)){
						if(objs[i].disabled != true) $(objs[i]).find('input.tnCheckBox_Input')[0].checked=bCheck;
					};
				}
			}
			if (treeView.bCheckChildren){
				var objs=$(oNode).next().find('input.tnCheckBox_Input');
				for (var i=0;i<objs.length;i++){ if(objs[i].disabled != true) objs[i].checked=bCheck;};
			}
			form.render();//美化复选框
			//[Event] 节点勾选后时触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {Element} oCheck CheckBox对象 @param {Boolean} bCheck 是否选中
			if (typeof(treeView.afterTreeViewLiteCheckNode)=='function') treeView.afterTreeViewLiteCheckNode(oNode, oCheck, bCheck);
		},

		//[Func] 展开节点
		nodeExpand:function (oNode,bExpand){
			if (typeof(bExpand)!='boolean') bExpand=oNode.nextSibling.style.display=='none';
			oNode.nextSibling.style.display=bExpand?'':'none';
			var oExpCol = $(oNode).children('div.tnPreExpCol');
			oExpCol.removeClass(bExpand?'tnPreExp':'tnPreCol');
			oExpCol.addClass(bExpand?'tnPreCol':'tnPreExp');
			$(oNode).children('div.tnFolder').toggleClass('tnFolderOpen',bExpand);
			//var divFolder=jt._('[children]div.tnFolder',oNode)[0];
			//if (divFolder){
			//	if (bExpand) { jt.addClass(divFolder, 'tnFolderOpen'); }else{ jt.removeClass(divFolder, 'tnFolderOpen') };
			//};
			if (oNode.jsonItem.isFolder) { oNode.jsonItem.isExpand=bExpand; }; //oNode.jsonItem.expanded
			//[Attr] children###<em>JSON节点属性</em>,子节点集
			//[Attr] childUrl###<em>JSON节点属性</em>,子节点URL,URL中可包含以下变量<br><code>{JTPath}</code>：JT.js所在位置<br><code>{URLNodeData}</code>：TreeViewLite 的 URLNodeData 属性<br><code>{XXX}</code>：节点JS的XXX属性，如{text}代表本节点的text属性
			if ((oNode.jsonItem.isFolder) && (!oNode.jsonItem.isLoaded)) {
				var sURL=oNode.jsonItem.childUrl||treeView.URLData;//没有设置子节点url的采用默认url
				if (/{URLNodeData}/i.test(sURL)) sURL=sURL.replace(/{URLNodeData}/ig, treeView.URLData);
				//子节点异步加载链接处理
				//子节点请求去除id参数，id参数仅用于root节点
				sURL = admin.util.delURLParam(sURL,treeView.idKey);
                sURL = admin.util.addURLParam(sURL,treeView.pidKey,oNode.jsonItem[treeView.idKey]);
				treeView.loadData(sURL, oNode); //动态加载树
			};
			//[Event] 节点展开时触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV @param {Boolean} bExpand 是否展开
			if(typeof(treeView.afterTreeViewLiteNodeExpand)=='function') treeView.afterTreeViewLiteNodeExpand(oNode,bExpand);
			// if(typeof(elem.afterNodeExpand)=='function') elem.afterNodeExpand(oNode,bExpand); //调用控件追加函数
		},

		//[Func] 查找（已加载）节点，sCondition格式为<br>"id=1200"，查找json中id为1200的第一个节点<br>"text=北京"，查找json中text为北京的第一个节点
		findNode:function(sCondition){//<br>"PATH=中国/福建省/福州市"，按路径查找(PATH为大写)
			var iPos=sCondition.indexOf('=');
			var key=sCondition.substr(0,iPos);
			var value=sCondition.substr(iPos+1);
			var objs=treeView.getAllChildNodes();
			for (var i=0; i<objs.length; i++){ if (objs[i].jsonItem[key].indexOf(value) != -1) { return objs[i]; } };
			return null;
		},
		//[Func] 重新加载子节点
		reloadNode:function(oParentNode){
			var oNodeSub = (oParentNode==treeView.elem)?oParentNode:oParentNode.nextSibling;
			oParentNode.jsonItem.isLoaded=false;
			oNodeSub.innerHTML = '';
			treeView.nodeExpand(oParentNode,true);
		},

		//[Func] 获取子节点（不包括子节点的子节点）
		getChildNodes:function(oNode){
			oNode = oNode || treeView.elem;
			var oNodeSub = (oNode==treeView.elem)?oNode:oNode.nextSibling;
			return $.makeArray($(oNodeSub).children('div.jTreeNode'));
			//return jt._('[children]div.jtTreeNode', oNodeSub);
		},
		//[Func] 获取所有子节点（包括子节点的子节点）
		getAllChildNodes:function(oNode){
			oNode = oNode || treeView.elem;
			var oNodeSub = (oNode==treeView.elem)?oNode:oNode.nextSibling;
			return $(oNodeSub).find('div.jTreeNode');
		},
		//[Func] 获取某节点的父节点
		getParentNode:function(oNode){
			if (oNode.parentNode==treeView.elem) return treeView.elem;
			return oNode.parentNode.previousSibling;
		},
		//[Func] 获取某节点的所有父节点
		getAllParentNodes:function(oNode){
			var arr=[];
			var tnode=oNode;
			while(tnode!=treeView.elem){
				if (tnode==document.body) return '';
				arr.push(tnode);
				if (tnode.parentNode==treeView.elem) break;
				tnode=tnode.parentNode.previousSibling;
			};
			arr.push(treeView.elem);
			arr.reverse();
			return arr;
		},

		//[Func] 动态加载树中，自动展开并聚焦，格式为："text=中国/福建省/福州市" 或 "id=0086/35/3501"
		focusNodePath:function(sPath){
			treeView.strFocusNodePath=sPath;
			treeView.focusNodePathEx();
		},
		focusNodePathEx:function(){
			if (treeView.strFocusNodePath=='') return;
			var sFld=treeView.strFocusNodePath.split('=')[0];
			var arrPath =treeView.strFocusNodePath.split('=')[1].split('/');
			var rnode=treeView.elem;
			for (var l=0; l<arrPath.length; l++){
				var objs=treeView.getChildNodes(rnode);
				for (var i=0; i<objs.length; i++){
					if (!objs[i].jsonItem) return; //递归未加载完时退出
					if (objs[i].jsonItem[sFld] == arrPath[l]){
						rnode = objs[i];
						if (l==arrPath.length-1) {
							treeView.nodeFocus(rnode,true);
							treeView.strFocusNodePath = '';
							return;
						};
						treeView.nodeExpand(rnode,true);
						break;
					}
				};
			};
		},

		//[Func] 获取节点路径<br> <code>oNode</code>为null时，则为ActiveNode<br><code>sField</code>为json字段名，如id、text
		getNodePath:function(oNode,sField){
			var tnode = (oNode==null?treeView.ActiveNode:oNode); if (tnode==null) return '';
			sField = admin.util.def(sField,'text');
			var sRet='';
			while(tnode!=treeView.elem){
				if (tnode==document.body) return '';
				sRet = tnode.jsonItem[sField] + (sRet!=''?'/':'') + sRet;
				if (tnode.parentNode==treeView.elem) break;
				tnode=tnode.parentNode.previousSibling;
			};
			return sRet;
		},


		//[Func] 选中节点
		nodeFocus:function (oNode,bScroll){
			if (treeView.ActiveNode==oNode) return;
			if (treeView.ActiveNode!=null) $(treeView.ActiveNode).removeClass('NodeFocus');
			treeView.ActiveNode=oNode;
			$(treeView.ActiveNode).addClass('NodeFocus');
			if(bScroll){
				try {
					$(treeView.elem).parent().animate({scrollTop:oNode.offsetTop-treeView.elem.offsetTop}, 200);
				} catch (e) {}
			}

			//自动展开上级
			var temNode=oNode;
			while ((temNode!=treeView.elem) && (temNode.parentNode!=treeView.elem)){
				temNode=temNode.parentNode.previousSibling;
				treeView.nodeExpand(temNode,true);
			};
			//[Event] 节点选中时触发 @param {Element} elem 树组件 @param {Element} oNode 节点DIV
			if(typeof(treeView.afterTreeViewLiteNodeFocus)=='function') treeView.afterTreeViewLiteNodeFocus(oNode);
		},


		//清除子节点DIV
		cleanNodeSub:function(oNode,sHTML){
			if ( (typeof(sHTML)=='undefined') && treeView.NotCleanNodes ) return;
			var oNodeSub = (oNode==treeView.elem)?oNode:oNode.nextSibling;
			var objs=oNodeSub.getElementsByTagName('div');
			for (var i=0;i<objs.length;i++) {
				objs[i].jsonItem=null;
				objs[i].onclick=null;
				objs[i].ondblclick=null;
				objs[i].onmouseover=null;
				objs[i].onmouseout=null;
			};
			oNodeSub.innerHTML = sHTML||'';
		},
        //将字符串中的 {} 解析成 JSON 的相应属性值
        parseField: function (sTemplate, json, bForceReplace){
			bForceReplace=admin.util.def(bForceReplace,true);
			var sVal=sTemplate;
			//解析{}
			sVal = sVal.replace(/{([^{}]+?)}/ig,function(word){
				var str = word.substring(1,word.length-1);
				if (/\?/i.test(str)){
					var arr=str.split(/[,\?\|]/);
					if (bForceReplace || json.hasOwnProperty(arr[0])){
						str=jUI.def(json[arr[0]],'').toString();
						for (var i=1; i<arr.length-1; (i=i+2)){
							if ((/^else$/ig.test(arr[i])) || (arr[i]==str)){ str = arr[i+1]; break; };
						}
					}else{
						str=word;
					}
				}else{
					str = (bForceReplace || json.hasOwnProperty(str))?str = jUI.def(json[str]):word;
				}
				return str;
			});
			//解析 [=fun()]
			//sVal = sVal.replace(/\[=[^\]\(]+?\([^\)\[\]]*?\)[\s\;]*?\]/ig,function(word){
			sVal = sVal.replace(/\[=[^\]\(]+?\(.*?\)[\s\;]*?\]/ig,function(word){
				if (/{\w+}/.test(word)) return word; //Witson 2018.8.22 不计算函数中包含{}
				var sCode=word.substr(2).replace(/[\s\;]*?\]$/,'');
				var str=word;
				try{ str = eval(sCode); }catch(e){}
				return str;
			});
			return sVal;
		},
		//[Func] 组件初始化
		render:function(param){
            treeView.param = param;
			//[Attr:elem.TreeStyle] 树型样式 (采用CSS方法实现) 支持如下样式:<br>NoFocusColor：选中时不改变颜色<br>NoOverColor：鼠标移上去时颜色不变<br>Icon_Folder：所有节点均显示为目录<br>Icon_OrgUser：节点显示为组织机构、用户<br>Icon_Org：节点显示为组织机构<br>NoIcon：无图标
            if(!param.elem)return;
            //初始化参数
            if(param.elem) treeView.elem = $('#'+param.elem).get(0);
            if(param.pidKey) treeView.pidKey = param.pidKey;
            if(param.idKey) treeView.idKey = param.idKey;
            if(param.isFolderKey) treeView.isFolderKey = param.isFolderKey;
            if(param.URLData) treeView.URLData = param.URLData;
            if(param.sTreeStyle) treeView.sTreeStyle = param.sTreeStyle;
            if(param.sTextField) treeView.sTextField = param.sTextField;
            if(param.sIconPath) treeView.sIconPath = param.sIconPath;
            if(param.sNodeIcon) treeView.sNodeIcon = param.sNodeIcon;
			if(param.iExpandLevel) treeView.iExpandLevel = parseInt(param.iExpandLevel);
            if((param.CheckBox||{}).sCheckBoxName) treeView.sCheckBoxName = param.CheckBox.sCheckBoxName;
            if(admin.util.isNotNullOrEmpty(treeView.sCheckBoxName)){
                if((param.CheckBox||{}).sCheckBoxName) treeView.sCheckBoxName = param.CheckBox.sCheckBoxName;
                if((param.CheckBox||{}).sCheckBoxChecked) treeView.sCheckBoxChecked = param.CheckBox.sCheckBoxChecked;
                if((param.CheckBox||{}).sCheckBoxDisabled) treeView.sCheckBoxDisabled = param.CheckBox.sCheckBoxDisabled;
                if((param.CheckBox||{}).sCheckBoxOnClick) treeView.sCheckBoxOnClick = param.CheckBox.sCheckBoxOnClick;
                if((param.CheckBox||{}).bCheckChildren) treeView.bCheckChildren = param.CheckBox.bCheckChildren;
                if((param.CheckBox||{}).bCheckParent) treeView.bCheckParent = param.CheckBox.bCheckParent;
                if (treeView.bCheckParent && treeView.bCheckChildren)treeView.bCheckParent=false;
            }

            if(param.afterTreeViewLiteLoadData)treeView.afterTreeViewLiteLoadData=param.afterTreeViewLiteLoadData;//数据加载后触发
            if(param.afterTreeViewLiteShowData)treeView.afterTreeViewLiteShowData=param.afterTreeViewLiteShowData;//数据显示后后触发
            if(param.afterTreeViewLiteNodeClick)treeView.afterTreeViewLiteNodeClick=param.afterTreeViewLiteNodeClick;//节点点击时触发
            if(param.afterTreeViewLiteNodeDblClick)treeView.afterTreeViewLiteNodeDblClick=param.afterTreeViewLiteNodeDblClick;//节点双击时触发
            if(param.afterTreeViewLiteMoveNode)treeView.afterTreeViewLiteMoveNode=param.afterTreeViewLiteMoveNode;//节点移动时触发
            if(param.afterTreeViewLiteCheckNode)treeView.afterTreeViewLiteCheckNode=param.afterTreeViewLiteCheckNode;//节点勾选后时触发
            if(param.afterTreeViewLiteNodeExpand)treeView.afterTreeViewLiteNodeExpand=param.afterTreeViewLiteNodeExpand;//节点展开时触发
            if(param.afterTreeViewLiteNodeFocus)treeView.afterTreeViewLiteNodeFocus=param.afterTreeViewLiteNodeFocus;//节点选中时触发
            if(param.afterTreeViewLiteInit)treeView.afterTreeViewLiteInit=param.afterTreeViewLiteInit;//树初始化完触发

			treeView.elem.className += 'jTreeViewLite TreeViewLite ' + (treeView.sTreeStyle!=''?treeView.sTreeStyle:'');

			treeView.elem.jsonItem={isFolder:false,isLoaded:false,level:0};
			//[Attr] AutoLoadData###控件自动加载数据 (默认true)
			treeView.loadData();
			treeView.elem.onselectstart = function(){return false;};
			//[Event] 树初始化完触发 @param {Element} elem 树组件
			if(typeof(treeView.afterTreeViewLiteInit)=='function') treeView.afterTreeViewLiteInit();
		}

    };


	exports('treeView', treeView);
	window.treeView = treeView;
});

