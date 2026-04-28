<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.util.*" %>
<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
<%	// grab extensions
	String sourceExt = s_bnUser.getUserExtension();
	String destExt = request.getParameter(Controller.PARAM_DESTEXT);
	if (destExt == null)
		destExt = "";
	// grab name
	String fullName = "";
	String lastName = request.getParameter(Controller.PARAM_LASTNAME);
	if (lastName != null)
		fullName = lastName;
	String firstName = request.getParameter(Controller.PARAM_FIRSTNAME);
	if (firstName != null)
	{
		if (fullName == "")
			fullName = firstName;
		else
		{
			fullName += ", ";
			fullName += firstName;
		}
	}
	// grab location
	String location = "";
	String location1 = request.getParameter(Controller.PARAM_LOCATION1);
	if (location1 != null)
		location = location1;
	String location2 = request.getParameter(Controller.PARAM_LOCATION2);
	if (location2 != null)
	{
		if (location == "")
			location = location2;
		else
		{
			location += ", ";
			location += location2;
		}
	}
	String heading = "Transfer Call";
	String nameLabel = "";
	if (fullName != "")
		nameLabel = "Full Name:";
	String locationLabel = "";
	if (location != "")
		locationLabel = "Location:";
	String useCase = Controller.UC_TRANSFER;
	String sourceLabel = "Active Extension:";
	String destLabel = "Transfer To Extension:";
	int oldDigitsToDial = s_bnUser.getDigitsToDial();
%>
		<font class="mctitle2"><%= heading %></font>
		<form name="call" action="controller" method="post">
			<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= useCase %>">
			<table>
				<tr>
					<td align="right"><%= sourceLabel %></td>
					<td><input type="text" name="<%= Controller.PARAM_SOURCEEXT %>" size="16" value="<%= sourceExt %>"></td>
				</tr>
				<tr>
					<td align="right"><%= destLabel %></td>
					<td><input type="text" name="<%= Controller.PARAM_DESTEXT %>" size="16" value="<%= destExt %>"></td>
				</tr>
				<tr>
					<td align="right"><%= nameLabel %></td>
					<td><%= fullName %></td>
				</tr>
				<tr>
					<td align="right"><%= locationLabel %></td>
					<td><%= location %></td>
				</tr>
				<tr>
					<td align="right">Digits to Dial (0=all):</th>
					<td>
						<input type="text" name="<%= Controller.PARAM_DIGITSTODIAL %>" value="<%= oldDigitsToDial %>" size="3">
					</td>
				</tr>
				<tr><td>&nbsp;</td><td>
					<input type="submit" value="<%= heading %>">
				</td></tr>
			</table>
		</form>
