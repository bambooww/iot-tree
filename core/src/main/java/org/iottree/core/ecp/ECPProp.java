package org.iottree.core.ecp;

import org.iottree.core.UAVal;
import org.iottree.core.util.Convert;
import org.json.JSONObject;

/**
 * prop definition
 * 
 * @author jason.zhu
 */
public class ECPProp
{
	String name ;
	
	
	String title = null ;
	
	String desc = null ;
	
	UAVal.ValTP valTP = UAVal.ValTP.vt_str ;
	
	/**
	 * 缺省字符串值
	 */
	String defStrV = null ;
	
	/**
	 * 是否是静态属性
	 * 静态属性只在DevPart中有效，并且只能在DevPart中设置
	 * 在设备引用时，此属性值都一样。在DevPart中修改之后，所有设备引用都会起作用
	 */
	private boolean bCompStatic =  false;
	
	public ECPProp(String n,UAVal.ValTP vtp)
	{
		this.name = n ;
		this.valTP = vtp ;
	}
	
	public String getName()
	{
		return this.name ;
	}
	
	public String getTitle()
	{
		return this.title ;
	}
	
	public boolean isCompStatic()
	{
		return this.bCompStatic ;
	}
	
	
	public JSONObject toJO()
	{
		return new JSONObject().put("n",this.name).putOpt("t", this.title).putOpt("d", this.desc)
				.put("vt", this.valTP.getInt()).putOpt("def_strv", this.defStrV)
				.put("comp_static", bCompStatic) ;
	}
	
	void fromJO(JSONObject jo)
	{
		this.valTP = UAVal.getValTp(jo.optInt("vt",UAVal.ValTP.vt_str.getInt())) ;
		this.title = jo.optString("t") ;
		this.desc = jo.optString("d") ;
		this.defStrV = jo.optString("def_strv") ;
		this.bCompStatic = jo.optBoolean("comp_static",false) ;
	}
	
	public static ECPProp createFromJO(JSONObject jo,StringBuilder failedr)
	{
		String n = jo.optString("n") ;
		if(Convert.isNullOrEmpty(n))
		{
			failedr.append("no prop n in jo") ;
			return null ;
		}
		UAVal.ValTP vt = UAVal.getValTp(jo.optInt("vt",UAVal.ValTP.vt_str.getInt())) ;
		ECPProp ret = new ECPProp(n,vt) ;
		ret.fromJO(jo);
		return ret ;
	}
}
