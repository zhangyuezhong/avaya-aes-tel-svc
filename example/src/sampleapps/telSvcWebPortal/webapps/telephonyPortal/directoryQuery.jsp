<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.util.*" %>
		<font class="mctitle2">Search Directory</font>
		<form name="directoryQuery" action="controller" method="post">
			<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= Controller.UC_QUERY %>">
			<table>
			<%
				for (int i=0; i < InetOrgPerson.displayOrder.length; i++) {
					String fieldName = InetOrgPerson.displayOrder[i];
					String fieldDesc = (String) InetOrgPerson.fieldNames.get(fieldName);
			%>
				<tr>
					<td align="right"><%= fieldDesc %>:</th>
					<td>
						<input type="text" size="32" name="<%= fieldName %>">
					</td>
				</tr>
			<%	} %>
				<tr>
					<td>&nbsp;</td>
					<td><input type="reset" value="Clear">&nbsp;<input type="submit" value="Search"></td>
				</tr>
			</table>
		</form>
