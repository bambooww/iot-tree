package org.iottree.core.ecp;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.UAManager;
import org.iottree.core.UAPrj;
import org.iottree.core.util.Convert;
import org.iottree.core.util.IDirBase;
import org.iottree.core.util.IdCreator;
import org.iottree.core.util.logger.ILogger;
import org.iottree.core.util.logger.LoggerManager;
import org.json.JSONObject;

public class ECPManager extends ECPNetContainer
{
	private static ILogger log = LoggerManager.getLogger(ECPManager.class) ;
	
	private static HashMap<String, ECPManager> id2instance = new HashMap<>();
	
	private static ECPManager getInstance(String tp,String mgr_id,File dir_base)
	{
		String did = tp+"-"+mgr_id;//dirb.getDirBaseId() ;
		ECPManager r = id2instance.get(did);
		if (r != null)
			return r;

		synchronized (ECPManager.class)
		{
			r = id2instance.get(did);
			if (r != null)
				return r;

			r = new ECPManager(tp,mgr_id,dir_base);
			id2instance.put(did, r);
			return r;
		}
	}
	
	public static ECPManager getInstanceByPrjId(String prj_id)
	{
		UAPrj prj = UAManager.getInstance().getPrjById(prj_id) ;
		if(prj==null)
			return null ;
		File dirb = prj.getPrjSubDir() ;
		return getInstance("prj",prj_id,dirb) ;
	}
	
	public static ECPManager getInstanceByPrj(UAPrj prj)
	{
		File dirb = prj.getPrjSubDir() ;
		return getInstance("prj",prj.getId(),dirb) ;
	}
	
	private static ECPManager ua_mgr_ins = null ;
	
	public static ECPManager getInstanceUA()
	{
		if(ua_mgr_ins!=null)
			return ua_mgr_ins;
		UAManager uam = UAManager.getInstance() ;
		File dirf = uam.getDirBaseFile() ;
		return ua_mgr_ins = getInstance("ua","_",dirf) ; // 
	}
	
	public static ECPManager getInstanceByContainerUID(String container_uid)
	{
		if("ua-_".equals(container_uid))
			return getInstanceUA() ;
		if(container_uid.startsWith("prj-"))
			return getInstanceByPrjId(container_uid.substring(4)) ;
		return null ;
	}
	
//	public static ECPNet getNetByUID(String uid)
//	{
//		List<String> ss = Convert.splitStrWith(uid, "-") ;
//		if(ss==null||ss.size()<3)
//			return null ;
//		ECPManager mgr =null ;
//		switch(ss.get(0))
//		{
//		case "ua":
//			mgr = getInstanceUA();
//			break ;
//		case "prj":
//			mgr = getInstanceByPrjId(ss.get(1));
//			break ;
//		case "comp":
//			ECPCompLib lib = ECPCompManager.getInstance().getLibById(ss.get(1)) ;
//			if(lib==null)
//				return null ;
//			ECPCompDef comp = lib.getCompById(ss.get(2)) ;
//			if(comp==null)
//				return null ;
//			// temp net wrapper comp
//		}
//		
//		if(mgr==null)
//			return null ;
//		return mgr.getNetById(ss.get(2)) ;
//	}
	
	private String tp ;
	
	private String mgrId ;

	private File dirBase ;
	
//	private LinkedHashMap<String,ECPNet> nets = null ;
	
	private LinkedHashMap<String,ECPGroupRoot> roots = null ; 

	private ECPManager(String tp,String mgr_id,File dirbase)
	{
		this.tp = tp ;
		this.mgrId = mgr_id ;
		this.dirBase = dirbase;
	}
	
	@Override
	public String getContainerTp()
	{
		return this.tp ;
	}
	
	@Override
	protected String getContainerId()
	{// ua  prj_xxxx
		return this.mgrId;
	}
	
	public String getMgrId()
	{
		return this.mgrId ;
	}
	
	// Group
	
