package org.iottree.core.ecp;

import org.json.JSONObject;

public abstract class ECPBase
{
	private final String id ;
	
	protected String name ;
	
	protected String title ;
	
	protected String desc = null ;
	
	public ECPBase(String id)
	{
		this.id = id ;
	}
	
	public String getName()
	{
		return this.name ;
	}
	
	public void setName(String n)
	{
		this.name = n ;
	}
	
	public final String getId()
	{
		return id ;
	}
	
	public String getTitle()
	{
		return this.title ;
	}
	
	public final void setTitle(String t)
	{
		this.title = t; 
	}
	
	public String getDesc()
	{
		return this.desc ;
	}
	
	public final void setBasic(String t,String d)
	{
		this.title = t;
		this.desc = d ;
	}
	
	public final void setBasic(String n,String t,String d)
	{
		this.name = n ;
		this.title = t;
		this.desc = d ;
	}
	
	public abstract boolean removeMe()  throws Exception;
	
	public JSONObject toJO()
	{
		return new JSONObject().put("id",this.id).putOpt("n", this.name).put("t", this.title).putOpt("d", desc);
	}
	
	public boolean fromJO(JSONObject jo)
	{
		this.name = jo.optString("n") ;
		this.title = jo.optString("t") ;
		this.desc = jo.optString("d") ;
		return true;
	}
}
