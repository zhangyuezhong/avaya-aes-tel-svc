/*
 * InetOrgPerson.java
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
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import com.avaya.common.logging.Level;
import com.avaya.common.logging.Logger;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import com.avaya.aes.telephonyPortal.Controller;

/*
 * An directory record, based on the inetOrgPerson LDAP directory schema.
 */
public class InetOrgPerson implements Comparable
{
	private static Logger log = Logger.getLogger( InetOrgPerson.class.getName() );

	// blank since that info is specified in the app's LDAP URL
	public static final String PEOPLE_NAME = "";

	// contains all this user's name/value pairs
	public HashMap<String, String> attributes;

	/*
	 * fields is an array of LDAPAttributes.
	 * The ordering of this array will determine the order of the attributes which are
	 * displayed when a list of people are displayed.  This includes 
	 * people who match the search criteria as well as the list of stored
	 * contacts (which is really just a list of stored unique attributes which are then
	 * searched).  The ordering of this array is also used to determine the order
	 * of the attributes which are listed when the "Search Directory" page is displayed.
	 * 
	 *  The first element of this array must be an attribute which is unique
	 *  within the entire LDAP directory.  This element's specialAttribute
	 *  is ignored. 
	 * 
	 *  The sortOrder field in an LDAPAttributes object
	 *  is used to determine the order of the list of people
	 *  that are displayed.  I.e. how the matching list is sorted
	 *  before being displayed.  A value of 0 for this field indicates
	 *  that the particular attribute is not part of the sort order.
	 *  
	 *  The briefAttribute field in an LDAPAttributes object
	 *  is used to determine if this attribute should always be displayed when displaying
	 *  a list of people.  A value of 'true' indicates that the attribute must be displayed.
	 *  A value of 'false' indicates that the attribute will only be displayed if it was part
	 *  of the search criteria. 
	 *  
	 *  The specialAttribute field in an LDAPAttributes object
	 *  is used to determine if this attribute requires special handling
	 *  when a list of people is displayed.  A value of PRIMARYTELEPHONE or ALTERNATETELEPHONE indicates that
	 *  the attribute contains a telephone number and additional call control links
	 *  must be displayed.  A value of EMAIL indicates that 
	 *  the attribute contains an email address and a "mailto:" link
	 *  must be displayed.
	 */
	public static LDAPAttributes[] ldapAttributes = 
	{
		//    				attributeName				headingName				sortOrder	briefAttribute	specialAttribute
		new LDAPAttributes( "uid", 						"UID", 					7, 			true,			LDAPAttributes.SpecialAttribute.NONE ), // this is the attribute which is guaranteed to be unique 
		new LDAPAttributes( "sn", 						"Last Name", 			1, 			true,			LDAPAttributes.SpecialAttribute.LASTNAME ), 
		new LDAPAttributes( "givenName", 				"First Name", 			2, 			true,			LDAPAttributes.SpecialAttribute.FIRSTNAME ), 
		new LDAPAttributes( "telephoneNumber", 			"Phone Number", 		0, 			true,			LDAPAttributes.SpecialAttribute.PRIMARYTELEPHONE ), 
		new LDAPAttributes( "mobileTelephoneNumber", 	"Cell Phone", 			0, 			true,			LDAPAttributes.SpecialAttribute.ALTERNATETELEPHONE ), 
		new LDAPAttributes( "mail", 					"E-mail", 				0, 			true,			LDAPAttributes.SpecialAttribute.EMAIL ), 
		new LDAPAttributes( "streetAddress", 			"Street Address", 		6, 			false,			LDAPAttributes.SpecialAttribute.NONE ), 
		new LDAPAttributes( "localityName", 			"City", 				5, 			true,			LDAPAttributes.SpecialAttribute.LOCATION1 ), 
		new LDAPAttributes( "stateOrProvinceName", 		"State", 				4, 			true,			LDAPAttributes.SpecialAttribute.LOCATION2 ), 
		new LDAPAttributes( "friendlyCountryName", 		"Country", 				3, 			false,			LDAPAttributes.SpecialAttribute.NONE ),
		new LDAPAttributes( "departmentNumber", 		"Department", 			0, 			false,			LDAPAttributes.SpecialAttribute.NONE ),
	};

