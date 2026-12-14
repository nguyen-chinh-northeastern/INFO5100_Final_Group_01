/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.FoodSupplier.StockItem;
import Business.FoodSupplier.SupplierWorkflow;
import Business.IconUtil;
import Business.Organization.StockInventoryOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.WorkRequest;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Kitchen Inventory Clerk work area (Global Snack Kitchen, Stock &amp; Inventory).
 *
 * <p>Use cases: fulfil or decline the Head Chef's IngredientRestockRequests
 * (fulfilling issues units from stock), and manage the stock &amp; packaging
 * catalog (add items, receive deliveries, watch LOW items).</p>
 *
 * @author rmacc
 * @author Lee Wang (update)
 */
public class KitchenInventoryClerkWorkAreaJPanel extends JPanel {
    private JPanel userProcessContainer;
    private UserAccount account;
    private StockInventoryOrganization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    public KitchenInventoryClerkWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            StockInventoryOrganization organization, Enterprise enterprise, EcoSystem business) {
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
     * the form) because the actions read the request / stock item from a fixed column.
     */
    private void initCustomComponents() {
        lblTitle.setText("Kitchen Inventory Clerk - " + (enterprise != null ? enterprise.getName() : ""));
        IconUtil.setButtonIcon(btnFulfill, "icon_approve.png", 16);
        IconUtil.setButtonIcon(btnReject, "icon_deny.png", 16);
        IconUtil.setButtonIcon(btnAddItem, "icon_approve.png", 16);
        IconUtil.setButtonIcon(btnReceive, "icon_order.png", 16);
    }

    private void refreshAll() {
        populateTable();
        populateStockTable();
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblRestocks.getModel();
        model.setRowCount(0);
        if (organization == null || organization.getWorkQueue() == null) return;

        for (WorkRequest wr : organization.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof IngredientRestockRequest req) {
                model.addRow(new Object[]{
                    req, req.getIngredientName(), req.getQuantityRequested(), req.getUrgencyLevel(),
                    req.getSender() != null ? req.getSender().getUsername() : "N/A",
                    req.getReceiver() != null ? req.getReceiver().getUsername() : "Unassigned",
                    req.getStatus(), req.getMessage()
                });
            }
        }
    }

    private void populateStockTable() {
        DefaultTableModel model = (DefaultTableModel) tblStock.getModel();
        model.setRowCount(0);
        if (organization == null) return;

        for (StockItem item : organization.getStockItems()) {
            model.addRow(new Object[]{
                item.getItemId(), item, item.getCategory(), item.getQuantityOnHand(),
                item.getUnit(), item.getReorderLevel(),
                item.isLowStock() ? "LOW - reorder" : "OK"
            });
        }
    }

    private void processRestock(String decision) {
        int row = tblRestocks.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a restock request first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        IngredientRestockRequest req = (IngredientRestockRequest) tblRestocks.getValueAt(row, 0);
        if (PlatformConstants.RESTOCK_FULFILLED.equalsIgnoreCase(req.getStatus())
                || PlatformConstants.RESTOCK_DECLINED.equalsIgnoreCase(req.getStatus())) {
            JOptionPane.showMessageDialog(this, "This request has already been finalized.", "Already Processed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Business rule (Lee): fulfilling takes the units out of stock; unknown/short items fail
        if (PlatformConstants.RESTOCK_FULFILLED.equals(decision)) {
            String error = SupplierWorkflow.issueStockForRestock(req, organization);
            if (SupplierWorkflow.NOT_IMPLEMENTED.equals(error)) {
                JOptionPane.showMessageDialog(this, error, "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (error != null) {
                JOptionPane.showMessageDialog(this, error + "\nDecline the request or receive more stock first.",
                        "Cannot Fulfil Restock", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String note = txtClerkNote.getText().trim();
        if (!note.isEmpty()) {
            req.setMessage(req.getMessage() + " | Clerk: " + note);
        }
        req.setReceiver(account);
        req.setStatus(decision);
        req.setResolveDate(new Date());
        txtClerkNote.setText("");
        refreshAll();
        JOptionPane.showMessageDialog(this, "Restock request " + req.getRestockId() + " marked as " + decision + ".",
                "Restock " + decision, JOptionPane.INFORMATION_MESSAGE);
    }

    private void addStockItemAction() {
        String name = txtItemName.getText();
        String category = (String) cmbCategory.getSelectedItem();
        String unit = txtUnit.getText();
        int qty = (int) spnStartQty.getValue();
        int reorder = (int) spnReorderLevel.getValue();

        // Business rule (Lee): required fields, no duplicate names, no negative numbers
        String error = SupplierWorkflow.validateNewStockItem(organization, name, category, unit, qty, reorder);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StockItem item = new StockItem(name.trim(), category, unit.trim(), qty, reorder);
        organization.getStockItems().add(item);
        txtItemName.setText("");
        txtUnit.setText("");
        populateStockTable();
        JOptionPane.showMessageDialog(this, item.getName() + " (" + item.getItemId() + ") added to inventory.",
                "Item Added", JOptionPane.INFORMATION_MESSAGE);
    }

    private void receiveUnitsAction() {
        int row = tblStock.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a stock item first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StockItem item = (StockItem) tblStock.getValueAt(row, 1);
        int units = (int) spnReceiveUnits.getValue();

        String error = item.receive(units);
        if (SupplierWorkflow.NOT_IMPLEMENTED.equals(error)) {
            JOptionPane.showMessageDialog(this, error, "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        populateStockTable();
        JOptionPane.showMessageDialog(this, "Received " + units + " " + item.getUnit() + " of " + item.getName()
                + ". On hand: " + item.getQuantityOnHand() + ".", "Stock Received", JOptionPane.INFORMATION_MESSAGE);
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
        restockTab = new javax.swing.JPanel();
        scrRestocks = new javax.swing.JScrollPane();
        tblRestocks = new javax.swing.JTable();
        actionPanel = new javax.swing.JPanel();
        lblStockNote = new javax.swing.JLabel();
        txtClerkNote = new javax.swing.JTextField();
        btnFulfill = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        stockTab = new javax.swing.JPanel();
        scrStock = new javax.swing.JScrollPane();
        tblStock = new javax.swing.JTable();
        southPanel = new javax.swing.JPanel();
        addPanel = new javax.swing.JPanel();
        lblItemName = new javax.swing.JLabel();
        txtItemName = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        cmbCategory = new javax.swing.JComboBox<>();
        lblUnit = new javax.swing.JLabel();
        txtUnit = new javax.swing.JTextField();
        lblOnHand = new javax.swing.JLabel();
        spnStartQty = new javax.swing.JSpinner();
        lblReorderAt = new javax.swing.JLabel();
        spnReorderLevel = new javax.swing.JSpinner();
        btnAddItem = new javax.swing.JButton();
        receivePanel = new javax.swing.JPanel();
        lblReceiveUnits = new javax.swing.JLabel();
        spnReceiveUnits = new javax.swing.JSpinner();
        btnReceive = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 25, 15, 25));
        setLayout(new java.awt.BorderLayout(10, 8));

        topPanel.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(102, 51, 153));
        lblTitle.setText("Kitchen Inventory Clerk");
        topPanel.add(lblTitle, java.awt.BorderLayout.WEST);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        topPanel.add(btnRefresh, java.awt.BorderLayout.EAST);

        add(topPanel, java.awt.BorderLayout.NORTH);

        restockTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblRestocks.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Restock ID", "Ingredient", "Qty", "Urgency", "Requested By", "Handled By", "Status", "Notes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRestocks.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblRestocks.getTableHeader().setReorderingAllowed(false);
        scrRestocks.setViewportView(tblRestocks);

        restockTab.add(scrRestocks, java.awt.BorderLayout.CENTER);

        actionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Inventory Fulfillment Actions"));
        actionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 8));

        lblStockNote.setText("Stock Note:");
        actionPanel.add(lblStockNote);

        txtClerkNote.setColumns(20);
        actionPanel.add(txtClerkNote);

        btnFulfill.setText("Approve & Restock Kitchen");
        btnFulfill.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFulfillActionPerformed(evt);
            }
        });
        actionPanel.add(btnFulfill);

        btnReject.setText("Decline (Out of Stock)");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        actionPanel.add(btnReject);

        restockTab.add(actionPanel, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Restock Requests", restockTab);

        stockTab.setLayout(new java.awt.BorderLayout(8, 8));

        tblStock.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "SKU", "Item", "Category", "On Hand", "Unit", "Reorder Level", "Stock Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblStock.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblStock.getTableHeader().setReorderingAllowed(false);
        scrStock.setViewportView(tblStock);

        stockTab.add(scrStock, java.awt.BorderLayout.CENTER);

        southPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        addPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Add Stock Item"));
        addPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        lblItemName.setText("Name:");
        addPanel.add(lblItemName);

        txtItemName.setColumns(14);
        addPanel.add(txtItemName);

        lblCategory.setText("Category:");
        addPanel.add(lblCategory);

        cmbCategory.setModel(new javax.swing.DefaultComboBoxModel<>(PlatformConstants.STOCK_CATEGORIES));
        addPanel.add(cmbCategory);

        lblUnit.setText("Unit:");
        addPanel.add(lblUnit);

        txtUnit.setColumns(6);
        addPanel.add(txtUnit);

        lblOnHand.setText("On Hand:");
        addPanel.add(lblOnHand);

        spnStartQty.setModel(new javax.swing.SpinnerNumberModel(0, 0, 100000, 1));
        addPanel.add(spnStartQty);

        lblReorderAt.setText("Reorder at:");
        addPanel.add(lblReorderAt);

        spnReorderLevel.setModel(new javax.swing.SpinnerNumberModel(10, 0, 100000, 1));
        addPanel.add(spnReorderLevel);

        btnAddItem.setText("Add Item");
        btnAddItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddItemActionPerformed(evt);
            }
        });
        addPanel.add(btnAddItem);

        southPanel.add(addPanel);

        receivePanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Receive Supplier Delivery (selected item)"));
        receivePanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        lblReceiveUnits.setText("Units:");
        receivePanel.add(lblReceiveUnits);

        spnReceiveUnits.setModel(new javax.swing.SpinnerNumberModel(10, 1, 100000, 1));
        receivePanel.add(spnReceiveUnits);

        btnReceive.setText("Receive Units");
        btnReceive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReceiveActionPerformed(evt);
            }
        });
        receivePanel.add(btnReceive);

        southPanel.add(receivePanel);

        stockTab.add(southPanel, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Stock & Packaging Inventory", stockTab);

        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshAll();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnFulfillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFulfillActionPerformed
        processRestock(PlatformConstants.RESTOCK_FULFILLED);
    }//GEN-LAST:event_btnFulfillActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        processRestock(PlatformConstants.RESTOCK_DECLINED);
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnAddItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddItemActionPerformed
        addStockItemAction();
    }//GEN-LAST:event_btnAddItemActionPerformed

    private void btnReceiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReceiveActionPerformed
        receiveUnitsAction();
    }//GEN-LAST:event_btnReceiveActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionPanel;
    private javax.swing.JPanel addPanel;
    private javax.swing.JButton btnAddItem;
    private javax.swing.JButton btnFulfill;
    private javax.swing.JButton btnReceive;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JComboBox<String> cmbCategory;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblItemName;
    private javax.swing.JLabel lblOnHand;
    private javax.swing.JLabel lblReceiveUnits;
    private javax.swing.JLabel lblReorderAt;
    private javax.swing.JLabel lblStockNote;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnit;
    private javax.swing.JPanel receivePanel;
    private javax.swing.JPanel restockTab;
    private javax.swing.JScrollPane scrRestocks;
    private javax.swing.JScrollPane scrStock;
    private javax.swing.JPanel southPanel;
    private javax.swing.JSpinner spnReceiveUnits;
    private javax.swing.JSpinner spnReorderLevel;
    private javax.swing.JSpinner spnStartQty;
    private javax.swing.JPanel stockTab;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblRestocks;
    private javax.swing.JTable tblStock;
    private javax.swing.JPanel topPanel;
    private javax.swing.JTextField txtClerkNote;
    private javax.swing.JTextField txtItemName;
    private javax.swing.JTextField txtUnit;
    // End of variables declaration//GEN-END:variables
}
