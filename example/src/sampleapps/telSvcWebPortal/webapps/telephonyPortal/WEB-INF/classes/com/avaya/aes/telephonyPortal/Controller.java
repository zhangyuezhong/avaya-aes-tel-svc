/*
 * Controller.java
 * 
 * Avaya Inc. - Proprietary (Restricted)
 * Solely for authorized persons having a need to know
 * pursuant to Company instructions.
 *
 * Copyright (c) 2006-2007 Avaya Inc. All Rights Reserved.
 * THIS IS UNPUBLISHED PROPRIETARY SOURCE CODE OF Avaya Inc.
 * The copyright notice above does not evidence any actual
 * or intended publication of such source code.
 */

package com.avaya.aes.telephonyPortal;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Enumeration;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import javax.naming.NamingException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.avaya.aes.telephonyPortal.ldap.InetOrgPerson;
import com.avaya.aes.telephonyPortal.ldap.LDAPSessionBean;

/**
 * Intended as the Controller from the Model-View-Controller pattern. Also the
 * 'FrontController' pattern specific to web design. This servlet is a single
 * point of entry into processing any user transaction.
 */
@SuppressWarnings("serial")
public class Controller extends HttpServlet
{
	static Logger log = Logger.getLogger( Controller.class.getName() );

	// request parameter names 
	public static final String PARAM_USECASE = "uc";

	public static final String PARAM_SOURCEEXT = "src";

	public static final String PARAM_DESTEXT = "dest";

	public static final String PARAM_LASTNAME = "lastName";

	public static final String PARAM_FIRSTNAME = "firstName";

	public static final String PARAM_LOCATION1 = "location1";

	public static final String PARAM_LOCATION2 = "location2";

	public static final String PARAM_DIGITSTODIAL = "digits";
	
	public static final String PARAM_DEBUGSTATE = "debugState";

	public static final String PARAM_CONTACTS = "contacts";

	public static final String PARAM_ADDCONTACTS = "addContacts";

	public static final String PARAM_DELCONTACTS = "delContacts";

	// values of PARAM_USECASE
	// call control use cases
	public static final String UC_MAKECALL = "makeCall";

	public static final String UC_CONFCALL = "confCall";

	public static final String UC_TRANSFER = "transferCall";

	public static final String UC_DISCONNECT = "dropCall";

	public static final String UC_ANSWER = "answerCall";

	// directory use cases
	public static final String UC_QUERY = "directoryQuery";

	public static final String UC_RESULTS = "directoryResults";

	public static final String UC_DISPLAYPERSON = "displayPerson";

	// Personal Info use cases
	public static final String UC_PREFERENCES = "userPrefs";

	public static final String UC_SESSIONINFO = "sessionInfo";

	public static final String UC_CONTACTS = "contacts";

	public static final String UC_HISTORY = "history";

	// attribute names
	// servlet init-params (application scope)
	public static final String ATTR_SHOWURLS = "ShowURLs";
	
	public static final String ATTR_SERVICEURL = "TelephonyServiceURL";

	public static final String ATTR_SWITCHES = "Switches";

	public static final String ATTR_DIGITSTODIAL = "_DigitsToDial"; // appended to each switch name 

	public static final String ATTR_DIRECTORYURL = "LDAPProviderURL";

	public static final String ATTR_ALTDIRECTORYURL = "AlternateLDAPProviderURL";

	// request attributes (page scope)
	public static final String ATTR_ERROR = "ERR";

	public static final String ATTR_STATUS = "status";

	public static final String ATTR_QUERYRESULTS = "queryResults";

	public static final String ATTR_QUERYPERSON = "queryPerson";

	// cookie names
	public static final String COOKIE_CONTACTS = "contacts";

	public static final String COOKIE_USEREXT = "userExt";

	public static final String COOKIE_DIGITSTODIAL = "userDigits";

