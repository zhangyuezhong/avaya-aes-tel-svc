<%@ page import="com.avaya.aes.telephonyPortal.*" %>
<%@ page import="com.avaya.aes.telephonyPortal.ldap.*" %>
<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.util.logging.*" %>

<jsp:useBean id="s_bnUser" scope="session" class="com.avaya.aes.telephonyPortal.UserSessionBean"/>
		<font class="mctitle2">History</font>
		<p>
		<table border="1" cellpadding="2">
			<tr><th>Time</th><th>Severity</th><th>Message</th><th>Exception</th>
			<%	LogRecord history[] = s_bnUser.getHistory();
				PrintWriter outWriter = new PrintWriter(out);
				for (int i=0; i < history.length; i++) {
			%>
				<tr>
					<td nowrap><%= new Date(history[i].getMillis()) %></td>
					<td><%	Level l = history[i].getLevel();
							if (l.intValue() >= Level.WARNING.intValue())
								out.print("<font color=\"red\">"+l+"</font>");
							else
								out.print(l);
						%>
					</td>
					<td><%= history[i].getMessage() %></td>
					<td>
						<%	Throwable th = history[i].getThrown();
							if (th == null)
								out.print("&nbsp;");
							else {
								out.println(th.toString());
								out.println("<!--");
								th.printStackTrace(outWriter);
								out.print("-->");
							}
						%>
				</tr>
			<%	} %>
		</table>