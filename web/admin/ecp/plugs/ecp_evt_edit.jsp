<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="
	org.iottree.core.*,
	org.iottree.core.util.*,
	java.io.*,
	java.util.*,
	java.net.*,
	org.iottree.core.ecp.*,
	java.util.*"%><%@ taglib uri="wb_tag" prefix="wbt"%>
<%
	boolean b_multi = "true".equals(request.getParameter("multi")) ;
%>
<html>
<head>
<title></title>
<jsp:include page="../../head.jsp">
	<jsp:param value="true" name="simple"/>
</jsp:include>
<script>
dlg.resize_to(550,450);
</script>
</head>
<body>
<form class="layui-form" action="">
<%--
  <div class="layui-form-item">
    <label class="layui-form-label">名称:</label>
    <div class="layui-input-inline" style="width:200px;">
      <input type="text" id="n" name="n" value=""  autocomplete="off" class="layui-input">
    </div>
  </div>
   --%>
<%
if(b_multi)
{
%>
  <div class="layui-form-item">
    <label class="layui-form-label">多行标题:</label>
    <div class="layui-input-inline"  style="width:300px;">
      <textarea id="t" name="t" class="layui-input"  style="width:100%;height:100px;"></textarea>
    </div>
  </div>
<%
}
else
{
%>
<div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>name</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:300px;">
      <input type="text" id="n" name="n" value=""  autocomplete="off" class="layui-input">
    </div>
  </div>
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>title</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:300px;">
      <input type="text" id="t" name="t" value=""  autocomplete="off" class="layui-input">
    </div>
  </div>
<%
}
%>
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>type</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:200px;">
      <select id="tp" >
<%
for(ECPEvent.TP tp:ECPEvent.TP.values())
{
	String seled = (tp==ECPEvent.TP.remind)?"selected":"";
%><option value="<%=tp.getValue()%>" <%=seled %> > <%=tp.getTitle() %></option><%
}
%>
      </select>
      </div>
      <div class="layui-form-mid"><wbt:g>lvl</wbt:g>:</div>
      <div class="layui-input-inline"  style="width:70px;">
	      <input type="number" id="lvl" name="lvl" value="1"  autocomplete="off" class="layui-input">
	    </div>
    </div>
   <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>desc</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:300px;">
      <textarea id="d" name="d"  class="layui-input" style="height:50px"></textarea>
    </div>
  </div>
 </form>
</body>
<script type="text/javascript">

var inputob = dlg.get_opener_opt("input") ;
if(inputob)
{
	$("#n").val(inputob.n||"") ;
	$("#t").val(inputob.t||"") ;
	$("#d").val(inputob.d||"") ;
	$("#tp").val(inputob.tp||0) ;
	$("#lvl").val(inputob.lvl||0) ;
}
var form ;
layui.use('form', function(){
	  form = layui.form;
	  form.render() ;
});
	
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

function do_submit(cb)
{
	let t = $('#t').val();
	let n = $('#n').val();
	let d = $('#d').val();
	
	let tp = get_input_val("tp",0,true) ;
	let lvl = get_input_val("lvl",0,true) ;
	cb(true,{n:n,t:t,d:d,tp:tp,lvl:lvl});
}

</script>
</html>                                                                                                                                                                                                                            