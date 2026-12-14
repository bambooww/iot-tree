package org.iottree.core.ecp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.iottree.core.util.Convert;
import org.json.JSONArray;
import org.json.JSONObject;

public class ECPNetPort extends ECPNode
{
	public static final String TP = "port" ;
	
	// in=false out=false represent no inout meaning,like gnd
	boolean bOut = true ;
	
	boolean bIn = true ; 
	
	int r90 = 0 ; //0-right 1-down 2-left 3-up
	
	private List<String> label_names = new ArrayList<>() ;

	public ECPNetPort(ECPNet net, String id)
	{
		super(net, id, null);
	}

	@Override
	public String getNodeTP()
	{
		return TP;
	}
	
	public List<String> getLabelNames()
	{
		return this.label_names ;
	}
	
	public boolean isOut()
	{
		return this.bOut ;
	}
	
	public boolean isIn()
	{
		return this.bIn ;
	}
	
	public int getR90()
	{
		return this.r90 ;
	}
	
	JSONObject calcEntryDef()
	{
		String ss = """
				{ owner_id:string, ix:number; iy:number;in:boolean,out:boolean,cp_src_id:string|null,r90:number}
				""";
		JSONObject r = new JSONObject() ;
		
		return r;
	}
	
	@Override
	public boolean removeMe()
	{
		return this.getNet().removePortById(this.getId())!=null ;
	}

	@Override
	public JSONObject toJO()
	{
		JSONObject jo = super.toJO() ;
		jo.putOpt("label_names", label_names) ;
		jo.put("out", this.bOut).put("in", bIn);
		jo.put("r90", this.r90) ;
		return jo ;
	}
	
	public void updateStructByJO(JSONObject jo)
	{
		super.updateStructByJO(jo);
		this.bIn = jo.optBoolean("in",true) ;
		this.bOut = jo.optBoolean("out",true) ;
		this.r90 = jo.optInt("r90",0) ;
		JSONArray jarr = jo.optJSONArray("label_names") ;
		this.label_names = Convert.transJSONArrayToStrList(jarr) ;
		if(this.label_names==null)
			this.label_names = Arrays.asList() ;
	}
}
