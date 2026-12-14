<%@ page contentType="text/html;charset=UTF-8"%><%@ page import="java.util.*,
	java.io.*,org.json.*,
	org.iottree.core.*,
	org.iottree.core.util.*,
	org.iottree.core.ecp.*
	"%><%!

%><%
if(!Convert.checkReqEmpty(request, out,"op"))
	return ;

String op = request.getParameter("op");
String grp_root_id = request.getParameter("grp_root_id");
ECPGroupRoot grp_root = null ;
ECPManager ecp_mgr = ECPManager.getInstanceUA() ;
if(Convert.isNotNullEmpty(grp_root_id))
{
	grp_root = ecp_mgr.getGroupRootById(grp_root_id) ;
	if(grp_root==null)
	{
		out.print("no group root found with id="+grp_root_id) ;
		return ;
	}
}

String grp_id = request.getParameter("grp_id") ;
ECPGroup grp = null ;
if(Convert.isNotNullEmpty(grp_id))
{
	grp = grp_root.findGroupInTree(grp_id) ;
	if(grp==null)
	{
		out.print("no group found with id="+grp_id) ;
		return ;
	}
}

String name = request.getParameter("name") ;
String title = request.getParameter("title") ;
String desc = request.getParameter("desc") ;
String jarr_str = request.getParameter("jarr") ;
String jstr = request.getParameter("jstr") ;
JSONArray input_jarr = null ;
JSONObject input_jo = null ;
if(Convert.isNotNullEmpty(jarr_str))
	input_jarr = new JSONArray(jarr_str) ;
if(Convert.isNotNullEmpty(jstr))
	input_jo = new JSONObject(jstr) ;

JSONObject tmpjo = null ;
StringBuilder failedr = new StringBuilder() ;

try
{
	switch(op)
	{
	case "grp_root_tree":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id"))
			return ;
		tmpjo = grp_root.toRenderTreeJO() ;
		tmpjo.write(out) ;
		return ;
	case "grp_root_del":
		return ;
	case "grp_root_add_edit":
		if(!Convert.checkReqEmpty(request, out, "name"))
			return ;
		boolean benable = !"false".equals(request.getParameter("enable")) ;
	
			if(Convert.isNullOrEmpty(grp_root_id))
				ecp_mgr.createNewGroupRoot(name, title, desc) ;
			else
				ecp_mgr.updateGroupRoot(grp_root_id, name, title, desc,benable);
			out.print("succ") ;
		return ;
	case "grp_add_sub":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id","grp_id","title"))
			return ;
		if(grp.addSubGroup(name, title, desc, failedr) !=null)
			out.print("succ") ;
		else
			out.print(failedr.toString()) ;
		return ;
	case "grp_edit":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id","grp_id","title"))
			return ;
		if(grp.updateMe(name, title, desc, failedr))
			out.print("succ") ;
		else
			out.print(failedr.toString()) ;
		return ;
	case "grp_add_net":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id","grp_id","title"))
			return ;
		if(grp.createNewNet(name, title, desc, failedr)!=null)
			out.print("succ") ;
		else
			out.print(failedr.toString()) ;
		return ;
	case "grp_del":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id","grp_id"))
			return ;
		if(grp.deleteMe(failedr))
			out.print("succ") ;
		else
			out.print(failedr.toString()) ;
		return ;
	}
}
catch(Exception ee)
{
	//ee.printStackTrace();
	out.print(ee.getMessage());
}
%>