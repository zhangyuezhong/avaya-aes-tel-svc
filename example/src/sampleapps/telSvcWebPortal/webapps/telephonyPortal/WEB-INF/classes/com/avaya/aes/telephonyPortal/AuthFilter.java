/*
 * AuthFilter.java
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
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.avaya.aes.telephonyPortal.ldap.*;

/**
 * Acts as a servlet filter to ensure that all requests are authenticated.
 */
public class AuthFilter implements Filter
{
	Logger log = Logger.getLogger( AuthFilter.class.getName() );

	// attribute names for credentials, stored in session
	public static final String ATTR_USER = "aes_user";

	public static final String ATTR_PASS = "aes_pass";

	public static final String ATTR_SWITCH = "aes_switch";

	/** init not needed */
	public void init( FilterConfig config ) throws ServletException
	{}

	/**
	 * Filters requests to check for valid credentials and logins
	 */
	public void doFilter( ServletRequest request, ServletResponse response, FilterChain chain ) throws IOException, ServletException
	{
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		HttpSession session = httpRequest.getSession();
		
		TelephonySessionBean tsb = Controller.getTelephonySessionBean( session );

		String remoteUserName = tsb.getRemoteUserName();
		
		// allow login.jsp and logout.jsp w/o authentication
		String path = httpRequest.getServletPath();

		if ( log.isLoggable( Level.INFO ) )
		{
			log.info( "path=" + path );
		}
		
		if ( path.equals( "/logout.jsp" ) || path.equals( "/login.jsp" ) )
		{
			chain.doFilter( request, response );
			return;
		}

		if ( !path.equals( "/index.jsp" ) && !path.equals( "/controller" ) )
		{
			if ( log.isLoggable( Level.WARNING ) )
				log.log( Level.WARNING, session.getId() + " invalid path=" + path );
			
			// block unauthorized access to the servlet, forward to login page
			request.setAttribute( Controller.ATTR_ERROR, "invalid path=" + path );
			request.getRequestDispatcher( "/login.jsp" ).forward( request, response );
			return;
		}
		String userName = (String) session.getAttribute( ATTR_USER );
		String password = (String) session.getAttribute( ATTR_PASS );
		String cmName = (String) session.getAttribute( ATTR_SWITCH );
		
		// find out if user is logged in

		if ( log.isLoggable( Level.INFO ) )
		{
			log.info( "userName=" + userName );
			log.info( "remoteUserName=" + remoteUserName );
		}
		if ( remoteUserName == null && userName != null )
		{
			session.setAttribute( ATTR_USER, null );
			session.setAttribute( ATTR_PASS, null );
			session.setAttribute( ATTR_SWITCH, null );
			userName = (String) session.getAttribute( ATTR_USER );
			password = (String) session.getAttribute( ATTR_PASS );
			cmName = (String) session.getAttribute( ATTR_SWITCH );;
		}
		
		try
		{
			// validateCredentials() should throw an exception
			// the first time after this code is executed during a session
			// and the first time this code is executed after logging out
			if ( log.isLoggable( Level.INFO ) )
				log.info( "validating credentials (1) userName=" + userName + " cmName=" + cmName );
			validateCredentials( userName, password, cmName );
			if ( log.isLoggable( Level.INFO ) )
				log.info( session.getId() + " has valid credentials (1)" );
		}
		catch ( Exception e )
		{
			// user has not logged in
			session.setAttribute( ATTR_USER, null );
			session.setAttribute( ATTR_PASS, null );
			session.setAttribute( ATTR_SWITCH, null );

			// try to log user in
			userName = request.getParameter( ATTR_USER );
			password = request.getParameter( ATTR_PASS );
			cmName = request.getParameter( ATTR_SWITCH );
			ServletContext application = session.getServletContext();
			URL serviceURL = (URL) application.getAttribute( Controller.ATTR_SERVICEURL );

			try
			{
				if ( log.isLoggable( Level.INFO ) )
					log.info( "validating credentials (2) userName=" + userName + " cmName=" + cmName );
				validateCredentials( userName, password, cmName );
				if ( log.isLoggable( Level.INFO ) )
					log.info( session.getId() + " has valid credentials (2)" );
				// success; set valid credentials
				if ( log.isLoggable( Level.INFO ) )
					log.info( "setting credentials (2) userName=" + userName + " cmName=" + cmName );
				setCredentials( session, userName, password, cmName );
				// successful login: set cookies
				Controller.setPersistentCookie( httpResponse, ATTR_USER, userName );
				Controller.setPersistentCookie( httpResponse, ATTR_SWITCH, cmName, userName );

				Controller.recordStatus( httpRequest, "Successfully logged in as " + userName + " via " + serviceURL.getHost() + " using switch " + cmName + ".", Level.INFO );
			}
			catch ( Exception e2 )
			{
				if ( log.isLoggable( Level.WARNING ) )
					log.log( Level.WARNING, session.getId() + " forcing login due to invalid credentials", e2 );

				// block unauthorized access to the servlet, forward to login page
				request.setAttribute( Controller.ATTR_ERROR, e2.getMessage() );
				request.getRequestDispatcher( "/login.jsp" ).forward( request, response );
				return;
			}
		}
		chain.doFilter( request, response );
	}

