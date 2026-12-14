package org.iottree.core.ecp;

import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.util.Convert;
import org.json.JSONObject;

public abstract class ECPNodeExt extends ECPNode
{
	/**
	 * 
	 * @param uid
	 * @return
	 */
	public static ECPNodeExt getCompOrCompInsByUID(String uid)
	{
		List<String> ss = Convert.splitStrWith(uid, "-") ;
		if("comp".equals(ss.get(0)))
			return  ECPCompManager.getInstance().getCompByUID(uid) ;
		if(ss.size()!=4)
			return null ;
		String comp_ins_id = ss.remove(3) ;
		String net_uid = Convert.combineStrWith(ss, '-') ;
		ECPNet net = ECPManager.getInstanceUA().getNetByUID(net_uid) ;
		if(net==null)
			return null ;
		return net.getCompInsById(comp_ins_id) ;
	}
	
	public ECPNodeExt(ECPNet net, String id, ECPNode cp_nd)
	{
		super(net, id, cp_nd);
	}
	
	public abstract LinkedHashMap<String,ECPEvent> listNodeExtEventsMap() ;
	
	public final ECPEvent getNodeExtEventByName(String n)
	{
		return this.listNodeExtEventsMap().get(n) ;
	}
	
	public final ECPEvent setNodeExtEventByJO(String evt_n,JSONObject jo,StringBuilder failedr) throws Exception
	{
		ECPEvent p = null ;
		LinkedHashMap<String,ECPEvent> n2e = listNodeExtEventsMap() ;
		if(Convert.isNotNullEmpty(evt_n))
		{
			p = this.getNodeExtEventByName(evt_n) ;
			if(p==null)
			{
				failedr.append("no event found with name="+evt_n) ;
				return null ;
			}
			
			if(jo==null)
			{
				n2e.remove(evt_n) ;
				this.saveNodeExt() ;
				return p ;
			}
			p.fromJO(jo) ;
			this.saveNodeExt() ;
			return p ;
		}
		
		p = ECPEvent.createFromJO(jo, failedr) ;
		if(p==null)
			throw new Exception(failedr.toString()) ;
		n2e.put(p.name,p) ;
		this.saveNodeExt() ;
		return p ;
	}
	
	public final ECPEvent delNodeExtEventByName(String n) throws Exception
	{
		ECPEvent r = listNodeExtEventsMap().remove(n) ;
		if(r==null)
			return null ;
		this.saveNodeExt();
		return r ;
	}

	public JSONObject extractNodeExtJO()
	{
		JSONObject jo = new JSONObject() ;
		jo.put("id",this.getId()) ;
		return jo ;
	}
	
	protected abstract void injectNodeExtJO(JSONObject jo) ;
	
	public abstract void saveNodeExt() throws Exception;
	
//	protected abstract void saveNodeExtJO(String id,JSONObject jo) throws Exception ;
//	
//	protected abstract JSONObject loadNodeExtJO() throws Exception ;
}
