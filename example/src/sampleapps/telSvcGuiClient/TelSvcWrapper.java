/*
 * TelSvcWrapper.java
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

//******************************************************************************
// Package
//******************************************************************************
package telSvcGuiClient;

//******************************************************************************
// Imports
//******************************************************************************
import java.net.URL;
import java.rmi.RemoteException;

import javax.xml.rpc.ServiceException;

import org.apache.axis.AxisFault;
import org.apache.axis.Constants;
import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.message.SOAPEnvelope;
import org.apache.axis.message.SOAPHeaderElement;

import com.avaya.ws.TelephonyService.Endpoints;
import com.avaya.ws.TelephonyService.Extension;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyService;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceService;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceServiceLocator;
import com.avaya.xml.ws.TelephonyService._2005._04._04.TelephonyServiceSoapBindingStub;


//******************************************************************************
// TelSvcWrapper
//******************************************************************************
/**
 * Simple wrapper class for the Telephony Service that handles interfacing to
 * the AXIS generated classes: setting HTTP and SOAP headers, etc.
 *
 * @author AVAYA, Inc.
 */

@SuppressWarnings("unused")
public class TelSvcWrapper {
    private static TelSvcWrapper telSvcTest;
    
    private TelephonyService port = null;
    private TelephonyServiceService service;
    private TelephonyServiceSoapBindingStub telSvcSoap = null;

    private static final String serviceName =
            "http://xml.avaya.com/ws/TelephonyService/2005/04/04";
    
    private static final String sessionNameSpace =
            "http://xml.avaya.com/ws/session";
    private static final String sessionKey = "sessionID";

    
    //**************************************************************************
    // TelSvcWrapper constructor
    //**************************************************************************
    /**
     * Initializes all the parameters for later use.  Gets a handle to the 
     * service, etc.
     *
     * @param serviceIP The IP address or DNS name of the server hosting the
     *      Telephony Web Service.
     * @param username The username of the user, as administered in the
     *      AE Services OAM
     * @param password The password of the user, as administered in the
     *      AE Services OAM 
     * @param switchName The switch name, as administered in the AE Services
     *      OAM switch connection screen.
     */
    public TelSvcWrapper(String serviceIP, String username, String password,
            String switchName, boolean useSSL) {
        
        URL serviceURL=null;

        // Locate the Telephony Service
        service = new TelephonyServiceServiceLocator();

        try {
            if (useSSL) {
                serviceURL = new URL("https://" + serviceIP +
                        ":8443/axis/services/TelephonyService");
            } else {
                serviceURL = new URL("http://" + serviceIP +
                        ":8080/axis/services/TelephonyService");
            }
        } catch(Exception e) {
            System.out.println("Error accessing URL");
        }

        // Get a handle to the specific stub instance.  Cast it to be able to 
        // do SOAP operations as well as invoke the service requests.
        if(serviceURL==null)
        {
            try {
                port = service.getTelephonyService();
                telSvcSoap = (TelephonyServiceSoapBindingStub)port;
                System.out.println("Service URL is NULL");
            } catch(Exception e) { 
                System.out.println("Error binding to Telephony Service");
                e.printStackTrace();
                return;
            }
        }
        else {
            try {
                port = service.getTelephonyService(serviceURL);
                telSvcSoap = (TelephonyServiceSoapBindingStub)port;
            } catch(Exception e)
            {
                System.out.println("Error binding to Telephony Service");
                e.printStackTrace();
                return;
            }
        }
        
        // Set the HTTP header with the username, password, and switch name.
        // This one call will cause these values to be sent in the HTTP header
        // of all subsequent requests.
        try {
            setHTTPHeader(username, password, switchName);
        } catch (Exception e) {
            System.out.println("Received exception when setting header " + e);
            e.printStackTrace();
        }
        
        // set initial soap header
        telSvcSoap = (TelephonyServiceSoapBindingStub)port;
        telSvcSoap.setHeader(sessionNameSpace, sessionKey, "0");
    }
    
    //**************************************************************************
    // attach
    //**************************************************************************
    /**
     * Send an attach request.  This is used to initiate the session.  It's an
     * optional step, but if you don't do it the first actual request will take
     * longer, and you won't be able to authenticate the user until they
     * actually invoke an operation.
     */
    public void attach() throws Exception {
        // The argument to attach is not used so send null.  We had to put a dummy
        // argument in the wsdl or .NET client stub generation would exclude the 
        // SOAP body entirely resulting in an invalid SOAP message.
        port.attach(null);

        // Set the session ID for the next request.
        setSessionID();
    }

    //**************************************************************************
    // release
    //**************************************************************************
    /**
     * Release all of the resources on the server and invalidate the session.
     */
    public void release() throws Exception {
        // The argument to release is not used so send null.  We had to put a dummy
        // argument in the wsdl or .NET client stub generation would exclude the 
        // SOAP body entirely resulting in an invalid SOAP message.
        port.release(null);
    }

    //**************************************************************************
    // makeCall
    //**************************************************************************
    /**
     * Make a call from ext1 to ext2.
     * 
     * @param ext1 The calling party.
     * @param ext2 The called party.
     */
    public void makeCall(String ext1, String ext2) {
        System.out.println("Starting to make a call");
        
        try {
            Endpoints ep = new Endpoints();
            ep.setOriginatingExtension(ext1);
            ep.setDestinationNumber(ext2);
            port.makeCall(ep);
        } catch(Exception e){ 
            System.out.println("Error invoking makecall to the Telephony Web service " + e);
            e.printStackTrace();
            return;
        }
        
        // Set the session ID for the next request.
        setSessionID();
    }

