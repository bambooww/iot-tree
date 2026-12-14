package org.iottree.core.ecp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.UAManager;
import org.iottree.core.UANode;
import org.iottree.core.UATag;
import org.iottree.core.ecp.util.PosTxt;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

public class ECPCompIns extends ECPNodeExt
{
	public static final String PN_TAGS_NUM = "tags_num" ;
	public static final String PN_INS_TT = "ins_tt" ;
	public static final String TP = "comp_ins" ;
	
	private String ref_comp_id="" ;
	
	private String ref_comp_model_id = "" ;
	
	//private boolean reverse = false;
	
	private int r90 = 0 ; //0-right 1-down 2-left 3-up
	
	private HashMap<String,PosTxt> name2postxt = new HashMap<>() ;
	
	private transient ECPCompDef refComp = null ;
	//private ArrayList<String> tag_paths = new ArrayList<>() ;
	
	// ext 
	protected LinkedHashMap<String,ECPProp> compins_name2prop = new LinkedHashMap<>() ;
	
	private List<String> tag_paths = new ArrayList<>() ;
	
	private LinkedHashMap<String,ECPEvent> compins_name2evt = new LinkedHashMap<>() ;
	
	// in member
	private transient LinkedHashMap<String,ECPProp> using_props = null;//new LinkedHashMap<>() ;
	private transient LinkedHashMap<String,ECPEvent> using_evts = null;//new LinkedHashMap<>() ;
	
	private List<UATag> ua_tags = null ;
	
	public ECPCompIns(ECPNet net, String id)
	{
		super(net, id,null);
	}

	@Override
	public String getNodeTP()
	{
		return TP;
	}
	
	public String getUID()
	{
		return this.getNet().getUID()+"-"+this.getId() ;
	}
	
	public String getRefCompId()
	{
		return this.ref_comp_id ;
	}
	
	public ECPCompDef getRefComp()
	{
		if(refComp!=null)
			return this.refComp ;
		
		if(Convert.isNullOrEmpty(this.ref_comp_id))
			return null ;
		
		return this.refComp = ECPCompManager.getInstance().findCompById(ref_comp_id) ;
	}
	
	public ECPCompModel getRefModel()
	{
		if(Convert.isNullOrEmpty(this.ref_comp_model_id))
			return null ;
		ECPCompDef c = this.getRefComp() ;
		if(c==null)
			return null ;
		return c.getModelById(this.ref_comp_model_id) ;
	}
	
	public LinkedHashMap<String,ECPProp> listCompInsPropsMap()
	{
		return this.compins_name2prop ;
	}
	
	public ECPProp getCompInsPropByName(String prop_n)
	{
		LinkedHashMap<String,ECPProp> ms = this.listCompInsPropsMap() ;
		if(ms==null)
			return null ;
		return ms.get(prop_n) ;
	}
	
	public ECPProp setPropByJO(String prop_n,JSONObject jo,StringBuilder failedr) throws Exception
	{
		ECPProp p = null ;
		LinkedHashMap<String,ECPProp> n2p = listCompInsPropsMap() ;
		if(Convert.isNotNullEmpty(prop_n))
		{
			p = this.getCompInsPropByName(prop_n) ;
			if(p==null)
			{
				failedr.append("no prop found with name="+prop_n) ;
				return null ;
			}
			
			if(jo==null)
			{
				n2p.remove(prop_n) ;
				this.saveCompInsExt() ;
				return p ;
			}
			p.fromJO(jo) ;
			this.saveCompInsExt() ;
			return p ;
		}
		
		p = ECPProp.createFromJO(jo, failedr) ;
		if(p==null)
			throw new Exception(failedr.toString()) ;
		n2p.put(p.name,p) ;
		this.saveCompInsExt() ;
		return p ;
	} 
	
	public synchronized LinkedHashMap<String,ECPProp> getUsingPropsMap()
	{
		if(this.using_props!=null)
			return this.using_props ;
		
		LinkedHashMap<String,ECPProp> ups = new LinkedHashMap<>() ;
		
		ECPCompDef c = getRefComp() ;
		if(c!=null)
			ups.putAll(c.listCompPropsMap());
		
		ups.putAll(this.compins_name2prop);
		return this.using_props = ups ;
	}
	
