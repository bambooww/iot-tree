package org.iottree.core.ecp;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.ecp.util.Jt;
import org.iottree.core.ecp.util.JtOfConn;
import org.iottree.core.ecp.util.JtOfInOut;
import org.iottree.core.ecp.util.PtId;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

public class ECPNet
{
	//private ECPNetContainer belongTo ;
	private ECPGroupRoot belongTo ;
	
	String id ;
	
	int x = 0 ;
	
	int y = 0 ;
	
	String name = null ;
	
	String title = null ;
	
	String desc = null ;
	
	boolean bEnable = true ;
	
	String grpId = null ; // none will in group root
	
	long updateDT = System.currentTimeMillis() ;
	
	LinkedHashMap<String,ECPCompIns> id2node = new LinkedHashMap<>() ;
	
	LinkedHashMap<String,ECPCompNet> id2compnet = new LinkedHashMap<>() ;
	
	LinkedHashMap<String,ECPConn> id2conn = new LinkedHashMap<>() ;
	
	LinkedHashMap<String,ECPCable> id2cable = new LinkedHashMap<>() ;
	
	LinkedHashMap<String,ECPNetLabel> id2label = new LinkedHashMap<>() ;
	
	LinkedHashMap<String,ECPNetPort> id2port = new LinkedHashMap<>() ;
	
	//LinkedHashMap<String,ECPArrow> id2arrow = new LinkedHashMap<>() ;
	
	//LinkedHashMap<String,ECPJoint> id2joint = new LinkedHashMap<>() ;
	
	int id_cc = 0 ;
	
	// ext
	
	//private ECPNetTags netTags = null ;
	private ECPGroup owner = null;
	
	public ECPNet(ECPGroupRoot ecpm,String id)
	{
		this.belongTo = ecpm ;
		this.id = id ;
		//this.owner = owner ;
	}
	
	public ECPGroupRoot getBelongTo()
	{
		return this.belongTo ;
	}
	
	public ECPManager getECPManager()
	{
		return this.belongTo.getManager() ;
	}
	
	public String getOwnerGroupId()
	{
		return this.grpId ;
	}
	
	public ECPGroup getOwner()
	{
		if(Convert.isNullOrEmpty(this.grpId))
			return null ;
		if(this.owner!=null)
			return this.owner ;
		return this.owner = this.belongTo.findGroupInTree(this.grpId) ;
	}
	
	void setOwner(String grp_id)
	{
		this.grpId = grp_id ;
		this.owner = this.belongTo.findGroupInTree(grp_id); //.findGroupById(this.grpId) ;
	}
	
	void setOwner(ECPGroup grp)
	{
		this.owner = grp ;
		this.grpId = grp.getId() ;
	}
	
	public ECPNet asBasic(String name,String title,String desc)
	{
		this.name = name ;
		this.title = title ;
		this.desc = desc ;
		return this ;
	}
	
	public String getId()
	{
		return this.id ;
	}
	
	public String getUID()
	{
		//return this.belongTo.getContainerUID()+"-"+this.id ;
		return this.belongTo.getId()+"-"+this.id ;
	}
	
	public int getX()
	{
		return this.x ;
	}
	
	public int getY()
	{
		return this.y ;
	}
	
	public String getName()
	{
		return name ;
	}

	public String getTitle()
	{
		if(this.title==null)
			return "" ;
		return this.title ;
	}
	
	public String getPathTitle()
	{
		var owner = getOwner() ;
		if(owner==null)
			return this.getTitle() ;
		return owner.getPathTitle()+"/"+this.getTitle() ;
	}
	
	public String getDesc()
	{
		if(this.desc==null)
			return "" ;
		return this.desc ;
	}

	public boolean isEnable()
	{
		return this.bEnable ;
	}
	
	public Date getUpdateDT()
	{
		return new Date(this.updateDT) ;
	}
	
	public LinkedHashMap<String,ECPCompIns> getId2Node()
	{
		return this.id2node ;
	}
	
	public LinkedHashMap<String,ECPCompNet> getId2CompNet()
	{
		return this.id2compnet ;
	}
	
