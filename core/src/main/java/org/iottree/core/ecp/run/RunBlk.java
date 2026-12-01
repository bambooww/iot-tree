package org.iottree.core.ecp.run;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.iottree.core.cxt.JSContext;
import org.iottree.core.cxt.JSObMap;
import org.iottree.core.cxt.JsEnv;
import org.iottree.core.cxt.JsMethod;
import org.iottree.core.cxt.JsProp;
import org.iottree.core.cxt.JsSub;
import org.iottree.core.cxt.JsSubOb;
import org.iottree.core.ecp.ECPNode;
import org.iottree.core.util.Convert;
import org.iottree.core.util.IdCreator;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 运行块类型
 * 
 * 设备树中的节点，可以定义多个运行块，每次运行按顺序执行
 * 
 * 运行块基于部件/设备树中的节点属性、故障定义运行以及插件。所有的定义名称在一个BlkTp内部都应该是唯一的。这样可以保证在blk内部
 * js上下文成员变量唯一。
 * 
 * 运行块在实现时，可以自动带有输入资源要求：
 * 	  1，应该包含设备固定属性和值类型
 *    2，需要绑定的标签要求（数值类型，历史存储和统计函数支持）
 *    3，动态输入属性，和动态输出属性
 *    4，可能会触发的故障定义（含检测措施和应对措施）
 *    5，其他设备树/部件可能的基础数据
 *    
 *  该类实现时分两种情况，一种是定义类型——可以通过配置文件或配置界面编辑完成类型定义（并且可以根据不同的IO插件初始化部分的参数）
 *     系统启动装载之后，形成一个运行块类型
 *     
 *  另一种情况是具体实例，通过上面类型，<b>复制Copy</b>出具体实例，并且在具体树节点中设置完备的参数，并且以树节点上下文进行定时的运行
 *    
 *  
 *  
 * @author zzj
 *
 */
public class RunBlk extends JSObMap implements IBlk
{
	public enum Mode
	{
		interval(0), //norma
		
		run_once(1); //项目启动时运行一次，可以用来做初始化
		
		private final int val;
		
		Mode(int v)
		{
			val = v;
		}

		public int getInt()
		{
			return val;
		}

		public String getTitle()
		{
			switch(val)
			{
			case 0:
				return "间隔运行";
			case 1:
				return "运行一次";
			default:
				return "" ;
			}
		}

		public static Mode valOfInt(int i)
		{
			switch (i)
			{
			case 1:
				return run_once;
			
			default:
				return interval;
			}
		}
	}
	
	/**
	 * run支持的外部调用过程。运行时，RT_call调用提供call 名称和参数
	 * 
	 * @author zzj
	 *
	 */
	public static class CallItem
	{
		public String name ;
		
		public String desc ;
		
		public boolean fromJO(JSONObject jo)
		{
			this.name = jo.optString("n") ;
			if(Convert.isNullOrEmpty(this.name))
				return false ;
			this.desc = jo.optString("d") ;
			return true ;
		}
		
		public CallItem copyMe()
		{
			CallItem ci = new CallItem() ;
			ci.name = this.name ;
			ci.desc = this.desc ;
			return ci ;
		}
	}
	/**
	 * 如果是空的表示类型定义，如果不为空，则表示是某个类型的具体实例
	 */
	RunBlk refTpBlk = null ;
	
	/**
	 * 如果是实例，则会有这个id
	 */
	String insId = null ;
	
	boolean bEnable = true ;
	
	/**
	 * 最小运行间隔
	 */
	long minRunIntv = -1 ;
	
	Mode mode = Mode.interval ;
	
	ECPNode insOwner = null;
	/**
	 * 如果是定义类型，此名称是类型名
	 */
	String name = null ;
	
	String title = null ;
	
	String desc = null ;
	
	LinkedHashMap<String,RunBlkPM> name2pm = new LinkedHashMap<>() ;
	
	ArrayList<IOProp> ioProps = new ArrayList<>() ;
	
	ArrayList<IOErrDef> ioErrDefs = new ArrayList<>() ;
	

	ArrayList<IOPlug> ioLeftPlugs = new ArrayList<>() ;
	
	ArrayList<IOPlug> ioRightPlugs = new ArrayList<>() ;
	
	ArrayList<CallItem> callItems = new ArrayList<>() ;
	/**
	 * 如果不是类型，则代表的是具体实例在类型定义的js代码之后的后续代码
	 * 实例可以是更具体的运行
	 */
	String runJS = null ;
	
