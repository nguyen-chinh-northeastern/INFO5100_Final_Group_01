/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.DeliveryCarrierEnterprise.DeliveryRiderRole;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.LastMileDeliveryRequest;
import Business.WorkQueue.WorkRequest;
import MapRouter.MapRouter;
import java.text.SimpleDateFormat;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import ui.DeliveryCarrierEnterprise.RouteTrackerPanel;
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
 * @author rmacc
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
        if (account == null || account.getWorkQueue() == null || lblPerformanceStats == null) {
            return;
        }

        int totalAssigned = 0;
        int deliveredCount = 0;
        double totalTimeRatio = 0.0;
        int timedDeliveries = 0;

        for (WorkRequest wr : account.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof LastMileDeliveryRequest) {
                LastMileDeliveryRequest req = (LastMileDeliveryRequest) wr;
                totalAssigned++;
                if ("Delivered".equalsIgnoreCase(req.getStatus())) {
                    deliveredCount++;
                    double ratio = req.getDeliveryTimeVsEstimatePercent();
                    if (ratio > 0) {
                        totalTimeRatio += ratio;
                        timedDeliveries++;
                    }
                }
            }
        }

        double successRate = totalAssigned > 0 ? (deliveredCount * 100.0 / totalAssigned) : 0.0;
        String timeVsEst = timedDeliveries > 0
                ? String.format("%.1f%% of est. time", totalTimeRatio / timedDeliveries)
                : "N/A";

        lblPerformanceStats.setText(String.format(
                "Equipment: %s   |   Success Rate: %.1f%% (%d/%d)   |   Avg Speed vs. Est.: %s",
                account.getEquipmentSummary(), successRate, deliveredCount, totalAssigned, timeVsEst
        ));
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
        selectedReq.setMessage("Delivered by " + account.getUsername());
        txtDeliveryNotes.setText("");
        JOptionPane.showMessageDialog(this, "Order " + selectedReq.getOrderId() + " confirmed Delivered!");
        populateTable();
        routeTrackerPanel.setRequest(selectedReq);
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
// Header
        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        String riderName = account != null ? account.getUsername() : "";
        JLabel lblTitle = new JLabel("Delivery Rider Work Area - " + riderName);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTitle.setForeground(new Color(204, 102, 0));
        topPanel.add(lblTitle, BorderLayout.WEST);
        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> populateTable());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        lblPerformanceStats = new JLabel("Equipment: Loading...");
        lblPerformanceStats.setFont(new Font("Tahoma", Font.BOLD, 12));
        topPanel.add(lblPerformanceStats, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
// Table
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
// Center Panel: Table + Route Tracker + Photo Preview
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(new JScrollPane(tblMyDeliveries), BorderLayout.CENTER);
        JPanel trackerAndPhotoPanel = new JPanel(new BorderLayout(10, 0));
        routeTrackerPanel = new RouteTrackerPanel();
        trackerAndPhotoPanel.add(routeTrackerPanel, BorderLayout.CENTER);
        JPanel photoPanel = new JPanel(new BorderLayout());
        photoPanel.setBorder(BorderFactory.createTitledBorder("Doorstep Proof Photo"));
        photoPanel.setPreferredSize(new Dimension(175, 175));
        imgDeliveryPhoto = new JLabel("", SwingConstants.CENTER);
        imgDeliveryPhoto.setForeground(Color.GRAY);
        photoPanel.add(imgDeliveryPhoto, BorderLayout.CENTER);
        trackerAndPhotoPanel.add(photoPanel, BorderLayout.EAST);
        centerPanel.add(trackerAndPhotoPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
// Bottom Action Controls
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Doorstep Delivery Actions"));
        bottomPanel.add(new JLabel("Doorstep Note:"));
        txtDeliveryNotes = new JTextField(16);
        bottomPanel.add(txtDeliveryNotes);
        btnOutForDelivery = new JButton("Start Delivery");
        btnOutForDelivery.addActionListener(e -> btnOutForDeliveryActionPerformed());
        IconUtil.setButtonIcon(btnOutForDelivery, "icon_order.png", 18);
        bottomPanel.add(btnOutForDelivery);
        btnUploadPhoto = new JButton("Upload Photo");
        btnUploadPhoto.addActionListener(e -> btnUploadPhotoActionPerformed());
        bottomPanel.add(btnUploadPhoto);
        btnDelivered = new JButton("Confirm Delivered");
        btnDelivered.addActionListener(e -> btnDeliveredActionPerformed());
        IconUtil.setButtonIcon(btnDelivered, "icon_approve.png", 18);
        bottomPanel.add(btnDelivered);
        JButton btnViewMap = new JButton("View Route on Map");
        btnViewMap.addActionListener(e -> {
            int selectedRow = tblMyDeliveries.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an order to view its route.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LastMileDeliveryRequest req = (LastMileDeliveryRequest) tblMyDeliveries.getValueAt(selectedRow, 0);
            String customsPort = "LAX International Cargo Terminal, Los Angeles, CA";
            String dispatchHub = "SwiftGlobal Logistics Hub, Downtown Los Angeles, CA";
            MapRouter.openDeliveryRoute(customsPort, dispatchHub, req.getDeliveryAddress());
        });
        bottomPanel.add(btnViewMap);
        add(bottomPanel, BorderLayout.SOUTH);
    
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
