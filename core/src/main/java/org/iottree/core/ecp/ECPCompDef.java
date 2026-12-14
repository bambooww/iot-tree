package org.iottree.core.ecp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * node template
 * 
 * @author jason.zhu
 *
 */
public class ECPCompDef extends ECPNodeExt implements Comparable<ECPCompDef>
{
	public static class Head implements Comparable<Head>
	{
		public ECPCompLib lib ;
		
		public String comp_id ;
		
		public String title ;
		
		public long update_dt ;
		
		Head(ECPCompLib lib,String id,String t,long dt)
		{
			this.lib = lib;
			this.comp_id = id ;
			this.title = t ;
			this.update_dt = dt ;
		}
		
		public String getUID()
		{
			return lib.getContainerUID()+"-"+this.comp_id ;
		}
		
		public JSONObject toJO()
		{
			return new JSONObject().putOpt("uid", getUID()).putOpt("id", comp_id)
					.putOpt("t", this.title).putOpt("dt", this.update_dt) ;
		}
		
		public static Head fromJO(ECPCompLib lib,JSONObject jo)
		{
			String id = jo.optString("id") ;
			if(Convert.isNullOrEmpty(id))
				return null ;
			//String uid = jo.optString("uid") ;
			String t = jo.optString("t",id) ;
			long dt = jo.optLong("dt") ;
			return new Head(lib,id,t,dt) ;
		}

		@Override
		public int compareTo(Head o)
		{
			long dv = o.update_dt-this.update_dt;
			if(dv>0) return 1 ;
			else if(dv<0) return -1 ;
			return 0 ;
		}
	}
	
	
	public static final String TP = "comp";
	
	ECPCompLib owner ;
	
	int id_cc = 0 ;
	
//	protected String init_js = null ;
//	
//	protected String loop_js = null ;
//	
//	protected String end_js = null ;
	
	// -- in ext
	
	private LinkedHashMap<String,ECPCompModel> id2model = null ;
	
	private LinkedHashMap<String,ECPProp> comp_name2prop = null;//new LinkedHashMap<>() ;
	
	private LinkedHashMap<String,ECPEvent> comp_name2evt = null ;
	
	private long up_dt = -1 ;
	
	public ECPCompDef(ECPCompLib owner,String id)
	{
		super(null, id, null);
		
		//this.setTitle(title) ;
		this.owner = owner ;
	}

	public Head getHead()
	{
		return new Head(owner,this.getId(),this.getTitle(),-1) ;
	}
	
	public ECPCompLib getOwnerLib()
	{
		return this.owner ;
	}
	
	public String getUID()
	{
		return this.owner.getContainerUID()+"-"+this.getId() ;
	}

	@Override
	public boolean removeMe() throws Exception
	{
		return this.owner.removeComp(this.getId())!=null ;
	}

	@Override
	public String getNodeTP()
	{
		return TP;
	}
	
	public long getUpDT()
	{
		return this.up_dt ;
	}
	/**
	 * list all models related to this comp
	 * @return
	 */
	public LinkedHashMap<String,ECPCompModel> listModels()
	{
		if(id2model!=null)
			return this.id2model ;
		
		try
		{
			this.loadCompExt();
		}
		catch ( Exception e)
		{
			e.printStackTrace();
		}
		return this.id2model ;
	}
	
	public ECPCompModel getModelById(String model_id)
	{
		LinkedHashMap<String,ECPCompModel> ms = this.listModels() ;
		if(ms==null)
			return null ;
		return ms.get(model_id) ;
	}
	
	// call by mgr page
	public ECPCompModel setModelByJO(String model_id,JSONObject jo,StringBuilder failedr) throws Exception
	{
		ECPCompModel cm = null ;
		LinkedHashMap<String,ECPCompModel> ms = listModels() ;
		if(Convert.isNotNullEmpty(model_id))
		{
			cm = this.getModelById(model_id) ;
			if(cm==null)
			{
				failedr.append("no model found with id="+model_id) ;
				return null ;
			}
			
			if(jo==null)
			{
				if(ms.remove(cm.getId())!=null)
					this.saveCompExt() ;
				return cm ;
			}
			cm.fromJO(jo) ;
			this.saveCompExt() ;
			return cm ;
		}
		
		cm = ECPCompModel.createFromJO(this, jo, failedr) ;
		if(cm==null)
			throw new Exception(failedr.toString()) ;
		ms.put(cm.getId(),cm) ;
		this.saveCompExt() ;
		return cm ;
	}
	