	//JSONObject runnerPM ;
	
	long _changeDT = System.currentTimeMillis() ;
	
	public transient boolean bPartClsRefed = false;
	/**
	 * 
	 * @param ref_tp_blk 如果是类型定义，则==null
	 */
	public RunBlk(RunBlk ref_tp_blk,ECPNode ins_owner)
	{
		refTpBlk = ref_tp_blk ;
		
		copyFromTP(ref_tp_blk) ;
		
		if(refTpBlk!=null)
		{
			insId = IdCreator.newSeqId() ;
			this.insOwner = ins_owner ;
		}
	}
	
	/**
	 * 为RunBlkRunner建立时使用的构造函数
	 */
	protected RunBlk(RunBlk inherit_blk,ECPNode top_tn,boolean b_top_self)
	{
		this.refTpBlk = inherit_blk.getRefTP() ;
		this.copyFromTP(inherit_blk);
		if(b_top_self)
			this.insId = IdCreator.newSeqId() ;
		else
			this.insId = inherit_blk.insId ;
		this.bEnable = inherit_blk.bEnable ;
		this.name = inherit_blk.name ;
		this.title = inherit_blk.title ;
		this.desc = inherit_blk.desc ;
		this.runJS = inherit_blk.runJS ;
		insOwner = top_tn;//.getSelfExt() ;
	}
	
	public ECPNode getInsOwner()
	{
		return this.insOwner ;
	}
	
//	public ECPNode getInsOwnerBase()
//	{
//		if(this.insOwner == null)
//			return null ;
//		return this.insOwner.getOwner() ;
//	}
	
	private void copyFromTP(RunBlk tp)
	{
		if(tp==null)
			return ;
//		this.bEnable = tp.bEnable ;
//		this.name = tp.name ;
//		this.title = tp.title ;
//		this.desc = tp.desc ;
//		this.runJS = tp.runJS ;
		
		for(RunBlkPM p:tp.name2pm.values())
		{
			RunBlkPM newp = p.copyMe(this) ;
			this.name2pm.put(newp.getName(),newp) ;
		}
		
		for(IOProp p:tp.ioProps)
		{
			IOProp newp = p.copyMe(this) ;
			
			this.ioProps.add(newp) ;
		}
		for(IOErrDef p:tp.ioErrDefs)
		{
			IOErrDef newp = p.copyMe(this) ;
			this.ioErrDefs.add(newp) ;
		}
		for(IOPlug p:tp.ioLeftPlugs)
		{
			IOPlug newp = p.copyMe(this) ;
			this.ioLeftPlugs.add(newp) ;
		}
		for(IOPlug p:tp.ioRightPlugs)
		{
			IOPlug newp = p.copyMe(this) ;
			this.ioRightPlugs.add(newp) ;
		}
		for(CallItem ci:tp.callItems)
		{
			this.callItems.add(ci.copyMe()) ;
		}
	}
	
//	public abstract String getTpName() ;
//	
//	public abstract String getTpTitle() ;
//	
//	public abstract String getTpDesc() ;
	
	public String getInsId()
	{
		return this.insId ;
	}
	
	public boolean isIns()
	{
		return Convert.isNotNullEmpty(this.insId) && this.refTpBlk!=null ;
	}
	
