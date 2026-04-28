/*
 * LDAPSessionBean.java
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

package com.avaya.aes.telephonyPortal.ldap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.StringTokenizer;
import com.avaya.common.logging.Level;
import com.avaya.common.logging.Logger;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchResult;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;

import com.avaya.aes.telephonyPortal.Controller;

/**
 * Encapsulates LDAP connection & querying within a user's session.
 */
public class LDAPSessionBean implements HttpSessionBindingListener
{
	Logger log = Logger.getLogger( LDAPSessionBean.class.getName() );

	// bean name; must match jsp:useBean
	public static final String BEAN_NAME = "s_bnLDAP";

	// not recommended to access the Context concurrently, so each user has their own
	protected InitialDirContext ctx;

	protected InitialDirContext altCtx;

	// URLs to LDAP service providers
	protected String providerURL;

	protected String altProviderURL;

	/** jsp:useBean requires a default constructor */
	public LDAPSessionBean()
	{
		ctx = altCtx = null;
		providerURL = altProviderURL = null;
	}

	/**
	 * A new user session has begun, get an LDAP link for 'em
	 * @see javax.servlet.http.HttpSessionBindingListener#valueBound(javax.servlet.http.HttpSessionBindingEvent)
	 */
	public void valueBound( HttpSessionBindingEvent bound )
	{
		HttpSession session = bound.getSession();
		ServletContext application = session.getServletContext();

		providerURL = (String) application.getAttribute( Controller.ATTR_DIRECTORYURL );
		altProviderURL = (String) application.getAttribute( Controller.ATTR_ALTDIRECTORYURL );

		log.info( "choosing LDAP provider" );
		chooseProvider();
		InitialDirContext chosenCtx = getContext();
		try
		{
			Hashtable ctxEnv = chosenCtx.getEnvironment();
			log.info( "LDAP provider " + ctxEnv.get( Context.PROVIDER_URL ) + " has been chosen" );
		}
		catch ( NamingException e )
		{
			log.log( Level.SEVERE, "Could not get the LDAP Environment", e );
		}
	}

	/**
	 * A user session has ended, drop resources
	 * @see javax.servlet.http.HttpSessionBindingListener#valueUnbound(javax.servlet.http.HttpSessionBindingEvent)
	 */
	public void valueUnbound( HttpSessionBindingEvent unbound )
	{
		try
		{
			InitialDirContext contexts[] = { ctx, altCtx };
			for ( int i = 0; i < contexts.length; i++ )
				if ( contexts[ i ] != null )
					contexts[ i ].close();
		}
		catch ( Exception e )
		{
			// ignore, not worth recovering from
		}

		// drop references
		ctx = altCtx = null;
		providerURL = altProviderURL = null;
	}

	/**
	 * Selects an LDAP provider between primary and alternate.
	 */
	protected void chooseProvider()
	{
		// no contexts yet-- create one
		if ( ctx == null && altCtx == null )
		{
			try
			{
				toggleContext();
			}
			catch ( NamingException e )
			{
				log.log( Level.WARNING, "Could not initialize LDAP Context using primary LDAP provider URL: " + providerURL, e );

				// use alternate
				try
				{
					toggleContext();
				}
				catch ( NamingException e2 )
				{
					log.log( Level.SEVERE, "Could not initialize LDAP Context using alternate LDAP provider URL: " + providerURL, e2 );
					altCtx = null;
				}
			}
		}
	}

	/**
	 * Returns whichever context is non-null: primary or alternate
	 */
	protected InitialDirContext getContext()
	{
		return ( ctx == null ) ? altCtx : ctx;
	}

	/**
	 * Attempts to toggle between the current LDAP Provider and the alternate provider.
	 */
	protected void toggleContext() throws NamingException
	{
		if ( ctx == null )
		{
			altCtx = null;
			ctx = createContext( providerURL );
		}
		else
		{
			ctx = null;
			altCtx = createContext( altProviderURL );
		}
	}

	/** Sets up an InitialDirContext for the specified LDAP Provider URL. */
	protected InitialDirContext createContext( String providerURL ) throws NamingException
	{
		Hashtable<String, String> ctxEnv = new Hashtable<String,String>( 2 );
		ctxEnv.put( Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory" );
		ctxEnv.put( Context.PROVIDER_URL, providerURL );
		return new InitialDirContext( ctxEnv );
	}

	/**
	 * Encodes a user input string for use in an LDAP search filter. See RFC 2254.
	 */
	public static String searchFilterEncode( String input )
	{
		if ( input == null )
			return null;
		StringBuffer output = new StringBuffer( input.length() );
		StringTokenizer strTok = new StringTokenizer( input, "\0()*\\", true );

		while ( strTok.hasMoreTokens() )
		{
			String token = strTok.nextToken();
			switch ( token.charAt( 0 ) )
			{
			case '\0':
				output.append( "\\00" );
				break;
			case '(':
				output.append( "\\28" );
				break;
			case ')':
				output.append( "\\29" );
				break;
			case '\\':
				output.append( "\\5c" );
				break;
			case '*':
				output.append( "\\2a" );
				break;
			default:
				output.append( token );
				break;
			}
		}

		return output.toString();
	}

	/**
	 * Queries for records matching the given queryPerson's attributes (substring)
	 */
	public InetOrgPerson[] query( InetOrgPerson queryPerson ) throws NamingException
	{
		NamingEnumeration results = null;
		try
		{
			results = queryPerson.queryLikePeople( getContext() );
		}
		catch ( NamingException e )
		{
			log.log( Level.WARNING, "Could not query 1st LDAP directory", e );

			try
			{
				toggleContext();
				results = queryPerson.queryLikePeople( getContext() );
			}
			catch ( NamingException e2 )
			{
				log.log( Level.SEVERE, "Could not query 2nd LDAP directory", e2 );
				throw e2;
			}
		}

		return convert( results );
	}

	/**
	 * Gets a record by its unique ID
	 */
	public InetOrgPerson query( String uniqueID ) throws NamingException
	{
		String uniqueIDs[] = { uniqueID };
		return query( uniqueIDs )[ 0 ];
	}

	/**
	 * Gets many records by unique ID
	 */
	public InetOrgPerson[] query( String uniqueIDs[] ) throws NamingException
	{
		try
		{
			return InetOrgPerson.getVerbose( getContext(), uniqueIDs );
		}
		catch ( NamingException e )
		{
			log.log( Level.WARNING, "Could not query 1st LDAP directory", e );

			try
			{
				toggleContext();
				return InetOrgPerson.getVerbose( getContext(), uniqueIDs );
			}
			catch ( NamingException e2 )
			{
				log.log( Level.SEVERE, "Could not query 2nd LDAP directory", e2 );
				throw e2;
			}
		}
	}

	/**
	 * Converts a query result from LDAP terms to InetOrgPerson[]
	 */
	public static InetOrgPerson[] convert( NamingEnumeration results ) throws NamingException
	{
		ArrayList<InetOrgPerson> resultArrayList = new ArrayList<InetOrgPerson>();
		while ( results.hasMoreElements() )
		{
			SearchResult sr = (SearchResult) results.nextElement();
			resultArrayList.add( InetOrgPerson.fromSearchResult( sr ) );
		}
		InetOrgPerson finalResults[] = new InetOrgPerson[ resultArrayList.size() ];
		resultArrayList.toArray( finalResults );

		// finalResults now contains all of the matching results
		// however it still needs to be sorted into an order where
		// the user can easily find someone ... 
		// so we will sort these results before returning 
		Arrays.sort( finalResults );
		return finalResults;
	}
}
