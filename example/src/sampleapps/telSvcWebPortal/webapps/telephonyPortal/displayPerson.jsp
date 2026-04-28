<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.util.*" %>

<jsp:useBean id="s_bnTelephony" scope="session" class="com.avaya.aes.telephonyPortal.TelephonySessionBean"/>
<jsp:useBean id="s_bnLDAP" scope="session" class="com.avaya.aes.telephonyPortal.ldap.LDAPSessionBean"/>

		<h2>Directory Detailed Results</h2>
		<form name="contacts" action="controller" method="post">
		<input type="hidden" name="<%= Controller.PARAM_USECASE %>" value="<%= Controller.UC_CONTACTS %>">
		<table border="1" cellpadding="2">
		<%
			String uniqueID = InetOrgPerson.ldapAttributes[ 0 ].getAttributeName();
			InetOrgPerson culprit = s_bnLDAP.query(request.getParameter(uniqueID));
			String attrNames[] = culprit.getDisplayedAttributes(true);
			
			for (int i=0; i < attrNames.length; i++) {
				String fieldDesc = (String) InetOrgPerson.fieldNames.get(attrNames[i]);
    			out.print("<tr><th align=\"right\">");
		        out.print((fieldDesc == null) ? attrNames[i] : fieldDesc);
				out.print(":</th><td>");
				out.print(culprit.displayAttribute(attrNames[i], true));
    			out.print("</td></tr>");
			}
		%>
		</table>
		<p>
		<input type="submit" name="<%= Controller.PARAM_ADDCONTACTS %>" value="Add to Contacts">
		<input type="submit" name="<%= Controller.PARAM_DELCONTACTS %>" value="Remove from Contacts">
		</form>
		
