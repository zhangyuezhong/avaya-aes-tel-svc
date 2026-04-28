<%@ page import="com.avaya.aes.telephonyPortal.AuthFilter" %>
<%@ page import="com.avaya.aes.telephonyPortal.Controller" %>
<%@ page import="com.avaya.aes.telephonyPortal.TelephonySessionBean" %>

<jsp:useBean id="s_bnTelephony" scope="session" class="com.avaya.aes.telephonyPortal.TelephonySessionBean"/>
<%	// make sure the user has not already logged in
	String remoteUserName = s_bnTelephony.getRemoteUserName();
	if (remoteUserName != null)
	{
		// the user is already logged in ... forward to index.jsp
%>
		<jsp:forward page="index.jsp"/>
<%
	}
	else
	{
		String showURLs = (String) application.getAttribute(Controller.ATTR_SHOWURLS);
		// get supported switches
		String switches[] = (String []) application.getAttribute(Controller.ATTR_SWITCHES);
		String userName = "";
		String selectedSwitch = "";

    		// process cookies
    		Cookie cookies[] = request.getCookies();
    		if (cookies != null) {
	    		for (int i=0; i < cookies.length; i++) {
	        		Cookie c = cookies[i];
	        		if (c.getName().equals(AuthFilter.ATTR_USER))
	        		{
	        			userName = c.getValue();
	        			break;
	        		}
			}
			if (userName.length() > 0)
	    		{
	    			for (int i=0; i < cookies.length; i++) {
	        			Cookie c = cookies[i];
	        			String cName = c.getName();
					if ( !cName.endsWith( "_" + userName ) )
						continue;
					String cNameStripped = cName.substring( 0, cName.length() - userName.length() - 1 );
	        			if (cNameStripped.equals(AuthFilter.ATTR_SWITCH))
	        			{
	        				selectedSwitch = c.getValue();
	        				break;
	        			}
				}
			}
		}
%>
<html>
	<head>
		<title>Telephony Service Web Portal</title>
		<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
		<META HTTP-EQUIV="Expires" CONTENT="-1">
		<LINK REL="stylesheet" TYPE="text/css" HREF="image/main.css">
	</head>
	<body onLoad="document.forms[0].elements[0].focus()">
		<table border="0">
			<tr>
				<td><img src="image/YourCompanyLogo.gif" width="266" height="45" alt="YourCompany"></td>
				<td class="mctitle">Telephony Service Web Portal</td>
			</tr>
		</table>
		<hr>
		<font class="mctitle2">Log In</font>
<%
		if (showURLs.equals("1"))
		{
%>
		<table>
			<tr>
				<td align="right">Telephony Service URL:</td>
				<td><%= application.getAttribute(Controller.ATTR_SERVICEURL) %></td>
			</tr>
			<tr>
				<td align="right">LDAP Directory URL:</td>
				<td><%= application.getAttribute(Controller.ATTR_DIRECTORYURL) %></td>
			</tr>
			<tr>
				<td align="right">LDAP Alternate Directory URL:</td>
				<td><%= application.getAttribute(Controller.ATTR_ALTDIRECTORYURL) %></td>
			</tr>
		</table>
<%
		}
%>
		<% if (request.getAttribute(Controller.ATTR_ERROR) != null) { %>
			<font color="red">
				<pre><%= request.getAttribute(Controller.ATTR_ERROR) %></pre>
			</font>
		<% } %>
		<form name="login" action="controller" method="post">
			<table>
				<tr>
					<td align="right">Username:</td>
					<td><input type="text" name="<%= AuthFilter.ATTR_USER %>" value="<%= userName %>"></td>
				</tr>
				<tr>
					<td align="right">Password:</td>
					<td><input type="password" name="<%= AuthFilter.ATTR_PASS %>"></td>
				</tr>
				<tr>
					<td align="right">Switch Name:</td>
					<td>
						<select name="<%= AuthFilter.ATTR_SWITCH %>">
						<%	for (int i=0; i < switches.length; i++) { %>						
							<option<%= switches[i].equals(selectedSwitch) ? " SELECTED" : "" %> value="<%= switches[i] %>"><%= switches[i] %>
						<%	} %>
						</select>
					</td>
				</tr>
				<tr>
					<td>&nbsp;</td>
					<td>
						<input type="submit" value="Login">
					</td>
				</tr>
			</table>
		</form>
		<hr>
		&copy;2006 YourCompany All Rights Reserved.
	</body>
</html>
<%
	}
%>
