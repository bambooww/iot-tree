package org.iottree.core.ecp.run;

import java.util.List;
import org.iottree.core.util.logger.ILogable;
import org.json.JSONObject;

/**
 * 为了使部件节点中定义的RunBlk和具体设备运行时使用RunBlkRunner在配置时统一
 * 特抽象出此接口。可以用来支持前端ui配置界面的接口统一。
 * 
 * @author zzj
 *
 */
public interface IBlk extends ILogable
{
	public RunBlk getRefTP() ;
	
	public String getRunJS() ;
	
	public List<IOPlug> getIOLeftPlugs();;
	
	public List<IOPlug> getIORightPlugs();
	
	public IOPlug getIOPlug(String def_name);
	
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
	
	
	public List<IOProp> getIOProps();
	
	public IOProp getIOProp(String def_name);
	
	public List<IOErrDef> getIOErrDefs();
	
	public IOErrDef getIOErrDef(String def_name);
	
	public IO getIO(String name);
	
	public List<IO> listIO();
	
	public JSONObject INS_toJO();

	public boolean INS_SET_setIOPM(String io_n,JSONObject pmjo,StringBuilder failedr) throws Exception;
	
	public boolean INS_SET_unsetIOPM(String io_n,StringBuilder failedr) throws Exception ;
	
	public boolean INS_SET_setBlkPM(JSONObject pm_vals,StringBuilder failedr) throws Exception ;
	/**
	 * 设置JS代码
	 * @param js
	 * @param failedr
	 * @return
	 * @throws Exception
	 */
	public boolean INS_SET_setJS(String js,StringBuilder failedr) throws Exception ;
}
