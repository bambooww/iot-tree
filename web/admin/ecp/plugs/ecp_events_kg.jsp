<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="
	org.iottree.core.*,
	org.iottree.core.util.*,
	java.io.*,org.json.*,
	java.util.*,
	java.net.*,org.iottree.core.ecp.*,
	java.util.*"%><%@ taglib uri="wb_tag" prefix="wbt"%>
<%
if(!Convert.checkReqEmpty(request, out, "uid"))
{
	response.sendRedirect("tn_null.jsp");
	//out.print("no uid input") ;
	return ;
}

String uid = request.getParameter("uid") ;
ECPNodeExt node = ECPNodeExt.getCompOrCompInsByUID(uid) ;
if(node==null)
{
	// out.print("no comp or comp ins found") ;
	response.sendRedirect("tn_null.jsp");
	return ;
}
String comp_ins_id = request.getParameter("comp_ins_id") ;
String container_uid = "" ;
String comp_uid = "" ;
boolean b_comp = "true".equalsIgnoreCase(request.getParameter("comp")) ;
ECPCompDef comp = null ;
ECPCompIns comp_ins = null ;
String title = null;
if(node instanceof ECPCompIns)
{
	comp_ins = (ECPCompIns)node ;
	comp = comp_ins.getRefComp() ;
	if(comp!=null)
		comp_uid = comp.getUID() ;
	title = comp_ins.getTitle() + "["+comp_ins.getName()+"]" ;
}
else if(node instanceof ECPCompDef)
{
	comp = (ECPCompDef)node ;
	comp_uid = comp.getUID() ;
	title = comp.getTitle() + "["+comp.getName()+"]" ;
}
else
{
	//out.print("no comp or comp ins found") ;
	response.sendRedirect("tn_null.jsp");
	return ;
}
%><!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8">
  <title></title>
<jsp:include page="../../head.jsp">
	<jsp:param value="true" name="tree"/>
</jsp:include>
    <style>
.layui-form-label{
    width: 120px;
}
.layui-input-block {
    margin-left: 140px;
    min-height: 36px;
    width:240px;
}
.layui-table-view
{
	margin-top: 1px;
}
  .layui-table-cell {
    height: auto;
    line-height: 18px;
}

.left {position: absolute;left:0px;top:0px;width:300px;height:100%;border:1px solid red;}
.right {position: absolute;left:405px;top:8px;width:450px;height:100%;border:0px solid red;margin:0px;}

