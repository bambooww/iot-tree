<%@ page contentType="text/html;charset=UTF-8"%><%@ page import="java.util.*,
				 java.io.*,
				 java.net.*,
				 org.iottree.core.util.*,
				 org.iottree.core.util.web.*,
				 org.iottree.core.*,java.nio.file.*,java.nio.charset.*,
				 org.iottree.core.res.*, org.iottree.portal.*,
				 org.iottree.core.util.xmldata.*,
				 org.apache.commons.fileupload2.core.*,
org.apache.commons.fileupload2.jakarta.servlet6.*,
org.apache.commons.fileupload2.core.*"%><%!
		 private static final int MEMORY_THRESHOLD   = 1024 * 1024 * 3;  // 3MB
		 private static final int MAX_FILE_SIZE      = 1024 * 1024 * 40; // 40MB
		 private static final int MAX_REQUEST_SIZE   = 1024 * 1024 * 50; // 50MB
		 
		 public static HashMap<String,String> getReqParams(List<DiskFileItem> fitems) throws Exception
		 {
		 	HashMap<String,String> ret = new HashMap<>();
		 	if(fitems==null||fitems.size()<=0)
		 		return ret;
		 	for(DiskFileItem fi:fitems)
		 	{
		 		if (!fi.isFormField())
		 			continue;
		 		
		        	String fn = fi.getFieldName();
		        	String v = fi.getString(Charset.forName("UTF-8")); 
		         ret.put(fn,v);
		 	}
		 	return ret;
		 }
%><%

if (!JakartaServletFileUpload.isMultipartContent(request))
{
    PrintWriter writer = response.getWriter();
    writer.println("Error: form must has enctype=multipart/form-data");
    writer.flush();
    return;
}

DiskFileItemFactory factory = DiskFileItemFactory.builder()
.setThreshold(MEMORY_THRESHOLD) 
.setPath(Path.of(System.getProperty("java.io.tmpdir"))) 
.get();


JakartaServletFileUpload<DiskFileItem, DiskFileItemFactory> upload = 
new JakartaServletFileUpload<>(factory);

upload.setMaxFileSize(MAX_FILE_SIZE); 
upload.setMaxSize(MAX_REQUEST_SIZE); 
upload.setHeaderCharset(Charset.forName("UTF-8")); 

File dirb = null ;

    List<DiskFileItem> formItems = upload.parseRequest(request);
    HashMap<String,String> pms = getReqParams(formItems);
    String prjid = pms.get("prjid") ;
    String nf_id = pms.get("nf_id") ;
    
    if(Convert.isNullOrEmpty(prjid))
    {
    	out.print("no prjid input");
    	return;
    }
    if(Convert.isNullOrEmpty(nf_id))
    {
    	out.print("no nf_id input");
    	return;
    }
    
    PortalManager pmgr = PortalManager.getInstanceByPrjId(prjid) ;
    if(pmgr==null){
    	out.print("no PortalManager found") ;
    	return ;
    }
  
    DiskFileItem fi = null ;
    
    if (formItems != null && formItems.size() > 0)
    {
    
        for (DiskFileItem item : formItems)
        {
            if (item.isFormField())
            	continue;

           	long flen = item.getSize();
           	if(flen<=0)
           		continue;
           	String tmpn = item.getName();
           	int k = tmpn.indexOf('.');
           	if(k<=0)
           		continue ;
           	fi = item ;
           	break;
        }
    }
    StringBuilder failedr = new StringBuilder() ;
    File tarf = pmgr.setNavFrameLogoFile(nf_id, fi, failedr) ;
    if(tarf==null)
    {
    	out.print(failedr.toString()) ;
    	return ;
    }
    %>succ=<%=tarf.getName()%>