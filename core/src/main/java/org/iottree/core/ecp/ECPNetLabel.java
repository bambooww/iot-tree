package org.iottree.core.ecp;

import org.iottree.core.ecp.util.PtId;
import org.iottree.core.util.Convert;
import org.json.JSONObject;

public class ECPNetLabel extends ECPBase
{
	ECPNet net;
	
	float x = 0 ;
	
	float y = 0 ;
	
	PtId jt_ptid = null ;
	
	public ECPNetLabel(ECPNet net,String id,String name)
	{
		super(id);
		this.net = net ;
		this.setName(name);
	}
	
	public PtId getPtJtId()
	{
		return this.jt_ptid ;
	}
	
	public String getJtID()
	{
		if(this.jt_ptid==null)
			return null ;
		return this.jt_ptid.id ;
	}

	@Override
	public boolean removeMe()
	{
		return this.net.removeLabelById(this.getId())!=null;
	}

	public JSONObject toJO()
	{
		JSONObject ret = super.toJO() ;
		ret.put("x",this.x).put("y", this.y) ;
		if(this.jt_ptid!=null)
			ret.putOpt("jt_ptid", this.jt_ptid.toJO()) ;
		return ret ;
	}
	
	public boolean fromJO(JSONObject jo)
	{
		if(!super.fromJO(jo)) return false;
		this.x = jo.optFloat("x",0) ;
		this.y = jo.optFloat("y",0) ;
		JSONObject tmpjo = jo.optJSONObject("jt_ptid") ;
		if(tmpjo!=null)
		{
			this.jt_ptid = PtId.parseFrom(tmpjo) ;
		}
		
		return true ;
	}
}
