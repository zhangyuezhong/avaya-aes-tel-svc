/*
 * TelephonySessionBean.java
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

import java.net.URL;
import java.rmi.RemoteException;
import com.avaya.common.logging.Level;
import com.avaya.common.logging.Logger;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;
import javax.xml.rpc.ServiceException;

import org.apache.axis.Constants;
import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.message.SOAPEnvelope;
import org.apache.axis.message.SOAPHeaderElement;

import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceService;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceServiceLocator;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceSoapBindingStub;

/* to see a stack trace un-comment this code
import com.avaya.aes.StackTrace;
to see a stack trace un-comment this code */

/**
 * Wraps the Telephony Service web services interface neatly for use in
 * a web application. This session-scoped bean also ties the user's
 * web session to their Telephony Service session.
 */
public class TelephonySessionBean implements HttpSessionBindingListener
{
	Logger log = Logger.getLogger( TelephonySessionBean.class.getName() );

	// bean variable name; must match jsp:useBean
	public static final String BEAN_NAME = "s_bnTelephony";

	public static final String AXIS_SESSION_NAMESPACE = "http://xml.avaya.com/ws/session";

	public static final String AXIS_SESSIONID_HEADERNAME = "sessionID";

	// save a reference for getter access from bean in JSPs 
	protected TelephonyServiceSoapBindingStub telephonyStub = null;

	protected TelephonyServiceService service = null;

	// HTTP session ID
	protected String sessionID;

	// Telephony Service sessionID (not HTTP sessionID)
	protected String remoteSessionID;

	/** public default constructor is required for useBean tag */
	public TelephonySessionBean()
	{
		remoteSessionID = "0";
	}

	/**
	 * A new session has been established due to a login, so create a new TelephonyService session.
	 * @see javax.servlet.http.HttpSessionBindingListener#valueBound(javax.servlet.http.HttpSessionBindingEvent)
	 */
	public void valueBound( HttpSessionBindingEvent bound )
	{
		/* to see a stack trace un-comment this code
		if ( log.isLoggable( Level.INFO ) )
		{
			StackTrace st = new StackTrace( new Throwable() );
			log.log( Level.INFO, "StackTrace\n" + st.toString() );
		}
		to see a stack trace un-comment this code */
		
		HttpSession session = bound.getSession();
		ServletContext application = session.getServletContext();

		sessionID = session.getId();
		
		// get the webservice locator from application-scope servlet initialization
		service = new TelephonyServiceServiceLocator();

		// get URL to TelephonyService       
		URL serviceURL = (URL) application.getAttribute( Controller.ATTR_SERVICEURL );
		try
		{
			// get a handle to the TelephonyService at the serviceURL
			telephonyStub = (TelephonyServiceSoapBindingStub) service.getTelephonyService( serviceURL );
			if ( log.isLoggable( Level.INFO ) )
				log.info( sessionID + " located telephony service at " + serviceURL );
		}
		catch ( ServiceException e )
		{
			log.log( Level.SEVERE, sessionID + " Could not locate TelephonyService at " + serviceURL, e );
		}
	}

	/**
	 * A logout or session timeout has occurred, so clean up their TelephonyService session.
	 * @see javax.servlet.http.HttpSessionBindingListener#valueUnbound(javax.servlet.http.HttpSessionBindingEvent)
	 */
	public void valueUnbound( HttpSessionBindingEvent unbound )
	{
		if ( telephonyStub != null )
		{
			try
			{
				// release the TelephonyService
				telephonyStub.release("");
				
				// reset the telephonyStub so it cannot be used again
				telephonyStub = null;

				if ( log.isLoggable( Level.INFO ) )
					log.info( sessionID + " released telephony service" );
			}
			catch ( RemoteException re )
			{
				// includes InvalidSessionException as subclass
				log.log( Level.WARNING, unbound.getSession().getId() + " Exception releasing TelephonyService session", re );
			}
		}
	}

