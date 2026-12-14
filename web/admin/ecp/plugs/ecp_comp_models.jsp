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

ECPCompDef comp = ECPCompManager.getInstance().getCompByUID(net_uid) ;
if(comp==null)
{
	out.print("no comp found with uid="+net_uid) ;
	return ;
}
String tt = comp.getTitle() ;
String container_uid = comp.getOwnerLib().getContainerUID() ;
String comp_uid = comp.getUID() ;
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
	<wbt:g>comp</wbt:g> : [<%=tt %>]
</div>
<div ></div>
<div class="prompt"></div>
</body>
<script type="text/javascript">
var comp_uid= "<%=comp_uid%>";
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

</script>
</html>                                                                                                                                                                                                                            