	// stores attribute names and their associated heading name for each attribute
	// fieldNames will contain all of the attribute names (and their heading name)
	// which can possibly be used to search the LDAP database.
	public static HashMap<String, String> fieldNames; // populated based on the values in the ldapAttributes array.

	// a list of attributes used for 'brief' display
	// this 'brief' display is the minimum set of fields to be displayed
	// the display will also include any fields used in the search which are not
	// in this 'brief' list
	private static ArrayList<String> briefAttributeList; // populated based on the values in the ldapAttributes array.

	public static String[] displayOrder; // populated based on the values in the ldapAttributes array.

	public static String[] sortOrder; // populated based on the values in the ldapAttributes array.

	static
	{
		int briefAttributeCount = 0;
		int sortOrderCount = 0;
		fieldNames = new HashMap<String, String>( ldapAttributes.length );
		displayOrder = new String[ ldapAttributes.length ];
		for ( int i = 0; i < ldapAttributes.length; i++ )
		{
			fieldNames.put( ldapAttributes[ i ].getAttributeName(), ldapAttributes[ i ].getHeadingName() );
			displayOrder[ i ] = ldapAttributes[ i ].getAttributeName();
			if ( ldapAttributes[ i ].getBriefAttribute() )
			{
				briefAttributeCount++;
			}
			if ( ldapAttributes[ i ].getSortOrder() > 0 )
			{
				sortOrderCount++;
			}
		}

		briefAttributeList = new ArrayList<String>( briefAttributeCount );
		for ( int i = 0; i < ldapAttributes.length; i++ )
		{
			if ( ldapAttributes[ i ].getBriefAttribute() )
				briefAttributeList.add( ldapAttributes[ i ].getAttributeName() );
		}

		sortOrder = new String[ sortOrderCount ];
		for ( int i = 0; i < ldapAttributes.length; i++ )
		{
			if ( ldapAttributes[ i ].getSortOrder() > 0 )
				sortOrder[ ldapAttributes[ i ].getSortOrder() - 1 ] = ldapAttributes[ i ].getAttributeName();
		}

		if ( log.isLoggable( Level.FINE ) )
		{
			for ( int i = 0; i < displayOrder.length; i++ )
			{
				log.fine( "displayOrder[" + i + "/" + displayOrder.length + "]=" + displayOrder[ i ] + "=" );
			}
			for ( int i = 0; i < briefAttributeList.size(); i++ )
			{
				log.fine( "briefAttributeList.get(" + i + ")=" + briefAttributeList.get( i ) + "=" );
			}
			for ( int i = 0; i < sortOrder.length; i++ )
			{
				log.fine( "sortOrder[" + i + "/" + sortOrder.length + "]=" + sortOrder[ i ] + "=" );
			}
		}
	}

	/**
	 * Creates a new InetOrgPerson with no attributes set
	 */
	public InetOrgPerson()
	{
		attributes = new HashMap<String, String>( briefAttributeList.size() );
	}

	/**
	 * Creates a new InetOrgPerson with attributes populated from the given LDAP
	 * SearchResult.
	 */
	public static InetOrgPerson fromSearchResult( SearchResult result ) throws NamingException
	{
		InetOrgPerson person = new InetOrgPerson();
		NamingEnumeration attrEnum = result.getAttributes().getAll();
		while ( attrEnum.hasMoreElements() )
		{
			Attribute attr = (Attribute) attrEnum.next();
			person.attributes.put( attr.getID(), (String)attr.get() );
		}
		return person;
	}

