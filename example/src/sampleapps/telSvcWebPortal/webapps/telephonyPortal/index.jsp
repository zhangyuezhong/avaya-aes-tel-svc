<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>

<jsp:useBean id="s_bnTelephony" scope="session" class="com.avaya.aes.telephonyPortal.TelephonySessionBean"/>
<jsp:useBean id="s_bnLDAP" scope="session" class="com.avaya.aes.telephonyPortal.ldap.LDAPSessionBean"/>
<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
<%	// get debugState
	boolean debugState = s_bnUser.getDebugState();
%>
<html>
	<head>
		<title>Telephony Service Web Portal</title>
		<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
		<META HTTP-EQUIV="Expires" CONTENT="-1">
		<LINK REL="stylesheet" TYPE="text/css" HREF="image/main.css">
		<jsp:include page="debug.js"/>
		<jsp:include page="checkAll.js"/>
	</head>
<%
	if (debugState)
	{
%>
		<body onLoad="if (document.forms[0] && document.forms[0].elements[1]) document.forms[0].elements[1].focus();javascript:showDebug()">
<%
	}
	else
	{
%>
		<body onLoad="if (document.forms[0] && document.forms[0].elements[1]) document.forms[0].elements[1].focus();javascript:hideDebug()">
<%
	}
%>
		<table border="0">
			<tr>
				<td><img src="image/YourCompanyLogo.gif" width="266" height="45" alt="YourCompany"></td>
				<td class="mctitle">Telephony Service Web Portal</td>
			</tr>
		</table>
		<hr>
		<table>
			<tr>
				<td valign="top"><jsp:include page="menu.jsp"/></td>
				<td valign="top">
					<% if (request.getAttribute(Controller.ATTR_ERROR) != null) { %>
						<font color="red">
							<pre><%= request.getAttribute(Controller.ATTR_ERROR) %></pre>
						</font>
					<% } %>
					<% if (request.getAttribute(Controller.ATTR_STATUS) != null) { %>
						<pre><%= request.getAttribute(Controller.ATTR_STATUS) %></pre>
					<% } %>				
					<% if (request.getParameter("page") != null) { %>
						<jsp:include page='<%= request.getParameter("page")+".jsp" %>'/>
					<% } %>
				</td>
			</tr>
		</table>
		<hr>
		&copy;2006 YourCompany All Rights Reserved.
	</body>
</html>
