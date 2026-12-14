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
String title = "" ;
ECPCompManager.getInstance().getLibMap();
boolean b_dlg = "true".equalsIgnoreCase(request.getParameter("dlg")) ;
boolean b_place = "true".equalsIgnoreCase(request.getParameter("place")) ;
String libid = request.getParameter("libid") ;
if(libid==null)
	libid = "" ;
boolean b_detail = "true".equalsIgnoreCase(request.getParameter("detail")) ;
%>
<html>
<head>
<title></title>
<jsp:include page="../head.jsp">
	<jsp:param value="true" name="simple"/>
</jsp:include>
<script src="/_js/ecp/ecp.js?v=1"></script>
<style>
body {background-color: #fff;}
table {table-layout: fixed;width:100%;border:1px solid #ccc;}
.layui-table-view .layui-table td, .layui-table-view .layui-table th {
    padding: 1px 0;
}
.left {position: absolute;left:0px;top:0px;width:400px;height:100%;border:0px solid red;}
.right {position: absolute;left:405px;top:8px;width:450px;height:100%;border:0px solid red;margin:0px;}
.detail {position: absolute;left:845px;top:8px;right:0px;height:100%;border:0px solid red;margin:0px;}
.seled {color:green;font-weight: bold;}
.seled_m {color:#ffa8a4;font-weight: bold;}
.right_op {width:28%;margin-left:2px;position: absolute;right:3px;top:10px;}
.right_op .ext {width:105px;height:105px;border:1px solid #888;margin:3px;}
</style>
</head>
<body style="overflow:hidden;">
<%--
<div class="toolbar" style="width:100%;height:30px;line-height:30px;border:1px solid #ccc;text-align: center;">
	<wbt:g>comp</wbt:g>
</div>
 --%>
<div class="left">
<%
	//String css1 ="bottom:310px;top:35px;position: absolute;left:2px;right:2px;" ;
	//String css2 = "bottom:0px;height:300px;position: absolute;left:2px;right:2px;" ;
	//if(b_dlg)
	//{
	//	css1 = "width:400px;height:500px;" ;
	//	css2 = "width:400px;height:400px;position:relative" ;
	//}
%>
<fieldset id="comp_list_c" class="layui-elem-field" style="bottom:10px;top:5px;position:relative;left:2px;width:390px;height:80%;">
  <legend><wbt:g>lib</wbt:g>
  <select id="libid" lay-filter="libid" lay-ignore style="height:22px;" onchange="update_lib_comps()">
<%
    for(ECPCompLib complib:ECPCompManager.getInstance().getLibMap().values())
	{
			String cssstr = "" ;
			String tmpid = "" ;
			String clibid = complib.getLibId() ;
			String tt = complib.getLibTitle() ;
			%><option value="<%=clibid%>"><%=tt %></option><%
	}
%>
      </select><wbt:g>comp,list</wbt:g>
      - <button id="" class="layui-btn layui-btn-xs layui-btn-primary" onclick="edit_comp()" title="&nbsp;新增计算模块"><i class="fa fa-plus"></i></button>
<button id="" class="layui-btn layui-btn-xs layui-btn-primary" onclick="location.reload()" title="&nbsp;刷新"><i class="fa fa-refresh"></i></button>
	</legend>
  <div class="layui-field-box" id="" >
  <input id="search_txt"  style="height:22px;width:250px;" onkeydown="do_search(event)"/>
  <button class="layui-btn layui-btn-xs layui-btn-primary" onclick="do_search()"><i class="fa fa-search"></i></button>
	
	<table id="comps_list"  lay-filter="comps_list"  lay-size="sm" lay-even="true" style="top:1px;width:100%;height:500px;">
</table>
</div>
</fieldset>


</div>
<div class="right">
<fieldset class="layui-elem-field"  style="width:420px;top:0px;position:absolute;bottom:345px;">
  <legend><wbt:g>comp_model</wbt:g>
  <button id="" class="layui-btn layui-btn-xs layui-btn-primary" onclick="edit_comp_model()" title="&nbsp;<wbt:g>add,comp_model</wbt:g>"><i class="fa fa-plus"></i></button>
  </legend>
  <div class="layui-field-box" id="model_list_c" >
  	<table id="model_list"  lay-filter="model_list"  lay-size="sm" lay-even="true" style="top:1px;width:100%;height:100%;">
</table>
  </div>
 </fieldset>
<fieldset class="layui-elem-field"  style="width:420px;bottom:0px;height:330px;position:absolute;">
  <legend><wbt:g>preview</wbt:g></legend>
  <div class="layui-field-box" style="overflow: hidden;">
  	 <div  id="preview" style="background-color: #333;width:70%;border:1px solid red;height:90%;"></div>
  	 <div class="right_op" style="">
  	 <button class="layui-btn layui-btn-sm layui-btn-primary" style="margin:2px;" onclick="edit_comp_cur()"><wbt:g>edit</wbt:g></button>
<%
if(b_place)
{
%><button class="layui-btn layui-btn-sm layui-btn-primary" style="margin:2px;" onclick="place_comp()"><wbt:g>place</wbt:g><i class="fa fa-arrow-right"></i></button>
<%
}
%>
  	 	<div class="ext">
  	 	</div>
  	 	<div class="ext" style="margin-top:7px;">
  	 	</div>
  	 </div>
	</div>
 </fieldset>
</div>
<%
if(b_detail)
{
%>
<div class="detail">
<fieldset class="layui-elem-field"  style="width:99%;top:0px;position:absolute;bottom:5px;">
  <legend><wbt:g>detail</wbt:g>
  <button id="" class="layui-btn layui-btn-xs layui-btn-primary" onclick="()" title="&nbsp;<wbt:g>add,comp_model</wbt:g>"><i class="fa fa-plus"></i></button>
  </legend>
  <div class="layui-field-box" id="detail_c" >
  	
  </div>
 </fieldset>
</div>
<%
}
%>
</body>
<script type="text/html" id="p_toolbar">
<div class="layui-btn-group">
  <button type="button" class="layui-btn layui-btn-xs layui-btn-primary" lay-event="edit"><i class="fa-solid fa-pencil"></i></button>
&nbsp;
  <button type="button" class="layui-btn layui-btn-xs layui-btn-primary" lay-event="del"><i class="fa-solid fa-times"></i></button>
  </div>
</script>
<script type="text/javascript">
var b_dlg = <%=b_dlg%> ;
if(b_dlg)
	dlg.resize_to(860,660);
var libid = "<%=libid%>";
var ecp_shower = new ecp.ECPShower("preview");
var form;
var table;
var cur_comp = null ;
layui.use(['form','table'], function(){
	  form = layui.form;
	  form.on("select(libid)",function(obj){
		  
		  update_lib_comps()
	  })
	  if(libid)
	  	$("#libid").val(libid) ;
	  form.render();
	  
	  table = layui.table;
	  render_tb()
	  
	  update_lib_comps();
	  
	  render_model_tb() ;
});

function render_tb()
{
	  let cols = [];
	 cols.push({field:'t',title: '<wbt:g>title</wbt:g>', width:'45%'});
	 
	 //cols.push({field:'model_num',title: '<wbt:g>c_model</wbt:g>', width:'20%'});
	 cols.push({field: 'dt', title: '<wbt:g>update,dt</wbt:g>', width:'40%',templet: function(d) {
	      let dt = new Date(d.dt)
	      //console.log(d);
	      return dt.format_local('yyyy-MM-dd hh:mm');
	    }});
	 cols.push({field: 'Oper', title: '<wbt:g>oper</wbt:g>', width:"15%" ,toolbar: '#p_toolbar'}) ;
	 
	table.render({
	    elem: '#comps_list'
    	    ,height: "full-95",className: 'ellipsis-left'
    	    ,page: false,even: true,limit:100000
    	    ,cols: [cols]
    		  ,data:[]
    		  ,text: {
    		      none: 'No Data'
    		  }
    	  });
	  
	  table.on('tool(comps_list)', function(obj){ // lay-filter="mc_acc_list"
		  var data = obj.data; //cur d
		  var lay_evt = obj.event; // lay-event
		  var tr = obj.tr; //tr DOM

		  if(lay_evt === 'del')
		  {
			  del_comp(data);
		  }
		  else if(lay_evt === 'edit')
		  {
			  edit_comp(data) ;
		  }
		  else if(lay_evt==='edit_ok')
		  {
			  //set_prop_row_ok(data)
		  }
		  else if(lay_evt === 'up')
		  {
			  //updown_runblk(data,true) ;
		  }
		  else if(lay_evt === 'down')
		  {
			  //updown_runblk(data,false) ;
		  }
		});
	  table.on('row(comps_list)', function(obj)
			  {
		  var trs = $(".layui-table-body.layui-table-main tr");
		  trs.each(function(){
			  $(this).removeClass("seled") ;
		  })
		  obj.tr.addClass("seled");
				  var data = obj.data; //cur d
				  	on_sel_comp(data)
			  });
	  
	  //refresh_table(true);
}

function on_sel_comp(d)
{
	//console.log(d)
	cur_comp = d ;
	send_ajax("./ecp_comp_ajax.jsp",{op:"comp_load_by_uid",comp_uid:d.uid},(bsucc,ret)=>{
		if(!bsucc || ret.indexOf("{")!=0) {dlg.msg(ret);return;}
		let data = null;
		eval("data="+ret) ;
		preview_comp(data)
	})
	
	refresh_models();
}
	
function refresh_models()
{
	if(!cur_comp) return ;
	send_ajax("./ecp_comp_ajax.jsp",{op:"list_models",comp_uid:cur_comp.uid},(bsucc,ret)=>{
		if(!bsucc || ret.indexOf("[")!=0) {dlg.msg(ret);return;}
		let data = null;
		eval("data="+ret) ;
		model_tb_reload(data)
	})
}

function preview_comp(d)
{
	//ecp_shower = new ecp.ECPShower("preview");
	ecp_shower.drawComp(d) ;
}

function edit_comp_detail(d)
{
	window.open("./ecp_net_detail.jsp?comp=true&net_uid="+d.uid)
}

function edit_comp_cur()
{
	if(!cur_comp) {dlg.msg("no comp selected");return;}
	edit_comp_detail(cur_comp);
}

function edit_comp(d)
{
	if(event)
		event.stopPropagation();
	
	let comp_id = d?d.id:"";
	let libid = $("#libid").val() ;
	let tt = "<wbt:g>edit,comp</wbt:g>" ;
	let op = comp_id?"edit_comp":"comp_new" ;
	dlg.open("ecp_comp_edit.jsp?libid="+libid+"&compid="+(comp_id||""),
			{title:tt},
			['<wbt:g>ok</wbt:g>','<wbt:g>close</wbt:g>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc)
						 {
							 dlg.msg(ret) ;
							 return;
						 }
						 
						 ret.op=op ;
						 ret.compid = comp_id||"";
						 send_ajax("./ecp_comp_ajax.jsp",ret,(bsucc,ret)=>{
							 if(ret.indexOf("succ=")!=0)
								{
									dlg.msg(ret) ;
									return ;
								}
								dlg.close();
								update_lib_comps();
						 })
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function del_comp(nd)
{//console.log(nd) ;
	dlg.confirm('<wbt:g>del,this,comp</wbt:g>?',{btn:["<wbt:g>yes</wbt:g>","<wbt:g>cancel</wbt:g>"],title:"<wbt:g>del,confirm</wbt:g>"},function ()
	{
		send_ajax("ecp_comp_ajax.jsp",{op:"del_comp",comp_uid:nd.uid},(bsucc,ret)=>{
			if(!bsucc || ret!="succ")
			{
				dlg.msg(ret);return;
			}
			location.reload();
		})
	});
}

function tb_reload(data)
{
	table.reload("comps_list",{data:data});
	$('.pe').on('input change', function() {
		set_dirty(true)
	});
}

function update_lib_comps()
{
	let libid = $("#libid").val()
	let search_txt = $("#search_txt").val()||"" ;
	send_ajax("./ecp_comp_ajax.jsp",{op:"comp_list_by_libid",libid:libid,search_txt:search_txt},(bsucc,ret)=>{
		if(!bsucc || ret.indexOf("[")!=0)
		{
			dlg.msg(ret);return ;
		}
		let hds = null;
		eval("hds="+ret) ;
		tb_reload(hds)
	})
}


function render_model_tb()
{
	  let cols = [];
	 cols.push({field:'n',title: '<wbt:g>comp_model</wbt:g>', width:'40%'});
	 cols.push({field: 'fac_tt', title: '<wbt:g>fac_tt</wbt:g>', width:'23%'});
	 cols.push({field: 'sup_tt', title: '<wbt:g>sup_tt</wbt:g>', width:'22%'});
	 cols.push({field: 'Oper', title: '<wbt:g>oper</wbt:g>', width:"15%" ,toolbar: '#p_toolbar'}) ;
	 
	table.render({
	    elem: '#model_list'
    	    ,height: "full-410",className: 'ellipsis-left'
    	    ,page: false,even: true,limit:100000
    	    ,cols: [cols]
    		  ,data:[]
    		  ,text: {
    		      none: 'No Data'
    		  }
    	  });
	  
	  table.on('tool(model_list)', function(obj){ // lay-filter="mc_acc_list"
		  var data = obj.data; //cur d
		  var lay_evt = obj.event; // lay-event
		  var tr = obj.tr; //tr DOM

		  if(lay_evt === 'del')
		  {
			  del_comp_model(data);
		  }
		  else if(lay_evt === 'edit')
		  {
			  edit_comp_model(data) ;
		  }
		  
		});
	  table.on('row(model_list)', function(obj)
			  {
		  var trs = $(".layui-table-body.layui-table-main tr");
		  trs.each(function(){
			  $(this).removeClass("seled_m") ;
		  })
		  obj.tr.addClass("seled_m");
				  var data = obj.data; //cur d
				  	on_sel_comp_mode(data)
			  });
	  
	  //refresh_table(true);
}

function on_sel_comp_mode(cm)
{
	console.log("on_sel_comp_mode",cm) ;
}

function model_tb_reload(data)
{
	table.reload("model_list",{data:data});
}

function del_comp_model(md)
{
	if(event)
		event.stopPropagation();
	dlg.confirm('<wbt:g>del,this,comp_model</wbt:g>?',{btn:["<wbt:g>yes</wbt:g>","<wbt:g>cancel</wbt:g>"],title:"<wbt:g>del,confirm</wbt:g>"},function ()
			{
				send_ajax("ecp_comp_ajax.jsp",{op:"del_model",comp_uid:md.comp_uid,model_id:md.id},(bsucc,ret)=>{
					if(!bsucc || ret!="succ")
					{
						dlg.msg(ret);return;
					}
					refresh_models();
				})
			});
}

function edit_comp_model(md)
{
	if(event)
		event.stopPropagation();
	if(!cur_comp) {dlg.msg("<wbt:g>pls,select,comp</wbt:g>");return;}

	let comp_uid = cur_comp?cur_comp.uid:"" ;
	if(md)
		comp_uid = md.comp_uid ;
	let model_id = md?md.id:"" ;
	let tt = md?"<wbt:g>edit,comp_model</wbt:g>":"<wbt:g>add,comp_model</wbt:g>" ;
	dlg.open(`ecp_comp_model_edit.jsp?comp_uid=\${comp_uid}&model_id=\${model_id}`,
			{title:tt},
			['<wbt:g>ok</wbt:g>','<wbt:g>close</wbt:g>'],
			[
				function(dlgw)
				{
					dlgw.do_submit((bsucc,ret)=>{
						 if(!bsucc)
						 {
							 dlg.msg(ret) ;
							 return;
						 }
						 
						 send_ajax("./ecp_comp_ajax.jsp",{op:"set_model",comp_uid:comp_uid,model_id:model_id,jstr:JSON.stringify(ret)},(bsucc,ret)=>{
							 if(ret.indexOf("succ")!=0)
								{
									dlg.msg(ret) ;
									return ;
								}
								dlg.close();
								refresh_models();
						 })
				 	});
				},
				function(dlgw)
				{
					dlg.close();
				}
			]);
}

function set_dirty(b)
{
	if(b)
	{
		b_dirty = true;
		$("#btn_set_to_node").css("background-color","yellow") ;
	}
	else
	{
		b_dirty = false;
		$("#btn_set_to_node").css("background-color","") ;
	}
	
}

function place_comp()
{
	let comp_def = ecp_shower.getECPCompDef();
	if(!comp_def) {dlg.msg("<wbt:g>pls,select,comp</wbt:g>");return;}
	//console.log(parent.location.href,b_dlg);
	if(parent && parent.placeCompIns)
		parent.placeCompIns(comp_def)
	if(b_dlg)
		dlg.show_over_dlg(false);
}

function win_close()
{
	dlg.close(0);
}

function get_input_val(id,defv,bnum)
{
	var n = $('#'+id).val();
	if(n==null||n=='')
	{
		return defv ;
	}
	if(bnum)
		return parseInt(n);
	return n;
}

function do_search(evt)
{
	if(evt)
	{//return
		if(evt.keyCode!=13) return ;
	}
	let stxt = $("#search_txt").val() ;
	update_lib_comps() ;
}

function resize_iframe_h()
{
	   var h = $(window).height() -10;
	   $("#comp_list_c").css("height",(h)+"px");
	   $(".left").css("height",h+"px");
	   $(".right").css("height",h+"px");
	   $("#comps_list").css("height",h+"px");
	   $("#model_list_c").css("height",(h-400)+"px");
	   $("#model_list").css("height",(h-400)+"px");
}

var resize_cc = 0 ;
$(window).resize(function(){
	resize_iframe_h();
	
	});
resize_iframe_h()
</script>
</html>                                                                                                                                                                                                                            