	/**
	 * Initializes the servlet. Note that this servlet requires load-on-startup
	 * to be set to 1 in web.xml, allowing the Controller to read its init-params
	 * before any requests come in.
	 */
	public void init( ServletConfig config ) throws ServletException
	{
		// we'll need to set some application-wide init-params
		ServletContext application = config.getServletContext();

		// get URL to TelephonyService
		URL serviceURL = null;
		try
		{
			// init-param name will be reused as application attribute name
			// get the param-value of the init-param whose param-name is ATTR_SERVICEURL 
			serviceURL = new URL( config.getInitParameter( ATTR_SERVICEURL ) );
		}
		catch ( MalformedURLException e )
		{
			String webXml = application.getRealPath( "/" ) + "WEB-INF/web.xml";
			ServletException se = new ServletException( "Malformed initialization parameter " + ATTR_SERVICEURL + ", please edit the configuration at " + webXml + " and restart this web application." );
			se.initCause( e );
			throw se;
		}
		// service URL is an application-scope attribute
		// store showURLs in an application-scope attribute for use application-wide (i.e. by .jsp pages)
		application.setAttribute( ATTR_SERVICEURL, serviceURL );

		// get switches to support
		// get the param-value of the init-param whose param-name is ATTR_SWITCHES
		String switchList = config.getInitParameter( ATTR_SWITCHES );
		if ( switchList == null )
		{
			String webXml = application.getRealPath( "/" ) + "WEB-INF/web.xml";
			throw new ServletException( "Missing initialization parameter " + ATTR_SWITCHES + ", please edit the configuration at " + webXml + " and restart this web application." );
		}

		// split the comma seperated list of switches
		String switches[] = switchList.split( "," );
		// store switches in an application-scope attribute for use application-wide (i.e. by .jsp pages)
		application.setAttribute( ATTR_SWITCHES, switches );

		// find out if any switches are configured with default digitsToDial
		for ( int i = 0; i < switches.length; i++ )
		{
			try
			{
				// set a default-default of 0, then get real default (if any)
				String attrName = switches[ i ] + ATTR_DIGITSTODIAL;
				application.setAttribute( attrName, new Integer( 0 ) );

				// get real default
				// get the param-value of the init-param whose param-name is attrName
				String attrValue = config.getInitParameter( attrName );
				if ( log.isLoggable( Level.INFO ) )
					log.info( attrName + "='" + attrValue + "'" );
				if ( attrValue != null )
				{
					Integer digits = new Integer( attrValue );
					if ( digits.intValue() >= 0 )
					{
						application.setAttribute( attrName, digits );
						if ( log.isLoggable( Level.INFO ) )
							log.info( attrName + "=" + digits );
					}
				}
			}
			catch ( Exception e )
			{
				if ( log.isLoggable( Level.WARNING ) )
					log.warning( "Could not get default digitsToDial for switch: " + switches[ i ] );
			}
		}

		// get URL to LDAP Directory Provider (and alternate URL)     
		// init-param name will be reused as application attribute name
		// get the param-value of the init-param whose param-name is ATTR_DIRECTORYURL
		String ldapURL = config.getInitParameter( ATTR_DIRECTORYURL );
		if ( ldapURL == null )
		{
			String webXml = application.getRealPath( "/" ) + "WEB-INF/web.xml";
			throw new ServletException( "Missing initialization parameter " + ATTR_DIRECTORYURL + ", please edit the configuration at " + webXml + " and restart this web application." );
		}
		
		// get the param-value of the init-param whose param-name is ATTR_ALTDIRECTORYURL
		String altLdapURL = config.getInitParameter( ATTR_ALTDIRECTORYURL );
		if ( altLdapURL == null )
		{
			String webXml = application.getRealPath( "/" ) + "WEB-INF/web.xml";
			throw new ServletException( "Missing initialization parameter " + ATTR_ALTDIRECTORYURL + ", please edit the configuration at " + webXml + " and restart this web application." );
		}
		
		// get the param-value of the init-param whose param-name is ATTR_SHOWURLS
		String showURLs = config.getInitParameter( ATTR_SHOWURLS );
		if ( showURLs == null )
		{
			String webXml = application.getRealPath( "/" ) + "WEB-INF/web.xml";
			throw new ServletException( "Missing initialization parameter " + ATTR_SHOWURLS + ", please edit the configuration at " + webXml + " and restart this web application." );
		}

		// store ldapURL, altLdapURL, and showURLs in an application-scope attribute for use application-wide (i.e. by .jsp pages)
		application.setAttribute( ATTR_DIRECTORYURL, ldapURL );
		application.setAttribute( ATTR_ALTDIRECTORYURL, altLdapURL );
		application.setAttribute( ATTR_SHOWURLS, showURLs );
	}

