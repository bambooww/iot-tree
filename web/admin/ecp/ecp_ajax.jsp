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

%><%

if(!Convert.checkReqEmpty(request, out,"op"))
	return ;

String op = request.getParameter("op");
String container_uid = request.getParameter("container_uid");
String net_uid = request.getParameter("net_uid") ;
String netid = request.getParameter("net_id") ;
String itemid = request.getParameter("itemid") ;
String nodeid = request.getParameter("nodeid") ;
String moduleid= request.getParameter("moduleid") ;
String name = request.getParameter("name") ;
String title = request.getParameter("title") ;
String desc = request.getParameter("desc") ;
String fulltp = request.getParameter("fulltp") ;

String comp_libid = request.getParameter("comp_libid") ;
String comp_id = request.getParameter("comp_id") ;
String comp_uid = request.getParameter("comp_uid") ;

String cxt_uid = request.getParameter("cxt_uid") ;

String tp = request.getParameter("tp") ;
float x = Convert.parseToFloat(request.getParameter("x"),0) ;
float y = Convert.parseToFloat(request.getParameter("y"),0) ;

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

ECPNet net = null;
ECPManager mnm = ECPManager.getInstanceUA() ;
//ECPNetContainer net_c = null ;
if(Convert.isNotNullEmpty(net_uid))
{
	 net = mnm.getNetByUID(net_uid) ;
	 if(net==null)
	 {
	 	out.print("no net found") ;
	 	return ;
	 }
	 //net_c = net.getBelongTo() ;
	 //if(net_c instanceof ECPManager)
	//	 mnm = (ECPManager)net_c ;
}

if(Convert.isNotNullEmpty(container_uid))
	mnm = ECPManager.getInstanceByContainerUID(container_uid) ;

ECPNode node=  null ;
ECPBase item = null ;
if(Convert.isNotNullEmpty(itemid))
{
	item = net.getNodeById(itemid);
	if(item==null)
	{
		out.print("no item found with id="+itemid) ;
		return ;
	}
}
if(Convert.isNotNullEmpty(nodeid))
{
	node = net.getNodeById(nodeid) ;
	if(node==null)
	{
		out.print("no node found with id="+nodeid) ;
		return ;
	}
}

ECPCompDef comp = null ;
if(Convert.isNotNullEmpty(comp_uid))
{
	comp = ECPCompManager.getInstance().getCompByUID(comp_uid) ;
	if(comp==null)
	{
		out.print("no comp found with comp_uid="+comp_uid) ;
		return ;
	}
}

String jstr = request.getParameter("jstr") ;
JSONObject in_jo = null ;
if(Convert.isNotNullEmpty(jstr))
	in_jo = new JSONObject(jstr) ;

StringBuilder failedr = new StringBuilder() ;
try
{
	switch(op)
	{
	case "add_edit_net":
		if(!Convert.checkReqEmpty(request, out, "grp_root_id","name"))
			return ;
		boolean benable = !"false".equals(request.getParameter("enable")) ;
	
			if(Convert.isNullOrEmpty(netid))
			{
				if(!Convert.checkReqEmpty(request, out, "grp_id"))
					return ;
				grp_root.createNewNet(grp,name, title, desc,benable) ;
			}
			else
				grp_root.updateNet(netid, name, title, desc,benable);
			out.print("succ") ;
		
		return ;
		
	case "del_net":
		if(!Convert.checkReqEmpty(request, out,"grp_root_id", "net_id"))
			return ;
		try
		{
			grp_root.delNet(netid);
			out.print("succ") ;
		}
		catch(Exception e)
		{
			out.print(e.getMessage()) ;
		}
		return ;
	case "load_net":
		if(!Convert.checkReqEmpty(request, out, "net_uid"))
			return ;
		net.renderOut(out);
		return ;
	case "net_save_basic": //只保存布局信息
		if(!Convert.checkReqEmpty(request, out, "net_uid","jstr"))
			return ;
		
		if(!net.updateStructByJO(in_jo,failedr))
		{
			out.print(failedr.toString()) ;
		}
		else
		{
			net.save();
			out.print("succ") ;
		}
		return ;
	case "list_net_json":
		//if(!Convert.checkReqEmpty(request, out, "grp_root_id"))
		//	return ;
		ECPManager ecp_mm = ECPManager.getInstanceUA();//.getInstanceByContainerUID(container_uid) ;
		//if(ecp_mm==null)
		//{
		//	out.print("no ecp mgr found with container id="+container_uid);
		//	return ;
		//}
		JSONArray jarr = new JSONArray() ;
		for(ECPGroupRoot groot:ecp_mm.listGroupRootMap().values())
		{
			String root_t = groot.getTitle() ;
			for(ECPNet n:groot.listNets())
			{
				jarr.put(new JSONObject().put("id",n.getUID()).put("title",n.getPathTitle()+"["+n.getName()+"]")) ;
			}
		}
		jarr.write(out) ;
		return ;
	case "update_net_compins_by_comp":
		if(!Convert.checkReqEmpty(request, out, "net_uids","comp_uid"))
			return ;
		List<String> nuids = Convert.splitStrWith(request.getParameter("net_uids"), ",") ;
		int net_cc = 0 ;
		int cc = 0 ;
		for(String nuid:nuids)
		{
			ECPNet nnn = mnm.getNetByUID(nuid) ;
			if(nnn==null)
				continue ;
			int rc = nnn.updateCompInsByComp(comp);
			net_cc ++ ;
			cc += rc ;
		}
		out.print("succ="+cc) ;
		return ;
	case "del_by_ids":
		if(!Convert.checkReqEmpty(request, out,"net_id", "ids"))
			return ;
		String ids = request.getParameter("ids") ;
		List<String> idlist = Convert.splitStrWith(ids, ",") ;
		try
		{
			int r = net.removeItemByIds(idlist) ;
			if(r>0)
				out.print("succ") ;
			else
				out.print("no_item_del") ;
		}
		catch(Exception e)
		{
			out.print(e.getMessage()) ;
		}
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