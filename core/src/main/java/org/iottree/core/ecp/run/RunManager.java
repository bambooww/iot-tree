package org.iottree.core.ecp.run;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.util.HashSet;
import java.util.LinkedHashMap;

import org.iottree.core.Config;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;


/**
 * 设备、部件运行管理
 * 
 * 基于运行块，设备树节点可以定义各种需要的运行块，并伴随相关的属性、故障等基本信息
 * 
 * @author zzj
 *
 */
public class RunManager
{
	private static RunManager instance = null ;
	
	public static RunManager getInstance()
	{
		if(instance!=null)
			return instance ;
		
		synchronized(RunManager.class)
		{
			if(instance!=null)
				return instance ;
			
			instance = new RunManager() ;
			return instance ;
		}
	}
	
	private static boolean bWebappAllLoaded = true;
	
	private static LinkedHashMap<String,IOPlug> ALL_IOPLUGS = null ;
	
	public static LinkedHashMap<String,IOPlug> getIOPlugsAll()
	{
		if(ALL_IOPLUGS!=null)
			return ALL_IOPLUGS ;
		
		if(!bWebappAllLoaded)
			throw new RuntimeException("must be gotten after webapp all loaded") ;
		
		synchronized(RunManager.class)
		{
			if(ALL_IOPLUGS!=null)
				return ALL_IOPLUGS ;
			
			try
			{
				//TODO 还需要根据不同的app装载不同的IOPlug，只有IOPlug装载完成之后，才能有效的装载运行块
				
				ALL_IOPLUGS = loadAllIOPlugs() ;
				return ALL_IOPLUGS;
			}
			catch(Exception e)
			{
				e.printStackTrace();
				return null ;
			}
		}
	}
	
	public static IOPlug getIOPlug(String plugn)
	{
		return getIOPlugsAll().get(plugn) ;
	}

	private static LinkedHashMap<String,IOPlug> loadAllIOPlugs() throws IOException
	{
		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        
		LinkedHashMap<String,IOPlug> rets = new LinkedHashMap<>() ;
        try (InputStream inps = classLoader.getResourceAsStream("com/iottree/platform/run/ext/io_plugs.json"))
        {
        	String txt = Convert.readStreamTxt(inps, 100000);
        	JSONArray jarr = new JSONArray(txt) ;
        	int n = jarr.length() ;
        	for(int i = 0 ; i < n ; i ++)
        	{
        		JSONObject jo = jarr.getJSONObject(i) ;
        		String cn = jo.optString("cn") ;
        		if(Convert.isNullOrEmpty(cn))
        			continue ;
        		try
        		{
	        		cn = "com.iottree.platform.run.ext."+cn ;
	        		Class<?> c = Class.forName(cn) ;
	        		Constructor<?> ccc = c.getConstructor(RunBlk.class) ;
	        		IOPlug drb = (IOPlug)ccc.newInstance((RunBlk)null) ;
	        		rets.put(drb.getPlugName(),drb) ;
        		}
        		catch(Exception e)
        		{
        			e.printStackTrace();
        		}
        	}
        }
        return rets ;
	}
	
	
	private static LinkedHashMap<String,RunBlk> ALL_BLKTPS = null ;
	
	public static LinkedHashMap<String,RunBlk> getBlocksAll()
	{
		if(ALL_BLKTPS!=null)
			return ALL_BLKTPS ;
		
		getIOPlugsAll() ;//must after IOPlug gotten
		
		synchronized(RunManager.class)
		{
			if(ALL_BLKTPS!=null)
				return ALL_BLKTPS ;
			
			try
			{
				ALL_BLKTPS = loadAllBlkTPs() ;
				return ALL_BLKTPS;
			}
			catch(Exception e)
			{
				e.printStackTrace();
				return null ;
			}
		}
	}
	
	public static RunBlk getBlkTP(String name)
	{
		return getBlocksAll().get(name) ;
	}
	
	private static LinkedHashMap<String,RunBlk> loadAllBlkTPs() throws Exception
	{
		LinkedHashMap<String,RunBlk> rets = new LinkedHashMap<>() ;
		File dir = getRunBlksDir() ;
		if(!dir.exists())
			return rets ;
		
		File[] fs =dir.listFiles(new FileFilter() {

			@Override
			public boolean accept(File f)
			{
				if(!f.isFile()) return false;
				String fn = f.getName() ;
				return fn.startsWith("blk_") && fn.endsWith(".json");
			}}) ;
		for(File f:fs)
		{
			String fn = f.getName() ;
			String jsfn = fn.substring(0,fn.length()-5)+".js" ;
			JSONObject tmpjo = Convert.readFileJO(f) ;
			File fjs = new File(f.getParentFile(),jsfn) ;
			if(fjs.exists())
			{
				String jstxt = Convert.readFileTxt(fjs) ;
				tmpjo.putOpt("run_js",jstxt) ;
			}
			RunBlk blk = new RunBlk(null,null) ;
			if(!blk.TP_fromJO(tmpjo))
				continue ;
			rets.put(blk.getName(),blk) ;
		}
		return rets ;
	}
	
	private static File getRunBlksDir()
	{
		return new File(Config.getDataDirBase(),"ecps/run_blks/") ;
	}
	
	public static boolean setSaveBlkTPJs(String tpname,String jstxt,StringBuilder failedr) throws Exception
	{
		RunBlk blk = getBlkTP(tpname);
		if(blk==null)
		{
			failedr.append("no tp blk found with name="+tpname) ;
			return false;
		}
		
		File dir = getRunBlksDir() ;
		File f = new File(dir,"blk_"+tpname+".js") ;
		if(!dir.exists())
			dir.mkdirs() ;
		Convert.writeFileTxt(f, jstxt);//may bk
		blk.setRunJS(jstxt);
		return true ;
	}
	
	private RunManager()
	{
	}

	
}