	private File calECPDir()
	{
		return new File(this.dirBase,"ecps/");
	}
	
	private File calECPGroupRootDir()
	{
		return new File(this.dirBase,"ecps/groups/");
	}
	
	File calGroupRootFile(String id)
	{
		File dir = calECPGroupRootDir() ;
		return new File(dir,"ecp_"+id+".grp.json") ;
	}
	
//	File calGroupRootFile(String id)
//	{
//		File dir = calECPGroupRootDir() ;
//		return new File(dir,"ecp_"+id+".grp.json") ;
//	}
	
	public LinkedHashMap<String,ECPGroupRoot> listGroupRootMap()
	{
		if(roots!=null)
			return this.roots;
		
		synchronized(this)
		{
			if(roots!=null)
				return roots;
			
			try
			{
				return roots = this.loadRootGroups() ;
			}
			catch(Exception ee)
			{
				ee.printStackTrace();
				return null ;
			}
		}
	}
	
	private LinkedHashMap<String,ECPGroupRoot> loadRootGroups() throws Exception
	{
		final FileFilter ff = new FileFilter() {
			@Override
			public boolean accept(File f)
			{
				if(!f.isFile()) return false;
				
				String fn = f.getName() ;
				return fn.startsWith("ecp_") && fn.endsWith(".grp.json") ;
			}};
		LinkedHashMap<String,ECPGroupRoot> rets = new LinkedHashMap<>() ;
		
		File dir = this.calECPGroupRootDir();//.getPrjSubDir() ;
		if(dir.exists())
		{
			for(File mnf:dir.listFiles(ff))
			{
				String fn = mnf.getName() ;
				String id = fn.substring(4,fn.length()-9) ;
				ECPGroupRoot mnn = loadGroupRoot(mnf,id) ;
				if(mnn==null)
				{
					log.warn("load ECPRootGrp failed :"+mnf.getCanonicalPath());
					continue ;
				}
				rets.put(id,mnn) ;
			}
		}
		return rets ;
	}
	
	private ECPGroupRoot loadGroupRoot(File f,String id) throws IOException
	{
		String txt = Convert.readFileTxt(f) ;
		if(Convert.isNullOrEmpty(txt))
			return null ;
		JSONObject jo = new JSONObject(txt)  ;
		
		ECPGroupRoot ret = new ECPGroupRoot(this,id) ;
		if(!ret.fromJO(jo))
		{
			return null ;
		}
		
		return ret ;
	}
	
	public void saveGroupRoot(ECPGroupRoot mnn) throws IOException
	{
		File f = calGroupRootFile(mnn.getId()) ;
		JSONObject jo = mnn.toJO() ;
		Convert.writeFileTxt(f, jo.toString());
	}
	
	public ECPGroupRoot getGroupRootById(String id)
	{
		return this.listGroupRootMap().get(id) ;
	}
	
	public ECPGroupRoot getGroupRootByName(String name)
	{
		for(ECPGroupRoot gp:this.listGroupRootMap().values())
		{
			if(name.equals(gp.getName()))
				return gp;
		}
		return null ;
	}
	
	public ECPGroup findGroupById(String group_id)
	{
		for(ECPGroup gp:this.listGroupRootMap().values())
		{
			ECPGroup r = gp.findGroupInTree(group_id) ;
			if(r!=null)
				return r ;
		}
		return null ;
	}
	
	public ECPGroupRoot createNewGroupRoot(String name,String title,String desc) throws Exception
	{
		if(Convert.isNotNullEmpty(name))
		{
			StringBuilder failedr = new StringBuilder() ;
			if(!Convert.checkVarName(name, failedr))
				throw new Exception(failedr.toString()) ;
			
			ECPGroup old_n = this.getGroupRootByName(name) ;
			if(old_n!=null)
				throw new Exception("group root with name "+name+ " existed") ;
		}
		String id = IdCreator.newSeqId() ;
		ECPGroupRoot rnn = new ECPGroupRoot(this,id);
		rnn.setBasic(name, title, desc) ;
		saveGroupRoot(rnn);
		this.listGroupRootMap().put(id,rnn) ;
		clearCache();
		return rnn ;
	}
	
