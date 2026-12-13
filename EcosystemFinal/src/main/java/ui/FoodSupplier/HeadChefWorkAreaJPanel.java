/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.Organization.Organization;
import Business.Organization.PackingFulfillmentOrganization;
import Business.Organization.StockInventoryOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author rmacc
 */

public class HeadChefWorkAreaJPanel extends JPanel {
    private JPanel userProcessContainer;
    private UserAccount account;
    private PackingFulfillmentOrganization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    private JTable tblTickets;
    private JTextField txtIngredient;
    private JSpinner spnQty;
    private JComboBox<String> cmbUrgency;

    public HeadChefWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            PackingFulfillmentOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initCustomComponents();
        populateTicketsTable();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 25, 15, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Head Chef Kitchen Queue - " + (enterprise != null ? enterprise.getName() : ""));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 102));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> populateTicketsTable());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        tblTickets = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Ticket ID", "Order ID", "Food Item", "Qty", "Assigned Chef", "Status", "Instructions"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblTickets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblTickets), BorderLayout.CENTER);

        JPanel bottomWrapper = new JPanel(new BorderLayout(8, 8));

        JPanel prepActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        prepActions.setBorder(BorderFactory.createTitledBorder("Kitchen Prep Actions"));

        JButton btnClaim = new JButton("Claim & Start Prep");
        IconUtil.setButtonIcon(btnClaim, "icon_order.png", 16);
        btnClaim.addActionListener(e -> claimTicketAction());
        prepActions.add(btnClaim);

        JButton btnComplete = new JButton("Complete & Mark Packed");
        IconUtil.setButtonIcon(btnComplete, "icon_approve.png", 16);
        btnComplete.addActionListener(e -> completeTicketAction());
        prepActions.add(btnComplete);

        JPanel restockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        restockPanel.setBorder(BorderFactory.createTitledBorder("Request Ingredient Restock from Inventory"));
        restockPanel.add(new JLabel("Ingredient:"));
        txtIngredient = new JTextField(16);
        restockPanel.add(txtIngredient);

        restockPanel.add(new JLabel("Units:"));
        spnQty = new JSpinner(new SpinnerNumberModel(20, 1, 500, 5));
        restockPanel.add(spnQty);

        restockPanel.add(new JLabel("Urgency:"));
        cmbUrgency = new JComboBox<>(new String[]{"Standard", "High", "Critical"});
        restockPanel.add(cmbUrgency);

        JButton btnRequestRestock = new JButton("Submit Restock Request");
        IconUtil.setButtonIcon(btnRequestRestock, "icon_approve.png", 16);
        btnRequestRestock.addActionListener(e -> requestRestockAction());
        restockPanel.add(btnRequestRestock);

        bottomWrapper.add(prepActions, BorderLayout.NORTH);
        bottomWrapper.add(restockPanel, BorderLayout.SOUTH);
        add(bottomWrapper, BorderLayout.SOUTH);
    }

    private void populateTicketsTable() {
        DefaultTableModel model = (DefaultTableModel) tblTickets.getModel();
        model.setRowCount(0);
        if (organization == null || organization.getWorkQueue() == null) return;

        for (WorkRequest wr : organization.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof KitchenPrepTicketRequest tkt) {
                model.addRow(new Object[]{
                    tkt, tkt.getOrderId(), tkt.getFoodItem(), tkt.getQuantity(),
                    tkt.getReceiver() != null ? tkt.getReceiver().getUsername() : "Unassigned",
                    tkt.getStatus(), tkt.getPrepNotes()
                });
            }
        }
    }

    private void claimTicketAction() {
        int row = tblTickets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a prep ticket first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        KitchenPrepTicketRequest tkt = (KitchenPrepTicketRequest) tblTickets.getValueAt(row, 0);
        if (!"Queued".equalsIgnoreCase(tkt.getStatus())) {
            JOptionPane.showMessageDialog(this, "Ticket is already '" + tkt.getStatus() + "'.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        tkt.setReceiver(account);
        tkt.setStatus("In Preparation");
        populateTicketsTable();
    }

    private void completeTicketAction() {
        int row = tblTickets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a prep ticket first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        KitchenPrepTicketRequest tkt = (KitchenPrepTicketRequest) tblTickets.getValueAt(row, 0);
        if ("Prepared".equalsIgnoreCase(tkt.getStatus())) {
            JOptionPane.showMessageDialog(this, "Ticket is already prepared.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        tkt.setReceiver(account);
        tkt.setStatus("Prepared");
        tkt.setResolveDate(new Date());
        if (tkt.getSourceOrder() != null) {
            tkt.getSourceOrder().setStatus(PlatformConstants.ORDER_PACKED);
        }
        populateTicketsTable();
        JOptionPane.showMessageDialog(this, "Ticket " + tkt.getTicketId() + " marked Prepared & Packed.");
    }

    private void requestRestockAction() {
        String ingredient = txtIngredient.getText().trim();
        int qty = (int) spnQty.getValue();
        String urgency = (String) cmbUrgency.getSelectedItem();
        if (ingredient.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an ingredient name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StockInventoryOrganization stockOrg = findStockOrganization();
        if (stockOrg == null) {
            JOptionPane.showMessageDialog(this, "Stock & Inventory Organization not found.", "Routing Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        IngredientRestockRequest req = new IngredientRestockRequest(
                ingredient, qty, urgency, "Kitchen replenishment requested by " + account.getUsername());
        req.setSender(account);
        stockOrg.getWorkQueue().getWorkRequestList().add(req);
        txtIngredient.setText("");
        JOptionPane.showMessageDialog(this, "Restock Request " + req.getRestockId() + " sent to Stock & Inventory.");
    }

    private StockInventoryOrganization findStockOrganization() {
        if (enterprise == null) return null;
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (org instanceof StockInventoryOrganization sio) {
                return sio;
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
