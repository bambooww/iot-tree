package org.iottree.core.ecp;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.iottree.core.util.Convert;
import org.iottree.core.util.IdCreator;
import org.iottree.core.util.logger.ILogger;
import org.iottree.core.util.logger.LoggerManager;
import org.json.JSONObject;

public class ECPGroupRoot extends ECPGroup
{
	private static ILogger log = LoggerManager.getLogger(ECPGroupRoot.class) ;
	
	ECPManager ecpMgr ;
	
	boolean bEnable = true ;
	
	private LinkedHashMap<String,ECPNet> nets = null ;
	
	public ECPGroupRoot(ECPManager ecp_mgr,String id)
	{
		super(null, id);
		this.ecpMgr = ecp_mgr ;
	}

	public ECPManager getManager()
	{
		return this.ecpMgr ;
	}
	
	public boolean isEnable()
	{
		return this.bEnable ;
	}
	
	public void setEnable(boolean ben)
	{
		this.bEnable = ben ;
	}
	
	public void save() throws IOException
	{
		this.ecpMgr.saveGroupRoot(this);
	}
	
	@Override
	public JSONObject toJO()
	{
		return super.toJO().put("en", bEnable);
	}
	
	@Override
	public boolean fromJO(JSONObject jo)
	{
		if(!super.fromJO(null, jo))
			return false;
		this.bEnable = jo.optBoolean("en",true) ;
		return true ;
	}
	
	public JSONObject toRenderTreeJO()
	{
		JSONObject jo = super.toRenderTreeJO()  ;
		String txt = this.getTitle()+"["+this.getName()+"]" ;
		jo.put("text",txt ) ;
		jo.put("tp", "grp_root") ;
		//jo.put("icon", "fa-solid fa-network-wired") ;
		jo.put("state", new JSONObject().put("opened", true)) ;
		return jo ;
	}
	
	// -- under  groups nets or others
	
	private File getGroupRootMeFile()
	{
		return ecpMgr.calGroupRootFile(this.getId()) ;
	}
	
	private File getGroupRootMeDir()
	{
		File d = getGroupRootMeFile().getParentFile();
		return new File(d,"ecp_"+this.getId()+"/") ;
	}
	
	
	public boolean setNetToGroup(String net_id,String group_id,StringBuilder failedr) throws IOException
	{
		ECPNet n = this.getNetById(net_id) ;
		if(n==null)
		{
			failedr.append("no net found") ;
			return false;
		}
		ECPGroup grp = this.findGroupInTree(group_id);
		if(grp==null)
		{
			failedr.append("no group found") ;
			return false;
		}
		
		grp.id2net.put(n.getId(),n) ;
		this.save();//(grp.getRoot());
		return true;
	}
	
	// - net
	
	public List<ECPNet> listNets()
	{
		ArrayList<ECPNet> ret = new ArrayList<>() ;
		LinkedHashMap<String,ECPNet> id2n = listNetsMap() ;
		if(id2n!=null)
			ret.addAll(id2n.values()) ;
		return ret ;
	}
	
	public LinkedHashMap<String,ECPNet> listNetsMap()
	{
		if(nets!=null)
			return this.nets;
		
		synchronized(this)
		{
			if(nets!=null)
				return nets;
			
			try
			{
				LinkedHashMap<String,ECPNet> id2n = new LinkedHashMap<>() ;
				List<ECPNet> sss = this.loadNets() ;
				if(sss!=null)
				{
					for(ECPNet net:sss)
					{
						net.onAfterLoaded() ;
						id2n.put(net.getId(), net) ;
					}
				}
				return nets = id2n ;
			}
			catch(Exception ee)
			{
				ee.printStackTrace();
				return null ;
			}
		}
	}
	
	public List<ECPNet> findNetsByGrpId(String group_id)
	{
		ArrayList<ECPNet> rets = new ArrayList<>() ;
		for(ECPNet net:this.listNetsMap().values())
		{
			if(group_id.equals(net.getOwnerGroupId()))
				rets.add(net) ;
		}
		return rets ;
	}
	
	private ArrayList<ECPNet> loadNets() throws Exception
	{
		final FileFilter ff = new FileFilter() {
			@Override
			public boolean accept(File f)
			{
				if(!f.isFile()) return false;
				
				String fn = f.getName() ;
				return fn.startsWith("ecp_") && fn.endsWith(".net.json") ;
			}};
		ArrayList<ECPNet> rets = new ArrayList<>() ;
		
		File dir = this.calNetDir();//.getPrjSubDir() ;
		if(dir.exists())
		{
			for(File mnf:dir.listFiles(ff))
			{
				String fn = mnf.getName() ;
				String id = fn.substring(4,fn.length()-9) ;
				ECPNet mnn = loadNet(mnf,id) ;
				if(mnn==null)
				{
					log.warn("load ECPNet failed :"+mnf.getCanonicalPath());
					continue ;
				}
				rets.add(mnn) ;
			}
		}
		return rets ;
	}
	
	private ECPNet loadNet(File f,String id) throws IOException
	{
		String txt = Convert.readFileTxt(f) ;
		if(Convert.isNullOrEmpty(txt))
			return null ;
		JSONObject jo = new JSONObject(txt)  ;
		
		ECPNet ret = new ECPNet(this,id) ;
		if(!ret.fromJO(jo))
		{
			return null ;
		}
		
		//load ext
		f = calNetFile(id,"ext") ;
		jo = Convert.readFileJO(f) ;
		if(jo==null) jo = new JSONObject() ;
		ret.injectExtJO(jo);
		return ret ;
	}
	
