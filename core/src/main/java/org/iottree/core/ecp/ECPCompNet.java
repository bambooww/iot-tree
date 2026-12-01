package org.iottree.core.ecp;

import org.iottree.core.util.Convert;
import org.json.JSONObject;

public class ECPCompNet extends ECPNode
{
	public static final String TP = "comp_net" ;
	
	private String ref_net_uid = null ;
	
	public ECPCompNet(ECPNet net, String id)
	{
		super(net, id,null);
	}

	@Override
	public String getNodeTP()
	{
		return TP;
	}
	
	public ECPNet getRefNet()
	{
		if(Convert.isNullOrEmpty(this.ref_net_uid))
			return null ;
		return ECPManager.getNetByUID(ref_net_uid) ;
	}

	@Override
	public JSONObject toJO()
	{
		JSONObject jo = super.toJO() ;
		jo.putOpt("ref_net_uid", ref_net_uid) ;
		return jo ;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		super.updateStructByJO(jo);
		this.ref_net_uid = jo.optString("ref_net_uid") ;
	}
	
}
