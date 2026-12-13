/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.FoodSupplier;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.Organization.StockInventoryOrganization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author rmacc
 */
public class KitchenInventoryClerkWorkAreaJPanel extends JPanel {
    private JPanel userProcessContainer;
    private UserAccount account;
    private StockInventoryOrganization organization;
    private Enterprise enterprise;
    private EcoSystem business;

    private JTable tblRestocks;
    private JTextField txtClerkNote;

    public KitchenInventoryClerkWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            StockInventoryOrganization organization, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.business = business;
        initCustomComponents();
        populateTable();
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
        btnRefresh.addActionListener(e -> populateTable());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        tblRestocks = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Restock ID", "Ingredient", "Qty", "Urgency", "Requested By", "Handled By", "Status", "Notes"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblRestocks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblRestocks), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Inventory Fulfillment Actions"));

        actionPanel.add(new JLabel("Stock Note:"));
        txtClerkNote = new JTextField(20);
        actionPanel.add(txtClerkNote);

        JButton btnFulfill = new JButton("Approve & Restock Kitchen");
        IconUtil.setButtonIcon(btnFulfill, "icon_approve.png", 16);
        btnFulfill.addActionListener(e -> processRestock("Fulfilled"));
        actionPanel.add(btnFulfill);

        JButton btnReject = new JButton("Decline (Out of Stock)");
        IconUtil.setButtonIcon(btnReject, "icon_deny.png", 16);
        btnReject.addActionListener(e -> processRestock("Declined"));
        actionPanel.add(btnReject);

        add(actionPanel, BorderLayout.SOUTH);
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

    private void processRestock(String decision) {
        int row = tblRestocks.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a restock request first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        IngredientRestockRequest req = (IngredientRestockRequest) tblRestocks.getValueAt(row, 0);
        if ("Fulfilled".equalsIgnoreCase(req.getStatus()) || "Declined".equalsIgnoreCase(req.getStatus())) {
            JOptionPane.showMessageDialog(this, "This request has already been finalized.", "Already Processed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String note = txtClerkNote.getText().trim();
        if (!note.isEmpty()) {
            req.setMessage(req.getMessage() + " | Clerk: " + note);
        }
        req.setReceiver(account);
        req.setStatus(decision);
        req.setResolveDate(new Date());
        txtClerkNote.setText("");
        populateTable();
        JOptionPane.showMessageDialog(this, "Restock request " + req.getRestockId() + " marked as " + decision + ".");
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