	public void destroy()
	{
	// no destruction needed
	}

	/**
	 * Validates the credentials for well-formedness
	 */
	protected void validateCredentials( String user, String password, String cmName )
	{
		if ( user == null && password == null && cmName == null )
			throw new IllegalArgumentException( "User must login." );
		if ( user == null || user.trim().equals( "" ) )
			throw new IllegalArgumentException( "User name cannot be blank." );
		if ( password == null )
			throw new NullPointerException( "Password cannot be null." );
		if ( cmName == null || cmName.trim().equals( "" ) )
			throw new IllegalArgumentException( "Switch name cannot be blank." );
	}

	/**
	 * Sets the credentials for the browser session and the Telephony Service session.
	 * @throws Exception 
	 */
	protected void setCredentials( HttpSession session, String user, String password, String cmName ) throws Exception
	{
		if ( log.isLoggable( Level.INFO ) )
			log.info( "user=" + user + " cmName=" + cmName );
		// match credentials with Telephony Service
		TelephonySessionBean tsb = Controller.getTelephonySessionBean( session );
		tsb.setRemoteCredentials( user, password, cmName );
		// store credentisls in the browser session
		session.setAttribute( ATTR_USER, user );
		session.setAttribute( ATTR_PASS, password );
		session.setAttribute( ATTR_SWITCH, cmName );

		// set up some initial user preferences
		try
		{
			setUserPreferences( session );
		}
		catch ( Exception e )
		{
			if ( log.isLoggable( Level.WARNING ) )
				log.log( Level.WARNING, "Could not set user preferences", e );
		}
	}

	/**
	 * Sets some default user preferences if possible 
	 */
	protected void setUserPreferences( HttpSession session ) throws NamingException
	{
		ServletContext application = session.getServletContext();
		UserSessionBean usb = Controller.getUserSessionBean( session );

		String userExt = usb.getUserExtension();
		String userName = (String) session.getAttribute( ATTR_USER );
		String switchName = (String) session.getAttribute( ATTR_SWITCH );
		Integer digitsToDial = (Integer) application.getAttribute( switchName + Controller.ATTR_DIGITSTODIAL );
		if ( log.isLoggable( Level.INFO ) )
			log.info( "userName=" + userName + " userExt=" + userExt + " switchName=" + switchName + " digitsToDial=" + digitsToDial );

		try
		{
			// lookup the user in the LDAP database using the userName as the unique attribute
			LDAPSessionBean lsb = Controller.getLDAPSessionBean( session );
			InetOrgPerson user = lsb.query( userName );
			// get the user's primary telephone number from the record retrieved by the above query
			// look for the primary telephone number attribute
			for ( int i = 0; i < InetOrgPerson.ldapAttributes.length; i++ )
			{
				if ( InetOrgPerson.ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.PRIMARYTELEPHONE )
				{
					// this is the primary telephone number attribute
					// use it's name to get the user's extension from the retrieved record
					userExt = user.getAttribute( InetOrgPerson.ldapAttributes[ i ].getAttributeName() );
					break;
				}
			}
			if ( userExt != null )
			{
				userExt = Controller.validateExtension( userExt );
				userExt = Controller.getLastDigits( userExt, digitsToDial.intValue() );
				// this in-memory setting will get overridden by any cookie value
				usb.setUserExtension( userExt );
			}
		}
		catch ( Exception e )
		{
			if ( log.isLoggable( Level.WARNING ) )
				log.log( Level.WARNING, "Could not set user extension", e );
			usb.setUserExtension( "" );
		}
		// this in-memory setting will get overridden by any cookie value
		usb.setDigitsToDial( digitsToDial.intValue() );
	}
}
