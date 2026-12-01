package org.iottree.core.ecp.run;

import java.util.List;

import org.iottree.core.UAVal;
import org.iottree.core.UAVal.ValTP;
import org.iottree.core.cxt.JsDef;
import org.iottree.core.cxt.JsProp;
import org.iottree.core.ecp.ECPNode;
import org.iottree.core.util.Convert;
import org.json.JSONObject;


/**
 * 属性IO，相关参数限定与blk对应树节点和子孙节点关联的属性
 * 因此，IOPM直接在Blk内部保存
 * @author zzj
 *
 */
public class IOProp extends IO
{
	public static final String TP = "prop";
	
	/**
	 * 相对于自身的子节点id
	 */
	String subTnId = null ;
	
	/**
	 * 自身或子节点中的属性名称
	 */
	String propN = null;
	
	/**
	 * 此IO需要的属性是否自动创建，true表示会在所属节点中，自动创建对应属性
	 */
	boolean bAutoCreated = false;
	
	/**
	 * 属性值类型
	 */
	ValTP vtp = ValTP.vt_int32 ;
	
	/**
	 * 是否是以ms为单位的持续时间定义-如果是界面可以支持弹出时间输入
	 */
	boolean b_dur_ms = false;
	
	/**
	 * false表示此属性不需要输入
	 */
	boolean b_in = true ;
	
	/**
	 * false表示，此属性没有输出
	 */
	boolean b_out = true ;
	
	String defStrV = null ;
	
	boolean b_static = false;
	
	boolean b_local_auto = false; //true=will auto created locally
	
	public IOProp(RunBlk owner)
	{
		super(owner) ;
	}
	
	public IOProp(RunBlk owner,String name,String title,String desc)
	{
		super(owner,name,title,desc);
	}
	
//	/**
//	 * 为RunBlkRunner中运行的IOProp对象做专门的支持
//	 * @param own_runner
//	 * @param iop
//	 */
//	IOProp(RunBlkRunner own_runner,IOProp iop)
//	{
//		super(own_runner,iop.name,iop.title,iop.desc);
//		
//	}
	
	@Override
	public String getIOType()
	{
		return TP ;
	}
	
	IOProp copyMe(RunBlk owner)
	{
		IOProp ret = new IOProp(owner) ;
		ret.setBasicFrom(this);
		ret.subTnId = this.subTnId ;
		ret.propN = this.propN ;
		ret.b_in = this.b_in ;
		ret.b_out = this.b_out ;
		ret.b_dur_ms = this.b_dur_ms ;
		ret.b_local_auto = this.b_local_auto ;
		ret.TP_setIODefPM(this.TP_getIODefPM());
		return ret ;
	}
	
	public String getSubTNPath()
	{
		return subTnId;
	}

	@JsDef
	public String getPropName()
	{
		return this.propN ;
	}
	
	public boolean isIn()
	{
		return this.b_in ;
	}
	
	public boolean isOut()
	{
		return this.b_out ;
	}
	
	public ValTP getValTP()
	{
		return this.vtp ;
	}
	
	/**
	 * 判断是否是持续时间毫秒定义
	 * @return
	 */
	public boolean isDurMS()
	{
		return this.b_dur_ms ;
	}
	
	public Object getValDefault()
	{
		if(defStrV==null)
			return null ;
		return UAVal.transStr2ObjVal(this.vtp, this.defStrV) ;
	}
	
	public boolean isLocalAuto()
	{
		return this.b_local_auto ;
	}

	public boolean isPartStatic()
	{
		return this.b_static ;
	}
	
	/**
	 * 从配置中设置此IO的参数
	 */
	@Override
	public void TP_setIODefPM(JSONObject plugpm)
	{
		this.vtp = UAVal.getValTp(plugpm.optString("vt","int32")) ;
		this.b_dur_ms = plugpm.optBoolean("dur_ms",false) ;
		//System.out.println("  TP_setIODefPM "+this.name+" dur_ms="+this.b_dur_ms) ;
		this.defStrV = plugpm.optString("default_strv") ;
		
		this.b_in = plugpm.optBoolean("in",true) ;
		this.b_out = plugpm.optBoolean("out",true) ;
		
		this.b_static = plugpm.optBoolean("static", false) ;
		this.b_local_auto = plugpm.optBoolean("local_auto",false) ;
	}
	
	@Override
	public JSONObject TP_getIODefPM()
	{
		JSONObject jo = new JSONObject() ;
		jo.put("vt",this.vtp.getStr()) ;
		jo.put("dur_ms",this.b_dur_ms) ;
		jo.putOpt("default_strv", this.defStrV) ;
		jo.put("in",this.b_in) ;
		jo.put("out",this.b_out) ;
		jo.put("static", this.b_static) ;
		jo.put("local_auto", this.b_local_auto) ;
		return jo;
	}

	@Override
	public boolean isIONeedPM()
	{
		return true;
	}
	
	@Override
	public boolean isIOPMSetInRunner()
	{
		return false;
	}

	/**
	 * 设置blk界面中，配置相关参数
	 */
	@Override
	public void setIOPM(JSONObject jo)
	{
		if(jo==null)
		{
			this.propN = null ;
			return ;
		}
		this.subTnId = jo.optString("sub_tnid") ;
		this.propN = jo.optString("pn") ;
	}

	@Override
	public JSONObject getIOPM()
	{
		if(Convert.isNullOrEmpty(this.propN))
			return null ;
		JSONObject jo = new JSONObject() ;
		jo.putOpt("sub_tnid",this.subTnId) ;
		jo.putOpt("pn", this.propN) ;
		return jo;
	}

