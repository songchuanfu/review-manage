(function($){
var myflow = $.myflow;

$.extend(true,myflow.config.props.props,{
	name : {name:'name', label:'名称', value:'新建流程', editor:function(){return new myflow.editors.inputEditor();}},
	key : {name:'key', label:'标识', value:'', editor:function(){return new myflow.editors.inputEditor();}},
	desc : {name:'desc', label:'描述', value:'', editor:function(){return new myflow.editors.inputEditor();}}
});

$.extend(true,myflow.config.tools.states,{
	  'start' : {
		        showType: 'image',
				type : 'start',
				name : {text:'开始',"font-family":"SimHei","font-size":"11px"},
				text : {text:'开始'},
				attr: { width: 48, height: 48},
				img : {src :'/assets/images/48/start.png',width : 48, height:48},
				props : {
					text: {name:'text',label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'开始'},
					temp1: {name:'temp1', label : '文本', value:'111', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor([{name:'aaa',value:1},{name:'bbb',value:2}]);}}
				}},
			'ordinary' : {type : 'ordinary',
				name : {text:'普通环节',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				attr:{fill:"90-#688cfc-#fff"},
				img : {src : '/assets/images/16/flow-node-state.gif',width : 16, height:16},
                props : {
                    text: {name:'text',label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'开始'},
                    temp1: {name:'temp1', label : '文本', value:'111', editor: function(){return new myflow.editors.inputEditor();}},
                    temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor([{name:'aaa',value:1},{name:'bbb',value:2}]);}}
                }
			   },
			'join' : {type : 'join',
				name : {text:'汇合环节',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				attr:{fill:"90-#abda6a-#fff"},
				img : {src : '/assets/images/16/flow-node-join-state.gif',width : 16, height:16},
				props : {
					text: {name:'text',label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'取消'},
					temp1: {name:'temp1', label : '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor([{name:'aaa',value:1},{name:'bbb',value:2}]);}}
				}},
			'compete-join' : {type : 'compete-join',
				name : {text:'竞争汇合',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				attr:{fill:"90-#cd28ff-#fff"},
				img : {src :  '/assets/images/16/flow-node-compete-join-state.gif',width : 16, height:16},
				props : {
					text: {name:'text',label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'错误'},
					temp1: {name:'temp1', label : '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor([{name:'aaa',value:1},{name:'bbb',value:2}]);}}
				}},
			'junction': {type : 'junction',
				name : {text:'并发迁移',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
                attr:{fill:"90-#949494-#fff"},
				img : {src : '/assets/images/16/flow-node-junction.gif',width : 16, height:16},
				props : {
					text: {name:'text',label: '显示', value:'', editor: function(){return new myflow.editors.inputEditor();}, value:'结束'},
					temp1: {name:'temp1', label : '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.inputEditor();}}
					
				}},
			'end': {type : 'end',
			   showType: 'image',
				name : {text:'结束',"font-family":"SimHei","font-size":"11px"},
				text : {text:'结束'},
				attr: { width: 48, height: 48},
				img : {src : '/assets/images/48/end.png',width :48, height:48},
				props : {
					text: {name:'text', label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'分支'},
					temp1: {name:'temp1', label: '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor('select.json');}}
				}},
			'serial' : {type : 'serial',
				name : {text:'串行环节',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				img : {src : '/assets/images/16/serial-exe-state.gif',width :16, height:16},
				attr:{fill:"90-#4cb171-#fff"},
				props : {
					text: {name:'text', label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'合并'},
					temp1: {name:'temp1', label: '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor('select.json');}}
				}},
			'compete' : {type : 'compete',
				name : {text:'竞争环节',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				attr:{fill:'90-#ffce6c-#fff'},
				img : {src :  '/assets/images/16/flow-node-compete-exe-state.gif',width :16, height:16},
				props : {
					text: {name:'text', label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'任务'},
					temp1: {name:'temp1', label: '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor('select.json');}}
				}},
				'subprocess' : {type : 'subprocess',
				name : {text:'子流程',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
					attr:{fill:'90-#e0701c-#fff'},
				img : {src : '/assets/images/16/subprocess-state.gif',width :16, height:16},
				props : {
					text: {name:'text', label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'任务'},
					temp1: {name:'temp1', label: '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor('select.json');}}
				}},
				'ordinary-migration' : {type : 'ordinary-migration',
				name : {text:'普通迁移',"font-family":"SimHei","font-size":"11px"},
				text : {text:'任务'},
				img : {src : '/assets/images/16/flow-line.gif',width :16, height:16},
				props : {
					text: {name:'text', label: '显示', value:'', editor: function(){return new myflow.editors.textEditor();}, value:'任务'},
					temp1: {name:'temp1', label: '文本', value:'', editor: function(){return new myflow.editors.inputEditor();}},
					temp2: {name:'temp2', label : '选择', value:'', editor: function(){return new myflow.editors.selectEditor('select.json');}}
				}}
});
})(jQuery);