	public ECPCompModel delModelById(String model_id,StringBuilder failedr) throws Exception
	{
		return this.setModelByJO(model_id, null, failedr) ;
	}
	

	public LinkedHashMap<String,ECPProp> listCompPropsMap()
	{
		if(this.comp_name2prop!=null)
			return this.comp_name2prop ;
		
		try
		{
			this.loadCompExt();
		}
		catch ( Exception e)
		{
			e.printStackTrace();
		}
		return this.comp_name2prop ;
	}
	
	public ECPProp getCompPropByName(String prop_n)
	{
		LinkedHashMap<String,ECPProp> ms = this.listCompPropsMap() ;
		if(ms==null)
			return null ;
		return ms.get(prop_n) ;
	}
	
	public ECPProp setCompPropByJO(String prop_n,JSONObject jo,StringBuilder failedr) throws Exception
	{
		ECPProp p = null ;
		LinkedHashMap<String,ECPProp> n2p = listCompPropsMap() ;
		if(Convert.isNotNullEmpty(prop_n))
		{
			p = this.getCompPropByName(prop_n) ;
			if(p==null)
			{
				failedr.append("no prop found with name="+prop_n) ;
				return null ;
			}
			
			if(jo==null)
			{
				n2p.remove(prop_n) ;
				this.saveCompExt() ;
				return p ;
			}
			p.fromJO(jo) ;
			this.saveCompExt() ;
			return p ;
		}
		
		p = ECPProp.createFromJO(jo, failedr) ;
		if(p==null)
			throw new Exception(failedr.toString()) ;
		n2p.put(p.name,p) ;
		this.saveCompExt() ;
		return p ;
	}
	
	public LinkedHashMap<String,ECPEvent> listCompEventsMap()
	{
		if(this.comp_name2evt!=null)
			return this.comp_name2evt ;
		
		try
		{
			this.loadCompExt();
		}
		catch ( Exception e)
		{
			e.printStackTrace();
		}
		return this.comp_name2evt ;
	}
	
	public ECPEvent getCompEventByName(String evt_n)
	{
		LinkedHashMap<String,ECPEvent> ms = this.listCompEventsMap() ;
		if(ms==null)
			return null ;
		return ms.get(evt_n) ;
	}
	
	public ECPEvent setCompEventByJO(String evt_n,JSONObject jo,StringBuilder failedr) throws Exception
	{
		ECPEvent p = null ;
		LinkedHashMap<String,ECPEvent> n2e = listCompEventsMap() ;
		if(Convert.isNotNullEmpty(evt_n))
		{
			p = this.getCompEventByName(evt_n) ;
			if(p==null)
			{
				failedr.append("no prop found with name="+evt_n) ;
				return null ;
			}
			
			if(jo==null)
			{
				n2e.remove(evt_n) ;
				this.saveCompExt() ;
				return p ;
			}
			p.fromJO(jo) ;
			this.saveCompExt() ;
			return p ;
		}
		
		p = ECPEvent.createFromJO(jo, failedr) ;
		if(p==null)
			throw new Exception(failedr.toString()) ;
		n2e.put(p.name,p) ;
		this.saveCompExt() ;
		return p ;
	}
	
	@Override
	public int compareTo(ECPCompDef o)
	{
		long dv = o.up_dt-this.up_dt;
		if(dv>0) return 1 ;
		else if(dv<0) return -1 ;
		return 0 ;
	}

	public JSONObject toJO()
	{
		JSONObject ret = super.toJO() ;
		ret.put("uid",this.getUID()) ;
		ret.put("id_cc", this.id_cc) ;
		int n = this.listModels().size() ;
		ret.put("model_num", n) ;
		ret.put("up_dt", this.up_dt) ;
//		ret.putOpt("init_js", this.init_js);
//		ret.putOpt("loop_js", this.loop_js);
//		ret.putOpt("end_js", this.end_js);
		
		
		return ret ;
	}
	
