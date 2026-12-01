package org.iottree.core.ecp.run;

import org.iottree.core.ecp.ECPCompIns;
import org.iottree.core.util.Convert;
import org.json.JSONObject;

public class RunBlkIns 
{
	String id ;
	
	String title ;
	
	String ref_RunBlk_tp = "" ;
	
	ECPCompIns owner ;
	
	private RunBlk ref_ru = null ;
	
	public RunBlkIns(ECPCompIns owner,String id)
	{
		this.owner = owner ;
		this.id = id ;
	}
	
	public ECPCompIns getOwner()
	{
		return this.owner ;
	}
	
	public String getId()
	{
		return this.id ;
	}
	
	public String getTitle()
	{
		return this.title ;
	}
	
	public String getRefRunBlkTP()
	{
		return this.ref_RunBlk_tp;
	}
	
	public RunBlk getRefRunBlk()
	{
		if(this.ref_ru!=null)
			return this.ref_ru ;
		
		return this.ref_ru = RunManager.getInstance().getBlkTP(this.ref_RunBlk_tp);//.getRunBlkByTP(ref_RunBlk_tp) ;
	}
	
	public JSONObject toJO()
	{
		return new JSONObject().put("id", this.id).putOpt("t", this.title)
				.put("ref_RunBlk_tp",this.ref_RunBlk_tp) ;
	}
	
	public static RunBlkIns createFromJO(ECPCompIns owner,JSONObject jo)
	{
		String id = jo.optString("id") ;
		if(Convert.isNullOrEmpty(id))
			return null ;
		RunBlkIns r = new RunBlkIns(owner,id) ;
		r.title = jo.optString("t") ;
		r.ref_RunBlk_tp = jo.optString("ref_RunBlk_tp") ;
		return r ;
	}
}