	public ECPGroupRoot updateGroupRoot(String id,JSONObject jo)  throws Exception
	{
		ECPGroupRoot rnn = this.getGroupRootById(id) ;
		if(rnn==null)
			throw new Exception("no net found with id="+id) ;
		rnn.fromJO(jo) ;
		this.saveGroupRoot(rnn);
		clearCache();
		return rnn ;
	}
	
	public ECPGroupRoot updateGroupRoot(String id,String name,String title,String desc,boolean ben) throws Exception
	{
		ECPGroupRoot rnn = this.getGroupRootById(id) ;
		if(rnn==null)
			throw new Exception("no net found with id="+id) ;
		
		ECPGroupRoot old_n = this.getGroupRootByName(name) ;
		if(old_n!=null&&old_n!=rnn)
			throw new Exception("net with name "+name+ "existed") ;
		rnn.setBasic(name, title, desc);
		rnn.setEnable(ben) ;
		this.saveGroupRoot(rnn);
		clearCache();
		return rnn ;
	}
	
	public ECPGroupRoot delGroupRoot(String id) throws Exception
	{
		ECPGroupRoot rnn = this.getGroupRootById(id) ;
		if(rnn==null)
			throw new Exception("no group root found with id="+id) ;
		File f = calGroupRootFile(id) ;
		f.delete() ;
		this.listGroupRootMap().remove(id);
		clearCache();
		return rnn ;
	}
	
