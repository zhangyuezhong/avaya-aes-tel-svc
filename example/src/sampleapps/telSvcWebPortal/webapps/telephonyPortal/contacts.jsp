<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.util.*" %>

<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
<jsp:useBean id="s_bnLDAP" scope="session" class="com.avaya.aes.telephonyPortal.ldap.LDAPSessionBean"/>
		<font class="mctitle2">Contacts</font>
		<p>Check the box next to a UID to update your contact list. Click on a UID to see additional details.
		<%	// get contacts info ready
			String[] contacts = s_bnUser.getContacts();
			InetOrgPerson[] people = s_bnLDAP.query(contacts);
			if (people.length > 0) {
		%>
		<form name="contacts" action="controller" method="post">
		<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= Controller.UC_CONTACTS %>">
		<table border="1" cellpadding="2">
		<%
			InetOrgPerson[] results = people;
			InetOrgPerson queryPerson = new InetOrgPerson();
			String columnNames[] = queryPerson.getDisplayedAttributes(false);
			
			out.print("<tr>");
			for (int i=0; i < columnNames.length; i++) {
				String fieldDesc = (String) InetOrgPerson.fieldNames.get(columnNames[i]);
				out.print("<th nowrap>");
				out.print(fieldDesc.replaceAll(" ", "<br>"));
				out.print("</th>");
			}
			out.print("</tr>");

			for (int y=0; y < results.length; y++) {
				out.println("<tr>");
				for (int x=0; x < columnNames.length; x++) {
					out.print("<td nowrap>");
					out.print(results[y].displayAttribute(columnNames[x], false));
					out.print("</td>");
				}
				out.println("</tr>");
			}
		%>
		</table>
		<p>
		<a href="javascript:checkAll(document.forms[0].contacts, true);">Check All</a> |
		<a href="javascript:checkAll(document.forms[0].contacts, false);">Uncheck All</a>
		<p>
		<input type="submit" name="<%= Controller.PARAM_ADDCONTACTS %>" value="Add to Contacts">
		<input type="submit" name="<%= Controller.PARAM_DELCONTACTS %>" value="Remove from Contacts">
		</form>
		<%	} else { %>
			<p>You have no contacts. Do a search to add contacts.
		<%	} %>