	public LinkedHashMap<String,ECPEvent> listCompInsEventsMap()
	{
		return this.compins_name2evt ;
	}
	
	public ECPEvent getCompInsEventByName(String evt_n)
	{
		LinkedHashMap<String,ECPEvent> ms = this.listCompInsEventsMap() ;
		if(ms==null)
			return null ;
		return ms.get(evt_n) ;
	}
	
	public ECPEvent setCompInsEventByJO(String evt_n,JSONObject jo,StringBuilder failedr) throws Exception
	{
		return setNodeExtEventByJO(evt_n,jo,failedr) ;
	}
	
	public LinkedHashMap<String,ECPEvent> getUsingEventsMap()
	{
		if(this.using_evts!=null)
			return this.using_evts ;
		
		LinkedHashMap<String,ECPEvent> ups = new LinkedHashMap<>() ;
		
		ECPCompDef c = getRefComp() ;
		if(c!=null)
		{
			var mp = c.listCompEventsMap() ;
			ups.putAll(mp);
		}
		
		if(this.compins_name2evt!=null)
			ups.putAll(this.compins_name2evt);
		return this.using_evts = ups ;
	}
	
	// run unit
	
	//public 
	
	private synchronized void clearCache()
	{
		this.using_props = null ;
		this.ua_tags = null ;
		this.using_evts = null ;
	}
	
	public List<UATag> listUATags()
	{
		if(ua_tags!=null) return ua_tags ;
		ArrayList<UATag> rets = new ArrayList<>() ;
		UAManager uam = UAManager.getInstance() ;
		if(this.tag_paths!=null)
		{
			for(String tagp:this.tag_paths)
			{
				UANode nd = uam.findNodeByPath(tagp) ;
				if(nd==null || !(nd instanceof UATag))
					continue ;
				rets.add((UATag)nd) ;
			}
		}
		return this.ua_tags = rets ;
	}
	
	public void setTags(List<String> tagpaths) throws Exception
	{
		this.tag_paths = tagpaths ;
		this.saveCompInsExt();
		clearCache() ;
	}
	
	private PosTxt getPosTxt(String n)
	{
		return this.name2postxt.get(n) ;
	}
	
	private PosTxt getOrCreatePosTxt(String n,String txt,String icon)
	{
		PosTxt pt = this.name2postxt.get(n) ;
		if(pt==null)
		{
			pt = new PosTxt(n).asTxt(txt).asIcon(icon) ;
			this.name2postxt.put(n, pt) ;
		}
		else
		{
			if(Convert.isNotNullEmpty(icon))
				pt.icon = icon ;
			pt.asTxt(txt) ;
		}
		return pt ;
	}
	
	private ArrayList<PosTxt> listPosTxt()
	{
		ArrayList<PosTxt> ret = new ArrayList<>() ;
		
		List<UATag> tags = this.listUATags() ;
		int tagn = 0 ;
		if(tags!=null)
			tagn = tags.size();
		
		PosTxt pt = getPosTxt(PN_TAGS_NUM) ;
		if(pt==null)
			pt = getOrCreatePosTxt(PN_TAGS_NUM,""+tagn,"\\uf02c").asShow(false, true) ;
		ret.add(pt) ;
		
		pt = getPosTxt(PN_INS_TT) ;
		if(pt==null)
			pt = getOrCreatePosTxt(PN_INS_TT, this.getTitle(), "").asShow(false,true).asPos(5, 15, 0) ;
		ret.add(pt) ;
		
		return ret ;
	}
	
