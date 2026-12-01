package org.iottree.core.ecp.util;

import org.iottree.core.util.Lan;

public enum LifeTP
{
	usage_time(0,"运行/使用时间","Run/Usage Time"),
	usage_num(1,"运行/使用次数","Run/Usage Number"),
	fixed_time(2,"固定时间","Fixed Time"); //fix during time after producted
	
	private final int val ;
	private final String tt_cn ;
	private final String tt_en ;
	
	LifeTP(int v,String t_cn,String t_en)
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
	
	public static LifeTP valueOf(int v)
	{
		switch(v)
		{
		case 0:
			return usage_time;
		case 1:
			return usage_num;
		case 2:
			return fixed_time ;
		default:
			return null ;
		}
	}
}
