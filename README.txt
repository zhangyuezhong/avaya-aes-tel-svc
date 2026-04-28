Welcome to the Telephony Web Service SDK!  

** Generating Client Stubs with Axis **
This SDK includes client stubs generated with Axis 1.2 wsdl2Java tool using 
the -W option.  If you choose to use Axis to generate stubs on your own be 
sure to use the -W option.



The Telephony Web Service is a high level web service that allows your 
application to perform the following requests:

- makeCall: Creates a 2 party call from the originating party to the destination
party.

- singleStepConferenceCall: Adds the specified destination party to the active
call on the originating party's terminal.

- singleStepTransferCall: Transfers the active call on the originating
party's terminal to the destination party.

- answerAlertingCall: Answers an alerting call on the specified party's
terminal.

- disconnectActiveCall: Disconnects the specified party from the active call
on their terminal.  Any other parties on that call remain connected.

In addition, the following methods are provided for session management:
- attach: Allows the application to start a session.  This is an optional step.
It allows the app to authenticate the user and absorb the time required to
initiate a session in a separate step from a telephony request.  If these
are not concerns, the app can simply set authentication credentials in the
first service request sent.

- release: When the app is done using the Telephony Web Service, it should send
a release request to allow the server to end the session and free up resources.

----------------------- DIRECTORY STRUCTURE -----------------------------------
- telsvcsdk/wsdl: Contains the single most important item: the WSDL file.
Using the web service tools of your choice, you can input the WSDL file and
generate client side stubs for your application.  The name of the WSDL file is
TelephonyService.wsdl.

- telsvcsdk/example/src: Contains the source code for the example applications
described below.

- telsvcsdk/example/lib: Contains the Axis jar files and the generated client
side Axis stubs for the example application described below.

- telsvcsdk/example/ant: Contains the Ant tool, which is used to run the
example application.

- telsvcsdk/example/bin: Contains the shell script / batch file used to run the
example application described below.

----------------------- EXAMPLE APPLICATIONS ----------------------------------
1) Telephony Service Gui Client sample application

This example application is a simple Java GUI based client for the telephony
service.  It allows the user to log in, then perform the basic telephony
operations listed above.  This application uses Jakarta Axis as it's client
side SOAP handling infrastructure.  telsvcsdk/example/lib contains all of the
Axis client side jars, as well as the generated TelephonyService stubs.  If
you would like to use Axis as your client side SOAP infrastructure, you can
feel free to use these jar files for your application.  Alternatively, you
can use the WSDL file and the platform of your choice.

This application requires that Oracle Java 1.7u6 or Openjdk 1.7u6 is installed on your machine. 
The TOMCAT ports (8080, 8443) need to be enabled from AES Management
Console(OAM). (from OAM, go to Security -> Standard Reserved Port and select port 8080,
8443 and apply change)

To run the application, simply type "ant.sh
runTelSvcGuiClient" (Linux) or  "ant.bat runTelSvcGuiClient" (Windows).

The user is first presented with a login screen.  This screen has text boxes
that allow the user to specify the following parameters:

- Service IP: This is the IP address of the server that is hosting the
telephony web service. IPv6 addresses must be enclosed in square brackets,
as in [2001:db8::a00:20ff:fea7:ccea].

- Username: The user's username.  The user should have been administered either
through the User Web Service or through the AE Services OAM web
pages.  They must have been provisioned in the AE Services OAM Web pages to
have permission to control the originating extension entered on the next
screen.

- Password: The user's password.

- Switch Name: This is the name of the Communication Manager as administered
in the AE Services OAM web pages.

There is also a checkbox that allows the user to specify whether they would like
to use SSL to connect securely, or use the unsecure port.

After the user enters this information, they will be authenticated with the 
Telephony Web Service, and a session will be created.  At this point, the user
can enter an originating extension and (in most cases) a destination extension,
then click one of the buttons to initiate a request.  makeCall,
singleStepConferenceCall and singleStepTransferCall all require both an
originating and a destination extension number.  answerAlertingCall and
disconnectActiveCall only use the originating extension number: the destination
extension number is ignored.

2) Telephony Service Web Portal sample application

In this sample application, the user can look up phone numbers from an LDAP
database and then call, transfer, or conference any of the matching database
entries from their phone set. User can also create their own contact list for
accessing frequently used phone numbers. These functions can be done within a
standard web browser.  Detailed steps for building the application within the
Eclipse development environment to create the telephonyPortal.war file and 
running the sample application are found in TelephonyServiceWebPortal.pdf.


------------------- PERMISSIONS / CERTIFICATE GENERATION ----------------------
All operations require that the user has permissions to control the originating
extension number.  These permissions are administered through the AE Services
OAM web pages.

The AE Server comes preconfigured with a certificate that has been signed
by a sample certificate authority.  This certificate is by default the same on
all servers.  Needless to say, this is not an extremely secure configuration!
This is intended to allow SSL to be working by default "out of the box", and is
not intended to be a long term secure configuration.  Much better is to use
the /usr/share/tomcat5/bin/makecert.sh script to generate a new script that is
signed by the sample CA.  This will use unique keys for the SSL handshake, so
the data will be secure, and it will work with the default keystore that is 
distributed with the SDK.  It still doesn't provide a great solution for server
authentication, however, as anybody that has an AE Server can generate a
certificate signed by the sample CA.

2 alternatives exist to get to a truly secure solution:

a) Use the makecert.sh script to generate a new private key / certificate.  Then
use the java keytool command to export a certificate for the avayakey alias.
Transfer this certificate file to your client machine, and use the
replaceKeystore.sh or replaceKeystore.bat script to import this certificate
into the client keystore as a trusted certificate.  Performing these steps will
ensure that the client will trust only that specific AE Server.

b) Use an alternative PKI (Public Key Infrastructure) to sign the certificate
for your AE Server, and use the replaceKeystore.sh or replaceKeystore.bat 
scripts to import a certificate into your client keystores.


-------------------- EXAMPLE CLIENT STUB GENERATION ---------------------------
This section will demonstrate how you can generate client stubs from the WSDL
file.  It shows how to use the Axis toolset to do so.

You'll need to have the following jars in your classpath:
axis.jar
commons-discovery.jar
commons-logging.jar
jaxrpc.jar
saaj.jar
wsdl4j.jar

Then simply execute the following command:
java org.apache.axis.wsdl.WSDL2Java -W TelephonyService.wsdl

There are many options on this command, to see them all execute this command:
java org.apache.axis.wsdl.WSDL2Java /?
