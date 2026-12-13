/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.DeliveryCarrierEnterprise.DeliveryRiderRole;

import Business.DeliveryCarrier.DeliveryRiderProfile;
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.Organization.LastMileDeliveryOrganization;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.LastMileDeliveryRequest;
import Business.WorkQueue.WorkRequest;
import MapRouter.MapRouter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import ui.DeliveryCarrierEnterprise.RouteTrackerPanel;

/**
 *
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 */
public class DeliveryRiderWorkAreaJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private UserAccount account;
    private Organization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    private JTable tblMyDeliveries;
    private JTextField txtDeliveryNotes;
    private JButton btnOutForDelivery;
    private JButton btnUploadPhoto;
    private JLabel imgDeliveryPhoto;
    private final JFileChooser fileChooser = new JFileChooser();
    private JButton btnDelivered;
    private JButton btnRefresh;

    private RouteTrackerPanel routeTrackerPanel;
    private JLabel lblPerformanceStats;

    private JTabbedPane tabbedPane;
    private JTable tblAvailableDeliveries;
    private JButton btnSelfAssign;
    private JLabel lblStandingNotice;

    public DeliveryRiderWorkAreaJPanel(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {

        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;

        FileFilter jpegFilter = new FileNameExtensionFilter("JPEG file", "jpg", "jpeg");
        FileFilter pngFilter = new FileNameExtensionFilter("PNG file", "png");
        fileChooser.addChoosableFileFilter(jpegFilter);
        fileChooser.addChoosableFileFilter(pngFilter);
        fileChooser.setFileFilter(pngFilter);

        initCustomComponents();
        populateTable();
        populateAvailableDeliveriesTable();
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblMyDeliveries.getModel();
        model.setRowCount(0);

        if (account == null || account.getWorkQueue() == null) {
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (WorkRequest request : account.getWorkQueue().getWorkRequestList()) {
            if (request instanceof LastMileDeliveryRequest) {
                LastMileDeliveryRequest lmdr = (LastMileDeliveryRequest) request;
                Object[] row = new Object[8];
                row[0] = lmdr;
                row[1] = lmdr.getRecipientName();
                row[2] = lmdr.getDeliveryAddress();
                row[3] = lmdr.getStorageRequirement() != null ? lmdr.getStorageRequirement() : "Ambient (Dry)";
                row[4] = lmdr.getDeliveryNotes() != null ? lmdr.getDeliveryNotes() : "";
                row[5] = lmdr.getStatus();
                row[6] = lmdr.getResolveDate() != null ? sdf.format(lmdr.getResolveDate()) : "Pending";
                row[7] = lmdr.getDeliveryPhoto() != null ? "Attached" : "None";
                model.addRow(row);
            }
        }
        updatePerformanceBanner();
    }

    private void updatePerformanceBanner() {
        if (account == null || lblPerformanceStats == null) {
            return;
        }

        DeliveryRiderProfile profile = getMyRiderProfile();
        int totalAssigned = profile.getTotalDeliveriesAssigned();
        int deliveredCount = profile.getCompletedDeliveriesCount();
        double successRate = profile.getCompletionRatePercent();
        double avgSpeed = profile.getAvgTimeVsEstimatePercent();
        boolean goodStanding = profile.isInGoodStanding();

        String timeVsEst = avgSpeed > 0
                ? String.format("%.1f%% of est. time", avgSpeed)
                : "N/A";
        String standingBadge = goodStanding ? "GOOD STANDING (Self-Assign Unlocked)" : "Standard Standing";

        lblPerformanceStats.setText(String.format(
             "Region: %s   |   Equipment: %s   |   Completion: %.1f%% (%d/%d)   |   Avg Speed: %s   |   Status: %s",
             profile.getServiceRegion(), profile.getEquipmentSummary(), successRate, deliveredCount, totalAssigned, timeVsEst, standingBadge
        ));


        if (lblStandingNotice != null) {
            if (goodStanding) {
                lblStandingNotice.setForeground(new Color(0, 128, 51));
                lblStandingNotice.setText("Eligible for Self-Assignment: Completion rate > 95% and Avg delivery time < 100% of estimate.");
            } else {
                lblStandingNotice.setForeground(new Color(204, 0, 0));
                lblStandingNotice.setText("Self-Assignment Locked: Requires > 95% completion rate AND < 100% avg delivery time vs. estimate.");
            }
        }
        if (btnSelfAssign != null) {
            btnSelfAssign.setEnabled(goodStanding);
        }
    }

    private void populateAvailableDeliveriesTable() {
        if (tblAvailableDeliveries == null) {
            return;
        }
        DefaultTableModel model = (DefaultTableModel) tblAvailableDeliveries.getModel();
        model.setRowCount(0);

        
        if (organization == null || organization.getWorkQueue() == null) {
            return;
        }

        DeliveryRiderProfile profile = getMyRiderProfile();
        for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
            if (request instanceof LastMileDeliveryRequest) {
                LastMileDeliveryRequest lmdr = (LastMileDeliveryRequest) request;
             if ("Ready for Dispatch".equalsIgnoreCase(lmdr.getStatus())
             && lmdr.getReceiver() == null
             && profile.supportsLocation(lmdr)) {
                    String storage = lmdr.getStorageRequirement() != null ? lmdr.getStorageRequirement() : "Ambient (Dry)";
                    boolean compatible = profile.supportsStorage(storage);
                    model.addRow(new Object[]{
                        lmdr,
                        lmdr.getRecipientName(),
                        lmdr.getDeliveryAddress(),
                        storage,
                        lmdr.getExpiryStatusLabel(),
                        lmdr.getHubToCustomerHours() + " hrs",
                        compatible ? "Compatible" : "Missing Equipment"
                    });
                }
            }
        }
    }

    private void btnOutForDeliveryActionPerformed() {
        int selectedRow = tblMyDeliveries.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an assigned delivery from the table.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LastMileDeliveryRequest selectedReq = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
        if ("Delivered".equalsIgnoreCase(selectedReq.getStatus())) {
            JOptionPane.showMessageDialog(this, "This order has already been delivered.", "Invalid Action", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Out for Delivery".equalsIgnoreCase(selectedReq.getStatus())) {
            JOptionPane.showMessageDialog(this, "This order is already marked Out for Delivery.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (isOrderBlocked(selectedReq)) {
            return;
        }

        selectedReq.setStatus("Out for Delivery");
        selectedReq.setOutForDeliveryTime(new Date());
        selectedReq.setMessage("Out for delivery with rider " + account.getUsername());
        JOptionPane.showMessageDialog(this, "Order " + selectedReq.getOrderId() + " is now Out for Delivery.");
        populateTable();
        routeTrackerPanel.setRequest(selectedReq);
    }

    private void btnUploadPhotoActionPerformed() {
        int selectedRow = tblMyDeliveries.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a delivery from the table first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LastMileDeliveryRequest selectedReq = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
        if (attachPhotoToRequest(selectedReq)) {
            populateTable();
            tblMyDeliveries.setRowSelectionInterval(selectedRow, selectedRow);
            JOptionPane.showMessageDialog(this, "Delivery photo attached to Order " + selectedReq.getOrderId() + ".");
        }
    }

    private boolean attachPhotoToRequest(LastMileDeliveryRequest req) {
        int returnVal = fileChooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                byte[] bytes = Files.readAllBytes(file.toPath());
                req.setDeliveryPhotoBytes(bytes);
                updatePhotoPreview(req.getDeliveryPhoto());
                return true;
            } catch (IOException ex) {
                Logger.getLogger(DeliveryRiderWorkAreaJPanel.class.getName()).log(Level.SEVERE, null, ex);
                JOptionPane.showMessageDialog(this, "Unable to load selected image.", "Image Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return false;
    }

    private void updatePhotoPreview(ImageIcon icon) {
        if (icon != null) {
            imgDeliveryPhoto.setIcon(icon);
            imgDeliveryPhoto.setText("");
        } else {
            imgDeliveryPhoto.setIcon(null);
            imgDeliveryPhoto.setText("<No Photo>");
        }
    }

    private void btnDeliveredActionPerformed() {
        int selectedRow = tblMyDeliveries.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a delivery from the table.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LastMileDeliveryRequest selectedReq = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
        if ("Delivered".equalsIgnoreCase(selectedReq.getStatus())) {
            JOptionPane.showMessageDialog(this, "This order has already been marked Delivered.", "Invalid Action", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (isOrderBlocked(selectedReq)) {
            return;
        }

        if (selectedReq.getDeliveryPhoto() == null) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "No delivery proof photo is attached. Would you like to upload one now?",
                    "Upload Proof of Delivery",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (choice == JOptionPane.CANCEL_OPTION) {
                return;
            }
            if (choice == JOptionPane.YES_OPTION) {
                attachPhotoToRequest(selectedReq);
            }
        }

        if (selectedReq.getOutForDeliveryTime() == null) {
            selectedReq.setOutForDeliveryTime(
                    selectedReq.getDispatchArrivalTime() != null ? selectedReq.getDispatchArrivalTime() : new Date()
            );
        }
        String notes = txtDeliveryNotes.getText().trim();
        if (!notes.isEmpty()) {
            selectedReq.setDeliveryNotes(notes);
        }
        selectedReq.setStatus("Delivered");
        selectedReq.setResolveDate(new Date());
        selectedReq.setMessage("Delivered by " + (account != null ? account.getUsername() : "Rider"));

        // Propagate "Delivered" status back to Food Ordering Platform & Supplier
        if (selectedReq.getSourceOrder() != null) {
            selectedReq.getSourceOrder().setStatus(Business.PlatformConstants.ORDER_DELIVERED);
            selectedReq.getSourceOrder().setResolveDate(new Date());
        }
        
        txtDeliveryNotes.setText("");
        JOptionPane.showMessageDialog(this, "Order " + selectedReq.getOrderId() + " confirmed Delivered!");
        populateTable();
        routeTrackerPanel.setRequest(selectedReq);
    }

    private void btnSelfAssignActionPerformed() {
        DeliveryRiderProfile profile = getMyRiderProfile();
        if (!profile.isInGoodStanding()) {
            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Self-assignment is restricted to riders in good standing (> 95%% completion rate and < 100%% avg time vs. estimate).\nYour current stats: %.1f%% completion, %.1f%% avg time.",
                            profile.getCompletionRatePercent(),
                            Math.max(0, profile.getAvgTimeVsEstimatePercent())
                    ),
                    "Not Eligible for Self-Assignment",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int selectedRow = tblAvailableDeliveries.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an available delivery to claim.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LastMileDeliveryRequest selectedReq = (LastMileDeliveryRequest) tblAvailableDeliveries.getValueAt(selectedRow, 0);
        if (!"Ready for Dispatch".equalsIgnoreCase(selectedReq.getStatus()) || selectedReq.getReceiver() != null) {
            JOptionPane.showMessageDialog(this, "This delivery is no longer available.", "Unavailable", JOptionPane.WARNING_MESSAGE);
            populateAvailableDeliveriesTable();
            return;
        }
        
        if (isOrderBlocked(selectedReq)) {
            return;
        }

        String reqStorage = selectedReq.getStorageRequirement();
        if (!profile.supportsStorage(reqStorage)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Equipment Mismatch: You are only equipped for [" + profile.getEquipmentSummary()
                    + "].\nThis package requires [" + reqStorage + "].",
                    "Incompatible Equipment",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        selectedReq.setReceiver(account);
        selectedReq.setStatus("Assigned");
        selectedReq.setMessage("Self-assigned by rider " + account.getUsername());
        if (!account.getWorkQueue().getWorkRequestList().contains(selectedReq)) {
            account.getWorkQueue().getWorkRequestList().add(selectedReq);
        }

        JOptionPane.showMessageDialog(this, "Order " + selectedReq.getOrderId() + " has been assigned to you!");
        populateTable();
        populateAvailableDeliveriesTable();
        tabbedPane.setSelectedIndex(0);
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(10, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 25, 14, 25));
        //setPreferredSize(new Dimension(880, 610));
        
        // Header matching Enterprise 1
        JPanel topPanel = new JPanel(new BorderLayout(10, 2));
        String riderName = account != null ? account.getUsername() : "";
        JLabel lblTitle = new JLabel("Delivery Rider - " + (enterprise != null ? enterprise.getName() : riderName));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18)); // Reduced from 24pt
        lblTitle.setForeground(new Color(0, 153, 51));
        topPanel.add(lblTitle, BorderLayout.WEST);

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> {
            populateTable();
            populateAvailableDeliveriesTable();
        });
        topPanel.add(btnRefresh, BorderLayout.EAST);

        lblPerformanceStats = new JLabel("Equipment: Loading...");
        lblPerformanceStats.setFont(new Font("Tahoma", Font.PLAIN, 11)); // Compact 11pt status bar
        topPanel.add(lblPerformanceStats, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        
        // Table sized to match Enterprise 1 vertical proportions
        tblMyDeliveries = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Order ID", "Recipient", "Delivery Address", "Storage Type", "Delivery Notes", "Status", "Delivered At", "Proof Photo"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblMyDeliveries.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMyDeliveries.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblMyDeliveries.getSelectedRow() >= 0) {
                LastMileDeliveryRequest selected = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(tblMyDeliveries.getSelectedRow(), 0);
                routeTrackerPanel.setRequest(selected);
                updatePhotoPreview(selected.getDeliveryPhoto());
            }
        });

        JPanel trackerAndPhotoPanel = new JPanel(new BorderLayout(10, 0));
        routeTrackerPanel = new RouteTrackerPanel();
        routeTrackerPanel.setPreferredSize(new Dimension(610, 145));
        trackerAndPhotoPanel.add(routeTrackerPanel, BorderLayout.CENTER);

        JPanel photoPanel = new JPanel(new BorderLayout());
        photoPanel.setBorder(BorderFactory.createTitledBorder("Doorstep Proof Photo"));
        photoPanel.setPreferredSize(new Dimension(175, 145));
        imgDeliveryPhoto = new JLabel("", SwingConstants.CENTER);
        imgDeliveryPhoto.setForeground(Color.GRAY);
        photoPanel.add(imgDeliveryPhoto, BorderLayout.CENTER);
        trackerAndPhotoPanel.add(photoPanel, BorderLayout.EAST);
        
       
        // Bottom Action Controls with Enterprise 1 Icons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Doorstep Delivery Actions"));
        bottomPanel.add(new JLabel("Doorstep Note:"));
        txtDeliveryNotes = new JTextField(14);
        bottomPanel.add(txtDeliveryNotes);

        btnOutForDelivery = new JButton("Start Delivery");
        btnOutForDelivery.addActionListener(e -> btnOutForDeliveryActionPerformed());
        IconUtil.setButtonIcon(btnOutForDelivery, "icon_order.png", 18);
        bottomPanel.add(btnOutForDelivery);

        btnUploadPhoto = new JButton("Upload Photo");
        IconUtil.setButtonIcon(btnUploadPhoto, "icon_order.png", 18);
        btnUploadPhoto.addActionListener(e -> btnUploadPhotoActionPerformed());
        bottomPanel.add(btnUploadPhoto);

        btnDelivered = new JButton("Confirm Delivered");
        btnDelivered.addActionListener(e -> btnDeliveredActionPerformed());
        IconUtil.setButtonIcon(btnDelivered, "icon_approve.png", 18);
        bottomPanel.add(btnDelivered);

        JButton btnViewMap = new JButton("View Route on Map");
        IconUtil.setButtonIcon(btnViewMap, "icon_order.png", 18);
        btnViewMap.addActionListener(e -> {
            int selectedRow = tblMyDeliveries.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an order to view its route.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LastMileDeliveryRequest req = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
            MapRouter.openDeliveryRoute(req.getCustomsPort(), req.getDispatchHub(), req.getDeliveryAddress());

        });
        bottomPanel.add(btnViewMap);
        bottomPanel.add(javax.swing.Box.createHorizontalGlue());
        
        // --- TAB 1: My Assigned Deliveries ---
        JPanel myDeliveriesTab = new JPanel(new BorderLayout(8, 8));

        // Anchor BOTH the Action Bar and Route Tracker at the TOP (NORTH) so CardLayout never clips them
        JPanel topControlsWrapper = new JPanel(new BorderLayout(8, 6));
        topControlsWrapper.add(bottomPanel, BorderLayout.NORTH);
        topControlsWrapper.add(trackerAndPhotoPanel, BorderLayout.SOUTH);

        myDeliveriesTab.add(topControlsWrapper, BorderLayout.NORTH);
        myDeliveriesTab.add(new JScrollPane(tblMyDeliveries), BorderLayout.CENTER);

        // --- TAB 2: Available Deliveries (Self-Assign) ---
        JPanel availableTab = new JPanel(new BorderLayout(10, 10));
        availableTab.setBorder(BorderFactory.createTitledBorder("Unassigned Deliveries Ready for Dispatch"));
        lblStandingNotice = new JLabel("Checking rider standing...");
        lblStandingNotice.setFont(new Font("Tahoma", Font.BOLD, 12));
        availableTab.add(lblStandingNotice, BorderLayout.NORTH);

        tblAvailableDeliveries = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Order ID", "Recipient", "Delivery Address", "Storage Type", "Hold Expiry", "Est. Last-Mile", "Equipment Match"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblAvailableDeliveries.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        availableTab.add(new JScrollPane(tblAvailableDeliveries), BorderLayout.CENTER);

        JPanel selfAssignBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        btnSelfAssign = new JButton("Claim & Self-Assign Delivery");
        btnSelfAssign.addActionListener(e -> btnSelfAssignActionPerformed());
        IconUtil.setButtonIcon(btnSelfAssign, "icon_approve.png", 18);
        selfAssignBottom.add(btnSelfAssign);
        availableTab.add(selfAssignBottom, BorderLayout.SOUTH);

        // Add both tabs to the main panel
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("My Assigned Deliveries", myDeliveriesTab);
        tabbedPane.addTab("Available Deliveries (Self-Assign)", availableTab);
        add(tabbedPane, BorderLayout.CENTER);
    }


    private DeliveryRiderProfile getMyRiderProfile() {
        if (organization instanceof LastMileDeliveryOrganization && account != null) {
            return ((LastMileDeliveryOrganization) organization).getOrCreateRiderProfile(account);
        }
        return new DeliveryRiderProfile(account);
    }
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private boolean isOrderBlocked(LastMileDeliveryRequest req) {
        if (req != null && req.getSourceOrder() != null) {
            String orderStatus = req.getSourceOrder().getStatus();
            if (Business.PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(orderStatus)
                    || Business.PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(orderStatus)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Order " + req.getOrderId() + " is currently '" + orderStatus + "' and cannot be processed.",
                        "Order Blocked",
                        JOptionPane.WARNING_MESSAGE
                );
                return true;
            }
        }
        return false;
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
