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
	
	public boolean dis_n = false;
	
	public boolean dis_t = false;
	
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
	
	public PosTxt asShow(boolean dis_n,boolean dis_t)
	{
		this.dis_n = dis_n ;
		this.dis_t = dis_t ;
		return this ;
	}
	
	public PosTxt asPos(int ix,int iy,int r)
	{
		this.ix = ix ;
		this.iy = iy ;
		this.r = r ;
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
		this.dis_n = jo.optBoolean("dis_n",false) ;
		this.dis_t = jo.optBoolean("dis_t",false) ;
	}
	
	public JSONObject toJO()
	{
		JSONObject r = new JSONObject().put("n", this.name).put("ix",this.ix).put("iy", this.iy)
				.put("r", this.r).putOpt("ico", this.icon).putOpt("txt", txt)
				.put("dis_n", dis_n).put("dis_t", dis_t);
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
		pt.dis_n = jo.optBoolean("dis_n",false) ;
		pt.dis_t = jo.optBoolean("dis_t",false) ;
		return pt ;
	}
}
