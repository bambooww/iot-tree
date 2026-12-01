package org.iottree.core.ecp;

import org.iottree.core.util.Convert;
import org.iottree.core.util.Lan;
import org.json.JSONObject;

public class ECPEvent
{
	public static enum EvtTP
	{
		remind(0,"提醒","Reminder"),
		warn(1,"警告","Warn"),
		error(2,"错误","Error"), 
		failure(3,"故障","Failure");
		
		private final int val ;
		private final String tt_cn ;
		private final String tt_en ;
		
		EvtTP(int v,String t_cn,String t_en)
		{
			val = v ;
			this.tt_cn = t_cn ;
			this.tt_en = t_en ;
		}
		
		public int getValue()
		{
			return val ;
		}
		
		public String getTitle()
		{
			if("cn".equals(Lan.getUsingLang()))
				return tt_cn;
			else
				return tt_en ;
		}
		
		public static EvtTP valueOf(int v)
		{
			switch(v)
			{
			case 0:
				return remind;
			case 1:
				return warn;
			case 2:
				return error ;
			case 3:
				return failure ;
			default:
				return null ;
			}
		}
	}
	
	EvtTP evt_tp = EvtTP.remind ;
	
	String name ;
	
	String title ;
	
	int level ;
	
	public ECPEvent(String name,EvtTP tp)
	{
		this.name = name ;
		this.evt_tp = tp ;
	}
	
	public EvtTP getEvtEP()
	{
		return this.evt_tp ;
	}
	
	public String getName()
	{
		return this.name ;
	}
	
	public String getTitle()
	{
		return this.title ;
	}
	
	public int getLevel()
	{
		return this.level ;
	}
	
	public JSONObject toJO()
	{
		return new JSONObject().put("n", this.name).put("t", this.title)
				.put("tp", this.evt_tp.getValue()).put("lvl", this.level) ;
	}
	
	void fromJO(JSONObject jo)
	{
		EvtTP tp = EvtTP.valueOf(jo.optInt("tp",0)) ;
		if(tp==null) tp = EvtTP.remind ;
		this.evt_tp = tp ;
		this.title = jo.optString("t") ;
		this.level = jo.optInt("lvl",0) ;
	}
	
	public static ECPEvent createFromJO(JSONObject jo,StringBuilder failedr)
	{
		String n = jo.optString("n") ;
		if(Convert.isNullOrEmpty(n))
		{
			failedr.append("no n found in jo");
			return null ;
		}
		EvtTP tp = EvtTP.valueOf(jo.optInt("tp",0)) ;
		if(tp==null) tp = EvtTP.remind ;
		ECPEvent r = new ECPEvent(n,tp) ;
		r.fromJO(jo) ;
		return r ;
	}
}
