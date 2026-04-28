<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="java.util.*" %>

<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
<%	// get old values for defaults
	String oldSourceExt = s_bnUser.getUserExtension();
	int oldDigitsToDial = s_bnUser.getDigitsToDial();
	boolean oldDebugState = s_bnUser.getDebugState();
	int oldDebugInt;
	if (oldDebugState)
		oldDebugInt = 1;
	else
		oldDebugInt = 0;

%>
		<font class="mctitle2">User Preferences</font>
		<form name="userPrefs" action="controller" method="post">
			<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= Controller.UC_PREFERENCES %>">
			<table>
				<tr>
					<td align="right">Extension:</th>
					<td><input type="text" name="<%= Controller.PARAM_SOURCEEXT %>" value="<%= oldSourceExt %>" size="16"></td>
				</tr>
				<tr>
					<td align="right">Digits to Dial (0=all):</th>
					<td>
						<input type="text" name="<%= Controller.PARAM_DIGITSTODIAL %>" value="<%= oldDigitsToDial %>" size="3">
					</td>
				</tr>
				<tr>
					<td align="right">Debug (0=off 1=on):</th>
					<td>
						<input type="text" name="<%= Controller.PARAM_DEBUGSTATE %>" value="<%= oldDebugInt %>" size="1">
					</td>
				</tr>
				<tr>
					<th align="right">&nbsp;</th>
					<td>
						<input type="reset" value="Reset">&nbsp;<input type="submit" value="Submit">
					</td>
				</tr>				
			</form>
		</table>