	public ECPNet getNetByUID(String uid)
	{
		List<String> ss = Convert.splitStrWith(uid, "-") ;
		if(ss==null||ss.size()!=2)
			return null ;
		ECPGroupRoot gr = this.getGroupRootById(ss.get(0)) ;
		if(gr==null)
			return null ;
		return gr.getNetById(ss.get(1)) ;
	}
	
//	public ECPGroup delGroup(String grp_root_id,String grp_id) throws Exception
//	{
//		ECPGroupRoot gr = this.getGroupRootById(grp_root_id) ;
//		if(gr==null)
//			throw new Exception("no group root found with id="+grp_root_id) ;
//		ECPGroup gp = gr.getSubGroupById(grp_id) ;
//		if(gp==null)
//			throw new Exception("no group found with id="+grp_id) ;
//		if(!gp.isEmpty())
//			throw new Exception("group is not empty") ;
//		if(gp.deleteMe())
//			return gp ;
//		return null ;
//	}
	
//	public boolean setNetToGroup(String net_id,String group_id,StringBuilder failedr) throws IOException
//	{
//		ECPNet n = this.getNetById(net_id) ;
//		if(n==null)
//		{
//			failedr.append("no net found") ;
//			return false;
//		}
//		ECPGroup grp = this.findGroupById(group_id);
//		if(grp==null)
//		{
//			failedr.append("no group found") ;
//			return false;
//		}
//		
//		grp.id2net.put(n.getId(),n) ;
//		this.saveGroupRoot(grp.getRoot());
//		return true;
//	}
//	
//	// - net
//	
//	public List<ECPNet> listNets()
//	{
//		ArrayList<ECPNet> ret = new ArrayList<>() ;
//		LinkedHashMap<String,ECPNet> id2n = listNetsMap() ;
//		if(id2n!=null)
//			ret.addAll(id2n.values()) ;
//		return ret ;
//	}
//	
//	public LinkedHashMap<String,ECPNet> listNetsMap()
//	{
//		if(nets!=null)
//			return this.nets;
//		
//		synchronized(this)
//		{
//			if(nets!=null)
//				return nets;
//			
//			try
//			{
//				LinkedHashMap<String,ECPNet> id2n = new LinkedHashMap<>() ;
//				List<ECPNet> sss = this.loadNets() ;
//				if(sss!=null)
//				{
//					for(ECPNet net:sss)
//					{
//						net.onAfterLoaded() ;
//						id2n.put(net.getId(), net) ;
//					}
//				}
//				return nets = id2n ;
//			}
//			catch(Exception ee)
//			{
//				ee.printStackTrace();
//				return null ;
//			}
//		}
//	}
//	
//	public List<ECPNet> findNetsByGrpId(String group_id)
//	{
//		ArrayList<ECPNet> rets = new ArrayList<>() ;
//		for(ECPNet net:this.listNetsMap().values())
//		{
//			if(group_id.equals(net.getOwnerGroupId()))
//				rets.add(net) ;
//		}
//		return rets ;
//	}
//	
//	private ArrayList<ECPNet> loadNets() throws Exception
//	{
//		final FileFilter ff = new FileFilter() {
//			@Override
//			public boolean accept(File f)
//			{
//				if(!f.isFile()) return false;
//				
//				String fn = f.getName() ;
//				return fn.startsWith("ecp_") && fn.endsWith(".net.json") ;
//			}};
//		ArrayList<ECPNet> rets = new ArrayList<>() ;
//		
//		File dir = this.calNetDir();//.getPrjSubDir() ;
//		if(dir.exists())
//		{
//			for(File mnf:dir.listFiles(ff))
//			{
//				String fn = mnf.getName() ;
//				String id = fn.substring(4,fn.length()-9) ;
//				ECPNet mnn = loadNet(mnf,id) ;
//				if(mnn==null)
//				{
//					log.warn("load ECPNet failed :"+mnf.getCanonicalPath());
//					continue ;
//				}
//				rets.add(mnn) ;
//			}
//		}
//		return rets ;
//	}
//	
//	private ECPNet loadNet(File f,String id) throws IOException
//	{
//		String txt = Convert.readFileTxt(f) ;
//		if(Convert.isNullOrEmpty(txt))
//			return null ;
//		JSONObject jo = new JSONObject(txt)  ;
//		
//		ECPNet ret = new ECPNet(this,id) ;
//		if(!ret.fromJO(jo))
//		{
//			return null ;
//		}
//		
//		//load ext
//		f = calNetFile(id,"ext") ;
//		jo = Convert.readFileJO(f) ;
//		if(jo==null) jo = new JSONObject() ;
//		ret.injectExtJO(jo);
//		return ret ;
//	}
//	
//	private File calNetDir()
//	{
//		return new File(this.dirBase,"ecps/nets/");
//	}
//	
//	
//	File calNetFile(String id,String suf)
//	{
//		if(Convert.isNullOrEmpty(suf))
//			suf = "net" ;
//		File dir = calNetDir() ;
//		return new File(dir,"ecp_"+id+"."+suf+".json") ;
//	}
//	
//	public void saveNet(ECPNet mnn) throws IOException
//	{
//		File f = calNetFile(mnn.getId(),null) ;
//		JSONObject jo = mnn.toJO() ;
//		Convert.writeFileTxt(f, jo.toString());
//	}
//	
//	public void saveNetExt(ECPNet mnn) throws IOException
//	{
//		File f = calNetFile(mnn.getId(),"ext") ;
//		JSONObject jo = mnn.extractExtJO() ;
//		Convert.writeFileTxt(f, jo.toString());
//	}
//	
//	public ECPNet getNetById(String id)
//	{
//		return this.listNetsMap().get(id) ;
//	}
//	
//	public ECPNet getNetByName(String name)
//	{
//		for(ECPNet net:this.listNetsMap().values())
//		{
//			if(name.equalsIgnoreCase(net.getName()))
//				return net ;
//		}
//		return null ;
//	}
//	
//	public ECPNet createNewNet(ECPGroup owner,String name,String title,String desc,boolean benable) throws Exception
//	{
//		if(Convert.isNotNullEmpty(name))
//		{
//			StringBuilder failedr = new StringBuilder() ;
//			if(!Convert.checkVarName(name, failedr))
//				throw new Exception(failedr.toString()) ;
//			
//			ECPNet old_n = owner.getNetByName(name) ;
//			if(old_n!=null)
//				throw new Exception("net with name "+name+ " is already existed in group") ;
//		}
//		
//		String id = IdCreator.newSeqId() ;
//		ECPNet rnn = new ECPNet(this,id).asBasic(name, title, desc) ;
//		rnn.bEnable = benable ;
//		rnn.setOwner(owner);
//		saveNet(rnn);
//		this.listNetsMap().put(id,rnn) ;
//		clearCache();
//		return rnn ;
//	}
//	
//	public ECPNet updateNet(String id,JSONObject jo)  throws Exception
//	{
//		ECPNet rnn = this.getNetById(id) ;
//		if(rnn==null)
//			throw new Exception("no net found with id="+id) ;
//		rnn.fromJO(jo) ;
//		this.saveNet(rnn);
//		clearCache();
//		return rnn ;
//	}
//	
//	public ECPNet updateNet(String id,String name,String title,String desc,boolean benable) throws Exception
//	{
//		ECPNet rnn = this.getNetById(id) ;
//		if(rnn==null)
//			throw new Exception("no net found with id="+id) ;
//		
//		ECPNet old_n = this.getNetByName(name) ;
//		if(old_n!=null&&old_n!=rnn)
//			throw new Exception("net with name "+name+ "existed") ;
//		rnn.name = name ;
//		rnn.title = title ;
//		rnn.desc = desc ;
//		rnn.bEnable = benable ;
//		this.saveNet(rnn);
//		clearCache();
//		return rnn ;
//	}
//	
//	public ECPNet delNet(String id) throws Exception
//	{
//		ECPNet rnn = this.getNetById(id) ;
//		if(rnn==null)
//			throw new Exception("no net found with id="+id) ;
//		File f = calNetFile(id,null) ;
//		if(f.delete())
//		{
//			f = calNetFile(id,"ext") ;
//			f.delete() ;
//		}
//		rnn = listNetsMap().remove(id) ;
//		if(rnn!=null)
//		{
//			rnn.getOwner().getId2NetMap().remove(id) ;
//		}
//		clearCache();
//		return rnn ;
//	}
//	
//
//	public ECPNet impNetByJO(JSONObject net_jo,String newname,String new_title,boolean force_replace,StringBuilder failedr) throws Exception
//	{
//		String id = IdCreator.newSeqId();//.optString("id") ;
//		//if(Convert.isn)
//		ECPNet ret = new ECPNet(this,id) ;
//		if(!ret.fromJO(net_jo))
//		{
//			failedr.append("invalid net jo format");
//			return null ;
//		}
//		
//		if(!Convert.checkVarName(newname, failedr))
//			throw new Exception(failedr.toString()) ;
//		
//		ECPNet old_n = this.getNetByName(newname) ;
//		if(old_n!=null && !force_replace)
//			throw new Exception("net with name "+newname+ " is already existed") ;
//		
//		List<ECPNet> nets = this.listNets();
//		
//		if(old_n!=null && force_replace)
//		{//replace old one
//			if(old_n.RT_isRunning())
//			{
//				failedr.append("cannot replace net ,becuse net is running") ;
//				return null;
//			}
//			ret.id = old_n.id ;
//			if(Convert.isNotNullEmpty(new_title))
//				ret.title = new_title ;
//			int k = nets.indexOf(old_n) ;
//			saveNet(ret);
//			nets.set(k,ret) ;
//			clearCache();
//			return ret ;
//		}
//		
//		//add new one
//		ret.id = IdCreator.newSeqId() ;
//		ret.name = newname ;
//		if(Convert.isNotNullEmpty(new_title))
//			ret.title = new_title ;
//		saveNet(ret);
//		nets.add(ret) ;
//		clearCache();
//		return ret ;
//	}
//
//	

	private synchronized void clearCache()
	{
		
	}
	
	// -------- rt
	
	
	
}