	public LinkedHashMap<String,ECPConn> getId2Conn()
	{
		return this.id2conn ;
	}
	
	public LinkedHashMap<String,ECPCable> getId2Cable()
	{
		return this.id2cable ;
	}
	
	public LinkedHashMap<String,ECPNetLabel> getId2NetLabel()
	{
		return this.id2label ;
	}
	
	public LinkedHashMap<String,ECPNetPort> getId2NetPort()
	{
		return this.id2port ;
	}
	
	private List<ECPNetPort> listPortByR90(int r90)
	{
		ArrayList<ECPNetPort> rets= new ArrayList<>() ;
		for(ECPNetPort np:this.id2port.values())
		{
			if(np.r90==r90)
				rets.add(np) ;
		}
		return rets ;
	}
	
	public JSONArray calcPortEntryIODefs(int w,int h)
	{
		JSONArray rets = new JSONArray() ;
		
		for(int r = 0 ; r < 4 ; r ++)
		{
			List<ECPNetPort> nps = listPortByR90(r) ;
			if(nps==null||nps.size()<=0)
				continue ;
			int idx = 0 ;
			for(ECPNetPort np:nps)
			{
				idx ++ ;
				ECPInOut io = new ECPInOut(null,np,idx,w,h) ;
				io.bPortEntry = true;
				rets.put(io.toJO()) ;
			}
		}
		return rets ;
	}
	
	public ECPNetLabel getNetLabelById(String id)
	{
		return this.id2label.get(id) ;
	}
	
	public ECPNetPort getNetPortById(String id)
	{
		return this.id2port.get(id) ;
	}
	
	public ECPCompIns getNodeById(String id)
	{
		return this.id2node.get(id) ;
	}
	
	public ECPCompNet getCompNetById(String id)
	{
		return this.id2compnet.get(id) ;
	}
	
	public ECPCompIns getCompInsById(String id)
	{
		ECPNode n = this.getNodeById(id) ;
		if(n==null)
			return null ;
		if(!(n instanceof ECPCompIns))
			return null ;
		return (ECPCompIns)n ;
	}
	
	public ECPInOut getInOutByUID(String uid)
	{
		int k = uid.indexOf('-');
		if(k<=0) return null ;
		String nid = uid.substring(0,k) ;
		String io_id = uid.substring(k+1) ;
		ECPNode nd = this.getNodeById(nid) ;
		if(nd==null)
			return null ;
		return nd.getInOutById(io_id) ;
	}
	
	public ECPConn getConnById(String id)
	{
		return this.id2conn.get(id) ;
	}
	
	public ECPCable getCableById(String id)
	{
		return this.id2cable.get(id) ;
	}
	
	
	public ECPBase findItemById(String id)
	{
		ECPNode nd = this.id2node.get(id) ;
		if(nd!=null)
			return nd ;
		
		ECPCompNet cn = this.id2compnet.get(id) ;
		if(cn!=null)
			return cn ;

		ECPConn c = this.id2conn.get(id);
		if(c!=null)
			return c ;
		
		ECPCable cb = this.id2cable.get(id);
		if(cb!=null)
			return cb ;
		
		ECPNetLabel lb = this.id2label.get(id) ;
		if(lb!=null)
			return lb ;
		
		ECPNetPort p = this.id2port.get(id) ;
		if(p!=null)
			return p ;
		return null ;
	}
	
	public int removeItemByIds(List<String> ids) throws Exception
	{
		int r = 0 ;
		for(String id:ids)
		{
			ECPBase eb = this.findItemById(id) ;
			if(eb==null)
				continue ;
			if(eb.removeMe())
				r ++ ;
		}
		if(r>0)
			this.save();
		return r ;
	}
	
	public Jt findJtById(String jt_id)
	{
		List<String> ss = Convert.splitStrWith(jt_id, ":");
		if(ss==null||ss.size()<2)
			return null ;
		switch(ss.get(0))
		{
		case Jt.JT_TP_IO:
			ECPInOut io = this.getInOutByUID(ss.get(1)) ;
			if(io==null)
				return null ;
			return new JtOfInOut(io);
		case Jt.JT_TP_CONN:
			if(ss.size()<3) return null ;
			
			ECPConn cc = this.getConnById(ss.get(1));
			if(cc==null)
				return null ;
			PtId pid = cc.getMidPtById(ss.get(2));
			if(pid==null)
				return null ;
			return new JtOfConn(cc,pid) ;
		}
		return null ;
	}
	
