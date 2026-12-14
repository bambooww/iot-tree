package org.iottree.core.ecp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.ecp.util.Point;
import org.iottree.core.ecp.util.Size;
import org.iottree.core.ecp.util.SubPM;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Process Unit (过程单元)
 * 
 * @author jason.zhu
 */
public abstract class ECPNode extends ECPBase //extends ECPJtSet
{
	ECPNet net;
	
	float x = 0 ;
	
	float y = 0 ;
	
	float w = 100 ;
	
	float h = 100 ;
	
	boolean bEnable = true ;
	
	boolean hide_rect = false;
	
	protected LinkedHashMap<String,ECPInOut> inouts = new LinkedHashMap<>() ;
	
	protected LinkedHashMap<String,SubPM> inner_dis = new LinkedHashMap<>() ;
	
	private ArrayList<ECPPropsPlugin> plugins = new ArrayList<>() ;
	
	// for client show only,not server using
	private JSONArray hmicomps = null;
	
	public ECPNode(ECPNet net,String id,ECPNode cp_nd)
	{
		super(id) ;
		
		this.net = net ;
		
		if(cp_nd!=null)
		{
			this.setBasic(cp_nd.getTitle(), cp_nd.getDesc());
			this.w = cp_nd.w ;
			this.h = cp_nd.h ;
			this.bEnable = cp_nd.bEnable ;
			
			for(ECPInOut io:cp_nd.inouts.values())
			{
				ECPInOut newio = io.copyMe(this) ;
				inouts.put(newio.getId(),newio) ;
			}
			
			for(SubPM ii:cp_nd.inner_dis.values())
			{
				SubPM newii = ii.copyMe() ;
				inner_dis.put(newii.getId(),newii) ;
			}
		}
	}
	
	
	public final ECPNet getNet()
	{
		return this.net ;
	}
	
//	@Override
//	public String getTP()
//	{
//		return TP;
//	}
	
	public abstract String getNodeTP() ;
	
	public float getX()
	{
		return this.x ;
	}
	
	public float getY()
	{
		return this.y ;
	}
	
	public Point getPos()
	{
		return new Point(this.x,this.y) ;
	}
	
	public float getW()
	{
		return this.w ;
	}
	
	public float getH()
	{
		return this.h ;
	}
	
	public Size getSize()
	{
		return new Size(this.w,this.h) ;
	}
	
	public boolean isEnable()
	{
		return this.bEnable ;
	}
	

	public LinkedHashMap<String,ECPInOut> getInOuts()
	{
		return this.inouts ;
	}
	
	public ECPInOut getInOutById(String id)
	{
		return this.getInOuts().get(id) ;
	}
	
	public ECPInOut getInOutByName(String n)
	{
		for(ECPInOut jt:this.getInOuts().values())
		{
			if(n.equals(jt.getName()))
				return jt ;
		}
		return null ;
	}
	
	public LinkedHashMap<String,SubPM> getInnerItems()
	{
		return this.inner_dis ;
	}
	
//	public ECPInnerItem getInnerItemById(String id)
//	{
//		return this.getInnerItems().get(id) ;
//	}
//	
//	public ECPInnerItem getInnerItemByName(String n)
//	{
//		for(ECPInnerItem jt:this.getInnerItems().values())
//		{
//			if(n.equals(jt.getName()))
//				return jt ;
//		}
//		return null ;
//	}

	public ECPInOut removeInOut(String id)
	{
		return this.getInOuts().remove(id);
	}
	
//	public ECPInnerItem removeInnerItem(String id)
//	{
//		return this.getInnerItems().remove(id) ;
//	}
	
	public List<ECPPropsPlugin> getPlugins()
	{
		return this.plugins ;
	}
	
	public ECPPropsPlugin getPluginById(String id)
	{
		for(ECPPropsPlugin jt:this.plugins)
		{
			if(id.equals(jt.getId()))
				return jt ;
		}
		return null ;
	}
	
	public ECPPropsPlugin removePlugin(String id)
	{
		ECPPropsPlugin io = getPluginById(id) ;
		if(io==null)
			return null ;
		if(this.plugins.remove(io))
			return io;
		return null ;
	}
	
