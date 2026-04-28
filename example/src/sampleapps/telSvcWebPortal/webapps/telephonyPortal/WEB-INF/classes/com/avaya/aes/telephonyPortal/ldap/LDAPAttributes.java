/*
 * LDAPAttributes.java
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

public class LDAPAttributes
{
	public enum SpecialAttribute { NONE, PRIMARYTELEPHONE, ALTERNATETELEPHONE, EMAIL, FIRSTNAME, LASTNAME, LOCATION1, LOCATION2 }

	private String attributeName;

	private String headingName;

	private int sortOrder;

	private boolean briefAttribute;
	
	private SpecialAttribute specialAttribute;
	
	public LDAPAttributes( String aN, String hN, int sO, boolean bA, SpecialAttribute sA )
	{
		attributeName = aN;
		headingName = hN;
		sortOrder = sO;
		briefAttribute = bA;
		specialAttribute = sA;
	};
	
	public String getAttributeName()
	{
		return attributeName;
	}

	public String getHeadingName()
	{
		return headingName;
	}

	public int getSortOrder()
	{
		return sortOrder;
	}
	
	public boolean getBriefAttribute()
	{
		return briefAttribute;
	}
	
	public SpecialAttribute getSpecialAttribute()
	{
		return specialAttribute;
	}
}