	void onAfterLoaded()
	{
		for(ECPNode n:this.id2node.values())
		{
			n.onAfterLoaded();
		}
	}

	public ECPNode removeNodeById(String id)
	{
		return this.id2node.remove(id) ;
	}
	
	public ECPCompNet removeCompNetById(String id)
	{
		return this.id2compnet.remove(id) ;
	}
	
	public ECPConn removeConnById(String id)
	{
		return this.id2conn.remove(id) ;
	}
	
	public ECPCable removeCableById(String id)
	{
		return this.id2cable.remove(id) ;
	}
	
	public ECPNetLabel removeLabelById(String id)
	{
		return this.id2label.remove(id) ;
	}
	
	public ECPNetPort removePortById(String id)
	{
		return this.id2port.remove(id) ;
	}
	/**
	 * when comp changed ,call this funcion to make net related comp ins
	 * 
	 * @param comp
	 * @return
	 */
	public int updateCompInsByComp(ECPCompDef comp)
	{
		int cc = 0 ;
		for(ECPNode nd:this.id2node.values())
		{
			if(nd instanceof ECPCompIns)
			{
				ECPCompIns ins = (ECPCompIns)nd ;
				if(ins.updateByComp(comp))
					cc ++ ;
			}
		}
		return cc ;
	}
	
	public boolean renderOut(Writer out) throws IOException
	{
		JSONObject jo = this.toJO() ;
		
		// fit for UI
		jo.putOpt("_tp", "_net") ;
		jo.putOpt("tpt", "Net") ;
		jo.putOpt("color", "#FFD700") ;
		jo.putOpt("icon", "\\uf126-90") ;
		//jo.putOpt("show_rt", this.bShowRT) ;
		jo.putOpt("runner",true) ;
		jo.putOpt("pm_ready",true) ;
		jo.putOpt("pm_err","") ;
		
		jo.write(out) ;
		return true ;
	}
	
	public JSONObject toListJO()
	{
		JSONObject jo = new JSONObject() ;
		jo.putOpt("id", this.id) ;
		jo.putOpt("uid", this.getUID());
		jo.putOpt("name", this.name) ;
		jo.putOpt("title", this.title) ;
		jo.putOpt("enable",this.bEnable) ;
		jo.putOpt("grp_id",this.grpId) ;
		return jo ;
	}

