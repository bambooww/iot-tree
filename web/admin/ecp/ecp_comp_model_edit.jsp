<%@ page contentType="text/html;charset=UTF-8"%><%@ page import="java.util.*,
	java.io.*,org.json.*,
	org.iottree.core.*,
	org.iottree.core.util.*,
	org.iottree.core.ecp.*,org.iottree.core.ecp.util.*
	"%><%@ taglib uri="wb_tag" prefix="wbt"%><%!

%><%
	if(!Convert.checkReqEmpty(request, out,"comp_uid"))
		return ;
	String comp_uid = request.getParameter("comp_uid") ;
	String model_id = request.getParameter("model_id") ;

	ECPCompDef comp = null;
	if(Convert.isNotNullEmpty(comp_uid))
	{
		comp = ECPCompManager.getInstance().getCompByUID(comp_uid) ;
		if(comp==null)
		{
			out.print("no comp found") ;
			return ;
		}
	}
	
	ECPCompModel model = null ;
	String name ="" ;
	String bar_code= "" ;
	String unique_code= "" ;
	String fac_id ="" ;
	String fac_tt ="" ;
	String sup_id ="" ;
	String sup_tt ="" ;
	LifeTP life_tp = null ;
	long life_val = -1 ;
	String desc = "" ;
	
	
	if(Convert.isNotNullEmpty(model_id))
	{
		model = comp.getModelById(model_id) ;
		if(model==null)
		{
			out.print("no comp model found") ;
			return ;
		}
		name = model.getName() ;
		bar_code = model.getBarCode() ;
		unique_code = model.getUniqueCode() ;
		fac_id = model.getFacId() ;
		fac_tt = model.getFacTT() ;
		sup_id = model.getSupplierId() ;
		sup_tt = model.getSupplierTT() ;
		life_tp = model.lifeTP ;
		life_val = model.lifeVal ;
		
		desc = model.getDesc() ;
	}
	else
	{
		model_id = "" ;
	}
%>
<html>
<head>
<title></title>
<jsp:include page="../head.jsp">
	<jsp:param value="true" name="simple"/>
</jsp:include>
<script>
dlg.resize_to(600,600);
</script>
</head>
<body>
<form class="layui-form" action="">
<div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>comp_model</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:350px;">
      <input type="text" id="name" name="name" value="<%=name %>"  autocomplete="off" class="layui-input">
    </div>
  </div>
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>unique_code</wbt:g>:</label>
    <div class="layui-input-inline" style="width:350px;">
      <input type="text" id="unique_code" name="unique_code" value="<%=unique_code %>"  autocomplete="off" class="layui-input">
    </div>
  </div>
  
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>bar_code</wbt:g>:</label>
    <div class="layui-input-inline" style="width:350px;">
      <input type="text" id="bar_code" name="bar_code" value="<%=bar_code %>"  autocomplete="off" class="layui-input">
    </div>
  </div>
  
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>fac_id</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:200px;">
      <input type="text" id="fac_id" name="fac_id" value="<%=fac_id %>"  autocomplete="off" class="layui-input">
    </div>
    <div class="layui-form-mid"><wbt:g>title</wbt:g>:</div>
    <div class="layui-input-inline"  style="width:200px;">
      <input type="text" id="fac_tt" name="fac_tt" value="<%=fac_tt %>"  autocomplete="off" class="layui-input">
    </div>
  </div>
  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>sup_id</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:200px;">
      <input type="text" id="sup_id" name="sup_id" value="<%=sup_id %>"  autocomplete="off" class="layui-input">
    </div>
    <div class="layui-form-mid"><wbt:g>title</wbt:g>:</div>
    <div class="layui-input-inline"  style="width:200px;">
      <input type="text" id="sup_tt" name="sup_tt" value="<%=sup_tt %>"  autocomplete="off" class="layui-input">
    </div>
  </div>


  <div class="layui-form-item">
    <label class="layui-form-label"><wbt:g>life_tp</wbt:g>:</label>
    <div class="layui-input-inline"  style="width:150px;">
      <select id="life_tp" >
      	<option value="-1" > --- </option>
<%
for(LifeTP ltp:LifeTP.values())
{
	String seled = (life_tp==ltp)?"selected":"" ;
%><option value="<%=ltp.getValue()%>" <%=seled %>><%=ltp.getTitle() %></option><%
}
%>
      </select>
      </div>
      <div class="layui-form-mid"><wbt:g>life_val</wbt:g>:</div>
      <div class="layui-input-inline"  style="width:170px;">
	      <input type="number" id="life_val" name="life_val" value="<%=life_val %>"  autocomplete="off" class="layui-input">
	    </div>
    </div>

  <div class="layui-form-item">
    <label class="layui-form-label">描述:</label>
    <div class="layui-input-inline" style="width:350px;">
    <textarea id="desc"  class="layui-input" style="height:50px;"><%=desc %></textarea>
      
    </div>
  </div>
 </form>
</body>
<script type="text/javascript">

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
	let name = $('#name').val();
	if(name==null||name=='')
	{
		cb(false,'<wbt:g>pls,input,comp_model</wbt:g>') ;
		return ;
	}
	let bar_code = $("#bar_code").val() ;
	let unique_code = $("#unique_code").val() ;
	let fac_id = $("#fac_id").val() ;
	let fac_tt = $("#fac_tt").val() ;
	let sup_id = $("#sup_id").val() ;
	let sup_tt = $("#sup_tt").val() ;
	let desc = $("#desc").val() ;
	let life_tp = get_input_val("life_tp",-1,true) ;
	let life_val = get_input_val("life_val",-1,true) ;
	cb(true,{n:name,bar_code:bar_code,unique_code:unique_code,fac_id:fac_id,fac_tt:fac_tt,
		sup_id:sup_id,sup_tt:sup_tt,life_tp:life_tp,life_val:life_val,desc:desc});
}

</script>
</html>                                                                                                                                                                                                                            