	protected void onAfterLoaded()
	{}
	
	@Override
	public boolean removeMe() throws Exception
	{
		return this.getNet().removeNodeById(this.getId())!=null ;
	}
	
	public JSONObject toJO()
	{
		JSONObject ret = super.toJO() ;
		ret.put("tp", this.getNodeTP()).put("x", this.x).put("y", this.y)
				.put("w", this.w).put("h", this.h).put("en", bEnable) ;
		
		ret.put("hide_rect", this.hide_rect) ;
		
		JSONArray inout_jarr = new JSONArray() ;
		ret.put("inouts", inout_jarr) ;
		for(ECPInOut io:this.inouts.values())
			inout_jarr.put(io.toJO()) ;
		
		JSONArray inner_jarr = new JSONArray() ;
		ret.put("inner_dis", inner_jarr) ;
		for(SubPM ii:this.inner_dis.values())
			inner_jarr.put(ii.toJO()) ;
		
		JSONArray plugins_jarr = new JSONArray() ;
		ret.put("plugins", plugins_jarr) ;
		for(ECPPropsPlugin io:this.plugins)
			plugins_jarr.put(io.toJO()) ;
		
		ret.putOpt("hmicomps", hmicomps) ;
		return ret ;
	}
	
	public boolean fromJO(JSONObject jo)
	{
		updateStructByJO(jo);
		return true;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		super.fromJO(jo) ;
		//super.updateStructByJO(jo);
		this.x = jo.optFloat("x",0);
		this.y = jo.optFloat("y",0);
		this.w = jo.optFloat("w",100);
		this.h = jo.optFloat("h",100);
		this.bEnable = jo.optBoolean("en",true) ;
		this.hide_rect = jo.optBoolean("hide_rect",false) ;
		
		updateByTemp(jo) ;
	}
	
	void updateByTemp(JSONObject jo)
	{// for comp ins using
		this.w = jo.optFloat("w",100);
		this.h = jo.optFloat("h",100);
		this.hide_rect = jo.optBoolean("hide_rect",false) ;
		
		JSONArray inout_jarr = jo.optJSONArray("inouts") ;
		LinkedHashMap<String,ECPInOut> ios = new LinkedHashMap<>() ;
		if(inout_jarr!=null)
		{
			int n = inout_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = inout_jarr.getJSONObject(i);
				String tmpid = tmpjo.optString("id") ;
				if(Convert.isNullOrEmpty(tmpid))
					continue ;
				ECPInOut io = new ECPInOut(this,tmpid) ;
				if(io.fromJO(tmpjo))
					ios.put(io.getId(),io) ;
			}
		}
		this.inouts = ios ;
		
		JSONArray inner_jarr = jo.optJSONArray("inner_dis") ;
		LinkedHashMap<String,SubPM> iis = new LinkedHashMap<>() ;
		if(inner_jarr!=null)
		{
			int n = inner_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = inner_jarr.getJSONObject(i);
				SubPM ii = SubPM.createFrom(tmpjo) ;
				if(ii==null)
					continue ;
				iis.put(ii.getId(),ii) ;
			}
		}
		this.inner_dis = iis ;
		
//		JSONArray plugin_jarr = jo.optJSONArray("plugins") ;
//		ArrayList<ECPPropsPlugin> pgs = new ArrayList<>() ;
//		if(plugin_jarr!=null)
//		{
//			int n = plugin_jarr.length() ;
//			for(int i = 0 ; i < n ; i ++)
//			{
//				JSONObject tmpjo = plugin_jarr.getJSONObject(i);
//				String tmpid = tmpjo.optString("id") ;
//				if(Convert.isNullOrEmpty(tmpid))
//					continue ;
//				ECPPropsPlugin io = new ECPPropsPlugin(this,tmpid) ;
//				if(io.fromJO(tmpjo))
//					pgs.add(io) ;
//			}
//		}
//		this.plugins = pgs ;
		
		this.hmicomps = jo.optJSONArray("hmicomps") ;
	}
}
