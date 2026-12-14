package org.iottree.core.ecp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.iottree.core.ecp.util.Jt;
import org.iottree.core.ecp.util.JtOfInOut;
import org.iottree.core.ecp.util.Point;
import org.iottree.core.ecp.util.PtId;
import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * electric cable ,in which has multi conn s
 * @author jason.zhu
 *
 */
public class ECPCable extends ECPBase
{
	public static class Core
	{
		public int idx ;
		
		public String name ;
		
		public String title ;
		
		public String color = "" ;
		
		public String f_jtid = "" ;
		
		public String t_jtid = "" ;
		
		Core(int idx)
		{
			this.idx = idx ;
		}
		
		public JSONObject toJO()
		{
			return new JSONObject().putOpt("n", this.name).putOpt("t", this.title)
					.putOpt("c", this.color).put("f_jtid", this.f_jtid).put("t_jtid", this.t_jtid) ;
		}
		
		public void fromJO(JSONObject jo)
		{
			this.name = jo.optString("n") ;
			this.title = jo.optString("t") ;
			this.color = jo.optString("c") ;
			this.f_jtid = jo.optString("f_jtid","") ;
			this.t_jtid = jo.optString("t_jtid","") ;
		}
	}
	
//	// cable core connect to node inout
//	public static class CoreJT extends PtId
//	{
//		public int idx = 0 ;
//		
//		CoreJT(int idx)
//		{
//			super(0,0,"");
//			this.idx = idx ;
//		}
//		
//		public JSONObject toJO()
//		{
//			JSONObject r = super.toJO() ; 
//			r.put("idx", this.idx) ;
//			return r ; 
//		}
//		
//		public static CoreJT createFromJO(JSONObject jo)
//		{
//			if(jo==null) return null ;
//			int idx = jo.optInt("idx",-1) ;
//			if(idx<0)
//				return null ;
//			
//			CoreJT r = new CoreJT(idx) ;
//			if(!r.fromJO(jo)) return null ;
//			return r ;
//		}
//	}
	
	ECPNet net ;
	
	String color = "blue" ;
	
	ArrayList<Core> cores = new ArrayList<>() ;
	
	private ArrayList<Point> pts = null ;
	
//	//from (pt idx=0), core 2 jt
//	private HashMap<Integer,CoreJT> f_idx2corejt = null ;
//	
//	//to (pt idx=len-1) core 2 jt
//	private HashMap<Integer,CoreJT> t_idx2corejt = null ;
	
	public ECPCable(ECPNet net,String id)
	{
		super(id);
		this.net = net ;
	}
	
	public ECPNet getNet()
	{
		return this.net ;
	}
	
	public String getColor()
	{
		return this.color ;
	}
	
	public List<Core> getCores()
	{
		return this.cores ;
	}
	
	public ECPInOut findInOut(boolean from_to,int idx)
	{
		if(idx<0||idx>this.cores.size()-1)
			return null ;
		Core c = this.cores.get(idx) ;
		String jtid = null ;
		if(from_to)
			jtid = c.f_jtid ;
		else
			jtid = c.t_jtid ;
		if(Convert.isNullOrEmpty(jtid))
			return null ;
		Jt jt = this.net.findJtById(jtid) ;
		if(jt==null)
			return null ;
		if(!(jt instanceof JtOfInOut))
			return null ;
		JtOfInOut jtio = (JtOfInOut)jt ;
		return jtio.getIO() ;
	}

	@Override
	public boolean removeMe() throws Exception
	{
		return this.getNet().removeCableById(this.getId())!=null ;
	}

	public JSONObject toJO()
	{
		JSONObject ret = super.toJO() ;
		
		ret.putOpt("c", this.color) ;
		
		JSONArray jarr = new JSONArray() ;
		ret.put("cores",jarr) ;
		for(Core cc:this.cores)
		{
			jarr.put(cc.toJO()) ;
		}
		
		JSONArray pts_jarr = new JSONArray() ;
		ret.put("pts",pts_jarr) ;
		if(this.pts!=null)
		{
			for(Point pt:this.pts)
			{
				pts_jarr.put(pt.toJO()) ;
			}
		}
		
//		JSONArray f_jarr = new JSONArray() ;
//		ret.put("f_corejts", f_jarr) ;
//		if(this.f_idx2corejt!=null)
//		{
//			for(CoreJT cjt:this.f_idx2corejt.values())
//			{
//				f_jarr.put(cjt.toJO()) ;
//			}
//		}
//		
//		JSONArray t_jarr = new JSONArray() ;
//		ret.put("t_corejts", t_jarr) ;
//		if(this.t_idx2corejt!=null)
//		{
//			for(CoreJT cjt:this.t_idx2corejt.values())
//			{
//				t_jarr.put(cjt.toJO()) ;
//			}
//		}
		
		return ret ;
	}
	
	private boolean fromJOLocal(JSONObject jo)
	{
		this.color = jo.optString("c") ;
		
		JSONArray jarr = jo.optJSONArray("cores") ;
		ArrayList<Core> ccs = new ArrayList<>() ;
		if(jarr!=null)
		{
			int n = jarr.length() ;
			for(int i = 0 ; i < n ; i ++)
			{
				JSONObject tmpjo = jarr.getJSONObject(i) ;
				Core cc = new Core(i) ;
				cc.fromJO(tmpjo);
				ccs.add(cc) ;
			}
		}
		this.cores = ccs ;
		
		JSONArray pts_jarr = jo.optJSONArray("pts") ;
		int n = 0 ;
		if(pts_jarr==null || (n = pts_jarr.length())<2)
			return false;
		ArrayList<Point> tppts = new ArrayList<>();
		for(int i = 0 ; i < n ; i ++)
		{
			JSONObject tmpjo = pts_jarr.getJSONObject(i) ;
			Point pt = Point.parseFrom(tmpjo) ;
			if(pt==null)
				continue ;
			tppts.add(pt) ;
		}
		if(tppts.size()<2) return false;
		this.pts = tppts ;
		
//		JSONArray cj_jarr = jo.optJSONArray("f_corejts") ;
//		HashMap<Integer,CoreJT> idx2cj = new HashMap<>() ;
//		if(cj_jarr!=null)
//		{
//			n = cj_jarr.length() ;
//			for(int i = 0 ; i < n ; i ++)
//			{
//				JSONObject tmpjo = cj_jarr.getJSONObject(i) ;
//				CoreJT cj = CoreJT.createFromJO(tmpjo) ;
//				if(cj==null)
//					continue ;
//				idx2cj.put(cj.idx,cj) ;
//			}
//		}
//		this.f_idx2corejt = idx2cj ;
//		
//		cj_jarr = jo.optJSONArray("t_corejts") ;
//		idx2cj = new HashMap<>() ;
//		if(cj_jarr!=null)
//		{
//			n = cj_jarr.length() ;
//			for(int i = 0 ; i < n ; i ++)
//			{
//				JSONObject tmpjo = cj_jarr.getJSONObject(i) ;
//				CoreJT cj = CoreJT.createFromJO(tmpjo) ;
//				if(cj==null)
//					continue ;
//				idx2cj.put(cj.idx,cj) ;
//			}
//		}
//		this.t_idx2corejt = idx2cj ;
		
		return true;
	}
	
	public boolean fromJO(JSONObject jo)
	{
		super.fromJO(jo) ;
		
		fromJOLocal(jo);
		
		return true;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		fromJOLocal(jo);
	}
}
