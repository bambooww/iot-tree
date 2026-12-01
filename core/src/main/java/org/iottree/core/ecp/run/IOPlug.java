package org.iottree.core.ecp.run;

import org.iottree.core.util.Convert;
import org.json.JSONObject;


/**
 * 除了本地节点上下文属性和故障定义，其他所有的进入运行块的IO接入都以插件形式存在
 * 
 * 如：实时tag，历史tag，工单维护等定制功能
 * 
 * 每个插件为运行块提供配置时功能，以及运行时js对象和功能支持。
 * @author zzj
 *
 */
public abstract class IOPlug extends IO
{
	//public static final String TP = "tag";
	
	public IOPlug(RunBlk owner)
	{
		super(owner) ;
	}
	
	public IOPlug(RunBlk owner,String name,String title,String desc)
	{
		super(owner,name,title,desc);
	}
	
	protected final IOPlug copyMe(RunBlk owner)
	{
		IOPlug ret = copyMePlug(owner) ;
		ret.setBasicFrom(this);
		ret.TP_setIODefPM(this.TP_getIODefPM());
		return ret ;
	}
	
	protected abstract IOPlug copyMePlug(RunBlk owner) ;

//	@Override
//	public String getTpName()
//	{
//		return TP;
//	}
//
//	@Override
//	public String getTpTitle()
//	{
//		return "标签输入输出";
//	}
//
//	@Override
//	public String getTpDesc()
//	{
//		return null;
//	}

	public abstract String getPlugName() ;
	
	public abstract String getPlugTitle() ;
	
	public JSONObject TP_toJO()
	{
		JSONObject ret = super.TP_toJO() ;
		//ret.put("_tp", this.getTpName()) ;
		ret.put("plug",this.getPlugName()) ;
		
		return ret ;
	}
	
	@Override
	public JSONObject INS_toJO()
	{
		JSONObject ret = super.INS_toJO() ;
		ret.put("plug",this.getPlugName()) ;
		ret.put("plug_t",this.getPlugTitle()) ;
		return ret ;
	}
	
	//public abstract IOPlugMember getMember(IOReal real) ;
	
	public static IOPlug TP_parseFromJO(RunBlk owner,JSONObject jo)
	{
		String plug = jo.optString("plug") ;
		if(Convert.isNullOrEmpty(plug))
			return null ;
		
		IOPlug p = RunManager.getIOPlug(plug) ;
		if(p==null)
		{
			System.out.println("warn:no IOPlug found with name="+plug) ;
			return null ;
		}
		p = p.copyMe(owner) ;
		p.TP_fromJO(jo) ;
		return p ;
	}
}
