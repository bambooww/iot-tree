<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="
	org.iottree.core.*,
	org.iottree.core.util.*,
	java.io.*,
	java.util.*,
	java.net.*,org.iottree.core.ecp.*,
	java.util.*"%><%@ taglib uri="wb_tag" prefix="wbt"%>
<%
if(!Convert.checkReqEmpty(request,  out, "grp_root_id"))
	return ;
	String grp_root_id = request.getParameter("grp_root_id") ;
	ECPManager mgr = ECPManager.getInstanceUA();
	ECPGroupRoot grp_root = mgr.getGroupRootById(grp_root_id) ;
	if(grp_root==null)
	{
		out.print("no group root found") ;
		return ;
	}
	
	String container_uid = mgr.getContainerUID() ;
%>
<html>
<head>
<title><wbt:g>process,graph,group</wbt:g> - <%=grp_root.getTitle() %></title>
<jsp:include page="../head.jsp">
	<jsp:param value="true" name="tree"/>
	<jsp:param value="true" name="tab"/>
</jsp:include>
<style type="text/css">
body {background-color: #f5f5f5;}
.top {position: absolute;top:0px;left:0px;width:100%;height:40px;background-color0: #cbd9e1;
	border-bottom: 1px solid #e6e6e6;line-height: 40px;padding-left:5px;}
.top .op {float:right;margin-right:10px;}
.left_ico {position:absolute;left:10px;top:5px;width:30px;height:30px;font-size:30px;color:#666;z-index:1000;border:1px solid #ff9436;}
.left {position: absolute;top:0px;left:0px;width:300px;bottom: 0px;border:1px solid #ccc;}
.tree {position:relative;top:40px;left:0px;width:100%;bottom: 180px;overflow: auto;min-width:298px;}
.left_btm {position:absolute;height:180px;left:0px;width:100%;bottom: 0px;border:1px solid #ccc;}
.right {position:absolute;top:0px;left:300px;bottom:0px;right:0px;}

.jstree-icon {display:none;}
.tn_icon {font-size: 10px;}
.tn_edit {color:green;}
.tn_plug_ico {width:30px;height:30px;background-color:#333333;color:#81ec21;}

.layui-tab-title {height: 30px;}
.no-close-tab .layui-tab-close {display: none !important;}
.layui-tab-content {padding:0px;}
.seled {background-color: #aeecff}
</style>
<script>
</script>
</head>
<body style="overflow:hidden;">
<button class="left_ico" onclick="show_hide_left()"><i class="fa-solid fa-angle-double-right"></i></button>
<div class="left">
<div class="top"><wbt:g>process,graph,group</wbt:g>
 <div class="op">
	 <button id="btn_add_group" onclick="add_sub_grp()" class="layui-btn layui-btn-xs layui-btn-primary"><i class="fa-solid fa-plus"></i><i class="fa-solid fa-folder"></i></button>
	 <button id="btn_add_net" onclick="edit_grp()" class="layui-btn layui-btn-xs layui-btn-primary"><i class="fa-solid fa-plus"></i><i class="fa-solid fa-network-wired"></i></button>
	 <button id="btn_" onclick="show_hide_left()" class="layui-btn layui-btn-xs layui-btn-primary"><i class="fa-solid fa-angle-double-left"></i></button>
<%--
	<button id="btn_sel_tree" onclick="on_sel_tree()"><i class="fa-solid fa-folder-tree"></i></button>
	<button id="btn_sel_list" onclick="on_sel_list()" style="border-color:#03a8d8"><i class="fa-solid fa-list"></i></button>
 --%>
</div>
</div>

<div class="tree" >
<div id="group_tree"></div>
</div>
<div class="left_btm">
<%
for(ECPNet net: grp_root.listNetsMap().values())
{
	if(net.getOwner()==null)
	{
		String nett = net.getTitle() ;
%><div ><%=nett %></div>
<%
	}

}
%>
</div>
</div>

<div class="right">
	<div class="layui-tab layui-tab-brief"  lay-filter="tab_editor" lay-allowclose="true" style="width:100%;height:100%">
	<%--
		<span id="right_tabs_btn" style="position:absolute;right:10px;top:10px;z-index:60001"><i class="fa fa-window-restore fa-lg" aria-hidden="true"></i></span>
		--%>
		<ul class="layui-tab-title">
			<li class="layui-this no-close-tab"  ><i class="fa fa-list-alt" ></i> <wbt:g>props</wbt:g></li>
		</ul>
		<div class="layui-tab-content" style="position:relative;bottom:0px;height:500px;">
			<div class="layui-tab-item"  style="position:relative;top:0px;bottom:0px;width:100%;height:100%;">
			      <iframe id="if_prop" src="./ecp_root_main.jsp" style="width:100%;height:100%;border:0px"></iframe>
			</div>
		</div>
	</div>
</div>

</body>
<script type="text/javascript">
var container_uid = "<%=container_uid%>" ;
var grp_root_id = "<%=grp_root_id%>";

var form ;

var jsTree ;
var layuiEle;

layui.use('form', function(){
	  form = layui.form;
	  form.on('select(cat_dds)', function(obj){
		    //refresh_tree();
	});
	  layuiEle = layui.element;
		layuiEle.on('tab', function(data)
			{
				var ifrm= null ;
				if(data.index==0)
				{//main hmi
					ifrm = $("#if_main")[0] ;
				}
				else
				{
					var id = $(this).attr('lay-id');
					ifrm = $("#if_"+id)[0] ;
				}
				if(ifrm!=null)
				{
					curTabIF = ifrm ;
					//console.log(curTabIF) ;
				}
			});
		
		layuiEle.render();
		
	  form.render() ;
});

$(".left_ico").css("display","none")
function show_hide_left()
{//console.log($(".left").css("display"))
	if($(".left").css('display')=='none')
	{
		$(".left").css("display","block");
		$(".right").css("left","300px");
		$(".left_ico").css("display","none")
		$(".layui-tab-title").css("left","0px")
	}
	else
	{
		$(".left").css("display","none");
		$(".right").css("left","0px");
		$(".left_ico").css("display","")
		$(".layui-tab-title").css("left","50px")
	}
		
}

function add_tab(id,title,u)
{
	var oldif = document.getElementById("if_"+id) ;
	if(oldif!=null)
	{
		layuiEle.tabChange('tab_editor', id);
		return ;
	}

	layuiEle.tabAdd('tab_editor', {
		    id:id,title: title
		    ,content:"<iframe class='ptab_if' id='if_"+id+"' src='"+u+"' style='width:100%;height:100%;border:0px;'></iframe>"
		});
	resize_iframe_h();
	layuiEle.tabChange('tab_editor', id);
}
function resize_iframe_h()
{
	   var h = $(window).height()-41;
	   $(".ptab_if").css("height",h+"px");
	   //$("iframe").css("height",h+"px");
}

//add_tab("sdfsdf","asdfasdf","./abc.jsp")

function on_sel_tree()
{
	$("#btn_sel_tree").css("border-color","#03a8d8");
	$("#btn_sel_list").css("border-color","");
	$(".tree").css("display","block") ;
	$(".list").css("display","none") ;
}

function on_sel_list()
{
	$("#btn_sel_tree").css("border-color","");
	$(".tree").css("display","none") ;
}

function tree_init()
{
		$.jstree.destroy();
		jsTree = $('#group_tree').jstree(
				{
					'core' : {
						'data' : {
							'url' :"ecp_group_ajax.jsp?op=grp_root_tree&grp_root_id="+grp_root_id,
							"dataType" : "json",
							"data":function(node){
		                        return {"id" : node.id};
		                    }
						},
						'check_callback' : function(o, n, p, i, m) {
							if(m && m.dnd && m.pos !== 'i') { return false; }
							if(o === "move_node" || o === "copy_node") {
								if(this.get_node(n).parent === this.get_node(p).id) { return false; }
							}
							return true;
						},
						'themes' : {
							'responsive' : false,
							'variant0' : 'small',
							'stripes' : false
						},
						multiple: false
					},
					'contextmenu' : { //
						
						'items' :(node)=>{
							return get_cxt_menu(node.original) ;
		                }
					},
					'unique' : {
						'duplicate' : function (name, counter) {
							return name + ' ' + counter;
						}
					},
					'plugins' : ['state','dnd','types','contextmenu','unique']
				}
		)
		
		jsTree.on('activate_node.jstree',(e,data)=>{
			on_tree_node_sel(data.node.original)
		})
	
		jsTree.on('state_ready.jstree', function (e, data) {
		    var selns = $('#group_tree').jstree(true).get_selected(true);
		    if(selns && selns.length==1)
		    	on_tree_node_sel(selns[0].original)
		    else
		    {
		    	jsTree.jstree('select_node', grp_root_id);
		    	let selns = $('#group_tree').jstree(true).get_selected(true);
		    	if(selns && selns.length==1)
			    	on_tree_node_sel(selns[0].original)
		    }
		});
}

function get_cxt_menu(nd)
{
	let r={} ;
	//console.log("cxtmenu",nd);
	if(nd.tp=='net')
	{
		r['edit_net_detail']={op_name:"edit_net_detail",label:"<i class='fa fa-network-wired'></i><wbt:g>edit,process,graph</wbt:g>",icon:"fa fa-pencil", "separator_after": true,action:CXTMENU_ACT} ;
		r['edit_net']={op_name:"edit_net",label:"<i class='fa fa-network-wired'></i><wbt:g>edit,process</wbt:g>",icon:"fa fa-pencil", "separator_after": true,action:CXTMENU_ACT} ;
		r['del_net']={op_name:"del_net",label:"<i class='fa fa-network-wired'></i><wbt:g>del,process</wbt:g>",icon:"fa fa-times", "separator_after": true,action:CXTMENU_ACT} ;
		return r ;
	}
	if(nd.tp=='grp')
		r['edit_group']={op_name:"edit_group",label:"<i class='fa fa-folder'></i><wbt:g>edit,group</wbt:g>",icon:"fa fa-pencil", "separator_after": true,action:CXTMENU_ACT} ;
	r['add_sub_group']={op_name:"add_sub_group",label:"<i class='fa fa-folder'></i><wbt:g>add,group</wbt:g>",icon:"fa fa-plus", "separator_after": true,action:CXTMENU_ACT} ;
	r['add_sub_net']={op_name:"add_sub_net",label:"<i class='fa-solid fa-network-wired'></i><wbt:g>add,process</wbt:g>",icon:"fa fa-plus", "separator_after": true,action:CXTMENU_ACT} ;
	
	if(nd.tp=='grp')
		r['del_group']={op_name:"del_group",label:"<i class='fa fa-folder'></i><wbt:g>del,group</wbt:g>",icon:"fa fa-times", "separator_after": true,action:CXTMENU_ACT} ;
	return r ;
}

function CXTMENU_ACT(data)
{
	let inst = $.jstree.reference(data.reference);
    let nd = inst.get_node(data.reference).original;
    //console.log(nd);
	switch(data.item.op_name)
	{
	case "add_sub_group":
		add_sub_grp(nd) ;
		return ;
	case "edit_group":
		edit_grp(nd);
		return ;
	case "del_group":
		del_group(container_uid,nd.id)
		return ;
	case "add_sub_net":
		add_net(nd) ;
		return ;
	case "edit_net":
		net_add_or_edit(container_uid,nd.id)
		return ;
	case "edit_net_detail":
		add_tab("_net_"+nd.id,"<i class='fa-solid fa-network-wired'></i>"+nd.t,"./ecp_net_detail.jsp?net_uid="+nd.net_uid) ;
		return ;
	case "del_net":
		del_net(container_uid,nd.id)
		return ;
	}
}

function update_tree()
{
	let dtree = $('#group_tree').jstree(true) ;
	let selns = dtree.get_selected(true);
	dtree.deselect_node(selns);
	dtree.select_node(cur_sel_device_id);
}

var cur_sel_node = null ;

function on_tree_node_sel(n)
{
	cur_sel_node = n ;
	//console.log(n) ;
	//update_list()
}

function edit_grp(nd)
{
	if(!nd)
	{
		if(!cur_sel_node) {dlg.msg("<wbt:g>pls,select,node</wbt:g>");return;}
		nd = cur_sel_node ;
	}

	let tt = "<wbt:lang>edit,ecp,group</wbt:lang> - "+nd.path_t ;
	let grp_id = nd.id ;
	dlg.open(`./ecp_group_edit.jsp?grp=true&grp_root_id=\${grp_root_id}&grp_id=\${grp_id}`, {title:tt},
			['<wbt:lang>ok</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc) { dlg.msg(ret) ; return; }
						 let pm = {...ret,op:"grp_edit",grp_root_id:grp_root_id,grp_id:grp_id}
						 send_ajax("./ecp_group_ajax.jsp",pm,(bsucc,rr)=>{
							 if(!bsucc || rr.indexOf("succ")!=0) {dlg.msg(rr) ;return ;}
							 dlg.close();
							 refresh_tree() ;
						 });
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function add_sub_grp(nd)
{//console.log(nd);
	if(!nd)
	{
		if(!cur_sel_node) {dlg.msg("<wbt:g>pls,select,node</wbt:g>");return;}
		nd = cur_sel_node ;
	}
	let tt = "<wbt:lang>add,ecp,group</wbt:lang> - "+nd.path_t ;
	let grp_id = nd.id ;
	dlg.open("./ecp_group_edit.jsp?grp=true", {title:tt},
			['<wbt:lang>ok</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc)
						 {
							 dlg.msg(ret) ;
							 return;
						 }
						 let pm = {...ret,op:"grp_add_sub",grp_root_id:grp_root_id,grp_id:grp_id}
						 send_ajax("./ecp_group_ajax.jsp",pm,(bsucc,rr)=>{
							 if(!bsucc || rr.indexOf("succ")!=0) {dlg.msg(rr) ;return ;}
							 dlg.close();
							 refresh_tree() ;
						 });
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function del_group(mgrid,grp_id)
{
	dlg.confirm('<wbt:lang>del,this,group</wbt:lang>?',{btn:['<wbt:lang>yes</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],title:"<wbt:lang>del,confirm</wbt:lang>"},function ()
    {
			send_ajax("./ecp_group_ajax.jsp",{op:"grp_del",grp_root_id:grp_root_id,grp_id:grp_id},function(bsucc,ret){
	    		if(!bsucc || ret!='succ')
	    		{
	    			dlg.msg("<wbt:lang>del,err</wbt:lang>:"+ret) ;
	    			return ;
	    		}
	    		location.reload();
	    	}) ;
	});
}

function add_net(nd)
{// 
	if(!nd)
	{
		if(!cur_sel_node) {dlg.msg("<wbt:g>pls,select,node</wbt:g>");return;}
		nd = cur_sel_node ;
	}
	let tt = "<wbt:lang>add,ecp,process</wbt:lang> - "+nd.path_t ;
	let grp_id = nd.id ;
	dlg.open("./ecp_net_edit.jsp?container_uid="+container_uid, {title:tt},
			['<wbt:lang>ok</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc)
						 {
							 dlg.msg(ret) ;
							 return;
						 }
						 let pm = {...ret,op:"grp_add_net",grp_root_id:grp_root_id,grp_id:grp_id}
						 send_ajax("./ecp_group_ajax.jsp",pm,(bsucc,rr)=>{
							 if(!bsucc || rr.indexOf("succ")!=0) {dlg.msg(rr) ;return ;}
							 dlg.close();
							 refresh_tree() ;
						 });
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function get_sel_tree_nodes()
{
	var tns = $('#group_tree').jstree(true).get_selected(true);
	var rets=[] ;
	for(var tn of tns)
	{
		rets.push(tn.original) ;
	}
	return rets;
}

function refresh_tree()
{
	$.jstree.destroy();
	tree_init();
}

tree_init();

function open_ecp(uid)
{
	window.open("./ecp/ecp_net_detail.jsp?net_uid="+uid) ;
}

function del_net(mgrid,netid)
{
	dlg.confirm('<wbt:lang>del,this,ecp</wbt:lang>?',{btn:['<wbt:lang>yes</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],title:"<wbt:lang>del,confirm</wbt:lang>"},function ()
    {
			send_ajax("./ecp_ajax.jsp",{op:"del_net",mgr_id:mgrid,net_id:netid},function(bsucc,ret){
	    		if(!bsucc || ret!='succ')
	    		{
	    			dlg.msg("<wbt:lang>del,err</wbt:lang>:"+ret) ;
	    			return ;
	    		}
	    		location.reload();
	    	}) ;
	});
}

function net_add_or_edit(container_uid,netid)
{
	var tt = "<wbt:lang>edit,process</wbt:lang>" ;
	if(!netid)
	{
		netid ="" ;
		tt = "<wbt:lang>add,process</wbt:lang>" ;
	}
		
	dlg.open("./ecp_net_edit.jsp?container_uid="+container_uid+"&net_id="+netid,
			{title:tt},
			['<wbt:lang>ok</wbt:lang>','<wbt:lang>cancel</wbt:lang>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc)
						 {
							 dlg.msg(ret) ;
							 return;
						 }
						 ret.op="add_edit_net" ;
						 ret.container_uid = container_uid ;
						 ret.net_id = netid; 
						 send_ajax("./ecp_ajax.jsp",ret,(bsucc,rr)=>{
							 if(!bsucc || rr.indexOf("succ")!=0)
								{
									dlg.msg(rr) ;
									return ;
								}
								dlg.close();
								location.reload();
						 });
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}
</script>
</html>                                                                                                                                                                                                                            