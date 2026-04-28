<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.TelephonySessionBean" %>
<%@ page import="java.util.*" %>
<jsp:useBean id="s_bnTelephony" scope="session" class="com.avaya.aes.telephonyPortal.TelephonySessionBean"/>
<%	// get the remote user name
	String remoteUserName = s_bnTelephony.getRemoteUserName();
%>
		<font class="mctitle2">Session Information</font>
		<table>
			<tr>
				<td align="right">Telephony Service URL:</td>
				<td><%= application.getAttribute(Controller.ATTR_SERVICEURL) %></td>
			</tr>
			<tr>
				<td align="right">Username:</td>
				<td><%= session.getAttribute(AuthFilter.ATTR_USER) %></td>
			</tr>
			<tr>
				<td align="right">Switch Name:</td>
				<td><%= session.getAttribute(AuthFilter.ATTR_SWITCH) %></td>
			</tr>
			<tr>
				<td align="right">Remote Username:</td>
				<td><%= remoteUserName %></td>
			</tr>
		</table>