	/**
	 * Queries an LDAP directory for people with matching attributes.
	 * an attribute's value will match the entered string for that attribute
	 * if the entered string matches any substring in the attribute's value
	 */
	public NamingEnumeration queryLikePeople( InitialDirContext ctx ) throws NamingException
	{
		// iterate through the attributes set
		Set attrKeys = attributes.keySet();
		int numAttrs = attrKeys.size();

		// construct a search filter
		StringBuffer filter = new StringBuffer();

		// figure out if a prefix 'and' operation is needed
		if ( numAttrs > 1 )
			filter.append( "(&" );

		// add a filter for each attr to the search string
		// when finished the entire filter for N entered attributes will look something like:
		// (&(attrName1=*attrValueEntered1*)(attrName2=*attrValueEntered2*)...(attrNameN=*attrValueEnteredN*))
		Iterator it = attrKeys.iterator();
		while ( it.hasNext() )
		{
			String attrKey = (String) it.next();
			filter.append( "(" ); // start with an open paren
			filter.append( attrKey ); // add the name of an attribute
			filter.append( "=" ); // add the equals sign
			filter.append( "*" ); // add a wildcard
			filter.append( LDAPSessionBean.searchFilterEncode( (String) attributes.get( attrKey ) ) ); // add the attribute value to match
			filter.append( "*" ); // add a wildcard
			filter.append( ")" ); // end with a closed paren
		}

		// close that prefix 'and' operation
		if ( numAttrs > 1 )
			filter.append( ")" );

		// determines what attributes will be in the SearchResults
		SearchControls controls = new SearchControls();
		controls.setReturningAttributes( getDisplayedAttributes( false ) );

		// log it
		if ( log.isLoggable( Level.INFO ) )
		{
			String providerURL = ctx.getEnvironment().get( Context.PROVIDER_URL ).toString();
			log.info( "Searching " + providerURL + " with filter string: " + filter );
		}

		// execute the query, finally
		return ctx.search( PEOPLE_NAME, filter.toString(), controls );
	}

	/**
	 * Determines what fields this person wants to display.
	 */
	public String[] getDisplayedAttributes( boolean displayAll )
	{
		// use a set that does not allow duplicate entries
		LinkedHashSet<String> displayedList = new LinkedHashSet<String>( attributes.size() + briefAttributeList.size() );

		// start with all attributes in their display order
		for ( int i = 0; i < displayOrder.length; i++ )
			displayedList.add( displayOrder[ i ] );
		if ( !displayAll )
		{
			// remove all attributes except those that should stay ;)
			for ( int i = 0; i < displayOrder.length; i++ )
				if ( !attributes.containsKey( displayOrder[ i ] ) && !briefAttributeList.contains( displayOrder[ i ] ) )
					displayedList.remove( displayOrder[ i ] );
		}

		// convert to an array and it's the desired display order
		String displayedArray[] = new String[ displayedList.size() ];
		return (String[]) displayedList.toArray( displayedArray );
	}

	/**
	 * Searches for a specific InetOrgPerson by its unique ID, and returning all
	 * attributes.
	 */
	public static InetOrgPerson getVerbose( InitialDirContext ctx, String uniqueID ) throws NamingException
	{
		String uniqueIDs[] = { uniqueID };
		return getVerbose( ctx, uniqueIDs )[ 0 ];
	}

	/**
	 * Searches for specific LDAP records corresponding to the given
	 * unique IDs.
	 */
	public static InetOrgPerson[] getVerbose( InitialDirContext ctx, String[] uniqueIDs ) throws NamingException
	{
		if ( uniqueIDs == null || uniqueIDs.length == 0 )
			return new InetOrgPerson[ 0 ];

		StringBuffer filter = new StringBuffer();

		// if more than one value, append prefix 'or' operator
		if ( uniqueIDs.length > 1 )
			filter.append( "(|" );

		for ( int i = 0; i < uniqueIDs.length; i++ )
		{
			// get the unique ID attribute name from the first element of the ldapAttributes array
			filter.append( "(" + ldapAttributes[ 0 ].getAttributeName() + "=" );
			filter.append( uniqueIDs[ i ] );
			filter.append( ")" );
		}

		// close prefix 'or' operation
		if ( uniqueIDs.length > 1 )
			filter.append( ")" );

		// determines which attributes are in the SearchResults
		SearchControls controls = new SearchControls();
		controls.setReturningAttributes( displayOrder );

		// log it
		if ( log.isLoggable( Level.INFO ) )
		{
			String providerURL = ctx.getEnvironment().get( Context.PROVIDER_URL ).toString();
			log.info( "Searching " + providerURL + " with filter string: " + filter );
		}

		// execute the query, finally
		NamingEnumeration results = ctx.search( PEOPLE_NAME, filter.toString(), controls );
		return LDAPSessionBean.convert( results );
	}

