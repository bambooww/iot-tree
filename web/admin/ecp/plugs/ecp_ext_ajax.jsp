<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false"%>
<%@ page import="java.util.*,
				java.io.*,
				java.util.*,
				org.json.*,
				org.iottree.core.*,
				org.iottree.core.util.*,
				org.iottree.core.ecp.*,
				java.net.*"%><%!
				
%><%
if(!Convert.checkReqEmpty(request, out,"op","uid"))
		return ;
	String op = request.getParameter("op") ;
	String uid = request.getParameter("uid") ;
	ECPNodeExt nd = ECPNodeExt.getCompOrCompInsByUID(uid) ;
	if(nd==null)
	{
		out.print("no node found with uid="+uid);
		return ;
	}
	
	String evt_n = request.getParameter("evt_n") ;
	ECPEvent evt = null ;
	if(Convert.isNotNullEmpty(evt_n))
	{
		evt = nd.getNodeExtEventByName(evt_n) ;
		if(evt==null)
		{
	out.print("no event found") ;
	return ;
		}
	}
	String n = request.getParameter("n") ;
	String t = request.getParameter("t") ;
	String desc = request.getParameter("d") ;
	
	int tp_v = Convert.parseToInt32(request.getParameter("tp"), 0) ;
	ECPEvent.TP tp = ECPEvent.TP.valueOf(tp_v) ;
	int lvl =  Convert.parseToInt32(request.getParameter("lvl"), 0) ;
	String jstr = request.getParameter("jstr") ;
	JSONObject inp_jo = new JSONObject() ;
	if(Convert.isNotNullEmpty(jstr))
	{
		inp_jo = new JSONObject(jstr) ;
	}
	
	String conn_id = request.getParameter("conn_id") ;
	
	StringBuilder failedr = new StringBuilder() ;
try
{
	switch(op)
	{
	
	case "set_evt":
		if(!Convert.checkReqEmpty(request, out,"jstr"))
	return ;
		
		boolean b_multi = "true".equals(request.getParameter("multi")) ;
		int cc = 0 ;
		if(b_multi)
		{
	/*
	List<String> lns = Convert.transMultiLineStrToList(t, true, true) ;
	for(String ln:lns)
	{
		DevEDef newdef = ab.addSelfEDef("", ln, desc, tp, lvl, failedr) ;
		if(newdef!=null)
			cc ++ ;
	}*/
		}
		else
		{
	ECPEvent newdef = nd.setNodeExtEventByJO(evt_n, inp_jo, failedr) ;
	if(newdef==null)
	{
		out.print("add ECPEvent failed "+failedr) ;
		return ;
	}
	cc ++ ;
		}
		if(cc>0)
	out.print("succ="+cc) ;
		else
	out.print("add failed") ;
		return ;
	
	case "del_evt":
		if(!Convert.checkReqEmpty(request, out,"evt_n"))
	return ;
		if(nd.delNodeExtEventByName(evt_n)==null)
	out.print("del failed") ;
		else
	out.print("succ") ;
		return ;
case "exp_to_temp":
	
	return ;
default:
		out.print("unknown op="+op) ;
		return ;
	}
}
catch(Exception ee)
{
	//ee.println(ee) ;
	out.print(ee.getMessage()) ;
}
%>