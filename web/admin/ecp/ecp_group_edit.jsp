<%@ page contentType="text/html;charset=UTF-8"%>
<%@ page import="java.util.*,
	java.io.*,
	org.iottree.core.*,
	org.iottree.core.basic.*,
	org.iottree.core.task.*,
	org.iottree.core.util.*,
	org.iottree.core.dict.*,
	org.iottree.core.comp.*,
	org.iottree.core.ecp.*
	"%><%@ taglib uri="wb_tag" prefix="wbt"%><%
	//if(!Convert.checkReqEmpty(request, out, ""))
	ECPManager mnm= ECPManager.getInstanceUA();

	String name="" ;
	String title = "" ;
	String desc="" ;
	
	boolean benable =true;
	//MNManager mnm = MNManager.getInstance(prj) ;
	String grp_root_id = request.getParameter("grp_root_id") ;
	String grp_id = request.getParameter("grp_id") ;
	boolean b_grp = "true".equals(request.getParameter("grp")) ;
	ECPGroupRoot grp_root = null;
	ECPGroup grp = null ;
	if(Convert.isNotNullEmpty(grp_root_id))
	{
		grp_root = mnm.getGroupRootById(grp_root_id) ;
		if(grp_root==null)
		{
			out.print("no group root found with id="+grp_root_id) ;
			return ;
		}
		name  = grp_root.getName() ;
		title =grp_root.getTitle() ;
		desc = grp_root.getDesc() ;
		benable = grp_root.isEnable() ;
		if(name==null) name="" ;
		if(title==null)
			title ="" ;
		if(desc==null)
			desc = "" ;
	}
	
	if(Convert.isNotNullEmpty(grp_id))
	{
		grp = grp_root.findGroupInTree(grp_id) ;
		if(grp==null)
		{
			out.print("no group found with id="+grp_id) ;
			return ;
		}
		name  = grp.getName() ;
		if(name==null) name="" ;
		title =grp.getTitle() ;
		desc = grp.getDesc() ;
		if(title==null)
			title ="" ;
		if(desc==null)
			desc = "" ;
	}
	
	String ben_chked = benable?"checked":"" ;
%>
<html>
<head>
<title>net editor</title>
<jsp:include page="../head.jsp">
	<jsp:param value="true" name="simple"/>
</jsp:include>
<script>
dlg.resize_to(600,400);
</script>
<style>
</style>
</head>
<body>
<form class="layui-form" action="">
 <div class="layui-form-item">
    <label class="layui-form-label"><wbt:lang>name</wbt:lang></label>
    <div class="layui-input-inline" style="width:200px;">
      <input type="text" name="name" id="name" value="<%=name %>"  class="layui-input"/>
    </div>
<%
if(!b_grp)
{
%>
     <div class="layui-input-inline" style="width:30px;">
      <input type="checkbox" class="layui-input" lay-skin="primary" id="enable"  <%=ben_chked %> />
    </div>
    <div class="layui-form-mid" style="width:50px;">Enable</div>
<%
}
%>
  </div>
 <div class="layui-form-item">
    <label class="layui-form-label"><wbt:lang>title</wbt:lang></label>
    <div class="layui-input-inline" style="width:60%;">
      <input type="text" name="title" id="title" value="<%=title %>"  class="layui-input"/>
    </div>
  </div>
  <div class="layui-form-item layui-form-text">
    <label class="layui-form-label"><wbt:lang>description</wbt:lang></label>
    <div class="layui-input-inline" style="width:60%;">
      <textarea name="desc" id="desc" class="layui-textarea"><%=desc %></textarea>
    </div>
  </div>
</form>
</body>
<script type="text/javascript">

layui.use('form', function(){
	  var form = layui.form;
	  form.render();
	});
	
function win_close()
{
	dlg.close(0);
}

function do_submit(cb)
{
	var n = $('#name').val();
	if(n==null||n=='')
	{
		//cb(false,'<wbt:g>pls,input,name</wbt:g>') ;
		n = "" ;
	}
	var tt = $('#title').val();
	if(tt==null||tt=='')
	{
		cb(false,'<wbt:g>pls,input,title</wbt:g>') ;
		return ;
	}
	var desc = document.getElementById('desc').value;
	if(desc==null)
		desc ='' ;
	//let benable = $("#enable").prop("checked") ;
	cb(true,{name:n,title:tt,desc:desc});
}

</script>
</html>