	private File calNetDir()
	{
		return new File(this.getGroupRootMeDir(),"nets/");
	}
	
	
	private File calNetFile(String id,String suf)
	{
		if(Convert.isNullOrEmpty(suf))
			suf = "net" ;
		File dir = calNetDir() ;
		return new File(dir,"ecp_"+id+"."+suf+".json") ;
	}
	
	public void saveNet(ECPNet mnn) throws IOException
	{
		File f = calNetFile(mnn.getId(),null) ;
		JSONObject jo = mnn.toJO() ;
		Convert.writeFileTxt(f, jo.toString());
	}
	
	public void saveNetExt(ECPNet mnn) throws IOException
	{
		File f = calNetFile(mnn.getId(),"ext") ;
		JSONObject jo = mnn.extractExtJO() ;
		Convert.writeFileTxt(f, jo.toString());
	}
	
	public ECPNet getNetById(String id)
	{
		return this.listNetsMap().get(id) ;
	}
	
	public ECPNet getNetByName(String name)
	{
		for(ECPNet net:this.listNetsMap().values())
		{
			if(name.equalsIgnoreCase(net.getName()))
				return net ;
		}
		return null ;
	}
	
	public ECPNet createNewNet(ECPGroup owner,String name,String title,String desc,boolean benable) throws Exception
	{
		if(Convert.isNotNullEmpty(name))
		{
			StringBuilder failedr = new StringBuilder() ;
			if(!Convert.checkVarName(name, failedr))
				throw new Exception(failedr.toString()) ;
			
			ECPNet old_n = owner.getNetByName(name) ;
			if(old_n!=null)
				throw new Exception("net with name "+name+ " is already existed in group") ;
		}
		
		String id = IdCreator.newSeqId() ;
		ECPNet rnn = new ECPNet(this,id).asBasic(name, title, desc) ;
		rnn.bEnable = benable ;
		rnn.setOwner(owner);
		saveNet(rnn);
		this.listNetsMap().put(id,rnn) ;
		clearCache();
		return rnn ;
	}
	
	public ECPNet updateNet(String id,JSONObject jo)  throws Exception
	{
		ECPNet rnn = this.getNetById(id) ;
		if(rnn==null)
			throw new Exception("no net found with id="+id) ;
		rnn.fromJO(jo) ;
		this.saveNet(rnn);
		clearCache();
		return rnn ;
	}
	
	public ECPNet updateNet(String id,String name,String title,String desc,boolean benable) throws Exception
	{
		ECPNet rnn = this.getNetById(id) ;
		if(rnn==null)
			throw new Exception("no net found with id="+id) ;
		
		ECPNet old_n = this.getNetByName(name) ;
		if(old_n!=null&&old_n!=rnn)
			throw new Exception("net with name "+name+ "existed") ;
		rnn.name = name ;
		rnn.title = title ;
		rnn.desc = desc ;
		rnn.bEnable = benable ;
		this.saveNet(rnn);
		clearCache();
		return rnn ;
	}
	
	public ECPNet delNet(String id) throws Exception
	{
		ECPNet rnn = this.getNetById(id) ;
		if(rnn==null)
			throw new Exception("no net found with id="+id) ;
		File f = calNetFile(id,null) ;
		if(f.delete())
		{
			f = calNetFile(id,"ext") ;
			f.delete() ;
		}
		rnn = listNetsMap().remove(id) ;
		if(rnn!=null)
		{
			rnn.getOwner().getId2NetMap().remove(id) ;
		}
		clearCache();
		return rnn ;
	}
	
	private synchronized void clearCache()
	{
		
	}
	
	public ECPNet impNetByJO(JSONObject net_jo,String newname,String new_title,boolean force_replace,StringBuilder failedr) throws Exception
	{
		String id = IdCreator.newSeqId();//.optString("id") ;
		//if(Convert.isn)
		ECPNet ret = new ECPNet(this,id) ;
		if(!ret.fromJO(net_jo))
		{
			failedr.append("invalid net jo format");
			return null ;
		}
		
		if(!Convert.checkVarName(newname, failedr))
			throw new Exception(failedr.toString()) ;
		
		ECPNet old_n = this.getNetByName(newname) ;
		if(old_n!=null && !force_replace)
			throw new Exception("net with name "+newname+ " is already existed") ;
		
		List<ECPNet> nets = this.listNets();
		
		if(old_n!=null && force_replace)
		{//replace old one
			if(old_n.RT_isRunning())
			{
				failedr.append("cannot replace net ,becuse net is running") ;
				return null;
			}
			ret.id = old_n.id ;
			if(Convert.isNotNullEmpty(new_title))
				ret.title = new_title ;
			int k = nets.indexOf(old_n) ;
			saveNet(ret);
			nets.set(k,ret) ;
			clearCache();
			return ret ;
		}
		
		//add new one
		ret.id = IdCreator.newSeqId() ;
		ret.name = newname ;
		if(Convert.isNotNullEmpty(new_title))
			ret.title = new_title ;
		saveNet(ret);
		nets.add(ret) ;
		clearCache();
		return ret ;
	}

	
}
