/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.DeliveryCarrier.DestinationHubUtil;
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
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
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author rmacc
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

        JPanel ordersTab = new JPanel(new BorderLayout(8, 8));
        tblOrders = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Order ID", "Food Item", "Qty", "Destination", "Recipient", "Status"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTab.add(new JScrollPane(tblOrders), BorderLayout.CENTER);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Kitchen Prep & Customs Dispatch Actions"));

        controlsPanel.add(new JLabel("Prep Note:"));
        txtPrepNotes = new JTextField(14);
        controlsPanel.add(txtPrepNotes);

        JButton btnSendToKitchen = new JButton("Send Prep Ticket to Chef");
        IconUtil.setButtonIcon(btnSendToKitchen, "icon_order.png", 16);
        btnSendToKitchen.addActionListener(e -> sendPrepTicketAction());
        controlsPanel.add(btnSendToKitchen);

        controlsPanel.add(new JLabel("Origin:"));
        cmbOriginCountry = new JComboBox<>(new String[]{"Japan", "South Korea", "Italy", "France", "Taiwan", "Germany"});
        controlsPanel.add(cmbOriginCountry);

        controlsPanel.add(new JLabel("Storage:"));
        cmbStorageType = new JComboBox<>(new String[]{"Ambient (Dry)", "Refrigerated (2-8°C)", "Frozen (-18°C)"});
        controlsPanel.add(cmbStorageType);

        JButton btnPackAndShip = new JButton("Pack & Forward to Customs");
        IconUtil.setButtonIcon(btnPackAndShip, "icon_approve.png", 16);
        btnPackAndShip.addActionListener(e -> packAndForwardToCustomsAction());
        controlsPanel.add(btnPackAndShip);

        ordersTab.add(controlsPanel, BorderLayout.SOUTH);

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
        ticketsTab.add(new JScrollPane(tblTickets), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Incoming Platform Orders", ordersTab);
        tabs.addTab("Kitchen Prep Tickets", ticketsTab);
        add(tabs, BorderLayout.CENTER);
    }

    private void populateTables() {
        DefaultTableModel orderModel = (DefaultTableModel) tblOrders.getModel();
        orderModel.setRowCount(0);
        DefaultTableModel ticketModel = (DefaultTableModel) tblTickets.getModel();
        ticketModel.setRowCount(0);

        if (organization == null || organization.getWorkQueue() == null) {
            return;
        }

        for (WorkRequest wr : organization.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof CrossBorderOrderRequest ord) {
                orderModel.addRow(new Object[]{
                    ord, ord.getFoodItem(), ord.getQuantity(),
                    ord.getDestinationCountry(), ord.getRecipientName(), ord.getStatus()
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
        JOptionPane.showMessageDialog(this, "Prep Ticket " + ticket.getTicketId() + " sent to Head Chef.");
    }

    private void packAndForwardToCustomsAction() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order to pack & ship.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CrossBorderOrderRequest order = (CrossBorderOrderRequest) tblOrders.getValueAt(row, 0);
        if (!PlatformConstants.ORDER_SUBMITTED.equalsIgnoreCase(order.getStatus())
                && !PlatformConstants.ORDER_PACKED.equalsIgnoreCase(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Order is already '" + order.getStatus() + "'.", "Invalid State", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CustomsClearanceOrganization customsOrg = findCustomsOrganization();
        if (customsOrg == null) {
            JOptionPane.showMessageDialog(this, "Customs Clearance Organization not found in ecosystem.", "Routing Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String storage = (String) cmbStorageType.getSelectedItem();
        int holdHours = "Frozen (-18°C)".equals(storage) ? 12 : ("Refrigerated (2-8°C)".equals(storage) ? 24 : 72);
        String[] route = DestinationHubUtil.resolveRegionalRoute(order.getDestinationCountry());

        order.setStatus(PlatformConstants.ORDER_PACKED);
        order.setReceiver(account);

        CustomsClearanceRequest ccr = new CustomsClearanceRequest();
        ccr.setSourceOrder(order);
        ccr.setOrderId(order.getOrderId());
        ccr.setItemDescription(order.getFoodItem() + " (x" + order.getQuantity() + ")");
        ccr.setOriginCountry((String) cmbOriginCountry.getSelectedItem());
        ccr.setDestinationCountry(order.getDestinationCountry());
        ccr.setPackageWeightKg(Math.round((1.5 + new Random().nextDouble() * 5.0) * 10.0) / 10.0);
        ccr.setRecipientName(order.getRecipientName());
        ccr.setDeliveryAddress(order.getDeliveryAddress());
        ccr.setCustomsPort(route[0]);
        ccr.setDispatchHub(route[1]);
        ccr.setStorageRequirement(storage);
        ccr.setMaxHoldHours(holdHours);
        ccr.setCustomsToHubHours(1.5);
        ccr.setHubToCustomerHours(1.2);
        ccr.setSender(account);
        ccr.setStatus("Pending Review");
        ccr.setMessage("Packed by " + account.getUsername() + " -> Border Inspection");
        customsOrg.getWorkQueue().getWorkRequestList().add(ccr);
        populateTables();
        JOptionPane.showMessageDialog(this, "Order " + order.getOrderId() + " Packed & Sealed and forwarded to Customs!");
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