	/**
	 * Sets credentials in the HTTP header to authenticate with the telephony service.
	 * @param userName telephony service user name
	 * @param password telephony service password
	 * @param switchName telephony service switch (case-sensitive; must have administered ASAI link)
	 * @throws Exception 
	 */
	public void setRemoteCredentials( String userName, String password, String switchName ) throws Exception
	{
		String userAtSwitch = userName + "@" + switchName;
		if ( log.isLoggable( Level.INFO ) )
			log.info( "Setting remote userName to: " + userAtSwitch );
		try
		{
			// this should be a fresh start
			telephonyStub.clearHeaders();

			telephonyStub.setUsername( userAtSwitch );
			telephonyStub.setPassword( password );
	
			// validate credentials and get sessionID explicitly
			setRemoteSessionID( "0" );
				
			// initiate authentication with the TelephonyService (and eventually TSAPI)
			telephonyStub.attach("");
			// store our new sessionID
			setRemoteSessionID( getRemoteSessionID() );
		}
		catch ( Exception e )
		{
			log.log( Level.WARNING, sessionID + " Exception attaching TelephonyService telephonyStub=" + telephonyStub.toString(), e );
			// back to a fresh start
			telephonyStub.clearHeaders();
			telephonyStub.setUsername( null );
			telephonyStub.setPassword( null );
			
			setRemoteSessionID( "0" );
			throw e;
		}		
	}
	
	public String getRemoteUserName()
	{
		try
		{
			return telephonyStub.getUsername();
		}
		catch ( Exception e )
		{
			log.log( Level.WARNING, "Could not get remote username", e );
			return null;
		}
	}
	
	/**
	 * Gets the current Telephony Service sessionID from the last response message.
	 * return "0" string on any error
	 */
	private String getRemoteSessionID()
	{
		try
		{
			Call previousCall = ( (Service) service ).getCall();
			SOAPEnvelope response = previousCall.getResponseMessage().getSOAPEnvelope();
			SOAPHeaderElement header = response.getHeaderByName( AXIS_SESSION_NAMESPACE, AXIS_SESSIONID_HEADERNAME );
			return (String) header.getValueAsType( Constants.XSD_STRING );
		}
		catch ( Exception e )
		{
			log.log( Level.WARNING, sessionID + " could not get remote sessionID", e );
			return "0";
		}
	}

	/**
	 * Sets sessionID in the Telephony Service header
	 */
	private void setRemoteSessionID( String id )
	{
		TelephonyServiceSoapBindingStub stub = (TelephonyServiceSoapBindingStub) telephonyStub;

		// Set SOAP session header
		stub.clearHeaders();
		stub.setHeader( AXIS_SESSION_NAMESPACE, AXIS_SESSIONID_HEADERNAME, id );
		remoteSessionID = id;

		if ( log.isLoggable( Level.INFO ) )
			log.info( sessionID + " set remote sessionID to: " + remoteSessionID );
	}

	public void makeCall( String ext1, String ext2 ) throws RemoteException
	{
		log.info( sessionID + " attempting to call from " + ext1 + " to " + ext2 );
		com.avaya.ws.TelephonyService.Endpoints endPts = new com.avaya.ws.TelephonyService.Endpoints(ext1, ext2);
		telephonyStub.makeCall( endPts );
		setRemoteSessionID( getRemoteSessionID() );
	}

	public void dropCall( String ext1 ) throws RemoteException
	{
		log.info( sessionID + " attempting to drop call on " + ext1 );
		com.avaya.ws.TelephonyService.Extension dropExt = new com.avaya.ws.TelephonyService.Extension( ext1 );
		telephonyStub.disconnectActiveCall( dropExt );
		setRemoteSessionID( getRemoteSessionID() );
	}

	public void answerCall( String ext1 ) throws RemoteException
	{
		log.info( sessionID + " attempting to answer call on " + ext1 );
		com.avaya.ws.TelephonyService.Extension answerExt  = new com.avaya.ws.TelephonyService.Extension( ext1 );
		telephonyStub.answerAlertingCall( answerExt );
		setRemoteSessionID( getRemoteSessionID() );
	}

	public void conferenceCall( String ext1, String ext2 ) throws RemoteException
	{
		log.info( sessionID + " attempting to conference call from " + ext1 + " to " + ext2 );
		com.avaya.ws.TelephonyService.Endpoints endPts = new com.avaya.ws.TelephonyService.Endpoints( ext1, ext2 );
		telephonyStub.singleStepConferenceCall( endPts );
		setRemoteSessionID( getRemoteSessionID() );
	}

	public void transferCall( String ext1, String ext2 ) throws RemoteException
	{
		log.info( sessionID + " attempting to transfer call from " + ext1 + " to " + ext2 );
		com.avaya.ws.TelephonyService.Endpoints endPts = new com.avaya.ws.TelephonyService.Endpoints( ext1, ext2 );
		telephonyStub.singleStepTransferCall( endPts );
		setRemoteSessionID( getRemoteSessionID() );
	}
}
