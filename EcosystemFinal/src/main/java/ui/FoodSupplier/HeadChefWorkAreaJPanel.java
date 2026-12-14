/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.FoodSupplier.SupplierWorkflow;
import Business.IconUtil;
import Business.Organization.Organization;
import Business.Organization.PackingFulfillmentOrganization;
import Business.Organization.StockInventoryOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkRequest;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Head Chef work area (Global Snack Kitchen, Packing &amp; Fulfillment).
 *
 * <p>Use cases: work through kitchen prep tickets ({@code Queued → In Preparation →
 * Prepared}; completing a ticket marks the order "Packed &amp; Sealed"), and request
 * ingredients or packaging from the Stock &amp; Inventory organization.</p>
 *
 * @author rmacc
 * @author Lee Wang (update)
 */

public class HeadChefWorkAreaJPanel extends JPanel {
    private JPanel userProcessContainer;
    private UserAccount account;
    private PackingFulfillmentOrganization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    public HeadChefWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            PackingFulfillmentOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initComponents();
        initCustomComponents();
        refreshAll();
    }

    /**
     * Runtime-only setup the Form Editor can't express: the title shows the enterprise
     * name and the buttons get scaled icons. Table headers can't be reordered (set in
     * the form) because column 0 holds the request object.
     */
    private void initCustomComponents() {
        lblTitle.setText("Head Chef Kitchen Queue - " + (enterprise != null ? enterprise.getName() : ""));
        IconUtil.setButtonIcon(btnClaim, "icon_order.png", 16);
        IconUtil.setButtonIcon(btnComplete, "icon_approve.png", 16);
        IconUtil.setButtonIcon(btnRequestRestock, "icon_approve.png", 16);
    }

    private void refreshAll() {
        populateTicketsTable();
        populateMyRestocksTable();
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

    /** Shows only the restock requests this chef sent to Stock &amp; Inventory. */
    private void populateMyRestocksTable() {
        DefaultTableModel model = (DefaultTableModel) tblMyRestocks.getModel();
        model.setRowCount(0);
        StockInventoryOrganization stockOrg = findStockOrganization();
        if (stockOrg == null || stockOrg.getWorkQueue() == null) return;

        for (WorkRequest wr : stockOrg.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof IngredientRestockRequest req && req.getSender() == account) {
                model.addRow(new Object[]{
                    req, req.getIngredientName(), req.getQuantityRequested(), req.getUrgencyLevel(),
                    req.getStatus(),
                    req.getReceiver() != null ? req.getReceiver().getUsername() : "Unassigned",
                    req.getMessage()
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

        // Business rule (Lee): Queued -> In Preparation only; paused if order held/cancelled
        String error = SupplierWorkflow.validatePrepTransition(tkt, PlatformConstants.TICKET_IN_PREP, account);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Start Prep", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tkt.setReceiver(account);
        tkt.setStatus(PlatformConstants.TICKET_IN_PREP);
        populateTicketsTable();
    }

    private void completeTicketAction() {
        int row = tblTickets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a prep ticket first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        KitchenPrepTicketRequest tkt = (KitchenPrepTicketRequest) tblTickets.getValueAt(row, 0);

        // Business rule (Lee): must be In Preparation and claimed by this chef
        String error = SupplierWorkflow.validatePrepTransition(tkt, PlatformConstants.TICKET_PREPARED, account);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Complete Ticket", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tkt.setReceiver(account);
        tkt.setStatus(PlatformConstants.TICKET_PREPARED);
        tkt.setResolveDate(new Date());
        // Only seal orders that are still waiting at the supplier: never overwrite a
        // Cancelled / On Hold decision from WorldBite or an order already In Transit
        if (tkt.getSourceOrder() != null
                && PlatformConstants.ORDER_SUBMITTED.equalsIgnoreCase(tkt.getSourceOrder().getStatus())) {
            tkt.getSourceOrder().setStatus(PlatformConstants.ORDER_PACKED);
        }
        populateTicketsTable();
        JOptionPane.showMessageDialog(this, "Ticket " + tkt.getTicketId() + " marked Prepared & Packed.",
                "Ticket Prepared", JOptionPane.INFORMATION_MESSAGE);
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
        populateMyRestocksTable();
        JOptionPane.showMessageDialog(this, "Restock Request " + req.getRestockId() + " sent to Stock & Inventory.",
                "Restock Requested", JOptionPane.INFORMATION_MESSAGE);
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

        topPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        tabs = new javax.swing.JTabbedPane();
        prepTab = new javax.swing.JPanel();
        scrTickets = new javax.swing.JScrollPane();
        tblTickets = new javax.swing.JTable();
        prepActions = new javax.swing.JPanel();
        btnClaim = new javax.swing.JButton();
        btnComplete = new javax.swing.JButton();
        restockTab = new javax.swing.JPanel();
        scrMyRestocks = new javax.swing.JScrollPane();
        tblMyRestocks = new javax.swing.JTable();
        restockPanel = new javax.swing.JPanel();
        lblIngredient = new javax.swing.JLabel();
        txtIngredient = new javax.swing.JTextField();
        lblUnits = new javax.swing.JLabel();
        spnQty = new javax.swing.JSpinner();
        lblUrgency = new javax.swing.JLabel();
        cmbUrgency = new javax.swing.JComboBox<>();
        btnRequestRestock = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 25, 15, 25));
        setLayout(new java.awt.BorderLayout(10, 8));

        topPanel.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(0, 102, 102));
        lblTitle.setText("Head Chef Kitchen Queue");
        topPanel.add(lblTitle, java.awt.BorderLayout.WEST);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        topPanel.add(btnRefresh, java.awt.BorderLayout.EAST);

        add(topPanel, java.awt.BorderLayout.NORTH);

        prepTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ticket ID", "Order ID", "Food Item", "Qty", "Assigned Chef", "Status", "Instructions"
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

        prepTab.add(scrTickets, java.awt.BorderLayout.CENTER);

        prepActions.setBorder(javax.swing.BorderFactory.createTitledBorder("Kitchen Prep Actions"));
        prepActions.setLayout(new java.awt.FlowLayout(0, 12, 6));

        btnClaim.setText("Claim & Start Prep");
        btnClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimActionPerformed(evt);
            }
        });
        prepActions.add(btnClaim);

        btnComplete.setText("Complete & Mark Packed");
        btnComplete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompleteActionPerformed(evt);
            }
        });
        prepActions.add(btnComplete);

        prepTab.add(prepActions, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Kitchen Prep Queue", prepTab);

        restockTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblMyRestocks.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Restock ID", "Ingredient / Supply", "Qty", "Urgency", "Status", "Handled By", "Notes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMyRestocks.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMyRestocks.getTableHeader().setReorderingAllowed(false);
        scrMyRestocks.setViewportView(tblMyRestocks);

        restockTab.add(scrMyRestocks, java.awt.BorderLayout.CENTER);

        restockPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Request Ingredient Restock from Inventory"));
        restockPanel.setLayout(new java.awt.FlowLayout(0, 10, 6));

        lblIngredient.setText("Ingredient:");
        restockPanel.add(lblIngredient);

        txtIngredient.setColumns(16);
        restockPanel.add(txtIngredient);

        lblUnits.setText("Units:");
        restockPanel.add(lblUnits);

        spnQty.setModel(new javax.swing.SpinnerNumberModel(20, 1, 500, 5));
        restockPanel.add(spnQty);

        lblUrgency.setText("Urgency:");
        restockPanel.add(lblUrgency);

        cmbUrgency.setModel(new javax.swing.DefaultComboBoxModel<>(PlatformConstants.RESTOCK_URGENCY_LEVELS));
        restockPanel.add(cmbUrgency);

        btnRequestRestock.setText("Submit Restock Request");
        btnRequestRestock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestRestockActionPerformed(evt);
            }
        });
        restockPanel.add(btnRequestRestock);

        restockTab.add(restockPanel, java.awt.BorderLayout.SOUTH);

        tabs.addTab("My Restock Requests", restockTab);

        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshAll();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimActionPerformed
        claimTicketAction();
    }//GEN-LAST:event_btnClaimActionPerformed

    private void btnCompleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteActionPerformed
        completeTicketAction();
    }//GEN-LAST:event_btnCompleteActionPerformed

    private void btnRequestRestockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestRestockActionPerformed
        requestRestockAction();
    }//GEN-LAST:event_btnRequestRestockActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClaim;
    private javax.swing.JButton btnComplete;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequestRestock;
    private javax.swing.JComboBox<String> cmbUrgency;
    private javax.swing.JLabel lblIngredient;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnits;
    private javax.swing.JLabel lblUrgency;
    private javax.swing.JPanel prepActions;
    private javax.swing.JPanel prepTab;
    private javax.swing.JPanel restockPanel;
    private javax.swing.JPanel restockTab;
    private javax.swing.JScrollPane scrMyRestocks;
    private javax.swing.JScrollPane scrTickets;
    private javax.swing.JSpinner spnQty;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblMyRestocks;
    private javax.swing.JTable tblTickets;
    private javax.swing.JPanel topPanel;
    private javax.swing.JTextField txtIngredient;
    // End of variables declaration//GEN-END:variables
}
