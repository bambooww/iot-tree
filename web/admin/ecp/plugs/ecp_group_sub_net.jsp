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
if(!Convert.checkReqEmpty(request, out, "net_uid"))
	return ;

String net_uid = request.getParameter("net_uid") ;
ECPNet net = ECPManager.getInstanceUA().getNetByUID(net_uid) ;
if(net==null)
{
	out.print("no net found") ;
	return ;
}

ECPGroup owner_pg = net.getOwner() ;
if(owner_pg==null)
{
	response.sendRedirect("tn_null.jsp") ;
	return ;
}
String title = net.getTitle() + "["+net.getName()+"]" ;
List<ECPGroup> pgs = owner_pg.listOffspringGroups() ;
pgs.add(0, owner_pg) ;
%>
<html>
<head>
<title></title>
<jsp:include page="../../head.jsp">
	<jsp:param value="true" name="simple"/>
</jsp:include>
<script src="/_js/ecp/ecp.js?v=1"></script>
<style>
.layui-table-view .layui-table td, .layui-table-view .layui-table th {
    padding: 1px 0;
}
.ellipsis-left {
    text-overflow: ellipsis;
    white-space: nowrap;
    overflow: hidden;
    direction: rtl;
}
.seled {background-color: #aaaaaa;}
.b_set {background-color: yellow;}
button {border:1px solid #ccc;}

.pg {border:1px solid #ccc;margin:2px;border-radius: 3px;}
.pg .p {background-color: #aaa;}
.pg .net {border:1px solid green;margin:5px;cursor: pointer;padding:6px;}
.prompt {color:#1d7983;}
</style>
</head>
<body style="overflow: hidden;">
<div class="toolbar" style="width:100%;height:30px;line-height:30px;border:1px solid #ccc;text-align: center;">
	<wbt:g></wbt:g><%=owner_pg.getPathTitle() %>
</div>
<%
JSONObject sub_net_id2ios = new JSONObject() ;
for(ECPGroup pg:pgs)
{
	String patht = pg.getPathTitleInGrp(owner_pg) ;
	Map<String,ECPNet> nets = pg.getId2NetMap() ;
	if(nets==null||nets.size()<=0)
		continue ;
%><div class="pg">
	<div class="p">~<%=patht %></div>
	<div class="nets">
<%
	for(ECPNet nn:nets.values())
	{
		if(nn==net) continue ;
		
		String tmp_nid = nn.getId() ;
		String nett = nn.getTitle() ;
		String netn = nn.getName() ;
		String n_uid = nn.getUID() ;
		
		JSONArray entry_ios = nn.calcPortEntryIODefs(200,120) ;
		//LinkedHashMap<String,ECPNetPort> id2port = nn.getId2NetPort();
		sub_net_id2ios.put(tmp_nid,entry_ios) ;
%>
	<div class="net" id="<%=n_uid%>" draggable='true' ondragstart='drag(event)'  
		sub_net_id="<%=tmp_nid %>" net_tt="<%=nett %>" net_n="<%=netn %>"
		><i class='fa fa-network-wired'></i> <%=nett %> - [<%=netn %>]</div>
<%
	}
%>
	</div>
</div>
<%
}
%>
<div class="prompt"><wbt:g>dnd_subprocess</wbt:g></div>
</body>
<script type="text/javascript">
var net_uid= "<%=net_uid%>";
var sub_net_id2ios = <%=sub_net_id2ios%> ;
var b_dirty = false;
var form;

layui.use(['form','table'], function(){
	  form = layui.form;
	  form.render();

	  update_ui();
});

function update_ui()
{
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

function drag(ev)
{
	var tar = $(ev.target);
	let x = ev.offsetX ;
	let y = ev.offsetY ;
	let sub_net_id = tar.attr("sub_net_id") ;
	let net_tt=tar.attr("net_tt") ;
	let net_n=tar.attr("net_n") ;
	let net_entry_ios = sub_net_id2ios[sub_net_id] ;
	let r = {_val:{sub_net_id:sub_net_id,net_tt:net_tt,net_n:net_n,net_entry_ios:net_entry_ios},_tp:"sub_net"};
	ecp.util.setDragEventData(ev,r);
}

</script>
</html>                                                                                                                                                                                                                            