	@Override
	public JSONObject toJO()
	{
		JSONObject jo = super.toJO() ;
		jo.put("uid",this.getUID()) ;
		jo.putOpt("ref_comp_id", ref_comp_id) ;
		ECPCompDef comp_def = this.getRefComp() ;
		if(comp_def!=null)
		{
			jo.putOpt("ref_comp_tt", comp_def.getTitle()) ;
			jo.put("w", comp_def.getW());
			jo.put("h", comp_def.getH());
		}
		jo.putOpt("ref_comp_model_id", ref_comp_model_id) ;
		// jo.putOpt("reverse", reverse) ;
		jo.put("r90",this.r90) ;

		JSONArray jarr = new JSONArray() ;
		jo.put("pos_txts", jarr) ;
		for(PosTxt pt:this.listPosTxt())
		{
			jarr.put(pt.toJO()) ;
		}
		
		return jo ;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		float w = this.getW() ;
		float h = this.getH() ;
		
		super.updateStructByJO(jo);
		
		this.w = w ;
		this.h = h ;//w h cannot be changed
		
		this.ref_comp_id = jo.optString("ref_comp_id") ;
		this.ref_comp_model_id = jo.optString("ref_comp_model_id") ;
		// this.reverse = jo.optBoolean("reverse") ;
		this.r90 = jo.optInt("r90",0) ;
		
//		JSONArray jarr = jo.optJSONArray("tag_paths") ;
//		ArrayList<String> tagps = new ArrayList<>() ;
//		if(jarr!=null)
//		{
//			int n = jarr.length() ;
//			for(int i = 0 ; i < n ; i ++)
//			{
//				String p = jarr.getString(i) ;
//				tagps.add(p) ;
//			}
//		}
		
		JSONArray jarr = jo.optJSONArray("pos_txts") ;
		HashMap<String,PosTxt> n2p = new HashMap<>() ; 
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				PosTxt pt = PosTxt.parseFrom(tmpjo) ;
				if(pt==null)
					continue ;
				n2p.put(pt.name,pt);
			}
		}
		this.name2postxt = n2p ;
	}
	
	/**
	 * update instance when comp changed
	 * @param comp
	 */
	public boolean updateByComp(ECPCompDef comp)
	{
		if(Convert.isNullOrEmpty(this.ref_comp_id))
			return false;
		if(!comp.getId().equals(this.ref_comp_id))
			return false;
		
//		this.init_js = comp.init_js ;
//		this.loop_js = comp.loop_js ;
//		this.end_js = comp.end_js ;
		this.updateByTemp(comp.toJO());
		
		clearCache() ;
		return true;
	}
	
	@Override
	public LinkedHashMap<String,ECPEvent> listNodeExtEventsMap()
	{
		return this.listCompInsEventsMap() ;
	}
	
	@Override
	public JSONObject extractNodeExtJO()
	{
		JSONObject jo = super.extractNodeExtJO() ;
		
		jo.putOpt("tag_paths", this.tag_paths) ;
		
		JSONArray prop_jarr = new JSONArray() ;
		jo.put("compins_props", prop_jarr) ;
		for(ECPProp p:this.compins_name2prop.values())
			prop_jarr.put(p.toJO()) ;
		
		JSONArray evt_jarr = new JSONArray() ;
		jo.put("compins_evts", evt_jarr) ;
		for(ECPEvent p:this.compins_name2evt.values())
			evt_jarr.put(p.toJO()) ;
		
		return jo ;
	}
	
	@Override
	protected void injectNodeExtJO(JSONObject jo)
	{
		this.tag_paths = Convert.transJSONArrayToStrList(jo.optJSONArray("tag_paths")) ;
		
		JSONArray prop_jarr = jo.optJSONArray("compins_props") ;
		LinkedHashMap<String,ECPProp> n2p = new LinkedHashMap<>() ;
		if(prop_jarr!=null)
		{
			int n = prop_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = prop_jarr.getJSONObject(i) ;
				StringBuilder failedr = new StringBuilder() ;
				ECPProp p = ECPProp.createFromJO(tmpjo, failedr);
				if(p==null)
					continue ;
				n2p.put(p.name,p) ;
			}
		}
		this.compins_name2prop = n2p ;
		
		JSONArray evts_jarr = jo.optJSONArray("compins_evts") ;
		LinkedHashMap<String,ECPEvent> n2e = new LinkedHashMap<>() ;
		if(evts_jarr!=null)
		{
			int n = evts_jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = evts_jarr.getJSONObject(i) ;
				StringBuilder failedr = new StringBuilder() ;
				ECPEvent p = ECPEvent.createFromJO(tmpjo, failedr);
				if(p==null)
					continue ;
				n2e.put(p.name,p) ;
			}
		}
		this.compins_name2evt = n2e ;
	}
	
	public void saveCompInsExt() throws IOException
	{
		this.getNet().saveExt();
	}
	
	@Override
	public void saveNodeExt() throws Exception
	{
		this.saveCompInsExt() ;
	}
	
	
}
