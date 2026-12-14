package org.iottree.core.ecp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.util.Convert;
import org.iottree.core.util.IdCreator;
import org.json.JSONArray;
import org.json.JSONObject;

public class ECPGroup extends ECPBase
{
	ECPGroup parent = null ;
	
	LinkedHashMap<String,ECPGroup> id2subgrp = new LinkedHashMap<>() ;
	
	// ArrayList<String> net_ids = new ArrayList<>() ;
	
	LinkedHashMap<String,ECPNet> id2net = null;//new LinkedHashMap<>() ;
	
	public ECPGroup(ECPGroup pg,String id)
	{
		super(id);
		this.parent = pg ;
	}
	
	public ECPGroup getParent()
	{
		return this.parent ;
	}
	
	public ECPGroupRoot getRoot()
	{
		if(this.parent==null)
			return (ECPGroupRoot)this ;
		return this.parent.getRoot() ;
	}
	
	public ECPManager getManager()
	{
		return this.getRoot().getManager() ;
	}

	@Override
	public boolean removeMe()
	{
		return false;
	}
	
	public LinkedHashMap<String,ECPGroup> getId2SubGroupMap()
	{
		return this.id2subgrp ;
	}
	
	public ECPGroup getSubGroupById(String id)
	{
		return this.id2subgrp.get(id) ;
	}
	
	public ECPGroup getSubGroupByName(String name)
	{
		for(ECPGroup g:this.id2subgrp.values())
		{
			if(name.equals(g.getName()))
				return g ;
		}
		return null ;
	}
	
	public String getPathTitle()
	{
		if(this.parent==null)
			return "/"+this.getTitle() ;
		return this.parent.getPathTitle()+"/"+this.getTitle() ;
	}
	
	public String getPathTitleInGrp(ECPGroup ppg)
	{
		if(this.parent==null || ppg==this.parent)
			return "/"+this.getTitle() ;
		return this.parent.getPathTitle()+"/"+this.getTitle() ;
	}
	
	public ECPGroup findGroupInTree(String grp_id)
	{
		if(grp_id.equals(this.getId()))
			return this ;
		for(ECPGroup g:this.id2subgrp.values())
		{
			ECPGroup tg = g.findGroupInTree(grp_id) ;
			if(tg!=null)
				return tg ;
		}
		return null ;
	}
	
	public ECPGroup addSubGroup(String name,String title,String desc,StringBuilder failedr) throws IOException
	{
		if(Convert.isNotNullEmpty(name))
		{
			ECPGroup oldg = this.getSubGroupByName(name) ;
			if(oldg!=null)
			{
				failedr.append("sub group with name="+name+" is already existed") ;
				return null ;
			}
		}
		String id = IdCreator.newSeqId() ;
		ECPGroup g = new ECPGroup(this,id) ;
		g.setBasic(name, title, desc);
		this.id2subgrp.put(id,g) ;
		this.getRoot().save();
		return g ;
	}
	
	public ECPGroup delSubGroup(String id) throws IOException
	{
		ECPGroup r = this.id2subgrp.remove(id);
		if(r!=null)
			this.getRoot().save();
		return r ;
	}
	
	public boolean deleteMe(StringBuilder failedr) throws IOException
	{
		ECPGroup pgp = this.getParent() ;
		if(pgp==null)
		{
			failedr.append("no parent group") ;
			return false;
		}
		if(!this.isEmpty())
		{
			failedr.append("group is not empty") ;
			return false;
		}
		return pgp.delSubGroup(this.getId())!=null ;
	}
	
	public List<ECPGroup> listOffspringGroups()
	{
		ArrayList<ECPGroup> pgs = new ArrayList<>() ;
		listOffspringGroups(pgs) ;
		return pgs ;
	}
	
	private void listOffspringGroups(ArrayList<ECPGroup> pgs)
	{
		for(ECPGroup pg:this.id2subgrp.values())
		{
			pgs.add(pg) ;
			pg.listOffspringGroups(pgs) ;
		}
	}
	
	public boolean updateMe(String name,String title,String desc,StringBuilder failedr) throws IOException
	{
		if(Convert.isNotNullEmpty(name))
		{
			ECPGroup oldg = this.getSubGroupByName(name) ;
			if(oldg!=null && oldg!=this)
			{
				failedr.append("sub group with name="+name+" is already existed") ;
				return false ;
			}
		}
		this.setBasic(name, title, desc);
		this.getRoot().save();
		return true ;
	}
	
