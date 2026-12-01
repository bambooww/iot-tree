package org.iottree.core.ecp.run;

import java.util.ArrayList;

import org.iottree.core.UAVal;
import org.iottree.core.UAVal.ValTP;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

public class RunBlkPM
{
	public static class EnumVal
	{
		public String strv ;
		public String tt ;
		
		EnumVal(String strv,String tt)
		{
			this.strv = strv ;
			this.tt = tt ;
		}
		
		public JSONArray toJArr()
		{
			JSONArray jo = new JSONArray() ;
			jo.put(strv) ;
			jo.put(tt) ;
			return jo ;
		}
	}
	
	private static EnumVal fromEnumValJArr(JSONArray jarr)
	{
		if(jarr.length()<2)
			return null ;
		String strv = jarr.getString(0) ;
		String tt = jarr.getString(1) ;
		if(strv==null || Convert.isNullOrEmpty(tt))
			return null ;
		return new EnumVal(strv,tt) ;
	}
	
	RunBlk owner ;
	
	String name ;
	
	String title ;
	
	String desc ;
	
	/**
	 * 值类型
	 */
	ValTP vtp = ValTP.vt_str ;
	
	boolean bNeeded = true;
	
	ArrayList<EnumVal> enumVals = null ;
	
	/**
	 * ins 中设置的具体值
	 */
	String pmVal = null ;
	
	public RunBlkPM(RunBlk owner)
	{
		this.owner =owner;
	}
	
	RunBlkPM copyMe(RunBlk owner)
	{
		RunBlkPM ret = new RunBlkPM(owner) ;
		ret.name = this.name ;
		ret.title = this.title ;
		ret.desc = this.desc ;
		ret.vtp = this.vtp ;
		ret.bNeeded = this.bNeeded ;
		ret.enumVals = this.enumVals ;
		ret.pmVal = this.pmVal ;
		return ret ;
	}
//	public RunBlkPM(RunBlk owner,String name,String title,String desc)
//	{
//		StringBuilder failedr = new StringBuilder() ;
//		if(!Convert.checkVarName(name, true, failedr))
//			throw new IllegalArgumentException(failedr.toString()) ;
//		
//		this.owner =owner;
//		
//		this.name = name ;
//		this.title = title ;
//		this.desc = desc ;
//	}
	
	public RunBlk getOwner()
	{
		return this.owner ;
	}
	
	public String getName()
	{
		return this.name;
	}
	
	public String getTitle()
	{
		return this.title ;
	}
	
	public String getDesc()
	{
		return this.desc ;
	}
	
	public ValTP getValTP()
	{
		if(this.vtp==null)
			return ValTP.vt_str ;
		return this.vtp ;
	}
	
	public boolean isNeeded()
	{
		return this.bNeeded ;
	}
	
	public ArrayList<EnumVal> getEnumVals()
	{
		return this.enumVals ;
	}
	
	public void INS_setPM(String pm_val)
	{
		this.pmVal = pm_val ;
	}
	
	public String INS_getPM()
	{
		return this.pmVal ;
	}
	
	public Object INS_getPMValObj()
	{
		return UAVal.transStr2ObjVal(this.vtp, this.pmVal);
	}
	
	public JSONObject TP_toJO()
	{
		JSONObject jo = new JSONObject() ;
		jo.put("n",this.name) ;
		jo.putOpt("t",this.title) ;
		jo.putOpt("d",this.desc) ;
		jo.put("vt", this.vtp.getStr()) ;
		jo.put("needed", this.bNeeded) ;
		if(enumVals!=null && enumVals.size()>0)
		{
			JSONArray jarr = new JSONArray() ;
			for(EnumVal ev:this.enumVals)
			{
				jarr.put(ev.toJArr()) ;
			}
			jo.put("enum_vals",jarr) ;
		}
		return jo ;
	}
	
	public JSONObject INS_toJO()
	{
		JSONObject jo = this.TP_toJO() ;
		jo.putOpt("pm_val", this.pmVal) ;
		return jo ;
	}
	
	public static RunBlkPM TP_fromJO(RunBlk owner,JSONObject jo)
	{
		String n = jo.optString("n") ;
		if(Convert.isNullOrEmpty(n))
			return null ;
		RunBlkPM ret = new RunBlkPM(owner) ;
		ret.name = n ;
		ret.title = jo.optString("t") ;
		ret.desc = jo.optString("d") ;
		ret.vtp = UAVal.getValTp(jo.optString("vt", "str")) ;
		ret.bNeeded = jo.optBoolean("needed", true) ;
		JSONArray jarr = jo.optJSONArray("enum_vals") ;
		int nn;
		if(jarr!=null && (nn=jarr.length())>0)
		{
			ArrayList<EnumVal> evs = new ArrayList<>() ;
			for(int i = 0 ; i < nn ; i ++)
			{
				JSONArray tmpjarr = jarr.getJSONArray(i) ;
				EnumVal ev = fromEnumValJArr(tmpjarr) ;
				if(ev==null)
					continue ;
				evs.add(ev) ;
			}
			ret.enumVals = evs ;
		}
		return ret ;
	}
	
	public static RunBlkPM INS_fromJO(RunBlk owner,JSONObject jo)
	{
		RunBlkPM bpm = TP_fromJO(owner,jo) ;
		if(bpm==null)
			return bpm ;
		
		bpm.pmVal = jo.optString("pm_val") ;
		return bpm ;
	}
}
