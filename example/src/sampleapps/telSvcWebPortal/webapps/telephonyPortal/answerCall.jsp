<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.util.*" %>
<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
<%	// grab extensions
	String sourceExt = s_bnUser.getUserExtension();
	String destExt = request.getParameter(Controller.PARAM_DESTEXT);
	if (destExt == null)
		destExt = "";
	String heading = "Answer Call";
	String useCase = Controller.UC_ANSWER;
	String sourceLabel = "Ringing Extension:";
%>
	<font class="mctitle2"><%= heading %></font>
	<form name="call" action="controller" method="post">
		<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= useCase %>">
		<table>
			<tr>
				<td align="right"><%= sourceLabel %></td>
				<td><input type="text" name="<%= Controller.PARAM_SOURCEEXT %>" size="16" value="<%= sourceExt %>"></td>
			</tr>
			<tr><td>&nbsp;</td><td>
				<input type="submit" value="<%= heading %>">
			</td></tr>
		</table>
	</form>
