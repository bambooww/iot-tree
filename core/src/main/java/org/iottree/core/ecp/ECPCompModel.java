package org.iottree.core.ecp;

import org.iottree.core.ecp.util.LifeTP;
import org.iottree.core.util.Convert;
import org.iottree.core.util.IdCreator;
import org.json.JSONObject;

/**
 * model of comp
 * 
 * a comp can has multi model
 * 
 * a comp ins using one of model in referenced comp
 * 
 * @author jason.zhu
 */
public class ECPCompModel
{
	ECPCompDef belongTo ;

	String id ;
	
	String name ; //model name,unique in comp
	
	String desc ;
	
	public String barCode ; // for WMS etc
	
	public String uniqueCode ; // for other system usage
	
	public String facId ; // product of factory
	
	public String facTT ; // factory title
	
	public String supplierId ; //
	
	public String supplierTT ;
	
	public LifeTP lifeTP = null ;
	
	public long lifeVal = -1 ;
	
	public ECPCompModel(ECPCompDef belongto,String id,String n)
	{
		this.belongTo = belongto ;
		this.id = id ;
		this.name = n ;
	}
	
	public ECPCompDef getBelongTo()
	{
		return this.belongTo ;
	}
	
	public String getId()
	{
		return this.id ;
	}
	
	public String getName()
	{
		return this.name ;
	}
	
	public String getDesc()
	{
		return desc ;
	}
	
	public String getBarCode()
	{
		if(this.barCode==null)
			return "" ;
		return this.barCode ;
	}
	
	public String getUniqueCode()
	{
		if(this.uniqueCode==null)
			return "" ;
		return this.uniqueCode ;
	}
	
	public String getFacId()
	{
		if(this.facId==null)
			return "" ;
		return this.facId ;
	}
	
	public String getFacTT()
	{
		if(this.facTT==null)
			return "" ;
		return this.facTT ;
	}
	
	public String getSupplierId()
	{
		if(this.supplierId==null)
			return "" ;
		return this.supplierId ;
	}
	
	public String getSupplierTT()
	{
		if(this.supplierTT==null)
			return "" ;
		return this.supplierTT ;
	}
	
	public JSONObject toJO()
	{
		JSONObject ret = new JSONObject().put("id", this.id).put("n", this.name)
				.putOpt("comp_uid", this.belongTo.getUID())
				.putOpt("d", this.desc).putOpt("bar_code", barCode).put("unique_code",this.uniqueCode)
				.putOpt("fac_id", this.facId).putOpt("fac_tt", this.facTT)
				.putOpt("sup_id", this.supplierId).putOpt("sup_tt",this.supplierTT);
		if(lifeTP!=null)
		{
			ret.put("life_tp", lifeTP.getValue());
			ret.put("life_val", this.lifeVal) ;
		}
		return ret;
	}
	
	void fromJO(JSONObject jo)
	{
		this.name = jo.optString("n") ;
		this.desc = jo.optString("d");
		this.barCode = jo.optString("bar_code") ;
		this.uniqueCode = jo.optString("unique_code");
		this.facId = jo.optString("fac_id") ;
		this.facTT = jo.optString("fac_tt") ;
		this.supplierId = jo.optString("sup_id") ;
		this.supplierTT = jo.optString("sup_tt") ;
		
		int tp = jo.optInt("life_tp", -1) ;
		if(tp>=0)
		{
			this.lifeTP = LifeTP.valueOf(tp) ;
			this.lifeVal = jo.optLong("life_val",-1) ;
		}
	}
	
	public static ECPCompModel createFromJO(ECPCompDef comp,JSONObject jo,StringBuilder failedr)
	{
		String n = jo.optString("n") ;
		if(Convert.isNullOrEmpty(n))
		{
			failedr.append("no name in input") ;
			return null ;
		}
		jo.put("id",IdCreator.newSeqId()) ;
		return fromJO(comp,jo) ;
	}
	
	public static ECPCompModel fromJO(ECPCompDef comp,JSONObject jo)
	{
		String id = jo.optString("id") ;
		String n = jo.optString("n") ;
		ECPCompModel r = new ECPCompModel(comp, id, n) ;
		r.fromJO(jo) ;
		return r ;
	}
}
