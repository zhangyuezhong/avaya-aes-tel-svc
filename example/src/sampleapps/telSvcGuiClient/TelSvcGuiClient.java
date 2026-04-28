/*
 * TelSvcGuiClient.java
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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.avaya.api.basictelephony.InvalidCredentialsException;
import com.avaya.api.basictelephony.SwitchNotReachableException;

//******************************************************************************
// Imports
//******************************************************************************

//******************************************************************************
// TelSvcGuiClient
//******************************************************************************
/**
 * Contains the GUI for the simple telephony web service client.
 *
 * @author AVAYA, Inc.
 */

@SuppressWarnings({"serial", "unused"})
public class TelSvcGuiClient extends JFrame {
    private TelSvcWrapper telSvc = null;
    private ActionListener actionListener = new MyActionListener();
    
    private static final Color BUTTON_BKGD_COLOR = new Color(80, 90, 170);
    private JTextField jText1; // Text field to display and receive number to dial.
    private JTextField jText2; // Text field to display and receive number to dial.
    
    private static final String MAKE_CALL = "Place Call";
    private static final String CONFERENCE_CALL = "Conference Party";
    private static final String TRANSFER_CALL = "Transfer Call";
    private static final String DISCONNECT_CALL = "Disconnect Call";
    private static final String ANSWER_CALL = "Answer Call";

    /**
     * Creates the main TelSvcGuiClient window, and makes it invisible.
     */
    public TelSvcGuiClient()
    {
        super("Telephony Service GUI");

        // obtain the ContentPane and set BorderLayout.
        Container contentpane = getContentPane();
        contentpane.setLayout(new BorderLayout(5, 5));
        contentpane.setBackground(Color.lightGray);

        // Create a panel and add various buttons to it. Actions generated
        // by these buttons are sent to actionListener.
        JPanel jPanel1 = new JPanel();
        JLabel jLabel0 =
            new JLabel(
                "Enter your phone number and the destination number then press"
                    + " a button",
                JLabel.CENTER);
        jLabel0.setForeground(BUTTON_BKGD_COLOR);
        jLabel0.setFont(new Font(jLabel0.getFont().getName(), Font.BOLD, 12));

        jPanel1.setBackground(Color.lightGray);
        jPanel1.setLayout(new GridLayout(2, 2, 5, 5));
        jPanel1.setBorder(new EmptyBorder(5, 100, 5, 100));
        
        JLabel jLabel1 = new JLabel("Originating Extension:");
        JLabel jLabel2 = new JLabel("Destination Extension:");
        jText1 = new JTextField(17);
        jText2 = new JTextField(17);

        jPanel1.add(jLabel1);
        jPanel1.add(jText1);
        jPanel1.add(jLabel2);
        jPanel1.add(jText2);
        
        JPanel jPanel2 = new JPanel();
        jPanel2.setBackground(Color.lightGray);
        jPanel2.setLayout(new FlowLayout());

        JButton jButton = new JButton(MAKE_CALL);
        jButton.setActionCommand(MAKE_CALL);
        jButton.addActionListener(actionListener);
        jButton.setBackground(BUTTON_BKGD_COLOR);
        jButton.setForeground(Color.WHITE);
        jPanel2.add(jButton);

        jButton = new JButton(CONFERENCE_CALL);
        jButton.setActionCommand(CONFERENCE_CALL);
        jButton.addActionListener(actionListener);
        jButton.setBackground(BUTTON_BKGD_COLOR);
        jButton.setForeground(Color.WHITE);
        jPanel2.add(jButton);

        jButton = new JButton(TRANSFER_CALL);
        jButton.setActionCommand(TRANSFER_CALL);
        jButton.addActionListener(actionListener);
        jButton.setBackground(BUTTON_BKGD_COLOR);
        jButton.setForeground(Color.WHITE);
        jPanel2.add(jButton);

        jButton = new JButton(DISCONNECT_CALL);
        jButton.setActionCommand(DISCONNECT_CALL);
        jButton.addActionListener(actionListener);
        jButton.setBackground(BUTTON_BKGD_COLOR);
        jButton.setForeground(Color.WHITE);
        jPanel2.add(jButton);

        jButton = new JButton(ANSWER_CALL);
        jButton.setActionCommand(ANSWER_CALL);
        jButton.addActionListener(actionListener);
        jButton.setBackground(BUTTON_BKGD_COLOR);
        jButton.setForeground(Color.WHITE);
        jPanel2.add(jButton);

        contentpane.add(jLabel0, BorderLayout.NORTH);
        contentpane.add(jPanel1, BorderLayout.CENTER);
        contentpane.add(jPanel2, BorderLayout.SOUTH);
        
        // set size of content pane and display it.
        setSize(650, 150);

        setDefaultLookAndFeelDecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        InitWindow initWindow = new InitWindow();

        addWindowListener(new MyWindowListener());
    }
    
