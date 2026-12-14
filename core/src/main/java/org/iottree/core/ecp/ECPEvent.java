package org.iottree.core.ecp;

import org.iottree.core.util.Convert;
import org.iottree.core.util.Lan;
import org.json.JSONObject;

public class ECPEvent
{
	public static enum TP
	{
		remind(0,"提醒","Reminder"),
		warn(1,"警告","Warn"),
		error(2,"错误","Error"), 
		failure(3,"故障","Failure");
		
		private final int val ;
		private final String tt_cn ;
		private final String tt_en ;
		
		TP(int v,String t_cn,String t_en)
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
		
		public static TP valueOf(int v)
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
		
		public String getIcon()
		{
			switch(val)
			{
			case 2:
				 return "<i class='fa-regular fa-bell' style='color:red'></i>";
			case 1:
				 return "<i class='fa-solid fa-triangle-exclamation' style='color:#b46c24;'></i>" ;
			case 4:
				 return "<i class='fa-regular fa-bell' style='color:red'></i><i class='fa-solid fa-wave-square'></i>";
			case 3:
				 return "<i class='fa-solid fa-triangle-exclamation' style='color:#b46c24;'></i><i class='fa-solid fa-wave-square'></i>" ;
			 default:
			 	return "<i class='fa-solid fa-screwdriver' style='color:#306ebb;'></i>";
			}
		}
		
		public String getColor()
		{
			switch(val)
			{
			case 2:
				 return "red";
			case 1:
				 return "#b46c24;" ;
			case 4:
				 return "red";
			case 3:
				 return "#b46c24;" ;
			 default:
			 	return "#306ebb;";
			}
		}
	}
	
	TP evt_tp = TP.remind ;
	
	String name ;
	
	String title ;
	
	String desc ;
	
	int level ;
	
	public ECPEvent(String name,TP tp)
	{
		this.name = name ;
		this.evt_tp = tp ;
	}
	
	public TP getTP()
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
	
	public String getDesc()
	{
		return this.desc ;
	}
	
	public int getLevel()
	{
		return this.level ;
	}
	
	public JSONObject toJO()
	{
		return new JSONObject().put("n", this.name).put("t", this.title).putOpt("d", this.desc)
				.put("tp", this.evt_tp.getValue()).put("lvl", this.level) ;
	}
	
	void fromJO(JSONObject jo)
	{
		TP tp = TP.valueOf(jo.optInt("tp",0)) ;
		if(tp==null) tp = TP.remind ;
		this.evt_tp = tp ;
		this.title = jo.optString("t") ;
		this.desc = jo.optString("d") ;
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
		if(!Convert.checkVarName(n, true, failedr))
			return null ;
		TP tp = TP.valueOf(jo.optInt("tp",0)) ;
		if(tp==null) tp = TP.remind ;
		ECPEvent r = new ECPEvent(n,tp) ;
		r.fromJO(jo) ;
		return r ;
	}
}
