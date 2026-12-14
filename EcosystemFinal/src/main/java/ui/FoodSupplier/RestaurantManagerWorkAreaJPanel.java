/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.DeliveryCarrier.DestinationHubUtil;
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.FoodSupplier.SupplierWorkflow;
import Business.IconUtil;
import Business.Network.Network;
import Business.Organization.CustomsClearanceOrganization;
import Business.Organization.Organization;
import Business.Organization.PackingFulfillmentOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkQueue;
import Business.WorkQueue.WorkRequest;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Restaurant Manager work area (Global Snack Kitchen, Packing &amp; Fulfillment).
 *
 * <p>Use case: accept a WorldBite order by sending a kitchen prep ticket to the
 * Head Chef, then, once the kitchen has prepared it, seal the order ("Packed &amp;
 * Sealed") and forward a CustomsClearanceRequest to SwiftGlobal Logistics.</p>
 *
 * @author rmacc
 * @author Lee Wang (update)
 */
public class RestaurantManagerWorkAreaJPanel extends JPanel {

    private JPanel userProcessContainer;
    private UserAccount account;
    private PackingFulfillmentOrganization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    /* Creates new form RestaurantManagerWorkAreaJPanel

    */

    public RestaurantManagerWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            PackingFulfillmentOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initComponents();
        initCustomComponents();
        populateTables();
    }

    /**
     * Runtime-only setup the Form Editor can't express: the title shows the enterprise
     * name, the buttons get scaled icons, and selecting an order fills the "Selected
     * Order" panel. Table headers can't be reordered (set in the form) because column 0
     * holds the request object.
     */
    private void initCustomComponents() {
        lblTitle.setText("Restaurant Manager - " + (enterprise != null ? enterprise.getName() : ""));
        IconUtil.setButtonIcon(btnSendToKitchen, "icon_order.png", 16);
        IconUtil.setButtonIcon(btnPackAndShip, "icon_approve.png", 16);
        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedOrderDetails();
            }
        });
    }

    private void clearDetails() {
        lblDetOrder.setText("Order: -");
        lblDetItem.setText("Item: -");
        lblDetRecipient.setText("Recipient: -");
        lblDetAddress.setText("Address: -");
        lblDetStatus.setText("Order Status: -");
        lblDetTicket.setText("Kitchen Ticket: -");
        lblDetCustoms.setText("Customs: -");
    }

    /** Fills the "Selected Order" panel from the selected row (read-only display). */
    private void showSelectedOrderDetails() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            clearDetails();
            return;
        }
        CrossBorderOrderRequest order = (CrossBorderOrderRequest) tblOrders.getValueAt(row, 0);
        lblDetOrder.setText("Order: " + order.getOrderId());
        lblDetItem.setText("Item: " + order.getFoodItem() + " (x" + order.getQuantity() + ")");
        lblDetRecipient.setText("Recipient: " + order.getRecipientName());
        // HTML lets long addresses wrap inside the fixed-width panel
        lblDetAddress.setText("<html>Address: " + order.getDeliveryAddress() + ", " + order.getDestinationCountry() + "</html>");
        lblDetStatus.setText("Order Status: " + order.getStatus());
        lblDetTicket.setText("Kitchen Ticket: " + ticketLabel(order));
        lblDetCustoms.setText("Customs: " + customsLabel(order));
    }

    /** "TKT-xxxxx (Status)" for the order's prep ticket, or "None". */
    private String ticketLabel(CrossBorderOrderRequest order) {
        KitchenPrepTicketRequest ticket = SupplierWorkflow.findTicketForOrder(organization.getWorkQueue(), order.getOrderId());
        return ticket == null ? "None" : ticket.getTicketId() + " (" + ticket.getStatus() + ")";
    }

    /** Customs request status for the order; "n/a" once the order is past customs, else "Not forwarded". */
    private String customsLabel(CrossBorderOrderRequest order) {
        CustomsClearanceOrganization customsOrg = findCustomsOrganization();
        WorkQueue customsQueue = customsOrg != null ? customsOrg.getWorkQueue() : null;
        CustomsClearanceRequest ccr = SupplierWorkflow.findCustomsRequest(customsQueue, order.getOrderId());
        if (ccr != null) {
            return ccr.getStatus();
        }
        boolean pastCustoms = PlatformConstants.ORDER_IN_TRANSIT.equalsIgnoreCase(order.getStatus())
                || PlatformConstants.ORDER_DELIVERED.equalsIgnoreCase(order.getStatus());
        return pastCustoms ? "n/a" : "Not forwarded";
    }

    private void populateTables() {
        DefaultTableModel orderModel = (DefaultTableModel) tblOrders.getModel();
        orderModel.setRowCount(0);
        DefaultTableModel ticketModel = (DefaultTableModel) tblTickets.getModel();
        ticketModel.setRowCount(0);
        clearDetails();

        if (organization == null || organization.getWorkQueue() == null) {
            return;
        }

        for (WorkRequest wr : organization.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof CrossBorderOrderRequest ord) {
                orderModel.addRow(new Object[]{
                    ord, ord.getFoodItem(), ord.getQuantity(),
                    ord.getDestinationCountry(), ord.getRecipientName(), ord.getStatus(),
                    ticketLabel(ord), customsLabel(ord)
                });
            } else if (wr instanceof KitchenPrepTicketRequest tkt) {
                ticketModel.addRow(new Object[]{
                    tkt, tkt.getOrderId(), tkt.getFoodItem(), tkt.getQuantity(),
                    tkt.getReceiver() != null ? tkt.getReceiver().getUsername() : "Unassigned",
                    tkt.getStatus(), tkt.getPrepNotes()
                });
            }
        }
    }

    private void sendPrepTicketAction() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CrossBorderOrderRequest order = (CrossBorderOrderRequest) tblOrders.getValueAt(row, 0);

        // Business rule (Lee): no duplicate tickets, only Submitted orders, not held/cancelled
        String error = SupplierWorkflow.validateNewPrepTicket(order, organization.getWorkQueue());
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Create Prep Ticket", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String notes = txtPrepNotes.getText().trim().isEmpty() ? "Standard export packaging & seal" : txtPrepNotes.getText().trim();
        KitchenPrepTicketRequest ticket = new KitchenPrepTicketRequest(order, notes);
        ticket.setSender(account);
        organization.getWorkQueue().getWorkRequestList().add(ticket);
        order.setReceiver(account);
        txtPrepNotes.setText("");
        populateTables();
        JOptionPane.showMessageDialog(this, "Prep Ticket " + ticket.getTicketId() + " sent to Head Chef.",
                "Prep Ticket Sent", JOptionPane.INFORMATION_MESSAGE);
    }

    private void packAndForwardToCustomsAction() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order to pack & ship.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CrossBorderOrderRequest order = (CrossBorderOrderRequest) tblOrders.getValueAt(row, 0);

        CustomsClearanceOrganization customsOrg = findCustomsOrganization();
        if (customsOrg == null) {
            JOptionPane.showMessageDialog(this, "Customs Clearance Organization not found in ecosystem.", "Routing Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double weightKg = ((Number) spnWeightKg.getValue()).doubleValue();

        // Business rule (Lee): prepared ticket required, no duplicate customs request, valid weight
        String error = SupplierWorkflow.validateCustomsDispatch(order, organization.getWorkQueue(),
                customsOrg.getWorkQueue(), weightKg);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Forward to Customs", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String storage = (String) cmbStorageType.getSelectedItem();
        int holdHours = PlatformConstants.STORAGE_TYPES[2].equals(storage) ? 12
                : (PlatformConstants.STORAGE_TYPES[1].equals(storage) ? 24 : 72);
        String[] route = DestinationHubUtil.resolveRegionalRoute(order.getDestinationCountry());

        order.setStatus(PlatformConstants.ORDER_PACKED);
        order.setReceiver(account);

        CustomsClearanceRequest ccr = new CustomsClearanceRequest();
        ccr.setSourceOrder(order);
        ccr.setOrderId(order.getOrderId());
        ccr.setItemDescription(order.getFoodItem() + " (x" + order.getQuantity() + ")");
        ccr.setOriginCountry((String) cmbOriginCountry.getSelectedItem());
        ccr.setDestinationCountry(order.getDestinationCountry());
        ccr.setPackageWeightKg(Math.round(weightKg * 10.0) / 10.0);
        ccr.setRecipientName(order.getRecipientName());
        ccr.setDeliveryAddress(order.getDeliveryAddress());
        ccr.setCustomsPort(route[0]);
        ccr.setDispatchHub(route[1]);
        ccr.setStorageRequirement(storage);
        ccr.setMaxHoldHours(holdHours);
        ccr.setCustomsToHubHours(1.5);
        ccr.setHubToCustomerHours(1.2);
        ccr.setSender(account);
        ccr.setStatus(PlatformConstants.CUSTOMS_PENDING_REVIEW);
        ccr.setMessage("Packed by " + account.getUsername() + " -> Border Inspection");
        customsOrg.getWorkQueue().getWorkRequestList().add(ccr);
        populateTables();
        JOptionPane.showMessageDialog(this, "Order " + order.getOrderId() + " Packed & Sealed and forwarded to Customs!",
                "Forwarded to Customs", JOptionPane.INFORMATION_MESSAGE);
    }

    private CustomsClearanceOrganization findCustomsOrganization() {
        if (business == null) {
            return null;
        }
        for (Network net : business.getNetworkList()) {
            for (Enterprise ent : net.getEnterpriseDirectory().getEnterpriseList()) {
                for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                    if (org instanceof CustomsClearanceOrganization cco) {
                        return cco;
                    }
                }
            }
        }
        return null;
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
        tabs = new javax.swing.JTabbedPane();
        ordersTab = new javax.swing.JPanel();
        scrOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        detailPanel = new javax.swing.JPanel();
        lblDetOrder = new javax.swing.JLabel();
        lblDetItem = new javax.swing.JLabel();
        lblDetRecipient = new javax.swing.JLabel();
        lblDetAddress = new javax.swing.JLabel();
        lblDetStatus = new javax.swing.JLabel();
        lblDetTicket = new javax.swing.JLabel();
        lblDetCustoms = new javax.swing.JLabel();
        controlsPanel = new javax.swing.JPanel();
        prepRow = new javax.swing.JPanel();
        lblPrepNote = new javax.swing.JLabel();
        txtPrepNotes = new javax.swing.JTextField();
        btnSendToKitchen = new javax.swing.JButton();
        customsRow = new javax.swing.JPanel();
        lblOrigin = new javax.swing.JLabel();
        cmbOriginCountry = new javax.swing.JComboBox<>();
        lblStorage = new javax.swing.JLabel();
        cmbStorageType = new javax.swing.JComboBox<>();
        lblWeight = new javax.swing.JLabel();
        spnWeightKg = new javax.swing.JSpinner();
        btnPackAndShip = new javax.swing.JButton();
        ticketsTab = new javax.swing.JPanel();
        scrTickets = new javax.swing.JScrollPane();
        tblTickets = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 25, 15, 25));
        setLayout(new java.awt.BorderLayout(10, 8));

        topPanel.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(153, 51, 0));
        lblTitle.setText("Restaurant Manager");
        topPanel.add(lblTitle, java.awt.BorderLayout.WEST);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        topPanel.add(btnRefresh, java.awt.BorderLayout.EAST);

        add(topPanel, java.awt.BorderLayout.NORTH);

        ordersTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order ID", "Food Item", "Qty", "Destination", "Recipient", "Status", "Kitchen Ticket", "Customs"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblOrders.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblOrders.getTableHeader().setReorderingAllowed(false);
        scrOrders.setViewportView(tblOrders);

        ordersTab.add(scrOrders, java.awt.BorderLayout.CENTER);

        detailPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Selected Order"));
        detailPanel.setPreferredSize(new java.awt.Dimension(270, 0));
        detailPanel.setLayout(new java.awt.GridLayout(7, 1, 0, 4));

        lblDetOrder.setText("Order: -");
        detailPanel.add(lblDetOrder);

        lblDetItem.setText("Item: -");
        detailPanel.add(lblDetItem);

        lblDetRecipient.setText("Recipient: -");
        detailPanel.add(lblDetRecipient);

        lblDetAddress.setText("Address: -");
        detailPanel.add(lblDetAddress);

        lblDetStatus.setText("Order Status: -");
        detailPanel.add(lblDetStatus);

        lblDetTicket.setText("Kitchen Ticket: -");
        detailPanel.add(lblDetTicket);

        lblDetCustoms.setText("Customs: -");
        detailPanel.add(lblDetCustoms);

        ordersTab.add(detailPanel, java.awt.BorderLayout.EAST);

        controlsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Kitchen Prep & Customs Dispatch Actions"));
        controlsPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        prepRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        lblPrepNote.setText("Prep Note:");
        prepRow.add(lblPrepNote);

        txtPrepNotes.setColumns(22);
        prepRow.add(txtPrepNotes);

        btnSendToKitchen.setText("Send Prep Ticket to Chef");
        btnSendToKitchen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSendToKitchenActionPerformed(evt);
            }
        });
        prepRow.add(btnSendToKitchen);

        controlsPanel.add(prepRow);

        customsRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        lblOrigin.setText("Origin:");
        customsRow.add(lblOrigin);

        cmbOriginCountry.setModel(new javax.swing.DefaultComboBoxModel<>(PlatformConstants.SUPPLIER_ORIGIN_COUNTRIES));
        customsRow.add(cmbOriginCountry);

        lblStorage.setText("Storage:");
        customsRow.add(lblStorage);

        cmbStorageType.setModel(new javax.swing.DefaultComboBoxModel<>(PlatformConstants.STORAGE_TYPES));
        customsRow.add(cmbStorageType);

        lblWeight.setText("Weight (kg):");
        customsRow.add(lblWeight);

        spnWeightKg.setModel(new javax.swing.SpinnerNumberModel(2.5, PlatformConstants.MIN_PACKAGE_WEIGHT_KG, PlatformConstants.MAX_PACKAGE_WEIGHT_KG, 0.1));
        spnWeightKg.setPreferredSize(new java.awt.Dimension(70, spnWeightKg.getPreferredSize().height));
        customsRow.add(spnWeightKg);

        btnPackAndShip.setText("Pack & Forward to Customs");
        btnPackAndShip.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPackAndShipActionPerformed(evt);
            }
        });
        customsRow.add(btnPackAndShip);

        controlsPanel.add(customsRow);

        ordersTab.add(controlsPanel, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Incoming Platform Orders", ordersTab);

        ticketsTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ticket ID", "Order ID", "Food Item", "Qty", "Chef", "Status", "Prep Notes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTickets.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblTickets.getTableHeader().setReorderingAllowed(false);
        scrTickets.setViewportView(tblTickets);

        ticketsTab.add(scrTickets, java.awt.BorderLayout.CENTER);

        tabs.addTab("Kitchen Prep Tickets", ticketsTab);

        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTables();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnSendToKitchenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSendToKitchenActionPerformed
        sendPrepTicketAction();
    }//GEN-LAST:event_btnSendToKitchenActionPerformed

    private void btnPackAndShipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPackAndShipActionPerformed
        packAndForwardToCustomsAction();
    }//GEN-LAST:event_btnPackAndShipActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPackAndShip;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSendToKitchen;
    private javax.swing.JComboBox<String> cmbOriginCountry;
    private javax.swing.JComboBox<String> cmbStorageType;
    private javax.swing.JPanel controlsPanel;
    private javax.swing.JPanel customsRow;
    private javax.swing.JPanel detailPanel;
    private javax.swing.JLabel lblDetAddress;
    private javax.swing.JLabel lblDetCustoms;
    private javax.swing.JLabel lblDetItem;
    private javax.swing.JLabel lblDetOrder;
    private javax.swing.JLabel lblDetRecipient;
    private javax.swing.JLabel lblDetStatus;
    private javax.swing.JLabel lblDetTicket;
    private javax.swing.JLabel lblOrigin;
    private javax.swing.JLabel lblPrepNote;
    private javax.swing.JLabel lblStorage;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblWeight;
    private javax.swing.JPanel ordersTab;
    private javax.swing.JPanel prepRow;
    private javax.swing.JScrollPane scrOrders;
    private javax.swing.JScrollPane scrTickets;
    private javax.swing.JSpinner spnWeightKg;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTable tblTickets;
    private javax.swing.JPanel ticketsTab;
    private javax.swing.JPanel topPanel;
    private javax.swing.JTextField txtPrepNotes;
    // End of variables declaration//GEN-END:variables
}
