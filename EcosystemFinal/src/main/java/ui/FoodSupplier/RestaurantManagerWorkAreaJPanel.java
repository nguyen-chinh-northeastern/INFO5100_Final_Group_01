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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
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

    private JTable tblOrders;
    private JTable tblTickets;
    private JTextField txtPrepNotes;
    private JComboBox<String> cmbStorageType;
    private JComboBox<String> cmbOriginCountry;
    private JSpinner spnWeightKg;

    // "Selected Order" detail panel
    private JLabel lblDetOrder;
    private JLabel lblDetItem;
    private JLabel lblDetRecipient;
    private JLabel lblDetAddress;
    private JLabel lblDetStatus;
    private JLabel lblDetTicket;
    private JLabel lblDetCustoms;

    /* Creates new form RestaurantManagerWorkAreaJPanel

    */

    public RestaurantManagerWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            PackingFulfillmentOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initCustomComponents();
        populateTables();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 25, 15, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Restaurant Manager - " + (enterprise != null ? enterprise.getName() : ""));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(153, 51, 0));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> populateTables());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ---------------- Tab 1: Incoming Platform Orders ----------------
        JPanel ordersTab = new JPanel(new BorderLayout(8, 8));
        tblOrders = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Order ID", "Food Item", "Qty", "Destination", "Recipient", "Status", "Kitchen Ticket", "Customs"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblOrders.getTableHeader().setReorderingAllowed(false); // column 0 must stay the ID object
        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedOrderDetails();
            }
        });
        ordersTab.add(new JScrollPane(tblOrders), BorderLayout.CENTER);
        ordersTab.add(buildDetailPanel(), BorderLayout.EAST);

        JPanel controlsPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Kitchen Prep & Customs Dispatch Actions"));

        // Row 1: accept order -> prep ticket for the Head Chef
        JPanel prepRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        prepRow.add(new JLabel("Prep Note:"));
        txtPrepNotes = new JTextField(22);
        prepRow.add(txtPrepNotes);

        JButton btnSendToKitchen = new JButton("Send Prep Ticket to Chef");
        IconUtil.setButtonIcon(btnSendToKitchen, "icon_order.png", 16);
        btnSendToKitchen.addActionListener(e -> sendPrepTicketAction());
        prepRow.add(btnSendToKitchen);
        controlsPanel.add(prepRow);

        // Row 2: seal + customs declaration -> SwiftGlobal Customs
        JPanel customsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        customsRow.add(new JLabel("Origin:"));
        cmbOriginCountry = new JComboBox<>(PlatformConstants.SUPPLIER_ORIGIN_COUNTRIES);
        customsRow.add(cmbOriginCountry);

        customsRow.add(new JLabel("Storage:"));
        cmbStorageType = new JComboBox<>(PlatformConstants.STORAGE_TYPES);
        customsRow.add(cmbStorageType);

        customsRow.add(new JLabel("Weight (kg):"));
        spnWeightKg = new JSpinner(new SpinnerNumberModel(2.5,
                PlatformConstants.MIN_PACKAGE_WEIGHT_KG, PlatformConstants.MAX_PACKAGE_WEIGHT_KG, 0.1));
        spnWeightKg.setPreferredSize(new Dimension(70, spnWeightKg.getPreferredSize().height));
        customsRow.add(spnWeightKg);

        JButton btnPackAndShip = new JButton("Pack & Forward to Customs");
        IconUtil.setButtonIcon(btnPackAndShip, "icon_approve.png", 16);
        btnPackAndShip.addActionListener(e -> packAndForwardToCustomsAction());
        customsRow.add(btnPackAndShip);
        controlsPanel.add(customsRow);

        ordersTab.add(controlsPanel, BorderLayout.SOUTH);

        // ---------------- Tab 2: Kitchen Prep Tickets (read-only) ----------------
        JPanel ticketsTab = new JPanel(new BorderLayout(8, 8));
        tblTickets = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Ticket ID", "Order ID", "Food Item", "Qty", "Chef", "Status", "Prep Notes"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblTickets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTickets.getTableHeader().setReorderingAllowed(false); // column 0 must stay the ID object
        ticketsTab.add(new JScrollPane(tblTickets), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Incoming Platform Orders", ordersTab);
        tabs.addTab("Kitchen Prep Tickets", ticketsTab);
        add(tabs, BorderLayout.CENTER);
    }

    /** Builds the titled-border "Selected Order" panel shown beside the orders table. */
    private JPanel buildDetailPanel() {
        JPanel detail = new JPanel(new GridLayout(7, 1, 0, 4));
        detail.setBorder(BorderFactory.createTitledBorder("Selected Order"));
        detail.setPreferredSize(new Dimension(270, 0));
        lblDetOrder = new JLabel();
        lblDetItem = new JLabel();
        lblDetRecipient = new JLabel();
        lblDetAddress = new JLabel();
        lblDetStatus = new JLabel();
        lblDetTicket = new JLabel();
        lblDetCustoms = new JLabel();
        for (JLabel l : new JLabel[]{lblDetOrder, lblDetItem, lblDetRecipient, lblDetAddress, lblDetStatus, lblDetTicket, lblDetCustoms}) {
            detail.add(l);
        }
        clearDetails();
        return detail;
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
        // TODO(Lee): once validateNewPrepTicket is implemented, delete this inline check;
        // the hold/cancel rule then lives in SupplierWorkflow.
        if (PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(order.getStatus())
                || PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Order is " + order.getStatus() + " and cannot be prepped.", "Blocked", JOptionPane.WARNING_MESSAGE);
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
        // TODO(Lee): once validateCustomsDispatch is implemented, delete this inline check.
        if (!PlatformConstants.ORDER_SUBMITTED.equalsIgnoreCase(order.getStatus())
                && !PlatformConstants.ORDER_PACKED.equalsIgnoreCase(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Order is already '" + order.getStatus() + "'.", "Invalid State", JOptionPane.WARNING_MESSAGE);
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
