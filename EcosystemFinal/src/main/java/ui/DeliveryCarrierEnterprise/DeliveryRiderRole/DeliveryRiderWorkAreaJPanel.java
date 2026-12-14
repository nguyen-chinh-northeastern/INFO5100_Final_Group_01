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
import java.awt.Color;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 * @author Lee Wang (update)
 */
public class DeliveryRiderWorkAreaJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private UserAccount account;
    private Organization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    private final JFileChooser fileChooser = new JFileChooser();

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

        initComponents();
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

    /**
     * Runtime-only setup the Form Editor can't express: the title shows the enterprise
     * (or rider) name, the buttons get scaled icons, and selecting an assigned delivery
     * shows its route in the tracker and its proof photo in the preview.
     */
    private void initCustomComponents() {
        String riderName = account != null ? account.getUsername() : "";
        lblTitle.setText("Delivery Rider - " + (enterprise != null ? enterprise.getName() : riderName));

        tblMyDeliveries.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblMyDeliveries.getSelectedRow() >= 0) {
                LastMileDeliveryRequest selected = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(tblMyDeliveries.getSelectedRow(), 0);
                routeTrackerPanel.setRequest(selected);
                updatePhotoPreview(selected.getDeliveryPhoto());
            }
        });

        IconUtil.setButtonIcon(btnOutForDelivery, "icon_order.png", 18);
        IconUtil.setButtonIcon(btnUploadPhoto, "icon_order.png", 18);
        IconUtil.setButtonIcon(btnDelivered, "icon_approve.png", 18);
        IconUtil.setButtonIcon(btnViewMap, "icon_order.png", 18);
        IconUtil.setButtonIcon(btnSelfAssign, "icon_approve.png", 18);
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

        topPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        lblPerformanceStats = new javax.swing.JLabel();
        tabbedPane = new javax.swing.JTabbedPane();
        myDeliveriesTab = new javax.swing.JPanel();
        topControlsWrapper = new javax.swing.JPanel();
        bottomPanel = new javax.swing.JPanel();
        lblDoorstepNote = new javax.swing.JLabel();
        txtDeliveryNotes = new javax.swing.JTextField();
        btnOutForDelivery = new javax.swing.JButton();
        btnUploadPhoto = new javax.swing.JButton();
        btnDelivered = new javax.swing.JButton();
        btnViewMap = new javax.swing.JButton();
        actionsGlue = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(32767, 0));
        trackerAndPhotoPanel = new javax.swing.JPanel();
        routeTrackerPanel = new ui.DeliveryCarrierEnterprise.RouteTrackerPanel();
        photoPanel = new javax.swing.JPanel();
        imgDeliveryPhoto = new javax.swing.JLabel();
        scrMyDeliveries = new javax.swing.JScrollPane();
        tblMyDeliveries = new javax.swing.JTable();
        availableTab = new javax.swing.JPanel();
        lblStandingNotice = new javax.swing.JLabel();
        scrAvailableDeliveries = new javax.swing.JScrollPane();
        tblAvailableDeliveries = new javax.swing.JTable();
        selfAssignBottom = new javax.swing.JPanel();
        btnSelfAssign = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 25, 14, 25));
        setLayout(new java.awt.BorderLayout(10, 6));

        topPanel.setLayout(new java.awt.BorderLayout(10, 2));

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(0, 153, 51));
        lblTitle.setText("Delivery Rider");
        topPanel.add(lblTitle, java.awt.BorderLayout.WEST);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        topPanel.add(btnRefresh, java.awt.BorderLayout.EAST);

        lblPerformanceStats.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        lblPerformanceStats.setText("Equipment: Loading...");
        topPanel.add(lblPerformanceStats, java.awt.BorderLayout.SOUTH);

        add(topPanel, java.awt.BorderLayout.NORTH);

        myDeliveriesTab.setLayout(new java.awt.BorderLayout(8, 8));

        topControlsWrapper.setLayout(new java.awt.BorderLayout(8, 6));

        bottomPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Doorstep Delivery Actions"));
        bottomPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 8));

        lblDoorstepNote.setText("Doorstep Note:");
        bottomPanel.add(lblDoorstepNote);

        txtDeliveryNotes.setColumns(14);
        bottomPanel.add(txtDeliveryNotes);

        btnOutForDelivery.setText("Start Delivery");
        btnOutForDelivery.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOutForDeliveryActionPerformed(evt);
            }
        });
        bottomPanel.add(btnOutForDelivery);

        btnUploadPhoto.setText("Upload Photo");
        btnUploadPhoto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadPhotoActionPerformed(evt);
            }
        });
        bottomPanel.add(btnUploadPhoto);

        btnDelivered.setText("Confirm Delivered");
        btnDelivered.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveredActionPerformed(evt);
            }
        });
        bottomPanel.add(btnDelivered);

        btnViewMap.setText("View Route on Map");
        btnViewMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewMapActionPerformed(evt);
            }
        });
        bottomPanel.add(btnViewMap);
        bottomPanel.add(actionsGlue);

        topControlsWrapper.add(bottomPanel, java.awt.BorderLayout.NORTH);

        trackerAndPhotoPanel.setLayout(new java.awt.BorderLayout(10, 0));

        routeTrackerPanel.setPreferredSize(new java.awt.Dimension(610, 145));
        trackerAndPhotoPanel.add(routeTrackerPanel, java.awt.BorderLayout.CENTER);

        photoPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Doorstep Proof Photo"));
        photoPanel.setPreferredSize(new java.awt.Dimension(175, 145));
        photoPanel.setLayout(new java.awt.BorderLayout());

        imgDeliveryPhoto.setForeground(new java.awt.Color(128, 128, 128));
        imgDeliveryPhoto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        photoPanel.add(imgDeliveryPhoto, java.awt.BorderLayout.CENTER);

        trackerAndPhotoPanel.add(photoPanel, java.awt.BorderLayout.EAST);

        topControlsWrapper.add(trackerAndPhotoPanel, java.awt.BorderLayout.SOUTH);

        myDeliveriesTab.add(topControlsWrapper, java.awt.BorderLayout.NORTH);

        tblMyDeliveries.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order ID", "Recipient", "Delivery Address", "Storage Type", "Delivery Notes", "Status", "Delivered At", "Proof Photo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMyDeliveries.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrMyDeliveries.setViewportView(tblMyDeliveries);

        myDeliveriesTab.add(scrMyDeliveries, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("My Assigned Deliveries", myDeliveriesTab);

        availableTab.setBorder(javax.swing.BorderFactory.createTitledBorder("Unassigned Deliveries Ready for Dispatch"));
        availableTab.setLayout(new java.awt.BorderLayout(10, 10));

        lblStandingNotice.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblStandingNotice.setText("Checking rider standing...");
        availableTab.add(lblStandingNotice, java.awt.BorderLayout.NORTH);

        tblAvailableDeliveries.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order ID", "Recipient", "Delivery Address", "Storage Type", "Hold Expiry", "Est. Last-Mile", "Equipment Match"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAvailableDeliveries.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrAvailableDeliveries.setViewportView(tblAvailableDeliveries);

        availableTab.add(scrAvailableDeliveries, java.awt.BorderLayout.CENTER);

        selfAssignBottom.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 8));

        btnSelfAssign.setText("Claim & Self-Assign Delivery");
        btnSelfAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelfAssignActionPerformed(evt);
            }
        });
        selfAssignBottom.add(btnSelfAssign);

        availableTab.add(selfAssignBottom, java.awt.BorderLayout.SOUTH);

        tabbedPane.addTab("Available Deliveries (Self-Assign)", availableTab);

        add(tabbedPane, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTable();
        populateAvailableDeliveriesTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnOutForDeliveryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOutForDeliveryActionPerformed
        btnOutForDeliveryActionPerformed();
    }//GEN-LAST:event_btnOutForDeliveryActionPerformed

    private void btnUploadPhotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadPhotoActionPerformed
        btnUploadPhotoActionPerformed();
    }//GEN-LAST:event_btnUploadPhotoActionPerformed

    private void btnDeliveredActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveredActionPerformed
        btnDeliveredActionPerformed();
    }//GEN-LAST:event_btnDeliveredActionPerformed

    private void btnViewMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMapActionPerformed
        int selectedRow = tblMyDeliveries.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order to view its route.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LastMileDeliveryRequest req = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
        MapRouter.openDeliveryRoute(req.getCustomsPort(), req.getDispatchHub(), req.getDeliveryAddress());
    }//GEN-LAST:event_btnViewMapActionPerformed

    private void btnSelfAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelfAssignActionPerformed
        btnSelfAssignActionPerformed();
    }//GEN-LAST:event_btnSelfAssignActionPerformed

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
    private javax.swing.Box.Filler actionsGlue;
    private javax.swing.JPanel availableTab;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton btnDelivered;
    private javax.swing.JButton btnOutForDelivery;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSelfAssign;
    private javax.swing.JButton btnUploadPhoto;
    private javax.swing.JButton btnViewMap;
    private javax.swing.JLabel imgDeliveryPhoto;
    private javax.swing.JLabel lblDoorstepNote;
    private javax.swing.JLabel lblPerformanceStats;
    private javax.swing.JLabel lblStandingNotice;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel myDeliveriesTab;
    private javax.swing.JPanel photoPanel;
    private ui.DeliveryCarrierEnterprise.RouteTrackerPanel routeTrackerPanel;
    private javax.swing.JScrollPane scrAvailableDeliveries;
    private javax.swing.JScrollPane scrMyDeliveries;
    private javax.swing.JPanel selfAssignBottom;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblAvailableDeliveries;
    private javax.swing.JTable tblMyDeliveries;
    private javax.swing.JPanel topControlsWrapper;
    private javax.swing.JPanel topPanel;
    private javax.swing.JPanel trackerAndPhotoPanel;
    private javax.swing.JTextField txtDeliveryNotes;
    // End of variables declaration//GEN-END:variables
}