    //**************************************************************************
    // main
    //**************************************************************************
    /**
     * Creates a new TelSvcGui client object.
     */
    public static void main(String args[]) {
        TelSvcGuiClient gui = new TelSvcGuiClient();
    }
    
    //**************************************************************************
    // initTelSvc
    //**************************************************************************
    /**
     * Takes the information entered on the init screen and creates a session
     * with the Telephony Web Service.  Displays error messages if session
     * establishment failed for some reason (e.g. authentication failure).  If
     * the session creation is successful, the window is made visible.
     *
     * @param serviceIP The IP address or DNS name of the server hosting the
     *      Telephony Web Service.
     * @param username The username of the user, as administered in the
     *      AE Services OAM
     * @param password The password of the user, as administered in the
     *      AE Services OAM 
     * @param switchName The switch name, as administered in the AE Services
     *      OAM switch connection screen.
     * @return true if the session was successfully created, false otherwise.
     */
    public boolean initTelSvc(String serviceIP, String username,
            String password, String switchName, boolean useSSL) {
        
        telSvc = new TelSvcWrapper(serviceIP, username, password, switchName,
                useSSL);
        try {
            telSvc.attach();
        } catch (InvalidCredentialsException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "The username or password was incorrect, please try again.",
                    "Invalid Credentials",
                    JOptionPane.ERROR_MESSAGE);            
            System.out.println("Invalid credentials!");
            return false;
        } catch (SwitchNotReachableException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "The specified switch is not reachable, please try again.",
                    "Switch Not Reachable",
                    JOptionPane.ERROR_MESSAGE);            
            System.out.println("Invalid switch!");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Unknown error " + e.getMessage(),
                    "Unknown Error",
                    JOptionPane.ERROR_MESSAGE);            
            e.printStackTrace();
            return false;
        }
        setVisible(true);
        return true;
    }
    
    //**************************************************************************
    // cleanup
    //**************************************************************************
    /**
     * Called when the user shuts down the main window.  Frees up all resources
     * on the server.
     */
    private void cleanup() {
        try {
            System.out.println("Releasing resources.");
            telSvc.release();
        } catch (Exception e) {
            System.out.println("Exception caught on release");
        }
    }

    //**************************************************************************
    // MyActionListener
    //**************************************************************************
    /**
     * Listens for GUI actions and performs the desired telephony operation.
     *
     * @author AVAYA, Inc.
     */
    private class MyActionListener implements ActionListener
    {
        /**
         * Actions generated by GUI are received here and corresponding actions
         * are taken.
         */
        public void actionPerformed(ActionEvent ae)
        {
            // determine which button is pressed by the user and take
            // appropriate action
            String buttonPressed = ae.getActionCommand();
            String origExt = jText1.getText().trim();
            String destExt = jText2.getText().trim();

            if (buttonPressed == null)
            {
                return;
            }
            else if (buttonPressed.equals(MAKE_CALL))
            {
                if (bothNumbersValid(origExt, destExt)) {
                    telSvc.makeCall(origExt, destExt);
                }
            }
            else if (buttonPressed.equals(CONFERENCE_CALL))
            {
                if (bothNumbersValid(origExt, destExt)) {
                    telSvc.conferenceCall(origExt, destExt);
                }
            }
            else if (buttonPressed.equals(TRANSFER_CALL))
            {
                if (bothNumbersValid(origExt, destExt)) {
                    telSvc.transferCall(origExt, destExt);
                }
            }
            else if (buttonPressed.equals(DISCONNECT_CALL))
            {
                if (origExtValid(origExt)) {
                    telSvc.disconnectCall(origExt);
                }
            }
            else if (buttonPressed.equals(ANSWER_CALL))
            {
                if (origExtValid(origExt)) {
                    telSvc.answerCall(origExt);
                }
            }
        }
        
        //**********************************************************************
        // origExtValid
        //**********************************************************************
        /**
         * Validates that both the originating and destination extension have
         * been entered.  This method is called for operations that need both an
         * originating and destination extension.  An error window is displayed
         * if there is no valid data in either field.
         *
         * @param origExt String containing the originating extension.
         * @param destExt String containing the destination extension.
         * @return true if both extensions were valid, false otherwise.
         */
        private boolean bothNumbersValid(String origExt, String destExt) {
            if ((origExt == null) || (origExt.length() == 0)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Please enter your phone number",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if ((destExt == null) || (destExt.length() == 0)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Please enter a valid destination number",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
            return true;
        }

        //**********************************************************************
        // origExtValid
        //**********************************************************************
        /**
         * Validates that the originating extension has been entered.  This
         * method is called for operations that only need an originating
         * extension.  An error window is displayed if there is no valid data.
         *
         * @param origExt String containing the originating extension.
         * @return true if the extension was valid, false otherwise.
         */
        private boolean origExtValid(String origExt) {
            if ((origExt == null) || (origExt.length() == 0)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Please enter your phone number",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
            return true;
        }
    }

    //**************************************************************************
    // InitWindow
    //**************************************************************************
    /**
     * This window is used to enter initialization information.  The IP address
     * of the AE Server, the username and password as well as the name of the
     * switch are all entered here.  The window disposes of itself after valid
     * authentication information has been entered.
     *
     * @author AVAYA, Inc.
     */
    private class InitWindow extends JFrame implements ActionListener
    {
        private static final String START_BUTTON = "Start";
        private JTextField jText1;
        private JTextField jText2;
        private JPasswordField jPass;
        private JTextField jText3;
        private JCheckBox jCheck;
        
        /**
         * This is the constructor to get action listener which will listen to
         * events generated by this GUI.
         */
        public InitWindow()
        {
            super("Telephony Service GUI Init Window");

            // obtain the ContentPane and set BorderLayout.
            Container contentpane = getContentPane();
            contentpane.setLayout(new BorderLayout(5, 5));
            contentpane.setBackground(Color.lightGray);

            // Create a panel and add various buttons to it. Actions generated
            // by these buttons are sent to actionListener.
            JPanel jPanel = new JPanel();
            JLabel jLabel0 =
                new JLabel(
                    "Enter the initialization information for the app, then "
                        + " press start.",
                    JLabel.CENTER);
            jLabel0.setForeground(BUTTON_BKGD_COLOR);
            jLabel0.setFont(
                    new Font(jLabel0.getFont().getName(), Font.BOLD, 12));

            jPanel.setBackground(Color.lightGray);
            jPanel.setLayout(new GridLayout(5, 2, 5, 5));
            jPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
            
            JLabel jLabel1 = new JLabel("Service IP:");
            jText1 = new JTextField(17);
            JLabel jLabel2 = new JLabel("Username:");
            jText2 = new JTextField(17);
            JLabel jLabel3 = new JLabel("Password:");
            jPass = new JPasswordField(17);
            JLabel jLabel4 = new JLabel("Switch Name:");
            jText3 = new JTextField(17);
            JLabel jLabel5 = new JLabel("Use SSL?");
            jCheck = new JCheckBox();

            jPanel.add(jLabel1);
            jPanel.add(jText1);
            jPanel.add(jLabel2);
            jPanel.add(jText2);
            jPanel.add(jLabel3);
            jPanel.add(jPass);
            jPanel.add(jLabel4);
            jPanel.add(jText3);
            jPanel.add(jLabel5);
            jPanel.add(jCheck);
            
            jPanel.setBackground(Color.lightGray);

            JButton jb = new JButton(START_BUTTON);
            jb.setActionCommand(START_BUTTON);
            jb.addActionListener(this);
            jb.setBackground(BUTTON_BKGD_COLOR);
            jb.setForeground(Color.WHITE);

            contentpane.add(jLabel0, BorderLayout.NORTH);
            contentpane.add(jPanel, BorderLayout.CENTER);
            contentpane.add(jb, BorderLayout.SOUTH);
            
            // set size of content pane and display it.
            setSize(400, 230);

            JFrame.setDefaultLookAndFeelDecorated(true);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setVisible(true);
        }
        
        /**
         * Actions generated by GUI are received here and corresponding actions
         * are taken.
         */
        public void actionPerformed(ActionEvent ae)
        {
            // determine which button is pressed by the user and take
            // appropriate action
            String buttonPressed = ae.getActionCommand();
            String serviceIP = jText1.getText().trim();
            String username = jText2.getText().trim();
            String password = new String(jPass.getPassword()).trim();
            String switchName = jText3.getText().trim();
            boolean useSSL = jCheck.isSelected();

            if (buttonPressed == null)
            {
                return;
            }
            else if (buttonPressed.equals(START_BUTTON))
            {
                // initTelSvc returns true if the login was successful, false
                // otherwise.  If the login was successful, dipsose of this
                // init window since the main window is now visible.
                if (initTelSvc(serviceIP, username, password, switchName,
                        useSSL)) {
                    this.dispose();
                }
            }
        }
    }

    /**
     * This is a very simple class that is used to do cleanup when the app is
     * terminated. The resources would get freed eventually without doing a 
     * release, but not until the session times out (default 24 hours).
     * The only event we care about is the windowClosing event.
     */
    private class MyWindowListener implements WindowListener
    {
        //**********************************************************************
        // windowClosing
        //**********************************************************************
        /**
         * Call the cleanup method to release our resources on the server
         * 
         * @see java.awt.event.WindowListener#windowClosing(java.awt.event.WindowEvent)
         */
        public void windowClosing(WindowEvent e) {
            cleanup();
        }

        public void windowActivated(WindowEvent e) {
        }
        public void windowClosed(WindowEvent e) {
        }
        public void windowDeactivated(WindowEvent e) {
        }
        public void windowDeiconified(WindowEvent e) {
        }
        public void windowIconified(WindowEvent e) {
        }
        public void windowOpened(WindowEvent e) {
        }
    }
}
