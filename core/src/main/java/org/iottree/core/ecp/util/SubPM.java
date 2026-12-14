package org.iottree.core.ecp.util;

import org.iottree.core.util.Convert;
import org.json.JSONObject;

public class SubPM
{
	public String id ;
	
	public String name ;
	
	public float ix ;
	
	public float iy ;
	
	public String sub_tp ;
	
	public JSONObject pm ;
	
	public SubPM(String id)
	{
		this.id = id ;
	}
	
	public String getId()
	{
		return this.id ;
	}
	
	public SubPM copyMe()
	{
		SubPM r = new SubPM(this.id) ;
		r.name = this.name ;
		r.ix = this.ix ;
		r.iy = this.iy ;
		r.sub_tp = this.sub_tp ;
		r.pm = this.pm ;
		return r ;
	}
	
	public JSONObject toJO()
	{
		return new JSONObject().put("id", this.id).putOpt("n", this.name)
				.put("ix", this.ix).put("iy", this.iy).put("sub_tp", this.sub_tp)
				.putOpt("pm", this.pm) ;
	}
	
	public static SubPM createFrom(JSONObject jo)
	{
		if(jo==null)
			return null ;
		
		String id = jo.optString("id") ;
		if(Convert.isNullOrEmpty(id))
			return null ;
		SubPM r = new SubPM(id) ;
		r.name = jo.optString("n") ;
		r.ix = jo.optFloat("ix",0) ;
		r.iy = jo.optFloat("iy",0) ;
		r.sub_tp = jo.optString("sub_tp") ;
		r.pm = jo.optJSONObject("pm") ;
		return r ;
	}
}
