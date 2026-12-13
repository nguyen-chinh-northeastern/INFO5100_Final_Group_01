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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Date;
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

    private JTable tblRestocks;
    private JTextField txtClerkNote;

    // Stock & Packaging Inventory tab
    private JTable tblStock;
    private JTextField txtItemName;
    private JComboBox<String> cmbCategory;
    private JTextField txtUnit;
    private JSpinner spnStartQty;
    private JSpinner spnReorderLevel;
    private JSpinner spnReceiveUnits;

    public KitchenInventoryClerkWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            StockInventoryOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initCustomComponents();
        refreshAll();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 25, 15, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Kitchen Inventory Clerk - " + (enterprise != null ? enterprise.getName() : ""));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(102, 51, 153));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Restock Requests", buildRestockTab());
        tabs.addTab("Stock & Packaging Inventory", buildStockTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ---------------- Tab 1: Restock Requests (Rachel's original layout) ----------------
    private JPanel buildRestockTab() {
        JPanel restockTab = new JPanel(new BorderLayout(8, 8));
        tblRestocks = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Restock ID", "Ingredient", "Qty", "Urgency", "Requested By", "Handled By", "Status", "Notes"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblRestocks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRestocks.getTableHeader().setReorderingAllowed(false); // column 0 must stay the ID object
        restockTab.add(new JScrollPane(tblRestocks), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Inventory Fulfillment Actions"));

        actionPanel.add(new JLabel("Stock Note:"));
        txtClerkNote = new JTextField(20);
        actionPanel.add(txtClerkNote);

        JButton btnFulfill = new JButton("Approve & Restock Kitchen");
        IconUtil.setButtonIcon(btnFulfill, "icon_approve.png", 16);
        btnFulfill.addActionListener(e -> processRestock(PlatformConstants.RESTOCK_FULFILLED));
        actionPanel.add(btnFulfill);

        JButton btnReject = new JButton("Decline (Out of Stock)");
        IconUtil.setButtonIcon(btnReject, "icon_deny.png", 16);
        btnReject.addActionListener(e -> processRestock(PlatformConstants.RESTOCK_DECLINED));
        actionPanel.add(btnReject);

        restockTab.add(actionPanel, BorderLayout.SOUTH);
        return restockTab;
    }

    // ---------------- Tab 2: Stock & Packaging Inventory ----------------
    private JPanel buildStockTab() {
        JPanel stockTab = new JPanel(new BorderLayout(8, 8));
        tblStock = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"SKU", "Item", "Category", "On Hand", "Unit", "Reorder Level", "Stock Status"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblStock.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblStock.getTableHeader().setReorderingAllowed(false); // column 0 must stay the ID object
        stockTab.add(new JScrollPane(tblStock), BorderLayout.CENTER);

        JPanel south = new JPanel(new GridLayout(2, 1, 0, 4));

        // Add a new stock line
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add Stock Item"));
        addPanel.add(new JLabel("Name:"));
        txtItemName = new JTextField(14);
        addPanel.add(txtItemName);
        addPanel.add(new JLabel("Category:"));
        cmbCategory = new JComboBox<>(PlatformConstants.STOCK_CATEGORIES);
        addPanel.add(cmbCategory);
        addPanel.add(new JLabel("Unit:"));
        txtUnit = new JTextField(6);
        addPanel.add(txtUnit);
        addPanel.add(new JLabel("On Hand:"));
        spnStartQty = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
        addPanel.add(spnStartQty);
        addPanel.add(new JLabel("Reorder at:"));
        spnReorderLevel = new JSpinner(new SpinnerNumberModel(10, 0, 100000, 1));
        addPanel.add(spnReorderLevel);
        JButton btnAddItem = new JButton("Add Item");
        IconUtil.setButtonIcon(btnAddItem, "icon_approve.png", 16);
        btnAddItem.addActionListener(e -> addStockItemAction());
        addPanel.add(btnAddItem);
        south.add(addPanel);

        // Receive a supplier delivery into the selected line
        JPanel receivePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        receivePanel.setBorder(BorderFactory.createTitledBorder("Receive Supplier Delivery (selected item)"));
        receivePanel.add(new JLabel("Units:"));
        spnReceiveUnits = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 1));
        receivePanel.add(spnReceiveUnits);
        JButton btnReceive = new JButton("Receive Units");
        IconUtil.setButtonIcon(btnReceive, "icon_order.png", 16);
        btnReceive.addActionListener(e -> receiveUnitsAction());
        receivePanel.add(btnReceive);
        south.add(receivePanel);

        stockTab.add(south, BorderLayout.SOUTH);
        return stockTab;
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
        // Minimal UI guard so a blank line can never be added before Lee's rule exists
        if (name == null || name.trim().isEmpty() || unit == null || unit.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an item name and unit.", "Validation Error", JOptionPane.WARNING_MESSAGE);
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