    //**************************************************************************
    // disconnectCall
    //**************************************************************************
    /**
     * Disconnect ext1 from the active call on their terminal.
     *
     * @param ext1 The terminal to disconnect from its active call.
     */
    public void disconnectCall(String ext1) {
        System.out.println("Disconnecting call");
        
        try {
            Extension ex = new Extension();
            ex.setExtension(ext1);
            port.disconnectActiveCall(ex);
        } catch(Exception e){ 
            System.out.println("Error invoking disconnect to the Telephony Web service " + e);
            e.printStackTrace();
            return;
        }
        
        // Set the session ID for the next request.
        setSessionID();
    }

    //**************************************************************************
    // answerCall
    //**************************************************************************
    /**
     * Answer the alerting call on ext1.
     *
     * @param ext1 The terminal that has an alerting call to be answered.
     */
    public void answerCall(String ext1) {
        System.out.println("Answering call");
        
        try {
            Extension ex = new Extension();
            ex.setExtension(ext1);
            port.answerAlertingCall(ex);
        } catch(Exception e){ 
            System.out.println("Error invoking answer to the Telephony Web service " + e);
            e.printStackTrace();
            return;
        }
        
        // Set the session ID for the next request.
        setSessionID();
    }

    //**************************************************************************
    // conferenceCall
    //**************************************************************************
    /**
     * Add ext2 to the active call on ext1.
     *
     * @param ext1 The terminal with an active call to which to add the desired
     *      party.
     * @param ext2 The party to be added to the active call on ext1.
     */
    public void conferenceCall(String ext1, String ext2) {
        System.out.println("Conferencing call");
        
        try {
            Endpoints ep = new Endpoints();
            ep.setOriginatingExtension(ext1);
            ep.setDestinationNumber(ext2);
            port.singleStepConferenceCall(ep);
        } catch(Exception e){ 
            System.out.println("Error invoking conference to the Telephony Web service " + e);
            e.printStackTrace();
            return;
        }
        
        // Set the session ID for the next request.
        setSessionID();
    }

    //**************************************************************************
    // transferCall
    //**************************************************************************
    /**
     * Transfer the active call on ext1 to ext2.
     *
     * @param ext1 The terminal with an active call to be transferred.
     * @param ext2 The party to which to transfer the active call on ext1.
     */
    public void transferCall(String ext1, String ext2) {
        System.out.println("Transfering call");
        
        try {
            Endpoints ep = new Endpoints();
            ep.setOriginatingExtension(ext1);
            ep.setDestinationNumber(ext2);
            port.singleStepTransferCall(ep);
        } catch(Exception e){ 
            System.out.println("Error invoking transfer to the Telephony Web service " + e);
            e.printStackTrace();
            return;
        }
        
        // Set the session ID for the next request.
        setSessionID();
    }

    //*************************************************************************
    //* getSessionID() - used to get the sessionID from the SOAP header
    //*************************************************************************
    /**
     * Gets the current sessionID from the last response message.
     */
    private String getSessionID() {
        String sessionID = "0";

        Call lastCall = null;
        SOAPEnvelope returnEnv;
        SOAPHeaderElement hdr;
        try {
            lastCall = ((Service)service).getCall();
        } catch (ServiceException e) {
            System.out.println("Error getting call object" + e);
        }
        
        if (lastCall != null) {
            try {
                returnEnv = lastCall.getResponseMessage().getSOAPEnvelope();
                hdr = returnEnv.getHeaderByName(sessionNameSpace, sessionKey);
                sessionID = (String)hdr.getValueAsType(Constants.XSD_STRING);
            } catch (AxisFault e) {
                System.out.println("Could not get session header" + e);
            } catch (Exception e) {
                System.out.println("Could not get session header" + e);
            }
        }
        
        return sessionID;
    }

    //*************************************************************************
    //* setHeader() - Sets the session ID.
    //*************************************************************************
    /**
     * Set the sessionID in the header for the next request.  This should be
     * done after every operation, as the session may have timed out between
     * requests, resulting in a new session ID.
     */
    private void setSessionID() {
        
        // SOAPHeaderElement is implemented in Vector in Axis, and
        // the TelephonyServer expects only one sessionID header element, 
        // so clear it before adding new one.
        // AES-786
        telSvcSoap.clearHeaders();
        
        String sessionID = getSessionID();

        // Set session ID in SOAP header
        telSvcSoap.setHeader(sessionNameSpace, sessionKey, sessionID);

        System.out.println("setHeader(): sessionID="+sessionID);
    }
    
    //*************************************************************************
    //* setHTTPHeader() - used to set various SOAP header fields
    //*************************************************************************
    /**
     * Sets the username and password fields in the HTTP header.
     */
    private void setHTTPHeader(String userName, String password,
            String switchName)
                      throws Exception, ServiceException, RemoteException{
        
        telSvcSoap.clearHeaders();

        // Set credentials in the HTTP header
        String userAtSwitch = userName+"@"+switchName;
        telSvcSoap.setUsername(userAtSwitch);
        telSvcSoap.setPassword(password);

        System.out.println("setHTTPHeader:  username="+userAtSwitch+
                " password=*****");
    }    
}