	@Override
	public String getIOPMTitle()
	{//
		if(Convert.isNullOrEmpty(this.propN))
			return "" ;
		ECPNode ab = this.getOwner().getInsOwner() ;
		if(ab==null)
			return this.propN ;
		
//		if(Convert.isNotNullEmpty(subTnId)&&!"_".equals(subTnId))
//		{
//			if(!subTnId.equals(ab.getId()))
//				ab = ab.findNodeByOffspringID(subTnId) ;
//		}
//		if(ab==null)
//			return this.propN ;
//		DevProp pp = ab.getUsingProp(propN) ;
//		if(pp==null)
//			return this.propN ;
//		return "["+pp.getName()+"]"+pp.getTitle()+" @ "+ ab.getPathTitle();
		return "" ;
	}

	@Override
	public boolean isIOPMReady(StringBuilder failedr)
	{
		boolean b = Convert.isNotNullEmpty(this.propN) ;
		if(!b)
			failedr.append("no prop name set") ;
		return b ;
	}

//	public DevProp getDevProp()
//	{
//		if(Convert.isNullOrEmpty(this.propN))
//			return null ;
//		ECPNode ab = this.getOwner().getInsOwner() ;
//		if(ab==null)
//			return null ;
//		
//		if(Convert.isNotNullEmpty(subTnId)&&!"_".equals(subTnId))
//		{
//			if(!subTnId.equals(ab.getId()))
//				ab = ab.findNodeByOffspringID(subTnId) ;
//		}
//		if(ab==null)
//			return null ;
//		return ab.getUsingProp(propN) ;
//	}
//	
//	
//	
//	private Object RT_curObjV = null ;
//	
//	public RTDevProp RT_getRTData()
//	{
//		RunBlkRunner rbr = (RunBlkRunner)this.getOwner() ;
//		ECPNode me_ab = rbr.getInsOwner() ;
//		ECPNode ab = me_ab.findNodeByOffspringID(this.subTnId) ;
//		if(ab==null)
//			return null ;
//		
//		RTNode rtd = ab.RT_getRTData() ;
//		return rtd.getOrCreateProp(this.propN) ;
//	}
	
	@Override
	public boolean RT_check(StringBuilder failedr)
	{
		//获取当前有效值，为进入具体运行时，就不需要再次获取值了
//		RT_curObjV = get_val();
//		if(this.isNeeded())
//		{
//			if(RT_curObjV==null && this.b_in)
//			{
//				failedr.append("属性值为空") ;
//				return false;
//			}
//		}
		//
		return true ;
	}
	
	@JsDef(desc="获取上一次更新时间")
	public long get_updt()
	{
//		RTDevProp rtprop = RT_getRTData();
//		if(rtprop==null)
//			return -1 ;
//		return rtprop.getUpDT() ;
		return -1 ;
	}
	
	@JsDef
	public Object get_val()
	{
//		RTDevProp rtprop = RT_getRTData();
//		if(rtprop==null)
//			return null ;
//		Object objv = rtprop.getObjVal() ;
//		if(objv==null)
//			return getValDefault();
//		return objv ;
		return null ;
	}
	
	public String get_str_val()
	{
//		RTDevProp rtprop = RT_getRTData();
//		if(rtprop==null)
//			return null ;
//		String objv = rtprop.getStrVal() ;
//		if(objv==null && Convert.isNotNullEmpty(this.defStrV))
//			return defStrV;//DevProp.transToStrVal( this.devProp.getValTP(),objVal) ;rtprop.tr;
//		return objv ;
		return "" ;
	}
	
	@JsDef
	public boolean set_val(Object obj)
	{
//		RTDevProp rtprop = RT_getRTData();
//		if(rtprop==null)
//			return false;
//		rtprop.setObjVal(obj);
		return true ;
	}
	
	public boolean set_str_val(String strv)
	{
//		RTDevProp rtprop = RT_getRTData();
//		if(rtprop==null)
//			return false;
//		rtprop.setStrVal(strv);
		return true ;
	}
	
	@Override
	public List<JsProp> JS_props()
	{
		List<JsProp> ps = super.JS_props();
		ps.add(new JsProp("_pv",null,Object.class,false,"prop value","")) ;
		return ps ;
	}
	
	@Override
	public Object JS_get(String key)
	{
		Object v = super.JS_get(key);
		if(v!=null)
			return v ;
		switch(key)
		{
		case "_pv":
			return "";// RT_curObjV ;//get in mem
		default:
			return null ;
		}
	}
	
	@Override
	public void JS_set(String key, Object v)
	{
		switch(key)
		{
		case "_pv":
			this.set_val(v) ;
			return ;
		}
		super.JS_set(key, v);
	}
	
	// rt
	
	/**
	 * 
	 */
//	@Override
//	public JSONObject RT_toJO()
//	{
//		if(rtProp==null)
//			return null ;
//		return rtProp.toJO() ;
//	}
//	
//	@Override
//	public boolean RT_fromJO(JSONObject jo)
//	{
//		if(jo==null)
//		{
//			rtProp = null ;
//			return true;
//		}
//		DevProp dp = this.getDevProp() ;
//		if(dp==null)
//			return false;
//		this.rtProp = RTDevProp.fromJO(dp, jo) ;
//		return this.rtProp!=null ;
//	}
	
	@Override
	public Object RT_RES_toVal()
	{
		return this.get_val() ;
	}
}