	public boolean isTP()
	{
		return this.refTpBlk==null ;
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
	

	public RunBlk getRefTP()
	{
		return this.refTpBlk ;
	}
	
	
	void setChange()
	{
		_changeDT = System.currentTimeMillis() ;
	}
	
	public long getChangeDT()
	{
		return this._changeDT ;
	}
	
	public String getRunJS()
	{
		return this.runJS ;
	}
	
	public void setRunJS(String jstxt)
	{
		this.runJS = jstxt ;
		
		setChange();
	}
	
	public void setInsBasic(JSONObject jo)
	{
		this.title = jo.optString("t") ;
		this.desc=  jo.optString("d") ;
		this.bEnable = jo.optBoolean("en") ;
		this.mode = Mode.valOfInt(jo.optInt("mode",0)) ;
		this.minRunIntv = jo.optLong("min_run_intv", -1) ;
	}
	
	public boolean isEnable()
	{
		return this.bEnable ;
	}
	
	public Mode getMode()
	{
		return this.mode ;
	}
	
	public long getMinRunIntv()
	{
		return this.minRunIntv ;
	}
	
	public LinkedHashMap<String,RunBlkPM> getBlkPMAll()
	{
		return this.name2pm ;
	}
	
	public final List<IOPlug> getIOLeftPlugs()
	{
		return ioLeftPlugs ;
	}
	
	public final List<IOPlug> getIORightPlugs()
	{
		return ioRightPlugs ;
	}
	
	public final IOPlug getIOPlug(String io_n)
	{
		List<IOPlug> iops = this.getIOLeftPlugs() ;
		if(iops!=null && iops.size()>0)
		{
			for(IOPlug p:iops)
			{
				if(io_n.equals(p.getIOName()))
					return p ;
			}
		}
		iops = this.getIORightPlugs() ;
		if(iops!=null && iops.size()>0)
		{
			for(IOPlug p:iops)
			{
				if(io_n.equals(p.getIOName()))
					return p ;
			}
		}
		return null ;
	}
	
	
	@SuppressWarnings("unchecked")
	public final <T extends IOPlug> T getIOPlugT(String io_n)
	{
		return (T)getIOPlug(io_n) ;
	}
//	/**
//	 * 实现类应该使用此方法注册IO接口
//	 * @param name
//	 * @param title
//	 * @param desc
//	 * @return
//	 */
//	protected IOPlug asIOTagDef(String name,String title,String desc)
//	{
//		IOPlug old = this.getIOTagDef(name) ;
//		if(old!=null)
//		{
//			old.asTitleDesc(title, desc) ;
//			return old ;
//		}
//		IOPlug tag = new IOPlug(name,title,desc) ;
//		this.ioTags.add(tag) ;
//		return tag ;
//	}
	
	
	public List<IOProp> getIOProps()
	{
		return ioProps ;
	}
	
	public final IOProp getIOProp(String io_n)
	{
		List<IOProp> props = this.getIOProps() ;
		if(props==null)
			return null ;
		for(IOProp p:props)
		{
			if(io_n.equals(p.getIOName()))
				return p ;
		}
		return null ;
	}
	
	public final List<IOErrDef> getIOErrDefs()
	{
		return ioErrDefs ;
	}
	
	public final IOErrDef getIOErrDef(String io_n)
	{
		List<IOErrDef> errdefs = this.getIOErrDefs() ;
		if(errdefs==null)
			return null ;
		for(IOErrDef p:errdefs)
		{
			if(io_n.equals(p.getIOName()))
				return p ;
		}
		return null ;
	}
	
	public final IO getIO(String name)
	{
		IO ret = this.getIOProp(name) ;
		if(ret!=null)
			return ret ;
		ret = this.getIOErrDef(name) ;
		if(ret!=null)
			return ret ;
		return this.getIOPlug(name) ;
	}
	
	public final List<IO> listIO()
	{
		ArrayList<IO> rets = new ArrayList<>() ;
		List<IOProp> ps = this.getIOProps();
		if(ps!=null)
			rets.addAll(ps) ;
		
		List<IOErrDef> eds = this.getIOErrDefs() ;
		if(eds!=null)
			rets.addAll(eds) ;
		
		List<IOPlug> plugs = this.getIOLeftPlugs() ;
		if(plugs!=null)
			rets.addAll(plugs) ;
		plugs = this.getIORightPlugs() ;
		if(plugs!=null)
			rets.addAll(plugs) ;
		return rets ;
	}
	
	public List<CallItem> getCallItems()
	{
		return this.callItems ;
	}
	
	public CallItem getCallItem(String name)
	{
		for(CallItem ci:this.callItems)
		{
			if(name.equals(ci.name))
				return ci ;
		}
		
		return null ;
	}
	//public abstract 
	
	public boolean isReady(StringBuilder failedr)
	{
		if(!checkBlkPMOk(failedr))
			return false;
		
		for(IOProp p:this.ioProps)
		{
			if(!p.isIOPMReady(failedr) && p.isNeeded())
			{
				failedr.append(" @IO "+p.getIOTitle()) ;
				return false;
			}
		}
		for(IOPlug p:this.ioLeftPlugs)
		{
			if(!p.isIOPMReady(failedr) && p.isNeeded())
			{
				failedr.append(" @IO "+p.getIOTitle()) ;
				return false;
			}
		}
		
//		if(this instanceof RunBlkRunner)
//		{
//			boolean b = ((RunBlkRunner)this).checkIOPropInited(failedr) ;
//			if(!b)
//			{
//				return false;
//			}
//		}
		return true;
	}
	
	
	public JSONObject toListJO()
	{
		JSONObject ret = new JSONObject() ;
		if(this.refTpBlk!=null)
		{
			ret.put("_tp", this.refTpBlk.getName()) ;
			ret.put("_tpt", this.refTpBlk.getTitle()) ;
		}
		ret.put("id", this.insId) ;
		ret.put("n",this.name) ;
		ret.putOpt("t", this.title) ;
		ret.putOpt("d", this.desc) ;
		ret.put("en", this.bEnable) ;
		ret.put("mode", this.mode.getInt()) ;
		ret.put("mode_t", this.mode.getTitle()) ;
		ret.put("min_run_intv", this.minRunIntv) ;
		StringBuilder err = new StringBuilder() ;
		boolean bready = this.isReady(err) ;
		ret.put("ready", bready) ;
		if(!bready)
			ret.putOpt("err", err.toString()) ;
		StringBuilder failedr = new  StringBuilder() ;
		
		
		boolean b = this.checkBlkPMOk(failedr) ;
		ret.put("blk_pm_ok", b) ;
		if(!b)
			ret.put("blk_pm_err", err.toString()) ;
		
		if(this.bPartClsRefed)
			ret.put("ref_partcls", true) ;
	
//		if(this instanceof RunBlkRunner)
//		{
//			StringBuilder fr = new StringBuilder() ;
//			b = ((RunBlkRunner)this).checkIOPropInited(fr) ;
//			ret.put("runner",true) ;
//			ret.put("blk_init_ok", b) ;
//			if(!b)
//				ret.put("blk_init_err", fr.toString()) ;
//			b = ((RunBlkRunner)this).checkIOPropAllSet(fr) ;
//			ret.put("blk_ioprop_all_set", b) ;
//		}
			
		return ret ;
	}
	
	private JSONObject toJO(boolean b_tp)
	{
		JSONObject ret = toListJO() ;
		//ret.put("_tp", this.getTpName()) ;
		
		JSONArray jarr = null;//new JSONArray() ;
		
		LinkedHashMap<String,RunBlkPM> n2pm = getBlkPMAll() ;
		if(n2pm!=null&&n2pm.size()>0)
		{
			jarr = new JSONArray() ;
			for(RunBlkPM pm:n2pm.values())
			{
				if(b_tp)
					jarr.put(pm.TP_toJO()) ;
				else
					jarr.put(pm.INS_toJO()) ;
			}
			ret.put("blk_pms",jarr) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("io_left_plugs",jarr) ;
		for(IOPlug iot:this.getIOLeftPlugs()) //.ioLeftPlugs)
		{
			if(b_tp)
				jarr.put(iot.TP_toJO()) ;
			else
				jarr.put(iot.INS_toJO()) ;
		}
		jarr = new JSONArray() ;
		ret.put("io_right_plugs",jarr) ;
		for(IOPlug iot:this.getIORightPlugs()) //.ioRightPlugs)
		{
			if(b_tp)
				jarr.put(iot.TP_toJO()) ;
			else
				jarr.put(iot.INS_toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("io_props",jarr) ;
		for(IOProp iot:this.getIOProps())
		{
			if(b_tp)
				jarr.put(iot.TP_toJO()) ;
			else
				jarr.put(iot.INS_toJO()) ;
		}
		
		jarr = new JSONArray() ;
		ret.put("io_errdefs",jarr) ;
		for(IOErrDef iot:this.getIOErrDefs())
		{
			if(b_tp)
				jarr.put(iot.TP_toJO()) ;
			else
				jarr.put(iot.INS_toJO()) ;
		}
		
		ret.putOpt("run_js",runJS) ;
		
		return ret ;
	}
	
	public JSONObject TP_toJO()
	{
		return toJO(true) ;
	}
	
	
	public boolean TP_fromJO(JSONObject jo)
	{
		this.name = jo.optString("n");
		if(Convert.isNullOrEmpty(this.name))
			return false;
		this.title = jo.optString("t") ;
		this.desc=  jo.optString("d") ;
		
		JSONArray jarr = jo.optJSONArray("blk_pms") ;
		if(jarr!=null&&jarr.length()>0)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				RunBlkPM pm = RunBlkPM.TP_fromJO(this, tmpjo) ;
				if(pm==null)
					continue ;
				this.name2pm.put(pm.getName(),pm) ;
			}
		}
		
		 jarr = jo.optJSONArray("io_props") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				IOProp iot = new IOProp(this) ;
				//IOProp iot = (IOProp)IODef.parseFromJO(tmpjo) ;
				if(!iot.TP_fromJO(tmpjo))
					continue ;
				this.ioProps.add(iot) ;
			}
		}
			
		jarr = jo.optJSONArray("io_errdefs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				IOErrDef iot = new IOErrDef(this) ;
				//IOErrDef iot = (IOErrDef)IODef.parseFromJO(tmpjo) ;
				if(!iot.TP_fromJO(tmpjo))
					continue ;
				this.ioErrDefs.add(iot) ;
			}
		}
		
