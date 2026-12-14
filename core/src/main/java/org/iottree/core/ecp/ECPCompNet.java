package org.iottree.core.ecp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * ref sub net instance
 *   sub net port --> entry
 * @author jason.zhu
 */
public class ECPCompNet extends ECPNode
{
//	/**
//	 * net port instance in this compnet
//	 * @author jason.zhu
//	 *
//	 */
//	public static class NetEntry
//	{
//		public ECPCompNet owner ;
//		
//		public String net_port_id ;
//		
//		// inner x ratio in unit [0-1]
//		public float in_x = 0 ;
//		
//		// inner y ratio in unit [0-1]
//		public float in_y = 0; 
//		
//		public int r90 = 0 ; //0-right 1-down 2-left 3-up
//		
//		private ECPNetPort net_port = null ;
//			
//		public NetEntry(ECPCompNet owner,String net_portid)
//		{
//			this.owner = owner ;
//			this.net_port_id = net_portid ;
//		}
//		
//		public ECPNetPort getNetPort()
//		{
//			if(this.net_port!=null)
//				return this.net_port ;
//			return this.net_port = owner.getRefNetPort(net_port_id) ;
//		}
//		
//		public JSONObject toJO()
//		{
//			JSONObject r = new JSONObject().put("net_port_id", this.net_port.getId());
//			r.put("ix", this.in_x).put("iy", this.in_y).put("r90", this.r90);
//			return r ;
//		}
//		
//		public static NetEntry fromJO(ECPCompNet owner,JSONObject jo)
//		{
//			String net_port_id = jo.optString("net_port_id") ;
//			if(Convert.isNullOrEmpty(net_port_id))
//				return null;
//			NetEntry ne = new NetEntry(owner,net_port_id) ;
//			ne.in_x = jo.optFloat("ix",0);
//			ne.in_y = jo.optFloat("iy",0);
//			ne.r90 = jo.optInt("r90",0) ;
//			return ne ;
//		}
//	}
	
	public static final String TP = "comp_net" ;
	
	// local or sub net
	private String ref_net_id = null ;
	
	private int r90 = 0 ; //0-right 1-down 2-left 3-up
	
//	private LinkedHashMap<String,NetEntry> netportid2entry = new LinkedHashMap<>() ;
//	
//	private ArrayList<ECPInOut> entryIOs = null ;
	
	private boolean b_refresh = false;
	
	public ECPCompNet(ECPNet net,String id,String ref_net_id)
	{
		super(net, id,null);
		this.ref_net_id = ref_net_id;
	}

	@Override
	public String getNodeTP()
	{
		return TP;
	}
	
	public ECPNet getRefNet()
	{
		if(Convert.isNullOrEmpty(this.ref_net_id))
			return null ;
		ECPGroup pg = this.getNet().getOwner() ;
		if(pg==null)
			return null ;
		
		return pg.findNetOffspringById(ref_net_id);
	}
	
	public Map<String,ECPNetPort> listRefNetPorts()
	{
		ECPNet net = this.getRefNet() ;
		if(net==null)
			return null ;
		return net.getId2NetPort() ;
	}
	
	public ECPNetPort getRefNetPort(String port_id)
	{
		ECPNet net = this.getRefNet() ;
		if(net==null)
			return null ;
		return net.getNetPortById(port_id) ;
	}
	
	@Override
	public LinkedHashMap<String,ECPInOut> getInOuts()
	{
		if(!this.b_refresh)
		{
			this.b_refresh = true;
			this.refreshEntryIO();
		}
		return super.getInOuts() ;
	}
	
	private void refreshEntryIO()
	{
		LinkedHashMap<String,ECPInOut> id2io = new LinkedHashMap<>() ;
		
		LinkedHashMap<String,ECPInOut> old_id2io = getInOuts() ;
		Map<String,ECPNetPort> id2ps = listRefNetPorts() ;
		if(id2ps!=null)
		{
			int idx = 0 ;
			for(ECPNetPort p:id2ps.values())
			{
				idx ++ ;
				String port_id = p.getId() ;
				ECPInOut io = old_id2io.get(port_id) ;
				if(io==null)
					io = new ECPInOut(this,p,idx,200,120) ;
				else
					io.updateByPort(p);
				id2io.put(io.getId(),io) ;
			}
		}
		super.inouts = id2io ;
	}
//	private synchronized void clear_cache()
//	{
//		this.entryIOs = null;
//	}

	@Override
	public JSONObject toJO()
	{
		JSONObject jo = super.toJO() ;
		jo.putOpt("ref_net_id", ref_net_id) ;
		jo.put("r90",this.r90) ;
		ECPNet net = this.getRefNet() ;
		if(net!=null)
			jo.putOpt("ref_net_tt", net.getTitle()) ;
		return jo ;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		super.updateStructByJO(jo);
		
		this.ref_net_id = jo.optString("ref_net_id") ;
		this.r90 = jo.optInt("r90",0) ;
		// this.refreshEntryIO() ;
	}
	
}
