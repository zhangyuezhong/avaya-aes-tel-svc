/*
 * UserSessionBean.java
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

import java.util.Iterator;
import java.util.TreeSet;
import java.util.Vector;
import com.avaya.common.logging.Level;
import java.util.logging.LogRecord;
import com.avaya.common.logging.Logger;

/**
 * Session-scoped bean to track a user's preferences, session history, and
 * contact list during a session. A dumb bean for the most part.
 */
public class UserSessionBean
{
	Logger log = Logger.getLogger( Controller.class.getName() );

	// bean name must match jsp:useBean
	public static final String BEAN_NAME = "s_bnUser";
	
	protected boolean debugState;
	
	protected String extension;

	protected int digitsToDial;

	protected Vector<LogRecord> history;

	protected TreeSet<String> contacts;

	// jsp:useBean constructor
	public UserSessionBean()
	{
		// default to 0 (dial all)
		extension = "";
		digitsToDial = 0;
		debugState = false;
		history = new Vector<LogRecord>();
		contacts = new TreeSet<String>();
	}

	public void setDebugState( boolean state )
	{
		debugState = state;
	}
	
	public boolean getDebugState()
	{
		return debugState;
	}
	
	public void setUserExtension( String ext )
	{
		extension = ext;
	}

	public String getUserExtension()
	{
		return extension;
	}

	public void setDigitsToDial( int digits )
	{
		digitsToDial = digits;
	}

	public int getDigitsToDial()
	{
		return digitsToDial;
	}

	public void recordHistory( LogRecord msg )
	{
		msg.setMillis( System.currentTimeMillis() );
		history.add( msg );
	}

	public LogRecord[] getHistory()
	{
		LogRecord[] msgs = new LogRecord[ history.size() ];
		history.toArray( msgs );
		return msgs;
	}

	/*
	 * add a contact
	 * don't worry if the contact already exists
	 * the contact list only contains unique IDs
	 * the other information displayed when the contact list
	 * is displayed is queried dynamically after the list of unique IDs is retrieved
	 */
	public boolean addContact( String contactUniqueID )
	{
		if ( contactUniqueID != null && !contactUniqueID.trim().equals( "" ) )
		{
			if ( !contacts.contains( contactUniqueID ) )
				return contacts.add( contactUniqueID );
		}
		else
		{
			if ( log.isLoggable( Level.WARNING ) )
				log.warning( "Could not add contact: either null or empty: " + contactUniqueID );
			return false;
		}
		return true;
	}

	/*
	 * remove a contact
	 * don't worry if the contact does not exist
	 */
	public boolean removeContact( String contactUniqueID )
	{
		if ( contactUniqueID != null && !contactUniqueID.trim().equals( "" ) )
		{
			if ( contacts.contains( contactUniqueID ) )
				return contacts.remove( contactUniqueID );
		}
		else
		{
			if ( log.isLoggable( Level.WARNING ) )
				log.warning( "Could not remove contact: either null or empty: " + contactUniqueID );
			return false;
		}
		return true;
	}

	public String[] getContacts()
	{
		String[] result = new String[ contacts.size() ];
		contacts.toArray( result );
		return result;
	}

	public String getContactList()
	{
		Iterator it = contacts.iterator();
		StringBuffer result = new StringBuffer();
		if ( it.hasNext() )
			result.append( it.next() );
		while ( it.hasNext() )
		{
			result.append( " " );
			result.append( it.next() );
		}
		return result.toString();
	}

	public boolean containsContact( String contact )
	{
		return contacts.contains( contact );
	}

	/*
	 * set the contact list from a list of unique IDs
	 * this method is called prior to adding or removing contacts from the list
	 * i.e. a new contact list (based on the contacts in COOKIE_CONTACTS) 
	 * is generated prior to adding or removing a list of contacts 
	 */
	public void setContactList( String contactList )
	{
		contacts.clear();
		String[] newContacts = contactList.split( " " );
		for ( int i = 0; i < newContacts.length; i++ )
		{
			if ( log.isLoggable( Level.FINE ) )
				log.fine( "newContacts[" + i + "/" + newContacts.length + "]=" + newContacts[ i ] );
			addContact( newContacts[ i ] );
		}
	}
}