	/**
	 * Gets an attribute value in its raw form.
	 */
	public String getAttribute( String attrName )
	{
		return (String) attributes.get( attrName );
	}

	/**
	 * Processes an attribute for HTML display
	 */
	public String displayAttribute( String attributeName, boolean checkTheBox )
	{
		if ( attributeName == null || !attributes.containsKey( attributeName ) )
			return "&nbsp;";
		String attrValue = (String) attributes.get( attributeName );
		if ( attrValue.trim().equals( "" ) )
			return "&nbsp;";

		String htmlAttrValue = Controller.htmlEncode( attrValue );
		String urlAttrValue = Controller.urlEncode( attrValue );

		if ( attributeName.equals( ldapAttributes[ 0 ].getAttributeName() ) )
		{
			String checkBox = "type=\"checkbox\"";
			if ( checkTheBox )
				checkBox += " checked=\"ON\"";

			// this attribute is the unique attribute ... add a checkbox
			return "<input " + checkBox + " name=\"" + Controller.PARAM_CONTACTS + "\" value=\"" + attrValue + "\">" + "<a href=\"index.jsp?page=" + Controller.UC_DISPLAYPERSON + "&" + attributeName + "=" + urlAttrValue + "\">" + htmlAttrValue + "</a>";
		}

		String firstName = "";
		String lastName = "";
		String location1 = "";
		String location2 = "";
		String returnValue = attrValue;
		boolean telephoneAttr = false;
			
		for ( int i = 1; i < ldapAttributes.length; i++ )
		{
			// store the values of each of the special attributes for later use
			if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.FIRSTNAME )
			{
				firstName = (String) attributes.get( ldapAttributes[ i ].getAttributeName() );
			}
			else if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.LASTNAME )
			{
				lastName = (String) attributes.get( ldapAttributes[ i ].getAttributeName() );
			}
			else if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.LOCATION1 )
			{
				location1 = (String) attributes.get( ldapAttributes[ i ].getAttributeName() );
			}
			else if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.LOCATION2 )
			{
				location2 = (String) attributes.get( ldapAttributes[ i ].getAttributeName() );
			}
			if ( ! attributeName.equals( ldapAttributes[ i ].getAttributeName() ) )
			{
				// this attribute is not the one we are looking for
				continue;
			}
			if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.EMAIL )
			{
				// this is an email attribute
				returnValue = "<a href=\"mailto:" + htmlAttrValue + "\">" + htmlAttrValue + "</a>";
			}
			else if ( ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.PRIMARYTELEPHONE || ldapAttributes[ i ].getSpecialAttribute() == LDAPAttributes.SpecialAttribute.ALTERNATETELEPHONE )
			{
				// this is a telephone attribute
				telephoneAttr = true;
				if ( log.isLoggable( Level.FINE ) )
				{
					String specialAttribute = ldapAttributes[ i ].getSpecialAttribute().toString();
					log.fine( "i=" + i + " specialAttribute=" + specialAttribute + " attributeName=" + ldapAttributes[ i ].getAttributeName() );
				}
			}
		}
		if ( telephoneAttr )
		{
			if ( log.isLoggable( Level.INFO ) )
			{
				log.fine( "attributeName=" + attributeName + " attrValue=" + attrValue + " is a telephoneAttr" );
			}
			String urlFirstNameValue = "";
			String urlLastNameValue = "";
			String urlLocation1Value = "";
			String urlLocation2Value = "";
			if ( firstName != null && !firstName.equals( "" ) )
			{
				urlFirstNameValue = Controller.urlEncode( firstName );
			}
			if ( lastName != null && !lastName.equals( "" ) )
			{
				urlLastNameValue = Controller.urlEncode( lastName );
			}
			if ( location1 != null && !location1.equals( "" ) )
			{
				urlLocation1Value = Controller.urlEncode( location1 );
			}
			if ( location2 != null && !location2.equals( "" ) )
			{
				urlLocation2Value = Controller.urlEncode( location2 );
			}
			// create the name and location strings which will be part of the URL
			String urlNameLocation = "";
			if ( urlFirstNameValue != null && !urlFirstNameValue.equals( "" ) )
			{
				urlNameLocation += "&" + Controller.PARAM_FIRSTNAME + "=" + urlFirstNameValue;
			}
			if ( urlLastNameValue != null && !urlLastNameValue.equals( "" ) )
			{
				urlNameLocation += "&" + Controller.PARAM_LASTNAME + "=" + urlLastNameValue;
			}
			if ( urlLocation1Value != null && !urlLocation1Value.equals( "" ) )
			{
				urlNameLocation += "&" + Controller.PARAM_LOCATION1 + "=" + urlLocation1Value;
			}
			if ( urlLocation2Value != null && !urlLocation2Value.equals( "" ) )
			{
				urlNameLocation += "&" + Controller.PARAM_LOCATION2 + "=" + urlLocation2Value;
			}
			returnValue = attrValue + "<br>" + "<a href=\"index.jsp?page=" + Controller.UC_MAKECALL + "&" + Controller.PARAM_DESTEXT + "=" + urlAttrValue + urlNameLocation + "\">Call</a> | " + "<a href=\"index.jsp?page=" + Controller.UC_CONFCALL + "&" + Controller.PARAM_DESTEXT + "=" + urlAttrValue + urlNameLocation + "\">Conf</a> | " + "<a href=\"index.jsp?page=" + Controller.UC_TRANSFER + "&" + Controller.PARAM_DESTEXT + "=" + urlAttrValue + urlNameLocation + "\">Xfer</a>";
		}

		return returnValue;
	}

	/**
	 * compare one InetOrgPerson to another for sort purposes
	 */
	public int compareTo( Object anotherInetOrgPerson ) throws ClassCastException
	{
		if ( !( anotherInetOrgPerson instanceof InetOrgPerson ) )
			throw new ClassCastException( "InetOrgPerson expected!" );
		String thisPersonAttrValue; // this person's attribute value
		String thisPersonAttrValueUpper; // this person's attribute value after conversion to uppercase
		String otherPersonAttrValue; // the other person's attribute value
		String otherPersonAttrValueUpper; // the other person's attribute value after conversion to uppercase

		for ( int i = 0; i < sortOrder.length; i++ )
		{
			thisPersonAttrValueUpper = otherPersonAttrValueUpper = ""; // set the upper case strings to empty strings

			thisPersonAttrValue = getAttribute( sortOrder[ i ] );
			if ( thisPersonAttrValue != null )
			{
				// getAttribute returned an actual string ... convert it to uppercase
				thisPersonAttrValueUpper = thisPersonAttrValue.toUpperCase();
			}

			otherPersonAttrValue = ( (InetOrgPerson) anotherInetOrgPerson ).getAttribute( sortOrder[ i ] );
			if ( otherPersonAttrValue != null )
			{
				// getAttribute returned an actual string ... convert it to uppercase
				otherPersonAttrValueUpper = otherPersonAttrValue.toUpperCase();
			}
			if ( log.isLoggable( Level.FINE ) )
			{
				log.fine( "sortOrder[" + i + "/" + sortOrder.length + "]=" + sortOrder[ i ] + "  otherPerson=" + otherPersonAttrValueUpper + "   thisPerson=" + thisPersonAttrValueUpper );
			}
			if ( !( thisPersonAttrValueUpper.equals( otherPersonAttrValueUpper ) ) )
				// the two upper case strings are not the same ... return their compareTo value
				return thisPersonAttrValueUpper.compareTo( otherPersonAttrValueUpper );
		}
		// all of the corresponding sortOrder fields must have been the same
		// between the two people ... so return 0 (which represents an equal comparison)
		return 0;
	}
}
