package org.iottree.core.ecp.run;

import java.util.List;

import org.iottree.core.cxt.JSObMap;
import org.iottree.core.cxt.JsDef;
import org.iottree.core.cxt.JsProp;
import org.iottree.core.util.Convert;
import org.iottree.core.util.logger.ILogable;
import org.json.JSONObject;

/**
 * block的输入输出统一定义
 * @author zzj
 *
 */
public abstract class IO extends JSObMap implements ILogable
{
	RunBlk owner ;
	
	String name = null ;
	
	String title = null ;
	
	String desc = null ;
	

	private boolean bNeed = true ;
	
	
	public IO(RunBlk owner)
	{
		this.owner =owner;
	}
	
	public IO(RunBlk owner,String name,String title,String desc)
	{
		StringBuilder failedr = new StringBuilder() ;
		if(!Convert.checkVarName(name, true, failedr))
			throw new IllegalArgumentException(failedr.toString()) ;
		
		this.owner =owner;
		
		this.name = name ;
		this.title = title ;
		this.desc = desc ;
	}
	
	IO asTitleDesc(String title,String desc)
	{
		this.title = title ;
		this.desc = desc ;
		return this ;
	}
	
	public RunBlk getOwner()
	{
		return this.owner ;
	}
	
	protected void setBasicFrom(IO io)
	{
		this.name = io.name ;
		this.title = io.title ;
		this.desc=io.desc ;
		this.bNeed = io.bNeed ;
	}
//	public abstract String getTpName() ;
//	
//	public abstract String getTpTitle() ;
//	
//	public abstract String getTpDesc() ;
	
	public abstract String getIOType() ;

	public String getIOName()
	{
		return this.name;
	}
	
	public String getIOTitle()
	{
		return this.title ;
	}
	
	public String getIODesc()
	{
		return this.desc ;
	}
	
	@JsDef
	public boolean isNeeded()
	{
		return this.bNeed ;
	}
	/**
	 * 类型专用的缺省参数设置
	 * @param plugpm
	 */
	public abstract void TP_setIODefPM(JSONObject plugpm) ;
	
	/**
	 * 
	 * @return
	 */
	public abstract JSONObject TP_getIODefPM() ;
	
	public abstract boolean isIONeedPM() ;
	
	public abstract boolean isIOPMSetInRunner() ;
	
	public abstract void setIOPM(JSONObject plugpm) ;
	
	public abstract JSONObject getIOPM() ;
	
	/**
	 * 用来支持配置界面显示
	 * @return
	 */
	public abstract String getIOPMTitle() ;
	
	public abstract boolean isIOPMReady(StringBuilder failedr) ;
	
	public JSONObject TP_toJO()
	{
		JSONObject ret = new JSONObject() ;
		//ret.put("_tp", this.getTpName()) ;
		ret.put("n",this.name) ;
		ret.putOpt("t", this.title) ;
		ret.putOpt("d", this.desc) ;
		JSONObject pm = this.TP_getIODefPM();
		ret.putOpt("def_pm", pm) ;
		
		ret.put("needed",this.bNeed) ;
		return ret ;
	}
	
	public boolean TP_fromJO(JSONObject jo)
	{
		this.name = jo.optString("n");
		if(Convert.isNullOrEmpty(this.name))
			return false;
		this.title = jo.optString("t") ;
		this.desc=  jo.optString("d") ;
		this.bNeed = jo.optBoolean("needed",true) ;
		JSONObject pm = jo.optJSONObject("def_pm") ;
		if(pm!=null)
			this.TP_setIODefPM(pm);
		return true;
	}
	
	/**
	 * 
	 * @param root_nc
	 * @param top_nd
	 * @return
	 */
	public JSONObject INS_toJO() //(AbstractNodeC root_nc,AbstractBase top_nd)
	{
		JSONObject ret = new JSONObject() ;
		//ret.put("_tp", this.getTpName()) ;
		ret.put("n",this.name) ;
		ret.putOpt("t", this.title) ; //为前端展示输出
		ret.putOpt("d", this.desc) ;
		ret.put("needed",this.bNeed) ;
		ret.put("ins_pm_need", this.isIONeedPM()) ;
		ret.put("ins_pm_in_runner", this.isIOPMSetInRunner()) ;
		if(this.isIONeedPM())
		{
			JSONObject pm = this.getIOPM();
			
			ret.putOpt("ins_pm", pm) ;
			ret.putOpt("ins_pm_tt", this.getIOPMTitle()) ;
			StringBuilder pm_sb = new StringBuilder() ;
			boolean bready = this.isIOPMReady(pm_sb) ;
			ret.putOpt("ins_pm_rd", bready) ;
			ret.putOpt("ins_pm_err", pm_sb.toString()) ;
		}
		ret.put("TP", this.TP_toJO());
		return ret ;
	}
	
	public boolean INS_fromJO(JSONObject jo) // RunBlkRunner runner, ,AbstractNodeC root_nc,AbstractBase top_nd)
	{
		this.name = jo.optString("n");
		if(Convert.isNullOrEmpty(this.name))
			return false;
//		this.title = jo.optString("t") ; //不允许修改TP中定义的内容
//		this.desc=  jo.optString("d") ;
//		this.bNeed = jo.optBoolean("needed",true) ;
		JSONObject pm = jo.optJSONObject("ins_pm") ;
		if(pm!=null)
		{
//			if(runner!=null)
//				runner.setIOPM(this.name,pm) ;
//			else
				this.setIOPM(pm);
		}
		return true;
	}
	
	@Override
	public List<JsProp> JS_props()
	{
		List<JsProp> jsp = super.JS_props();
		jsp.add(new JsProp("title",null,String.class,false,"部件标题","")) ;
		jsp.add(new JsProp("desc",null,String.class,false,"部件型号","")) ;
		return jsp;
	}
	
	@Override
	public Object JS_get(String key)
	{
		Object objv = super.JS_get(key) ;
		if(objv!=null)
			return objv ;
		
		switch(key)
		{
		case "name":
			return this.getIOName() ;
		
		default:
			return null ;
		}
	}
	
	
//	public RunBlkRunner RT_getBlkRunner() //throws RTException
//	{
//		if(!(this.owner instanceof RunBlkRunner))
//			throw new RTException("not in RunBlkRunner") ;
//		
//		return (RunBlkRunner)this.owner ;
//	}
	
	/**
	 * 每次运行都会调用，用来确保IO本身正常
	 * 1，prop可以用此判断输入条件是否具备，如果不具备（如输入值无效等），则不会进入具体进行
	 * 2 ,查看IO可以在此判断相关插件对象是否有效
	 * @param failedr
	 * @return
	 */
	public abstract boolean RT_check(StringBuilder failedr) ;
	
	/**
	 * 运行时产生的数据，设备树会根据此内容定时进行存储。
	 * 并且在设备树运行前，进行装载
	 * 
	 * 不同io可以根据需要进行运行数据的保存和恢复
	 * @return
	 */
	public JSONObject RT_toJO() {return null ;}
	
	public boolean RT_fromJO(JSONObject jo) {return true;} 
	
	/**
	 * IO相对于设备树运行结果输出，可以是单个值，也可以是JSONObjec谈对象
	 * 此函数配合blkrunner，可以为外界提供统一的运行结果数据格式
	 * @return
	 */
	public Object RT_RES_toVal()
	{
		return null ;
	}
	
	@JsDef
	public boolean is_io_ready()
	{
		if(!this.isIONeedPM())
			return true ;
		StringBuilder failedr = new StringBuilder() ;
		return isIOPMReady(failedr) ;
	}
}