	public boolean fromJO(JSONObject jo)
	{
		if(!super.fromJO(jo))
			return false;
		this.id_cc = jo.optInt("id_cc",0) ;
		this.up_dt = jo.optLong("up_dt",-1) ;
		return true ;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		super.updateStructByJO(jo);
		this.id_cc = jo.optInt("id_cc",0) ;
		if(jo.has("up_dt"))
			this.up_dt = jo.getLong("up_dt") ;
//		this.init_js = jo.optString("init_js","");
//		this.loop_js = jo.optString("loop_js","");
//		this.end_js = jo.optString("end_js","");
		
		
	}
	
	public void save() throws Exception
	{
		this.owner.saveComp(this);
	}
	
	
	@Override
	public LinkedHashMap<String,ECPEvent> listNodeExtEventsMap()
	{
		return this.listCompEventsMap() ;
	}
	
	@Override
	public JSONObject extractNodeExtJO()
	{
		JSONObject ext_jo = super.extractNodeExtJO() ;
		LinkedHashMap<String,ECPCompModel> ms = listModels() ;
		JSONArray jarr = new JSONArray() ;
		if(ms!=null)
		{
			for(ECPCompModel m:ms.values())
			{
				jarr.put(m.toJO()) ;
			}
			ext_jo.put("models",jarr) ;
		}
		
		JSONArray prop_jarr = new JSONArray() ;
		ext_jo.put("comp_props", prop_jarr) ;
		for(ECPProp p:this.comp_name2prop.values())
			prop_jarr.put(p.toJO()) ;
		
		JSONArray evt_jarr = new JSONArray() ;
		ext_jo.put("comp_evts", evt_jarr) ;
		for(ECPEvent p:this.comp_name2evt.values())
			evt_jarr.put(p.toJO()) ;
		
		return ext_jo ;
	}
	
	@Override
	protected void injectNodeExtJO(JSONObject ext_jo)
	{
		if(ext_jo==null)
			ext_jo = new JSONObject() ;
		
		LinkedHashMap<String,ECPCompModel> ms = new LinkedHashMap<>() ;
		JSONArray jarr = ext_jo.optJSONArray("models") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				ECPCompModel cp = ECPCompModel.fromJO(this, tmpjo) ;
				if(cp==null)
					continue ;
				ms.put(cp.getId(),cp) ;
			}
		}
		this.id2model = ms ;
		
		JSONArray prop_jarr = ext_jo.optJSONArray("comp_props") ;
		LinkedHashMap<String,ECPProp> n2p = new LinkedHashMap<>() ;
		if(prop_jarr!=null)
		{
			int n = prop_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = prop_jarr.getJSONObject(i) ;
				StringBuilder failedr = new StringBuilder() ;
				ECPProp p = ECPProp.createFromJO(tmpjo,failedr) ;
				if(p==null)
					continue ;
				n2p.put(p.name,p) ;
			}
		}
		this.comp_name2prop = n2p;
		
		JSONArray evt_jarr = ext_jo.optJSONArray("comp_evts") ;
		LinkedHashMap<String,ECPEvent> n2e = new LinkedHashMap<>() ;
		if(evt_jarr!=null)
		{
			int n = evt_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = evt_jarr.getJSONObject(i) ;
				StringBuilder failedr = new StringBuilder() ;
				ECPEvent p = ECPEvent.createFromJO(tmpjo,failedr) ;
				if(p==null)
					continue ;
				n2e.put(p.name,p) ;
			}
		}
		this.comp_name2evt = n2e;
	}
	
	@Override
	public void saveNodeExt() throws Exception
	{
		this.saveCompExt() ;
	}
	
	/**
	 * models + props
	 * 
	 * @throws Exception
	 */
	public synchronized void saveCompExt() throws Exception
	{
		JSONObject ext_jo = this.extractNodeExtJO() ;
		this.owner.saveExtByCompId(this.getId(), ext_jo);
	}
	
	private synchronized void loadCompExt() throws Exception
	{
		JSONObject ext_jo = this.owner.loadExtByCompId(this.getId());
		this.injectNodeExtJO(ext_jo);
	}
}
