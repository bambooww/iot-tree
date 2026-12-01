package org.iottree.core.ecp;

import org.iottree.core.util.Convert;
import org.iottree.core.util.logger.ILogable;
import org.json.JSONObject;

public class RTEvent implements ILogable
{
	ECPNode owner = null;
	
	ECPEvent devEvt = null ;
	
	boolean bTriggered = false;
	
	/**
	 * 状态改变时间
	 */
	long chgedDT = -1 ;
	
	/**
	 * 上一次计算结果时间
	 */
	long lastDT = -1 ;
	
	String triggeredInf = null ;
	
	JSONObject evtData = null ;
	
	boolean bErr = false;
	
	String errInf = null ;
	
	public RTEvent(ECPNode owner,ECPEvent dp)
	{
		this.owner = owner ;
		this.devEvt = dp ;
	}
	
	public ECPNode getOwner()
	{
		return this.owner ;
	}
	

	
	public ECPEvent getECPEvent()
	{
		return this.devEvt ;
	}
	
	public boolean isTriggered()
	{
		return this.bTriggered ;
	}
	
	public long getChgedDT()
	{
		return this.chgedDT ;
	}
	
	public String getTriggeredInf()
	{
		return this.triggeredInf ;
	}
	
	public JSONObject getEventData()
	{
		return evtData ;
	}
	
	public boolean isErr()
	{
		return this.bErr ;
	}
	
	public String getErrInf()
	{
		return errInf ;
	}
	
	
	public JSONObject toJO()
	{
		JSONObject jo = new JSONObject() ;
		jo.put("n", this.devEvt.getName()) ;
		jo.putOpt("trig", this.bTriggered) ;
		jo.putOpt("chg_dt", this.chgedDT) ;
		jo.putOpt("last_dt", this.lastDT) ;
		jo.putOpt("trig_inf", this.triggeredInf) ;
		jo.putOpt("b_err", this.bErr) ;
		jo.putOpt("err_inf", this.errInf) ;
		return jo ;
	}
	
	public static RTEvent fromJO(ECPNode owner,ECPEvent dp,JSONObject jo)
	{
		String pn = jo.optString("n") ;
		if(Convert.isNullOrEmpty(pn))
			return null ;
		RTEvent rdp = new RTEvent(owner,dp) ;
		rdp.bTriggered = jo.optBoolean("trig",false) ;
		rdp.chgedDT = jo.optLong("chg_dt") ;
		rdp.lastDT = jo.optLong("last_dt") ;
		rdp.triggeredInf = jo.optString("trig_inf") ;
		rdp.bErr = jo.optBoolean("b_err",false) ;
		rdp.errInf = jo.optString("err_inf") ;
		return rdp ;
	}
	
	private boolean chkTriggerChg(boolean btrigg,String inf)
	{
		if(this.bTriggered!=btrigg)
			return true ;
		if(btrigg)
		{
			if(Convert.isNullOrEmpty(inf))
			{
				if(Convert.isNotNullEmpty(this.triggeredInf))
					return true;
			}
			else
			{
				if(!inf.equals(this.triggeredInf))
					return true ;
			}
		}
		
		return false;
	}
	
//	boolean RT_run() //throws NoSuchMethodException, ScriptException
//	{
//		String ret_jstr = null ;
//		try
//		{
//			DevNodeCodeItem ci = devEvt.JS_getJsFuncCodeItem() ;
//			ret_jstr = (String)ci.runCodeFunc() ;
//		}
//		catch(Exception ee)
//		{
//			bErr = true ;
//			this.errInf = ee.getMessage() ;
//			LOG_debug(ee.getMessage(), ee);
//			return false;
//		}
//		
//		boolean btrigg ;
//		String inf  ;
//		
//		if(ret_jstr.startsWith("["))
//		{
//			JSONArray jarr = new JSONArray(ret_jstr) ;
//			if(jarr.length()<1) return false;
//			btrigg = jarr.optBoolean(0) ;
//			inf  = jarr.optString(1) ;
//			evtData = jarr.optJSONObject(2) ;
//		}
//		else
//		{
//			JSONObject jo = new JSONObject(ret_jstr) ;
//			btrigg = jo.optBoolean("triggered",false) ;
//			inf = jo.optString("inf") ;
//			evtData = jo.optJSONObject("data") ;
//		}
//		
//		if(!chkTriggerChg(btrigg, inf))
//		{
//			this.lastDT = System.currentTimeMillis() ;
//		}
//		else
//		{
//			this.bTriggered = btrigg ;
//			this.triggeredInf = inf ;
//			this.chgedDT=this.lastDT = System.currentTimeMillis() ;
//		}
//		
//		bErr = false;
//		errInf = null ;
//		return true ;
//	}
}
