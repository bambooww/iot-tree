<%@ page contentType="text/html;charset=UTF-8"%><%@ page import="java.util.*,
	java.io.*,
	org.json.*,
	org.iottree.core.*,
	org.iottree.core.task.*,
	org.iottree.core.basic.*,
	org.iottree.core.util.*,
	org.iottree.core.util.xmldata.*,
	org.iottree.core.router.*,
	org.iottree.core.dict.*,
	org.iottree.core.util.xmldata.*,
	org.iottree.core.util.web.*,
	org.iottree.core.ecp.*
	"%><%!

%><%if(!Convert.checkReqEmpty(request, out,"op"))
	return ;

String op = request.getParameter("op");
String container_uid = request.getParameter("container_uid");
String net_uid = request.getParameter("net_uid") ;

String name = request.getParameter("name") ;
String title = request.getParameter("title") ;
String desc = request.getParameter("desc") ;

String comp_ins_id = request.getParameter("comp_ins_id") ;

float x = Convert.parseToFloat(request.getParameter("x"),0) ;
float y = Convert.parseToFloat(request.getParameter("y"),0) ;

ECPNet net = null;
ECPManager mnm = null ;
ECPNetContainer net_c = null ;
if(Convert.isNotNullEmpty(net_uid))
{
	 net = ECPManager.getNetByUID(net_uid) ;
	 if(net==null)
	 {
	 	out.print("no net found") ;
	 	return ;
	 }
	 net_c = net.getBelongTo() ;
	 if(net_c instanceof ECPManager)
		 mnm = (ECPManager)net_c ;
}

if(Convert.isNotNullEmpty(container_uid))
	mnm = ECPManager.getInstanceByContainerUID(container_uid) ;

ECPCompIns comp_ins = null ;
if(Convert.isNotNullEmpty(comp_ins_id))
{
	comp_ins = net.getCompInsById(comp_ins_id) ;
	if(comp_ins==null)
	{
		out.print("no comp_ins found with comp_ins_id="+comp_ins_id) ;
		return ;
	}
}

String jstr = request.getParameter("jstr") ;
JSONObject in_jo = null ;
if(Convert.isNotNullEmpty(jstr))
	in_jo = new JSONObject(jstr) ;

String jarr_str = request.getParameter("jarr") ;
JSONArray in_jarr = null ;
if(Convert.isNotNullEmpty(jarr_str))
	in_jarr = new JSONArray(jarr_str) ;

StringBuilder failedr = new StringBuilder() ;
try
{
	switch(op)
	{
	case "set_comp_ins_tags":
		if(!Convert.checkReqEmpty(request, out, "net_uid","comp_ins_id","jarr"))
			return ;
		List<String> ps = Convert.transJSONArrayToStrList(in_jarr) ;
		int ps_num = ps!=null?ps.size():0 ;
		comp_ins.setTags(ps) ;
	
		out.print("succ="+ps_num) ;
		return ;
	default:
		out.print("unknown op="+op) ;
		return ;
	}
}
catch(Exception e)
{
	e.printStackTrace();
	out.print(e.getMessage()) ;
}%>