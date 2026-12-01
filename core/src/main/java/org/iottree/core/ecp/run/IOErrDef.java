package org.iottree.core.ecp.run;

import org.iottree.core.cxt.JsDef;
import org.iottree.core.util.Convert;
import org.json.JSONObject;


public class IOErrDef extends IO
{
	public static final String TP = "errdef";
	
	/**
	 * 子节点路径
	 */
	String subTnId = null ;
	
	/**
	 * 自身或子节点中的属性名称
	 */
	String defId = null;
	
	public IOErrDef(RunBlk owner)
	{
		super(owner) ;
	}
	
	public IOErrDef(RunBlk owner,String name,String title,String desc)
	{
		super(owner,name,title,desc);
	}
	
	@Override
	public String getIOType()
	{
		return TP ;
	}
	
	IOErrDef copyMe(RunBlk owner)
	{
		IOErrDef ret = new IOErrDef(owner) ;
		ret.setBasicFrom(this);
		ret.subTnId = this.subTnId ;
		ret.defId = this.defId ;
		ret.TP_setIODefPM(this.TP_getIODefPM());
		return ret ;
	}
	

	@Override
	public void TP_setIODefPM(JSONObject plugpm)
	{
		
	}

	@Override
	public JSONObject TP_getIODefPM()
	{
		return null ;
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

	@Override
	public void setIOPM(JSONObject jo)
	{
		if(jo==null)
		{
			this.subTnId = null;
			this.defId = null;
			return ;
		}
		this.subTnId = jo.optString("sub_tnid") ;
		this.defId = jo.optString("def_id") ;
	}

	@Override
	public JSONObject getIOPM()
	{
		if(Convert.isNullOrEmpty(this.defId))
			return null ;
		JSONObject jo = new JSONObject() ;
		jo.putOpt("sub_tnid",this.subTnId) ;
		jo.putOpt("def_id", this.defId) ;
		return jo;
	}
	
	@Override
	public String getIOPMTitle()
	{
//		DevEDef edef = getRelatedErrDef() ;
//		if(edef==null)
//		{
//			return null;
//		}
//		AbstractBase ab = this.getOwner().getInsOwner() ;
//		return "["+edef.getName()+"]"+edef.getTitle()+" @ "+ab.getPathTitle() ;
		return "" ;
	}
	
//	public DevEDef getRelatedErrDef()
//	{
//		boolean b = Convert.isNotNullEmpty(this.defId) ;
//		if(!b)
//			return null;
//		AbstractBase ab = this.getOwner().getInsOwner() ;
//		if(Convert.isNotNullEmpty(this.subTnId)) 
//			ab = ab.findNodeByOffspringID(this.subTnId) ;
//		if(ab==null)
//		{
//			return null;
//		}
//		return ab.getUsingEDef(this.defId) ;
//	}

	@Override
	public boolean isIOPMReady(StringBuilder failedr)
	{
		boolean b = Convert.isNullOrEmpty(this.defId) ;
		if(b)
		{
			failedr.append("no prop name set") ;
			return false;
		}
//		AbstractBase ab = this.getOwner().getInsOwner() ;
//		if(Convert.isNotNullEmpty(this.subTnId)) 
//			ab = ab.findNodeByOffspringID(this.subTnId) ;
//		if(ab==null)
//		{
//			failedr.append("sub path node not found "+this.subTnId) ;
//			return false;
//		}
//		DevEDef edef = ab.getUsingEDef(this.defId) ;
//		if(edef==null)
//		{
//			failedr.append("not found edef with id="+this.defId) ;
//			return false;
//		}
		return true ;
	}
	
//	@JsDef(desc="获取或自动生成绑定的故障定义")
//	public DevEDef get_or_create_bind_edef(String name,String title,String desc,int err_tp,int err_lvl) throws Exception
//	{
//		DevEDef old_edef = getRelatedErrDef() ;
//		if(old_edef!=null)
//			return old_edef ;
//		
//		DevEDef.TP errtp = DevEDef.TP.valueOf(err_tp) ;
//		
//		 RunBlk blk = this.getOwner() ;
//		AbstractBase ab = blk.getInsOwner() ;
//		DevEDef edef = ab.getOrCreateSelfErrDef(name, title, desc,errtp , err_lvl);
//		JSONObject input_jo = new JSONObject() ;
//		input_jo.put("def_id",edef.getId()) ;
//		StringBuilder failedr = new StringBuilder() ;
//		if(!blk.INS_SET_setIOPM(this.getIOName(), input_jo, failedr))
//			throw new Exception("get_or_create_bind_edef err:"+failedr.toString()) ;
//		return edef ;
//	}
//	
//	public RTDevEReal RT_getRTData()
//	{
//		RunBlkRunner rbr = (RunBlkRunner)this.getOwner() ;
//		AbstractBase me_ab = rbr.getInsOwner() ;
//		AbstractBase ab = me_ab.findNodeByOffspringID(this.subTnId) ;
//		if(ab==null)
//			return null ;
//		RTNode rtd = ab.RT_getRTData() ;
//		return rtd.getOrCreateErr(defId) ;
//	}
	
	
	
	@Override
	public boolean RT_check(StringBuilder failedr)
	{
//		RTDevEReal err = RT_getRTData() ;
//		if(this.isNeeded() && err==null)
//		{
//			failedr.append("没有对应故障定义") ;
//			return false;
//		}
		return true ;
	}

	@JsDef
	public void trigger_err() throws Exception
	{
//		RTDevEReal err = RT_getRTData() ;
//		if(err==null)
//			return ;
//		
//		err.RT_trigger();
	}
	
	@JsDef
	public void release_err() throws Exception
	{
//		RTDevEReal err = RT_getRTData() ;
//		if(err==null)
//			return ;
//		
//		err.RT_release();
	}
	
	@JsDef
	public void trigger_or_not(boolean b) throws Exception
	{
		if(b)
			trigger_err() ;
		else
			release_err();
	}
}

