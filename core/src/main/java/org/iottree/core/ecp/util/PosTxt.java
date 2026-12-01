package org.iottree.core.ecp.util;

import org.iottree.core.util.Convert;
import org.json.JSONObject;

public class PosTxt
{
	public String name ;
	
	public String icon = null;
	
	public float ix = 0 ;
	
	public float iy = 0 ;
	
	public float r = 0 ; //ratation
	
	public String txt = null ;
	
	public PosTxt(String name)
	{
		this.name = name ;
	}
	
	public PosTxt asTxt(String txt)
	{
		this.txt = txt ;
		return this ;
	}
	
	public PosTxt asIcon(String ico)
	{
		this.icon = ico ;
		return this ;
	}
	
	public PosTxt(String name,float ix,float iy,float r,String txt)
	{
		this.name = name ;
		this.ix = ix ;
		this.iy = iy ;
		this.r = r ;
		this.txt = txt ;
	}
	
	public PosTxt(float ix,float iy,String txt)
	{
		this.ix = ix ;
		this.iy = iy ;
		this.txt = txt ;
	}
	
	public PosTxt(JSONObject jo)
	{
		this.ix = jo.getFloat("ix") ;
		this.iy = jo.getFloat("iy") ;
		this.r = jo.optFloat("r",0) ;
		this.txt = jo.optString("txt","") ;
	}
	
	public JSONObject toJO()
	{
		JSONObject r = new JSONObject().put("n", this.name).put("ix",this.ix).put("iy", this.iy)
				.put("r", this.r).putOpt("ico", this.icon).putOpt("txt", txt);
		return r ;
	}
	
	public static PosTxt parseFrom(JSONObject jo)
	{
		if(jo==null)
			return null ;
		String n = jo.optString("n") ;
		if(Convert.isNullOrEmpty(n))
			return null ;
		PosTxt pt = new PosTxt(n) ;
		pt.ix = jo.optFloat("ix",0) ;
		pt.iy = jo.optFloat("iy",0) ;
		pt.r = jo.optFloat("r",0) ;
		pt.txt = jo.optString("txt") ;
		pt.icon = jo.optString("ico") ;
		return pt ;
	}
}
