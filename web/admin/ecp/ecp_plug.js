
function DTPlugItem(opt)
{
	this.name=opt.name ;
	this.title_cn = opt.title_cn ;
	this.title_en = opt.title_en ;
	this.icon = opt.icon ;
	this.width = opt.width ;
	this.url = opt.url ;
	this.refresh_seled=(opt.refresh_seled===false?false:true)
	this.fix_url = opt.fix_url||false
	this.over_dlg = opt.over_dlg||false
	this.div_id = opt.div_id ;
	this.open = opt.open||false;
	this.pos = opt.pos||1 ;
	
	this.getTitle=function(lan)
	{
		if("cn"==lan)
			return this.title_cn ;
		else
			return this.title_en ;
	}
}

var BAR_WIDTH = 50;

var __page_dt_plugs = null ;

function DTPlugs(panel,net_uid,lan)
{
	this.net_uid = net_uid ;
	this.panel = panel ;
	this.lan = lan||"en";
	
	this.left_bar = $("#left_bar").css("width",BAR_WIDTH+"px");
	this.left_div = $("#left");
	this.mid_div = $("#mid") ;
	this.right_bar = $("#right_bar");
	this.right_div = $("#right");
	
	this.leftItems=[];
	this.midItems=[];
	this.rightItems=[];
	
	this.curLeftItem = null ;
	this.curRightItem = null ;
	
	this.curNode = null ;
	
	__page_dt_plugs = this ;
	
	this.set_plug_item=function(opt)
	{
		switch(opt.pos)
		{
		case 1: //left
			this.leftItems.push(new DTPlugItem(opt))
			break;
		case 2://mid
			this.midItems.push(new DTPlugItem(opt))
			break;
		case 3://right
			this.rightItems.push(new DTPlugItem(opt))
			break;
		}
	}
	
	this.get_plug_item=function(n)
	{
		let items = this.leftItems ;
		for(let item of items)
		{
			if(item.name==n)
				return item;
		}
		items=  this.midItems;
		for(let item of items)
		{
			if(item.name==n)
				return item;
		}
		items = this.rightItems ;
		for(let item of items)
		{
			if(item.name==n)
				return item;
		}
		return null;
	}
	
	this.init_left_mid_right=function()
	{
		let left_icos = "" ;
		for(let item of this.leftItems)
		{
			left_icos += `<div id="left_ico_${item.name}" class="bar_item" title="${item.title}" onclick="dt_plugs.show_item('${item.name}',this)">${item.icon}</div>` ;
		}
		this.left_bar.html(left_icos) ;
		
		let right_icos = "" ;
		for(let item of this.rightItems)
		{
			right_icos += `<div id="right_ico_${item.name}" class="bar_item" title="${item.title}" onclick="dt_plugs.show_item('${item.name}',this)">${item.icon}</div>` ;
		}
		this.right_bar.html(right_icos) ;
	}

	this.init=function(items)
	{
		if(items)
		{
			for(let item of items)
				this.set_plug_item(item);
		}
		
		this.init_left_mid_right();
		
		this.hide_item(1);
		this.hide_item(2);
		this.hide_item(3);
		
		if(items)
		{
			for(let item of items)
			{
				if(item.open) this.show_item(item.name)
			}
		}
		
	}
	
	
	this.show_item = function(n,db_hide)
	{//console.log("show_item",n,db_hide)
		let pi = null;
		if(n)
		{
			pi = this.get_plug_item(n) ;
			if(!pi) return ;
		}
		if(db_hide===undefined||db_hide===null)
			db_hide = true ;
		
		if(pi.over_dlg)
		{
			//if(db_hide) {dlg.show_over_dlg(false) ;return;}
			this.show_pi_over_dlg(pi)
			return ;
		}
		
		this.show_pi_item(pi,db_hide) ;
	}
	
	this.cur_over_dlg_pi = null ;
	
	this.show_pi_over_dlg=function(pi)
	{
		//let u = pi.url
		let u = pi.url+"&net_uid="+net_uid+"&uid="+(this.curNode?this.curNode.getUID():"");
		let left = true ;
		if(pi.pos==1)
		{
			left=true;
			let lft = $("#left") ;
			let iff = lft.find(".if")
			let pi_n = iff.attr("pi_name") ;
			let oldsrc = iff.attr("src") ;
			this.curLeftItem = pi ;
			this.curRightItem = null ;
		}
		else if(pi.pos==3)
		{
			left=false;
			this.curRightItem = pi ;
			this.curLeftItem = null ;
		}
		if(this.cur_over_dlg_pi!=pi)
			dlg.show_over_dlg(false,"",{hide_quick:true}) ;
		let opt = {overlay_hide:true,left:left,ratio:pi.over_dlg,h:false,title:pi.getTitle(this.lan)}
		dlg.show_over_dlg(true,u,opt);
		this.cur_over_dlg_pi = pi;
	}
	
	this.show_pi_item=function(pi,db_hide)
	{
		if(!pi) return;
		if(pi.over_dlg)
		{
			this.cur_over_dlg_pi = pi ;
			if(!dlg.is_show_over_dlg()) return ;
		}
		
		if(pi.pos==1)
		{//left
			let lft = $("#left") ;
			if(db_hide&&this.curLeftItem == pi)
				pi = null ;//close
			
			if(pi)
			{
				lft.find('.hd_t').html(pi.getTitle(this.lan)) ;
				$(".left").find(".not_if").css("display","none")
				if(pi.url)
				{
					let iff = lft.find(".if")
					let pi_n = iff.attr("pi_name") ;
					let oldsrc = iff.attr("src") ;
					if(pi.fix_url)
					{
						if(!oldsrc || pi.name!==pi_n)
						{
							let u = pi.url
							if(pi.over_dlg)
							{
								//dlg.show_over_dlg(true,u,{overlay_hide:true,left:true,ratio:pi.over_dlg,h:false,title:pi.getTitle(this.lan)});
								dlg.update_over_dlg_url(u,pi.getTitle(this.lan)) ;
								this.curLeftItem = pi ;
								return ;
							}
							else
								iff.attr("src",u).attr("pi_name",pi.name) ;		
						}
						//return ;
					}
					else
					{
						let u = pi.url+"&net_uid="+net_uid+"&uid="+(this.curNode?this.curNode.getUID():"");
						if(!pi_n || !oldsrc || oldsrc!=u || pi.refresh_seled || pi_n!=pi.name)
						{//console.log(u)
							if(pi.over_dlg)
							{
								//dlg.show_over_dlg(true,u,{overlay_hide:true,left:true,ratio:pi.over_dlg,h:false,title:pi.getTitle(this.lan)});
								dlg.update_over_dlg_url(u,pi.getTitle(this.lan)) ;
								this.curLeftItem = pi ;
								return;
							}
							else
								iff.attr("src",u).attr("pi_name",pi.name) ;
						}
							
					}
				}
				else if(pi.div_id)
				{
					lft.find("#"+pi.div_id).css("display","") ;
					lft.find(".if").css("display","none")
				}
				
				this.left_bar.find('.bar_item').removeClass("seled") ;
				$("#left_ico_"+pi.name).addClass("seled") ;
				this.left_div.css("display","").css("width",pi.width+"px");
				this.mid_div.css("left",(pi.width+BAR_WIDTH)+"px") ;
				this.panel.updatePixelSize() ;
				this.curLeftItem = pi ;
			}
			else
			{
				this.hide_item(1)
			}
			
		}
		else if(pi.pos==2)
		{//mid
			
		}
		else if(pi.pos==3)
		{//right
			let lft = $("#right") ;
			if(db_hide&&this.curRightItem == pi)
				pi = null ;//close
			if(pi)
			{
				lft.find('.hd_t').html(pi.getTitle(this.lan)) ;
				$(".right").find(".not_if").css("display","none")
				if(pi.url)
				{
					let iff = lft.find(".if")
					let pi_n = iff.attr("pi_name") ;
					let oldsrc = iff.attr("src") ;
					if(pi.fix_url)
					{
						if(!oldsrc || pi.name!==pi_n)
						{
							let u = pi.url
							if(pi.over_dlg)
							{
								//dlg.show_over_dlg(true,u,{overlay_hide:true,left:false,ratio:pi.over_dlg,h:false,title:pi.getTitle(this.lan)});
								dlg.update_over_dlg_url(u,pi.getTitle(this.lan)) ;
								this.curRightItem = pi ;
								return ;
							}
							else
								iff.attr("src",u).attr("pi_name",pi.name) ;		
						}
					}
					else
					{
						let u = pi.url+"&net_uid="+net_uid+"&uid="+(this.curNode?this.curNode.getUID():"");
						if(!pi_n || !oldsrc || oldsrc!=u || pi.refresh_seled || pi_n!=pi.name)
						{
							if(pi.over_dlg)
							{
								//dlg.show_over_dlg(true,u,{overlay_hide:true,left:true,ratio:pi.over_dlg,h:false,title:pi.getTitle(this.lan)});
								dlg.update_over_dlg_url(u,pi.getTitle(this.lan)) ;
								this.curRightItem = pi ;
								return;
							}
							else
								iff.attr("src",u).attr("pi_name",pi.name) ;
						}
							
					}
				}
				else if(pi.div_id)
				{
					lft.find("#"+pi.div_id).css("display","") ;
					lft.find(".if").css("display","none")
				}
				this.right_bar.find('.bar_item').removeClass("seled") ;
				$("#right_ico_"+pi.name).addClass("seled") ;
				this.right_div.css("display","").css("width",pi.width+"px");
				this.mid_div.css("right",(pi.width+BAR_WIDTH)+"px") ;
				this.panel.updatePixelSize() ;
				this.curRightItem = pi ;
			}
			else
			{
				this.hide_item(3)
			}
		}
	}
	
	this.hide_item=function(pos)
	{
		if(pos==1)
		{//left
			let lft = $("#left") ;

			this.left_bar.find('.bar_item').removeClass("seled") ;
			this.left_div.css("display","none");
			this.mid_div.css("left",BAR_WIDTH+"px") ;
			this.panel.updatePixelSize() ;
			this.curLeftItem = null ;
		}
		else if(pos==2)
		{//mid
			
		}
		else if(pos==3)
		{//right
			let lft = $("#right") ;
			this.right_bar.find('.bar_item').removeClass("seled") ;
			this.right_div.css("display","none");
			this.mid_div.css("right",BAR_WIDTH+"px") ;
			this.panel.updatePixelSize() ;
			this.curRightItem = null ;
		}
	}

	this.on_ecp_seled=function(nd)
	{ //console.log("on_ecp_seled",nd);
		this.curNode=nd;
		if(this.curLeftItem)
			this.show_pi_item(this.curLeftItem,false) ;
		if(this.curRightItem)
			this.show_pi_item(this.curRightItem,false) ;
		
	}
}