		jarr = jo.optJSONArray("io_left_plugs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				IOPlug iot = IOPlug.TP_parseFromJO(this,tmpjo) ;
				if(iot==null)
					continue ;
				this.ioLeftPlugs.add(iot) ;
			}
		}
		
		jarr = jo.optJSONArray("io_right_plugs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				IOPlug iot = IOPlug.TP_parseFromJO(this,tmpjo) ;
				if(iot==null)
					continue ;
				this.ioRightPlugs.add(iot) ;
			}
		}
		
		jarr = jo.optJSONArray("call_names") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				CallItem ci = new CallItem() ;
				if(ci.fromJO(tmpjo))
					this.callItems.add(ci) ;
			}
		}
		
		this.runJS = jo.optString("run_js") ;
		return true;
	}
	
	

	public static RunBlk newBlkIns(ECPNode ins_owner,RunBlk tp,JSONObject basic_jo)
	{
		RunBlk ret = new RunBlk(tp,ins_owner) ;
		ret.setInsBasic(basic_jo) ;
		return ret ;
	}
	/**
	 * 本地对象是个具体实例时，输出的JSON对象
	 * @return
	 */
	public JSONObject INS_toJO()
	{
		JSONObject jo =  toJO(false) ;
		jo.put("insid",this.insId) ;
		
		return jo ;
	}
	
	public static RunBlk INS_fromJO(ECPNode ins_owner,JSONObject jo,StringBuilder failedr)
	{
		String _tp = jo.optString("_tp") ;
		if(Convert.isNullOrEmpty(_tp))
		{
			failedr.append("no _tp in jo") ;
			return null ;
		}
		RunBlk blktp = RunManager.getBlkTP(_tp) ;
		if(blktp==null)
		{
			failedr.append("no blk tp with name="+_tp+" found") ;
			return null ;
		}
		return INS_fromJO(ins_owner,blktp,jo,failedr) ;
	}
	
	public static RunBlk INS_fromJO(ECPNode ins_owner,RunBlk tp,JSONObject jo,StringBuilder failedr)
	{
		String insid = jo.optString("insid") ;
		if(Convert.isNullOrEmpty(insid))
		{
			failedr.append("no ins id") ;
			return null ;
		}
		String name = jo.optString("n");
		
		RunBlk ret = new RunBlk(tp,ins_owner) ;
		ret.insId = insid ;
		ret.name = name ;
		ret.title = jo.optString("t") ;
		ret.desc=  jo.optString("d") ;
		ret.bEnable = jo.optBoolean("en") ;
		ret.mode = Mode.valOfInt(jo.optInt("mode",0)) ;
		ret.minRunIntv = jo.optLong("min_run_intv", -1) ;
		
		//
		JSONArray jarr = jo.optJSONArray("blk_pms") ;
		if(jarr!=null&&jarr.length()>0)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				RunBlkPM pm = RunBlkPM.INS_fromJO(ret, tmpjo) ;
				if(pm==null)
					continue ;
				ret.name2pm.put(pm.getName(),pm) ;
			}
		}
		
		jarr = jo.optJSONArray("io_props") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				
				String nn = tmpjo.optString("n") ;
				if(Convert.isNullOrEmpty(nn))
					continue ;
				
				IOProp p = ret.getIOProp(nn) ;
				if(p==null)
					continue ;
				p.INS_fromJO(tmpjo) ;
			}
		}
			
		jarr = jo.optJSONArray("io_errdefs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				String nn = tmpjo.optString("n") ;
				if(Convert.isNullOrEmpty(nn))
					continue ;
				
				IOErrDef p = ret.getIOErrDef(nn) ;
				if(p==null)
					continue ;
				p.INS_fromJO(tmpjo) ;
			}
		}
		
		jarr = jo.optJSONArray("io_left_plugs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				String nn = tmpjo.optString("n") ;
				if(Convert.isNullOrEmpty(nn))
					continue ;
				
				IOPlug p = ret.getIOPlug(nn) ;
				if(p==null)
					continue ;
				p.INS_fromJO(tmpjo) ;
			}
		}
		
		jarr = jo.optJSONArray("io_right_plugs") ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				String nn = tmpjo.optString("n") ;
				if(Convert.isNullOrEmpty(nn))
					continue ;
				
				IOPlug p = ret.getIOPlug(nn) ;
				if(p==null)
					continue ;
				p.INS_fromJO(tmpjo) ;
			}
		}
		
		ret.runJS = jo.optString("run_js") ;
		return ret;
	}
	//public static RunBlk 
	
	/**
	 * 内存中设置
	 * @param io_n
	 * @param pmjo
	 * @param failedr
	 * @return
	 */
	protected boolean setIOPM(String io_n,JSONObject pmjo,StringBuilder failedr)
	{
		if(!this.isIns())
		{
			failedr.append("not instance blk") ;
			return false;
		}
		IO p = this.getIO(io_n) ;
		if(p==null)
		{
			failedr.append("not io found with name="+io_n) ;
			return false;
		}
		p.setIOPM(pmjo);
		return true; 
	}
	
	@Override
	public boolean INS_SET_setIOPM(String io_n,JSONObject pmjo,StringBuilder failedr) throws Exception
	{
		boolean r = setIOPM(io_n,pmjo,failedr) ;
//		if(r)
//			this.getInsOwner().save();

		return r ;
	}
	
	@Override
	public boolean INS_SET_unsetIOPM(String io_n,StringBuilder failedr) throws Exception
	{
		boolean r = setIOPM(io_n,null,failedr) ;
//		if(r)
//			this.getInsOwner().save();
		return true ;
	}


	protected boolean setBlkPM(HashMap<String,String> pm_vals,StringBuilder failedr)
	{
		if(!this.isIns())
		{
			failedr.append("not instance blk") ;
			return false;
		}
		for(Map.Entry<String,String> n2v:pm_vals.entrySet())
		{
			RunBlkPM pm = this.name2pm.get(n2v.getKey()) ;
			if(pm==null)
				continue ;
			
			pm.INS_setPM(n2v.getValue());
		}
		return true; 
	}
	
	@Override
	public boolean INS_SET_setBlkPM(JSONObject pm_vals,StringBuilder failedr) throws Exception
	{
		HashMap<String,String> pms = new HashMap<>() ;
		for(String n:pm_vals.keySet())
		{
			String v = pm_vals.getString(n) ;
			pms.put(n,v) ;
		}
		boolean r = setBlkPM(pms,failedr) ;
//		if(r)
//			this.getInsOwner().save();

		return r ;
	}
	

	public boolean checkBlkPMOk(StringBuilder failedr)
	{
		LinkedHashMap<String,RunBlkPM> n2bpm = this.getBlkPMAll() ;
		if(n2bpm==null||n2bpm.size()<=0)
			return true ;
		
		for(RunBlkPM bpm:n2bpm.values())
		{
			if(!bpm.isNeeded())
				continue ;
			Object v = bpm.INS_getPMValObj() ;
			if(v==null)
			{
				failedr.append("no blk pm ["+bpm.getName()+"] set") ;
				return false;
			}
		}
		return true ;
	}
	
	
	
	@Override
	public boolean INS_SET_setJS(String js, StringBuilder failedr) throws Exception
	{
		this.runJS = js ;
		return true;
	}
	
	
	// js
	
	@Override
	public List<JsProp> JS_props()
	{
		List<JsProp> jsp = super.JS_props();
		List<IO> ios = this.listIO() ;
		for(IO io:ios)
		{
			jsp.add(new JsProp(io.getIOName(),io,null,true,io.getIOTitle(),io.getIODesc())) ;
		}
		return jsp;
	}
	
	@Override
	public Object JS_get(String  key)
	{
		Object ob = super.JS_get(key) ;
		if(ob!=null)
			return ob ;
		if(key.startsWith("$"))
		{
			switch(key)
			{
			case "$this":
				return this ;
			case "$sys":
				return JSContext.sys;
			case "$debug":
				return JSContext.debug;
			case "$util":
				return JSContext.util;
//			case "$device":
//				return this.getInsOwner().getRelatedNodeC() ;
			case "$node":
				return this.getInsOwner() ;
//			case "$blk_pm":
//				LinkedHashMap<String,RunBlkPM> n2bpm = this.getBlkPMAll() ;
//				if(n2bpm!=null && n2bpm.size()>0)
//				{
//					return new RunBlkPMS(n2bpm) ;
//				}
//				return null;
			}
			
			//env
			JsEnv env = JsEnv.getInThLoc();
			if(env!=null)
			{
				return env.JS_get(key) ;
			}
		}
		
		IO io = this.getIO(key) ;
		if(io!=null)
			return io ;
		
		switch(key)
		{
		case "_name":
			return this.getName() ;
		
		default:
			return null ;
		}
		
	}
	
	public final List<JsSub> JS_CXT_get_root_subs() //(boolean no_parent,boolean no_this)
	{
		List<JsSub> rets = new ArrayList<>() ;
		List<JsProp> jps = JS_getSysPropsCxt();
		rets.addAll(jps) ;
		ECPNode ab = this.getInsOwner() ;
//		AbstractNodeC nodec = ab.getRelatedNodeC() ;
//		if(nodec instanceof Device)
//		{
//			rets.add(new JsProp("$device",nodec,null,true,nodec.getTitle(),nodec.getDesc())) ;
//		}
		rets.add(new JsProp("$node",ab,null,true,ab.getTitle(),ab.getDesc())) ;
		rets.add(new JsProp("$this",this,null,true,this.getTitle(),this.getDesc())) ;
		
		
//		LinkedHashMap<String,RunBlkPM> n2bpm = this.getBlkPMAll() ;
//		if(n2bpm!=null && n2bpm.size()>0)
//		{
//			RunBlkPMS blkpms = new RunBlkPMS(n2bpm) ;
//			rets.add(new JsProp("$blk_pm",blkpms,null,true,"blk parameter","")) ;
//		}
		
		List<JsSub> subs = this.JS_get_subs() ;
		if(subs!=null)
		{
			for(JsSub sub:subs)
			{
				if(sub instanceof JsMethod || !sub.hasSub())
					continue ;// root has no method
				if(sub instanceof JsProp && ((JsProp)sub).isSysTag())
					continue ;
				rets.add(sub);
			}
		}
		
		JsEnv env = JsEnv.getInThLoc() ;
		if(env!=null)
		{
			jps = env.JS_get_props() ;
			if(jps!=null)
				rets.addAll(jps) ;
		}
		
		return rets ;
	}
	
	public static List<JsProp> JS_getSysPropsCxt()
	{
		ArrayList<JsProp> jps = new ArrayList<>() ;
//		jps.add(new JsProp("$sys",DevContext.sys,null,true,"system","System support func")) ;
//		jps.add(new JsProp("$util",DevContext.util,null,true,"util","System util func")) ;
//		jps.add(new JsProp("$debug",DevContext.debug,null,true,"system","System debug func")) ;
		return jps;
	}
	
	public final JsSub JS_CXT_get_root_sub(String name)
	{
		for(JsSub jp: JS_CXT_get_root_subs())
		{
			if(jp.getName().equals(name))
				return jp ;
		}
		return null ;
	}
	/**
	 * this node will be a context, and get sub prop by unique id
	 * @param sub_prop_id  like xxx.xx
	 * @return
	 */
	public final JsSubOb JS_CXT_get_sub_by_id(String sub_id)
	{
		if(Convert.isNullOrEmpty(sub_id))
			return null ;
		
		List<String> ss = Convert.splitStrWith(sub_id, ".") ;
		String rootn = ss.get(0) ;
		int n = ss.size() ;
		JsSub jp1 = JS_CXT_get_root_sub(rootn) ;
		if(jp1==null)
			return null ;
		Object pv = this.JS_get(rootn) ;
		if(n==1)
			return new JsSubOb(jp1,pv) ;

		JsSub jss = null ;
		for(int i = 1 ; i < n ; i ++)
		{
			if(pv==null || !(pv instanceof JSObMap))
				return null ;
			
			JSObMap pv_ob = (JSObMap)pv ; 
			
			String name = ss.get(i) ;
			jss = pv_ob.JS_get_sub(name) ;
			if(jss==null)
				return null ;
			pv = pv_ob.JS_get(name) ;
		}
		return new JsSubOb(jss,pv) ;
	}
}
