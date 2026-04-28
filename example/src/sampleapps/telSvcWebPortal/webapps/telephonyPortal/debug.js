<script language="JavaScript">
<!-- 	
	// timestamp generating function
	function genTimeStamp (dt) {
		return(genDate(dt) + ' ' + genTime(dt));
	}

	// date generating function
	function genDate (dt) {
		return (
			dt.getFullYear() + "-"
			+ (dt.getMonth() < 9 ? '0' : '') + (dt.getMonth() + 1) + "-"
			+ (dt.getDate() < 10 ? '0' : '') + dt.getDate()
		);
	}

	// time generating function
	function genTime (dt) {
		return (
			(dt.getHours() < 10 ? '0' : '') + dt.getHours() + ":"
			+ (dt.getMinutes() < 10 ? '0' : '') + (dt.getMinutes()) + ":"
			+ (dt.getSeconds() < 10 ? '0' : '') + (dt.getSeconds())
		);
	}

	// Show the debug window
	function showDebug() 
	{
	  if (window.top.debugWindow && ! window.top.debugWindow.closed)
	    return;
	    
	  window.top.debugWindow =
	      window.open( "", "Debug", "left=0,top=0,width=700,height=700,scrollbars=yes,status=yes,resizable=yes" );

	  window.top.debugWindow.opener = self;
	  // open the document for writing
	  window.top.debugWindow.document.open();
	  window.top.debugWindow.document.write( "<HTML><HEAD><TITLE>Debug Window</TITLE></HEAD><BODY><PRE>\n" );
	}

	// If the debug window exists, then close it
	function hideDebug() 
	{
	  if (window.top.debugWindow && ! window.top.debugWindow.closed) 
	  {
	    window.top.debugWindow.close();
	    window.top.debugWindow = null;
	  }
	}

	// If the debug window exists, then write to it
	function debug(text) 
	{
	  if (window.top.debugWindow && ! window.top.debugWindow.closed) 
	  {
	    var date = new Date();
	    var timeStamp = genTimeStamp(date);
	    window.top.debugWindow.document.write(timeStamp+"\t"+text+"\n");
	  }
	}

// -->
</script>