.w_top {background-color:#1bad94;position0: absolute;height:23px;top0:0px;width:100%;}
.w_op {background-color:#cccccc;position0: absolute;height:23px;top0:0px;width:100%;text-align: right;}
.w_main {position: absolute;top:0px;bottom:10px;width:100%;overflow-y: auto;}

.item {border:1px solid #ccc;margin:5px;position: relative;min-height:27px;}
.item .t {position: absolute;top:5px;left:5px;font-weight:bold;}
.item .tp {position: absolute;top:5px;right:25px;}
.item .lvl {position: absolute;top:20px;left:7px;right:5px;}
.item .op {position: absolute;right:5px;top:1px;}
    </style>
</head>
<body  style="overflow: hidden;">
<div class="left" style0="top:00px;width:100%;height:99%;overflow-y:auto ;position: absolute;">
<%
	if(comp!=null)
	{
		String comp_tt = comp.getTitle() ;
%>
	  	<div class="w_top" title="" ><wbt:g>comp,evt_alm_err,def</wbt:g>:<%=comp_tt %> 
	  	</div>
<%
	if(b_comp)
	{
%>
	  	<div class="w_op" >
	  	<button id="btn_add_def" class="layui-btn layui-btn-xs layui-btn-primary" style="right:35px;top:1px;" onclick="add_evt(false)" ><i class="fa fa-plus"></i> </button>
<%--
		 <button id="btn_add_def" class="layui-btn layui-btn-xs layui-btn-primary" style="right:35px;top:1px;" onclick="add_err_def(true)" ><i class="fa fa-plus"></i> <i class="fa fa-plus"></i> </button>
--%>
	  	</div>
<%
}

	for(ECPEvent evt:comp.listCompEventsMap().values())
	{
		String evt_n = evt.getName() ;
		String evt_t = evt.getTitle() ;
		ECPEvent.TP evt_tp = evt.getTP() ;
		int lvl  = evt.getLevel() ;
%><div class="item">
	<div class="t"><span style="color:<%=evt_tp.getColor()%>"><%=evt_tp.getIcon()%> <%=evt_tp.getTitle()%> [<%=lvl%>]</span>  <%=evt_t%> - <%=evt_n%></div>
	<div class="tp"></div>
	<div class="lvl"></div>
	<div class="op">
		<button class="layui-btn layui-btn-xs layui-btn-primary" onclick="evt_del('<%=evt_n%>','<%=evt_t%>')"><i class="fa fa-times" style="color:red"></i></button>
	</div>
</div>
<%
}
%>
<br>
<%
}

if(comp_ins!=null)
{
	String comp_ins_tt = comp_ins.getTitle() ;
%>
	  		<div class="w_top" title="" ><wbt:g>local,evt_alm_err,def</wbt:g>:<%=comp_ins_tt%> -- <span id="sub_tt"></span>
			</div>
			<div class="w_op" >
	  	<button id="btn_add_def" class="layui-btn layui-btn-xs layui-btn-primary" style="right:35px;top:1px;" onclick="add_evt(false)" ><i class="fa fa-plus"></i> </button>
<%--
		 <button id="btn_add_def" class="layui-btn layui-btn-xs layui-btn-primary" style="right:35px;top:1px;" onclick="add_err_def(true)" ><i class="fa fa-plus"></i> <i class="fa fa-plus"></i> </button>
 --%>
		 <button onclick="location.reload()" class="layui-btn layui-btn-xs layui-btn-primary" ><i class="fa fa-refresh"></i></button>
	  	</div>
	<%
	for(ECPEvent evt:comp_ins.listCompInsEventsMap().values())
			{
		String evt_n = evt.getName() ;
		String evt_t = evt.getTitle() ;
		ECPEvent.TP evt_tp = evt.getTP() ;
		int lvl  = evt.getLevel() ;
	%><div class="item">
	<div class="t"><span style="color:<%=evt_tp.getColor()%>"><%=evt_tp.getIcon()%> <%=evt_tp.getTitle() %> [<%=lvl %>]</span>  <%=evt_t %> - <%=evt_n %></div>
	<div class="tp"></div>
	<div class="lvl"></div>
	<div class="op">
		<button class="layui-btn layui-btn-xs layui-btn-primary" onclick="evt_del('<%=evt_n%>','<%=evt_t%>')"><i class="fa fa-times" style="color:red"></i></button>
	</div>
</div>
	<%
	}
}
%>
</div>


<div class="right">
</div>

<script>
var comp_ins_id = "<%=comp_ins_id%>" ;
var comp_uid = "<%=comp_uid%>";
var uid = "<%=uid%>" ;
var title = "<%=title%>" ;
var form ;
var table ;

var cur_def = null ;

function exp_to_temp(def)
{
	console.log(def) ;
	
}

function add_evt(b_multi)
{
	edit_evt(null,b_multi) ;
}

function edit_evt(ob,b_multi)
{
	let op = "set_evt" ;
	let evt_n="" ;
	let tt = "["+title+"] - <wbt:g>add,evt_alm_err,def</wbt:g>";
	if(b_multi)
		tt = "["+title+"] - <wbt:g>add,multi,evt_alm_err,def</wbt:g>";
	if(ob)
	{
		evt_n = ob.n ;
		tt="["+title+"] - <wbt:g>edit,evt_alm_err,def</wbt:g>"
	}
	
	dlg.open(`ecp_evt_edit.jsp?multi=\${b_multi}`,{title:tt,w:'500px',h:'400px',input:ob},
			['<wbt:g>ok</wbt:g>','<wbt:g>cancel</wbt:g>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						if(!bsucc)
						{
							dlg.msg(ret);return ;
						}
						// console.log(ret) ;
						let pm = {op:op,uid:uid,evt_n:evt_n,multi:b_multi||false,jstr:JSON.stringify(ret)};
						send_ajax("ecp_ext_ajax.jsp",pm,(bsucc,ret)=>{
							if(!bsucc || ret.indexOf("succ")!=0)
							{
								dlg.msg(ret) ;
								return ;
							}
							dlg.close();
							location.reload();
						}) ;
					});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function evt_del(n,t)
{
	dlg.confirm('<wbt:g>confirm,del,item</wbt:g>['+t+']?',{btn:["<wbt:g>yes</wbt:g>","<wbt:g>cancel</wbt:g>"],title:"<wbt:g>del,confirm</wbt:g>"},function ()
	{
		send_ajax("ecp_ext_ajax.jsp",{op:"del_evt",uid:uid,evt_n:n},(bsucc,ret)=>{
			if(!bsucc || ret!="succ")
			{
				dlg.msg(ret) ;
				return ;
			}
			dlg.close();
			location.reload();
		}) ;
	});
}

function mgr_err_model()
{
	event.stopPropagation();
	dlg.show_over_dlg(true,"../ml/kg_device_node.jsp?cuid="+cuid+"&tree_nid="+tree_nid,
			{ratio:"80%",h:false,title:"节点[<%=title%>]故障模型"});
}
//

function syn_errdef_ml(deviceid)
{
	dlg.loading(true) ;
	send_ajax("../ml/kg_ajax.jsp",{op:"syn_device_tree",deviceid:deviceid},(bsucc,ret)=>{
		dlg.loading(false) ;
		if(!bsucc || ret!="succ")
		{
			dlg.msg(ret);return ;
		}
		dlg.msg("syn done") ;
	}) ;
}

layui.use(['form'], function()
		{
	form = layui.form;
		});



function fit_height()
{
	var hpx =($(window).height()-40);
	//dlg.msg(hpx) ;
	$("#tab_bd").css("height",hpx+"px")
}
fit_height();
$(window).resize(function(){
	fit_height();
});



</script>
</body>
</html>                                                                                                                                                                                                            