	public ECPNet createNewNet(String name,String title,String desc,StringBuilder failedr) throws Exception
	{
		//ECPManager mgr = this.getManager() ;
		ECPNet net = this.getRoot().createNewNet(this,name, title, desc, true) ;
		id2net.put(net.getId(),net) ;
		this.getRoot().save();
		return net ;
	}
	
	public LinkedHashMap<String,ECPNet> getId2NetMap()
	{
		if(this.id2net!=null)
			return this.id2net ;
		
		LinkedHashMap<String,ECPNet> id2n = new LinkedHashMap<>() ;
		List<ECPNet> nets = this.getRoot().findNetsByGrpId(this.getId()) ;
		if(nets!=null)
		{
			for(ECPNet n:nets)
				id2n.put(n.getId(),n) ;
		}
		return this.id2net = id2n ;
	}
	
	public ECPNet getNetById(String id)
	{
		return this.getId2NetMap().get(id) ;
	}
	
	public ECPNet getNetByName(String name)
	{
		for(ECPNet n:this.getId2NetMap().values())
		{
			if(name.equals(n.getName()))
				return n ;
		}
		return null ;
	}
	
	public ECPNet findNetOffspringById(String net_id)
	{
		ECPNet n = this.getNetById(net_id) ;
		if(n!=null)
			return n;
		for(ECPGroup pg:this.getId2SubGroupMap().values())
		{
			n = pg.findNetOffspringById(net_id) ;
			if(n!=null)
				return n ;
		}
		return n ;
	}
	
	public boolean isEmpty()
	{
		if(this.getId2SubGroupMap().size()>0)
			return false;
		if(this.getId2NetMap().size()>0)
			return false;
		return true ;
	}
	
	@Override
	public JSONObject toJO()
	{
		JSONObject r = super.toJO();
		r.put("path_t", this.getPathTitle()) ;
		
		JSONArray jarr = new JSONArray() ;
		r.put("sub_grps",jarr) ;
		for(ECPGroup g:id2subgrp.values())
		{
			jarr.put(g.toJO()) ;
		}
		
//		jarr = new JSONArray() ;
//		r.put("nets",jarr) ;
//		for(ECPNet n:id2net.values())
//		{
//			jarr.put(n.getId()) ;
//		}
		
		return r ;
	}
	
	protected boolean fromJO(ECPGroup pg,JSONObject jo)
	{
		String id = jo.optString("id") ;
		if(Convert.isNullOrEmpty(id))
			return false;
		
		this.parent = pg ;
		super.fromJO(jo) ;
		
		JSONArray jarr = jo.optJSONArray("sub_grps") ;
		LinkedHashMap<String,ECPGroup> id2g = new LinkedHashMap<>() ;
		if(jarr!=null)
		{
			
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				String id0 = tmpjo.optString("id") ;
				if(Convert.isNullOrEmpty(id0))
					continue ;
				ECPGroup tmpg = new ECPGroup(this,id0) ;
				tmpg.fromJO(this, tmpjo) ;
				id2g.put(id0,tmpg) ;
			}
		}
		this.id2subgrp = id2g ;
		
//		jarr = jo.optJSONArray("nets") ;
//		LinkedHashMap<String,ECPNet> id2n = new LinkedHashMap<>() ;
//		List<String> ids = Convert.transJSONArrayToStrList(jarr) ;
//		if(ids!=null)
//		{
//			for(String tmpid:ids)
//			{
//				ECPNet net = ECPManager.getInstanceUA().getNetById(tmpid) ;
//				if(net==null)
//					continue ;
//				id2n.put(tmpid,net) ;
//			}
//		}
//		this.id2net = id2n ;
		return true ;
	}
	
	public JSONObject toRenderTreeJO()
	{
		JSONObject jo = new JSONObject() ;
		jo.put("id", this.getId()) ;
		jo.put("tp", "grp") ;
		jo.put("icon", "fa-solid fa-folder") ;
		jo.putOpt("n", this.getName()) ;
		jo.putOpt("t", this.getTitle()) ;
		String txt = this.getTitle()+"["+this.getName()+"]" ;
		jo.put("text",txt ) ;
		jo.put("path_t", this.getPathTitle()) ;
		jo.put("state", new JSONObject().put("opened", true)) ;
		
		JSONArray jarr = new JSONArray() ;
		for(ECPGroup subg:this.id2subgrp.values())
		{
			JSONObject jo0 = subg.toRenderTreeJO() ;
			jarr.put(jo0) ;
		}
		
		for(ECPNet net:this.getId2NetMap().values())
		{
			jarr.put(net.toRenderTreeInGrpJO()) ;
		}
		
		jo.put("children", jarr) ;
		return jo ;
	}
	
	
}
