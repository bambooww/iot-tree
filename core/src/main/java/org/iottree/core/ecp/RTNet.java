package org.iottree.core.ecp;

import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;

import org.iottree.core.util.logger.ILogger;
import org.iottree.core.util.logger.LoggerManager;
import org.json.JSONArray;
import org.json.JSONObject;

public class RTNet
{
	private ILogger log ;
	
	private HashMap<String,RTCompIns> id2rt_ins = null;//new HashMap<>() ;
	
	private ECPNet net ;
	
	//private transient 
	
	public RTNet(ECPNet net)
	{
		this.net = net ;
		log = LoggerManager.getLogger("RTNet_"+net.getId()) ;
	}
	
	public ECPNet getNet()
	{
		return this.net ;
	}
	
	public String getNetId()
	{
		return this.net.getId() ;
	}
	
	public HashMap<String,RTCompIns> getRTCompInsMap()
	{
		return this.getRTCompInsMap(false) ;
	}
	
	private synchronized HashMap<String,RTCompIns> getRTCompInsMap(boolean b_reload)
	{
		if(id2rt_ins!=null && !b_reload)
			return this.id2rt_ins ;
		
		HashMap<String,RTCompIns> id2ins = new HashMap<>() ;
		for(ECPNode nd:net.getId2Node().values())
		{
			if(!(nd instanceof ECPCompIns))
				continue ;
			
			ECPCompIns ins = (ECPCompIns)nd ;
			RTCompIns rt_cins = new RTCompIns(ins) ;
			id2ins.put(ins.getId(),rt_cins) ;
		}
		
		return this.id2rt_ins = id2ins ;
	}
	
	protected void RT_runInit()
	{
		HashMap<String,RTCompIns> id2ins = getRTCompInsMap(true) ;
		for(RTCompIns ins:id2ins.values())
		{
			ins.RT_runInit();
		}
	}
	
	protected void RT_runLoop()
	{
		HashMap<String,RTCompIns> id2ins = getRTCompInsMap(false) ;
		for(RTCompIns ins:id2ins.values())
		{
			ins.RT_runLoop();
		}
	}
	
	protected void RT_runEnd()
	{
		HashMap<String,RTCompIns> id2ins = getRTCompInsMap(false) ;
		for(RTCompIns ins:id2ins.values())
		{
			ins.RT_runEnd();
		}
	}
	
//	private void RT_tickAllNodes()
//	{
//		
//	}
	
	private transient Timer netTickTimer = null ;
	
	private boolean RT_running = false;

	public synchronized boolean RT_start(StringBuilder failedr)
	{
		if(netTickTimer!=null)
		{
			netTickTimer.cancel();
		}
		
		RT_runInit();
		
		netTickTimer = new Timer() ;
		
		TimerTask netTick1S = new TimerTask() {
	        @Override
	        public void run()
	        {
	            try
	            {
	            	RT_runLoop();
	            }
	            catch(Exception ee)
	            {
	            	log.warn("RTNet ["+RTNet.this.getNetId()+"] Tick Err",ee);
	            }
	        }
	    };
	    
		netTickTimer.schedule(netTick1S, 0, 1000);
		
		RT_running = true ;
		
		return true;
	}

	public synchronized void RT_stop()
	{
		if(netTickTimer!=null)
		{
			netTickTimer.cancel();
			netTickTimer = null;
		}
		
		RT_runEnd();
		RT_running = false ;
	}

	public boolean RT_isRunning()
	{
		return RT_running ;
	}
	
	public JSONObject RT_toJO()
	{
		JSONObject ret = new JSONObject() ;
		JSONArray jarr = new JSONArray() ;
		ret.put("rt_compins", jarr) ;
		for(RTCompIns ci:id2rt_ins.values())
		{
			jarr.put(ci.RT_toJO()) ;
		}
		return ret;
	}
}
