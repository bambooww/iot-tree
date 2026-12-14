package org.iottree.core.store;

import java.util.HashMap;
import java.util.List;

import org.iottree.core.util.Convert;
import org.iottree.core.util.logger.ILogger;
import org.iottree.core.util.logger.LoggerManager;
import org.iottree.core.util.xmldata.data_val;
import org.json.JSONObject;

import org.neo4j.driver.*;

public class SourceNeo4J extends Source
{
	static ILogger log = LoggerManager.getLogger(SourceNeo4J.class) ;
	
	private static HashMap<String,Driver> name2neo4jdrv = new HashMap<>() ;
	
	static
	{
		Runtime.getRuntime().addShutdownHook(new Thread() {
			@Override
			public void run()
			{
				for(Driver drv:name2neo4jdrv.values())
				{
					try
					{
						drv.close();
					}
					catch(Exception ee) {}
				}
			}
		});
	}
	
	@data_val
	String url = "neo4j://localhost:7687" ;
	
	@data_val
	String user = null ;
	
	@data_val
	String psw = null ;
	
	
//	private InfluxDBClient influxDB = null ;
	
	public SourceNeo4J asParams(String url,String user,String psw)
	{
		this.url = url ;
		this.user = user ;
		this.psw = psw ;
		return this ;
	}
	
	@Override
	public String getSorTp()
	{
		return "neo4j";
	}

	@Override
	public String getSorTpTitle()
	{
		return "Neo4J";
	}
	
	public String getUrl()
	{
		if(url==null)
			return "" ;
		return this.url;
	}
	
	public String getUser()
	{
		if(user==null)
			return "" ;
		return this.user;
	}
	
	public String getPsw()
	{
		if(psw==null)
			return "" ;
		return this.psw;
	}
	
	public boolean checkValid(StringBuilder failedr)
	{
		if(Convert.isNullOrEmpty(url))
		{
			failedr.append("source neo4j url is null or empty") ;
			return false;
		}
		if(Convert.isNullOrEmpty(user))
		{
			failedr.append("source neo4j user is null or empty") ;
			return false;
		}
		if(Convert.isNullOrEmpty(psw))
		{
			failedr.append("source neo4j psw is null or empty") ;
			return false;
		}
		return true ;
	}

	
	public boolean checkConn(StringBuilder failedr)
	{
		//throw new RuntimeException("no impl") ;
		if(!this.checkValid(failedr))
			return false ;
		
		try
		{
			Driver drv = getNeo4JDriver() ;
			if(drv==null)
			{
				failedr.append("get neo4j driver error") ;
				return false;
			}
			drv.verifyConnectivity();
		}
		catch(Exception ee)
		{
			failedr.append(ee.getMessage()) ;
			ee.printStackTrace();
			return false;
		}
		return true;
	}
	
	private Driver neo4jDrv = null ;
	
	public synchronized Driver getNeo4JDriver()
	{
		if(this.neo4jDrv!=null)
			return this.neo4jDrv ;
		
		this.neo4jDrv = GraphDatabase.driver(this.url, AuthTokens.basic(user, psw)) ;
		
		name2neo4jdrv.put(this.name,this.neo4jDrv) ;
		return this.neo4jDrv ;
	}

	public static final String EXCHG_TP ="source_neo4j" ;

	@Override
	public String getExchgTP()
	{
		return EXCHG_TP;
	}

	@Override
	protected JSONObject toExchgPmJO()
	{
		return null;
	}

	@Override
	protected boolean fromExchgPmJO(JSONObject pmjo)
	{
		return false;
	}
}