	public JSONObject toJO()
	{
		JSONObject ret = this.toListJO();
		ret.put("x", this.x);
		ret.put("y", this.y);
		ret.put("id_cc", this.id_cc) ;
		
		JSONArray jarr = new JSONArray() ;
		ret.put("nodes", jarr) ;
		for(ECPNode u:id2node.values())
		{
			jarr.put(u.toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("compnets", jarr) ;
		for(ECPCompNet u:id2compnet.values())
		{
			jarr.put(u.toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("conns", jarr) ;
		for(ECPConn aa:id2conn.values())
		{
			jarr.put(aa.toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("cables", jarr) ;
		for(ECPCable aa:id2cable.values())
		{
			jarr.put(aa.toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("labels", jarr) ;
		for(ECPNetLabel aa:id2label.values())
		{
			jarr.put(aa.toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("ports", jarr) ;
		for(ECPNetPort aa:id2port.values())
		{
			jarr.put(aa.toJO()) ;
		}
		
		return ret ;
	}
	
	public boolean fromJO(JSONObject jo)
	{
		this.name = jo.getString("name") ;
		this.title = jo.optString("title",this.title) ;
		this.desc= jo.optString("desc",this.desc) ;
		this.bEnable = jo.optBoolean("enable",true) ;
		this.grpId = jo.optString("grp_id") ;
		StringBuilder failedr = new StringBuilder() ;
		return updateStructByJO(jo,failedr);
	}
	
	public boolean updateStructByJO(JSONObject jo,StringBuilder failedr)
	{
		this.x = jo.optInt("x",0) ;
		this.y = jo.optInt("y",0) ;
		this.id_cc = jo.optInt("id_cc",0) ;
		
		JSONArray jarr = jo.optJSONArray("nodes") ;
		int n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPCompIns> id2node = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			String tp = tmpjo.optString("tp") ;
			ECPCompIns u = new ECPCompIns(this,id) ;// ECPNode.createByTp(this,tp,id) ;
			//if(u==null)
			//	continue ;
			if(!u.fromJO(tmpjo))
				continue ;
			id2node.put(u.getId(),u) ;
		}
		this.id2node = id2node;
		
		jarr = jo.optJSONArray("compnets") ;
		n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPCompNet> id2cn = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			String r_net_id = tmpjo.optString("ref_net_id") ;
			if(Convert.isNullOrEmpty(id) || Convert.isNullOrEmpty(r_net_id))
				continue ;
			ECPCompNet u = new ECPCompNet(this,id,r_net_id) ;
			if(!u.fromJO(tmpjo))
				continue ;
			id2cn.put(u.getId(),u) ;
		}
		this.id2compnet = id2cn;
		
		jarr = jo.optJSONArray("conns") ;
		n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPConn> id2conn = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			if(Convert.isNullOrEmpty(id))
				continue ;
			ECPConn aa = new ECPConn(this,id) ;
			if(!aa.fromJO(tmpjo))
				continue ;
			id2conn.put(aa.getId(),aa) ;
		}
		this.id2conn = id2conn;
		
		jarr = jo.optJSONArray("cables") ;
		n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPCable> id2cable = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			if(Convert.isNullOrEmpty(id))
				continue ;
			ECPCable aa = new ECPCable(this,id) ;
			if(!aa.fromJO(tmpjo))
				continue ;
			id2cable.put(aa.getId(),aa) ;
		}
		this.id2cable = id2cable;
		
		
		jarr = jo.optJSONArray("labels") ;
		n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPNetLabel> id2lb = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			String nn = tmpjo.optString("n") ;
			if(Convert.isNullOrEmpty(id) || Convert.isNullOrEmpty(nn))
				continue ;
			ECPNetLabel lb = new ECPNetLabel(this,id,nn) ;
			if(!lb.fromJO(tmpjo))
				continue ;
			id2lb.put(lb.getId(),lb) ;
		}
		this.id2label = id2lb;
		
		jarr = jo.optJSONArray("ports") ;
		n = jarr!=null?jarr.length():0;
		LinkedHashMap<String,ECPNetPort> id2p = new LinkedHashMap<>() ;
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = jarr.getJSONObject(i) ;
			String id = tmpjo.optString("id") ;
			if(Convert.isNullOrEmpty(id))
				continue ;
			ECPNetPort lb = new ECPNetPort(this,id) ;
			if(!lb.fromJO(tmpjo))
				continue ;
			id2p.put(lb.getId(),lb) ;
		}
		this.id2port = id2p;
		
		return true;
	}

	public JSONObject extractExtJO()
	{
		JSONObject ret = new JSONObject() ;
		
		JSONArray jarr = new JSONArray() ;
		ret.put("nodes", jarr) ;
		for(ECPCompIns u:id2node.values())
		{
			jarr.put(u.extractNodeExtJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("conns", jarr) ;
		for(ECPConn aa:id2conn.values())
		{
			jarr.put(aa.extractNodeExtJO()) ;
		}
		return ret ;
	}
	
	void injectExtJO(JSONObject jo)
	{
		JSONArray jarr = jo.optJSONArray("nodes") ;
		HashMap<String,JSONObject> id2jo = new HashMap<>() ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				String id = tmpjo.optString("id") ;
				if(Convert.isNullOrEmpty(id))
					continue ;
				id2jo.put(id,tmpjo) ;
			}
		}
		for(ECPCompIns u:id2node.values())
		{
			JSONObject tmpjo = id2jo.get(u.getId()) ;
			if(tmpjo==null) tmpjo = new JSONObject() ;
			u.injectNodeExtJO(tmpjo); //
		}
		
		jarr = jo.optJSONArray("conns") ;
		if(jarr!=null)
		{
			id2jo = new HashMap<>() ;
			if(jarr!=null)
			{
				int n = jarr.length() ;
				for(int i = 0 ; i < n ; i ++)
				{
					JSONObject tmpjo = jarr.getJSONObject(i) ;
					String id = tmpjo.optString("id") ;
					if(Convert.isNullOrEmpty(id))
						continue ;
					id2jo.put(id,tmpjo) ;
				}
			}
		}
		for(ECPConn cc:id2conn.values())
		{
			JSONObject tmpjo = id2jo.get(cc.getId()) ;
			if(tmpjo==null) tmpjo = new JSONObject() ;
			cc.injectNodeExtJO(tmpjo);
		}
	}
	
//	void saveNetTags(ECPNetTags nettags) throws IOException
//	{
//		String netid = nettags.getNet().getId() ;
//		File dir = this.calNetDir();
//		File f = new File(dir,"ecp_"+netid+".tags.json") ;
//		Convert.writeFileJO(f, nettags.toJO());
//	}
//
//	ECPNetTags loadNetTags(ECPNet net) throws IOException
//	{
//		File dir = this.calNetDir();
//		File f = new File(dir,"ecp_"+net.getId()+".tags.json") ;
//		
//		return ret ;
//	}
	
	
	//save net only
	public void save() throws IOException
	{
		this.belongTo.saveNet(this);
	}
	
	// save not in net graph
	public void saveExt() throws IOException
	{
		this.belongTo.saveNetExt(this);
	}
	
	public JSONObject toRenderTreeInGrpJO()
	{
		JSONObject retjo = new JSONObject() ;
		String did = this.getId();
		String txt = "<span title=' ID="+did+"'>"
				+this.getTitle();
		retjo.put("text",txt) ;
		retjo.put("id",did);
		retjo.put("net_uid", this.getUID()) ;
		retjo.putOpt("n", this.getName()) ;
		retjo.put("icon", "fa fa-network-wired") ;
		retjo.put("tp", "net") ;
		retjo.put("t", this.getTitle()) ;
		//retjo.put("nid", this.getId()) ;
		return retjo;
	}
	
	Thread rtTH = null ;
	boolean rtRun = false;
//	
//	MNCxtPk rtCxtPrj = new MNCxtPk() {
//
//		@Override
//		public String CXT_getUID()
//		{
//			return belongTo.getMsgNetContainerId();
//		}} ;
//	
//	public MNCxtPk RT_getCxtPk()
//	{
//		return rtCxtPrj ;
//	}

	private Runnable rtCxtPrjRunner = new Runnable() {

		@Override
		public void run()
		{
			RT_run() ;
		}
	};
	
	private void RT_run()// throws Exception
	{
		try
		{
//			RT_CXT_load() ;
//			
//			StringBuilder failedr = new StringBuilder() ;
//			for(MNNet net:this.listNets())
//			{
//				if(!net.isEnable())
//					continue ;
//				
//				net.RT_startNetFlow(failedr);
//			}
//		
//			while(rtRun)
//			{
//				Thread.sleep(300);
//				
//				synchronized(this) //cannot be stopped
//				{
//					RT_CXT_save(false);
//				}
//			}
		}
		catch(Exception ee)
		{
			ee.printStackTrace();
		}
		finally
		{
			//RT_stop() ;
			rtTH = null ;
			rtRun=false;
		}
	}
	
	public synchronized void RT_start()
	{
		if(rtRun)
			return ;
		
		rtRun = true ;
		rtTH  =new Thread(rtCxtPrjRunner);
		rtTH.start();
	}
	
	public synchronized void RT_stop()
	{
		if(!rtRun)
			return ;

//		for(MNNet net:this.listNets())
//		{
//			if(!net.isEnable())
//				continue ;
//			net.RT_stopNetFlow();
//		}
		
		rtRun = false;
	}
	
	public boolean RT_isRunning()
	{
		return rtRun ;
	}
}