	/**
	 * All jsp forms are submitted to here so Controller brokers transactions,
	 * handles common functionality, and directs flow from one use case to the next.
	 */
	protected void doPost( HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException
	{
		HttpSession session = request.getSession();
		String userName = (String) session.getAttribute( AuthFilter.ATTR_USER );
		String useCase = request.getParameter( PARAM_USECASE );

		TelephonySessionBean tsb = getTelephonySessionBean( session );
		UserSessionBean usb = getUserSessionBean( session );

		// reads user's cookies into their user preferences
		// information from the cookies overides the
		// default user preferences
		readCookies( request, usb, userName );

		try
		{
			// no action is requested? show 'em the menu
			if ( useCase == null )
			{
				request.getRequestDispatcher( "/index.jsp" ).forward( request, response );
				return;
			}

			if ( useCase.equals( UC_MAKECALL ) )
			{
				tsb.makeCall( getSourceExt( request ), getDestExt( request ) );
				recordStatus( request, "Successfully made a call from " + getSourceExt( request ) + " to " + getDestExt( request ), Level.INFO );
				useCase = UC_DISCONNECT;
			}
			else if ( useCase.equals( UC_CONFCALL ) )
			{
				tsb.conferenceCall( getSourceExt( request ), getDestExt( request ) );
				recordStatus( request, "Successfully conferenced in a call from " + getSourceExt( request ) + " to " + getDestExt( request ), Level.INFO );
				useCase = UC_DISCONNECT;
			}
			else if ( useCase.equals( UC_TRANSFER ) )
			{
				tsb.transferCall( getSourceExt( request ), getDestExt( request ) );
				recordStatus( request, "Successfully transferred a call from " + getSourceExt( request ) + " to " + getDestExt( request ), Level.INFO );
				useCase = UC_DISCONNECT;
			}
			else if ( useCase.equals( UC_DISCONNECT ) )
			{
				tsb.dropCall( getSourceExt( request ) );
				recordStatus( request, "Successfully dropped a call from " + getSourceExt( request ), Level.INFO );
				useCase = UC_ANSWER;
			}
			else if ( useCase.equals( UC_ANSWER ) )
			{
				tsb.answerCall( getSourceExt( request ) );
				recordStatus( request, "Successfully answered " + getSourceExt( request ), Level.INFO );
				useCase = UC_DISCONNECT;
			}
			// TODO: maybe this should be under doGet()
			else if ( useCase.equals( UC_QUERY ) )
			{
				int matched = useCasePostQuery( request );
				recordStatus( request, "Successfully matched " + matched + " records", Level.INFO );
				// next page will be query results
				useCase = UC_RESULTS;
			}
			else if ( useCase.equals( UC_PREFERENCES ) )
			{
				usb.setDigitsToDial( getDigitsToDial( request ) );
				usb.setDebugState( getDebugState( request ) );
				// validate the input extension
				getSourceExt( request );
				// but store it raw so it looks how they entered it
				usb.setUserExtension( request.getParameter( PARAM_SOURCEEXT ) );
				setPersistentCookie( response, COOKIE_USEREXT, urlEncode( usb.getUserExtension().trim() ), userName );
				setPersistentCookie( response, COOKIE_DIGITSTODIAL, String.valueOf( usb.getDigitsToDial() ), userName );
				recordStatus( request, "Successfully updated user preferences.", Level.INFO );
			}
			else if ( useCase.equals( UC_CONTACTS ) )
			{
				useCaseEditContacts( request, response, usb );
				// use case stays the same to display new contact list
				useCase = UC_CONTACTS;
			}
		}
		catch ( Exception e )
		{
			log.log( Level.WARNING, session.getId() + " MAJOR USE CASE FAILURE", e );
			LogRecord record = new LogRecord( Level.WARNING, useCase + " operation failed" );
			record.setThrown( e );
			usb.recordHistory( record );

			// return to main page with an error message to display
			request.setAttribute( ATTR_ERROR, e.getMessage() );
		}

		// return to main page (try same use case again)
		request.getRequestDispatcher( "/index.jsp?page=" + useCase ).forward( request, response );
		return;
	}

	/** handles a directory query use case */
	private int useCasePostQuery( HttpServletRequest request ) throws NamingException
	{
		HttpSession session = request.getSession();
		LDAPSessionBean lsb = getLDAPSessionBean( session );

		// search results are matched against this queryPerson
		InetOrgPerson queryPerson = new InetOrgPerson();

		// find all the search criteria parameters
		Enumeration parameters = request.getParameterNames();
		while ( parameters.hasMoreElements() )
		{
			String paramName = (String) parameters.nextElement();
			// ignore use case parameter (it's the only non-criteria param on the form)
			if ( paramName.equals( PARAM_USECASE ) )
				continue;
			// ignore empty fields
			String value = request.getParameter( paramName );
			if ( value == null || value.trim().equals( "" ) )
				continue;
			// add criteria to the search
			queryPerson.attributes.put( paramName, value );
		}

		// execute the query
		InetOrgPerson results[] = lsb.query( queryPerson );

		// store results for display later in this request's processing
		request.setAttribute( ATTR_QUERYRESULTS, results );
		request.setAttribute( ATTR_QUERYPERSON, queryPerson );
		return results.length;
	}

	/** handles an add/remove user contacts use case */
	private void useCaseEditContacts( HttpServletRequest request, HttpServletResponse response, UserSessionBean usb )
	{
		HttpSession session = request.getSession();
		String userName = (String) session.getAttribute( AuthFilter.ATTR_USER );
		// remove missing contacts from form or add?
		boolean delContacts = ( request.getParameter( PARAM_DELCONTACTS ) != null );
		String updateContacts[] = request.getParameterValues( PARAM_CONTACTS );
		if ( updateContacts == null )
			recordStatus( request, "No contacts were checked; contact list not modified.", Level.INFO );
		else
		{
			boolean anyErrors = false;
			for ( int i = 0; i < updateContacts.length; i++ )
			{
				if ( delContacts )
				{
					if ( !usb.removeContact( updateContacts[ i ] ) )
						anyErrors = true;
				}
				else
				{
					if ( !usb.addContact( updateContacts[ i ] ) )
						anyErrors = true;
				}
				if ( log.isLoggable( Level.FINE ) )
					log.fine( "delContacts=" + delContacts + " updateContacts[" + i + "/" + updateContacts.length + "]=" + updateContacts[ i ] + " anyErrors=" + anyErrors );
			}
			setPersistentCookie( response, COOKIE_CONTACTS, usb.getContactList().trim(), userName );
			if ( anyErrors )
				recordStatus( request, "Errors occurred while updating contact list.", Level.WARNING );
			else
				recordStatus( request, "Successfully updated contact list.", Level.INFO );
		}
	}

	/** gets the source extension parameter from the request form */
	private String getSourceExt( HttpServletRequest request )
	{
		return validateExtension( request.getParameter( PARAM_SOURCEEXT ) );
	}

	/** gets the destination extension parameter from the request form */
	private String getDestExt( HttpServletRequest request )
	{
		return getLastDigits( validateExtension( request.getParameter( PARAM_DESTEXT ) ), getDigitsToDial( request ) );
	}

	/** gets the number of digits to dial parameter from the request form */
	private int getDigitsToDial( HttpServletRequest request )
	{
		int digitsToDial = Integer.parseInt( request.getParameter( PARAM_DIGITSTODIAL ) );
		if ( digitsToDial < 0 )
			throw new IllegalArgumentException( "Number of digits to dial must be non-negative: " + digitsToDial );
		return digitsToDial;
	}
	
	/** gets the debugState from the request form */
	private boolean getDebugState( HttpServletRequest request )
	{
		int debugInt = Integer.parseInt( request.getParameter( PARAM_DEBUGSTATE ) );
		if ( debugInt < 0 || debugInt > 1 )
			throw new IllegalArgumentException( "Debug must be 0 or 1: " + debugInt );
		// now that it has been validated ... convert from int to boolean
		if ( debugInt > 0 )
			return true;
		else
			return false;
	}

	/** chops a number to dial down to desired size (taking from right to left) */
	static String getLastDigits( String in, int numDigits )
	{
		if ( in == null )
			return null;
		if ( numDigits == 0 )
			return in;
		int chopIndex = in.length() - numDigits;
		// can't chop off less than 1 last digit
		return ( chopIndex < 1 ) ? in : in.substring( chopIndex );
	}

	/** determines if an extension is valid and converts it to dialable digits only */
	static String validateExtension( String ext )
	{
		if ( ext == null || ext.trim().equals( "" ) )
			throw new IllegalArgumentException( "Extension cannot be blank" );

		// space to build the new extension string
		StringBuffer newExtension = new StringBuffer( ext.length() );
		try
		{
			// chop out common punctuation from phone numbers
			StringTokenizer extTok = new StringTokenizer( ext, ",- +" );
			while ( extTok.hasMoreTokens() )
			{
				String extToken = extTok.nextToken();
				// make sure each digit is valid
				for ( int i = 0; i < extToken.length(); i++ )
				{
					char digit = extToken.charAt( i );
					// allow * and #
					if ( digit == '*' || digit == '#' )
						newExtension.append( digit );
					// convert letters to digits
					else if ( Character.isUpperCase( digit ) || Character.isLowerCase( digit ) )
						newExtension.append( alpha2Numeric( digit ) );
					else if ( !Character.isDigit( digit ) )
						throw new NumberFormatException( "Invalid character in extension: " + digit );
					else
						newExtension.append( digit );
				}
			}
		}
		catch ( NumberFormatException e )
		{
			IllegalArgumentException e2 = new IllegalArgumentException( "Extension is not a number: " + ext );
			e2.initCause( e );
			throw e2;
		}
		return newExtension.toString();
	}

	/**
	 * Converts a digit in a phone number from alphabetic to numeric
	 */
	private static char alpha2Numeric( char digit )
	{
		digit = Character.toUpperCase( digit );
		if ( digit >= 'S' ) // make 4 letters fit onto 7 key
			digit--;
		if ( digit >= 'Y' ) // make 4 letters fit onto 9 key (Z became Y)
			digit--;
		// after the above left-shift letters are divisible by 3 (dropping remainder)
		// add 2 (A is on the 2)
		digit = Integer.toString( ( ( digit - 'A' ) / 3 ) + 2 ).charAt( 0 );
		return digit;
	}

	/**
	 * Records the result of a use case
	 */
	static void recordStatus( HttpServletRequest request, String message, Level l )
	{
		HttpSession session = request.getSession();
		UserSessionBean usb = getUserSessionBean( session );
		request.setAttribute( ATTR_STATUS, message );
		usb.recordHistory( new LogRecord( l, message ) );
	}

	/**
	 * Processes incoming cookies for each request and applies their values
	 * to the user's preferences
	 */
	private void readCookies( HttpServletRequest request, UserSessionBean usb, String userName )
	{
		Cookie cookies[] = request.getCookies();
		for ( int i = 0; i < cookies.length; i++ )
		{
			Cookie c = cookies[ i ];
			String cName = c.getName();
			String cValue = c.getValue();
			log.fine( "cName=" + cName + " cValue=" + cValue );
			if ( cValue == null )
				continue;
			if ( cValue.trim().equals( "" ) )
				continue;
			if ( !cName.endsWith( "_" + userName ) )
				continue;
			String cNameStripped = cName.substring( 0, cName.length() - userName.length() - 1 );
			log.fine( "cName=" + cName + " cNameStripped=" + cNameStripped );
			if ( COOKIE_CONTACTS.equals( cNameStripped ) )
				usb.setContactList( cValue );
			else if ( COOKIE_USEREXT.equals( cNameStripped ) )
			{
				log.fine( "setting user extension from cookie to: " + urlDecode( cValue ) );
				usb.setUserExtension( urlDecode( cValue ) );
			}
			else if ( COOKIE_DIGITSTODIAL.equals( cNameStripped ) )
			{
				log.fine( "setting digits to dial from cookie to: " + Integer.parseInt( cValue ) );
				usb.setDigitsToDial( Integer.parseInt( cValue ) );
			}
		}
	}

	/**
	 * Adds a new Cookie with a year to live to the response
	 */
	static void setPersistentCookie( HttpServletResponse response, String name, String cValue, String userName )
	{
		String cName = name + "_" + userName;
		log.info( "cName=" + cName + " cValue=" + cValue );
		Cookie c = new Cookie( cName, cValue );
		c.setMaxAge( 60 * 60 * 24 * 365 );
		response.addCookie( c );
	}
	/**
	 * Adds a new Cookie with a year to live to the response
	 */
	static void setPersistentCookie( HttpServletResponse response, String cName, String cValue )
	{
		log.info( "cName=" + cName + " cValue=" + cValue );
		Cookie c = new Cookie( cName, cValue );
		c.setMaxAge( 60 * 60 * 24 * 365 );
		response.addCookie( c );
	}

	/**
	 * Iffy code to do a jsp:useBean manually
	 */
	public static TelephonySessionBean getTelephonySessionBean( HttpSession session )
	{
		TelephonySessionBean s_bnTelephony = null;
		synchronized ( session )
		{
			s_bnTelephony = (TelephonySessionBean) session.getAttribute( TelephonySessionBean.BEAN_NAME );
			if ( s_bnTelephony == null )
			{
				// cheating and using the regular constructor
				s_bnTelephony = new TelephonySessionBean();
				
				// the following call to setAttribute() results in the valueBound() method 
				// of the TelephonySessionBean class being called
				session.setAttribute( TelephonySessionBean.BEAN_NAME, s_bnTelephony );
			}
		}
		return s_bnTelephony;
	}

	/**
	 * Iffy code to do a jsp:useBean manually
	 */
	public static LDAPSessionBean getLDAPSessionBean( HttpSession session )
	{
		LDAPSessionBean s_bnLDAP = null;
		synchronized ( session )
		{
			s_bnLDAP = (LDAPSessionBean) session.getAttribute( LDAPSessionBean.BEAN_NAME );
			if ( s_bnLDAP == null )
			{
				// cheating and using the regular constructor
				s_bnLDAP = new LDAPSessionBean();
				session.setAttribute( LDAPSessionBean.BEAN_NAME, s_bnLDAP );
			}
		}
		return s_bnLDAP;
	}

	/**
	 * Iffy code to do a jsp:useBean manually
	 */
	public static UserSessionBean getUserSessionBean( HttpSession session )
	{
		UserSessionBean s_bnUser = null;
		synchronized ( session )
		{
			s_bnUser = (UserSessionBean) session.getAttribute( UserSessionBean.BEAN_NAME );
			if ( s_bnUser == null )
			{
				// cheating and using the regular constructor
				s_bnUser = new UserSessionBean();
				session.setAttribute( UserSessionBean.BEAN_NAME, s_bnUser );
			}
		}
		return s_bnUser;
	}

	/**
	 * Encodes user-input data to be safely displayed in HTML
	 */
	public static String htmlEncode( String input )
	{
		if ( input == null )
			return null;

		StringBuffer output = new StringBuffer( input.length() + 32 );
		StringTokenizer strTok = new StringTokenizer( input, "<>\"&", true );
		while ( strTok.hasMoreTokens() )
		{
			String token = strTok.nextToken();
			switch ( token.charAt( 0 ) )
			{
			case '<':
				output.append( "&lt;" );
				break;
			case '>':
				output.append( "&gt;" );
				break;
			case '\"':
				output.append( "&quot;" );
				break;
			case '&':
				output.append( "&amp;" );
				break;
			default:
				output.append( token );
				break;
			}
		}
		return output.toString();
	}

	/**
	 *  Encodes a string to be safe to put in a hyperlink
	 */
	public static String urlEncode( String s )
	{
		if ( s == null )
			return null;
		try
		{
			return URLEncoder.encode( s, "UTF-8" );
		}
		catch ( UnsupportedEncodingException useless )
		{
			// UTF-8 better be supported
			return s;
		}
	}

	/**
	 * Decodes a string that was encoded into a hyperlink
	 */
	public static String urlDecode( String s )
	{
		if ( s == null )
			return null;
		try
		{
			return URLDecoder.decode( s, "UTF-8" );
		}
		catch ( UnsupportedEncodingException useless )
		{
			// UTF-8 better be supported
			return s;
		}
	}
}
