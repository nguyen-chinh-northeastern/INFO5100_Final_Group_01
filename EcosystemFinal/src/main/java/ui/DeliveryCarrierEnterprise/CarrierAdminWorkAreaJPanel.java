/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.DeliveryCarrierEnterprise;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.WorkQueue.DispatchIssueRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import ui.AdministrativeRole.ManageEmployeeJPanel;
import ui.AdministrativeRole.ManageOrganizationJPanel;
import ui.AdministrativeRole.ManageUserAccountJPanel;

/**
 *
 * @author Rachel Macaulay
 */
public class CarrierAdminWorkAreaJPanel extends JPanel {

    private JPanel userProcessContainer;
    private Enterprise enterprise;
    private EcoSystem business;
    private JTable tblIssues;

    public CarrierAdminWorkAreaJPanel(JPanel userProcessContainer, Enterprise enterprise, EcoSystem business) {
        this.userProcessContainer = userProcessContainer;
        this.enterprise = enterprise;
        this.business = business;

        initCustomComponents();
        populateIssuesTable();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 30, 20, 30));

        // 1. Header
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Carrier Admin Work Area - " + (enterprise != null ? enterprise.getName() : ""));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 51, 153));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> populateIssuesTable());
        topPanel.add(btnRefresh, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 2. Top Management Buttons (Reuses existing AdministrativeRole panels)
        JPanel adminNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        adminNavPanel.setBorder(BorderFactory.createTitledBorder("Enterprise Administration"));

        JButton btnManageOrg = new JButton("Manage Organization");
        IconUtil.setButtonIcon(btnManageOrg, "icon_admin.png", 18);
        btnManageOrg.addActionListener(e -> {
            ManageOrganizationJPanel panel = new ManageOrganizationJPanel(userProcessContainer, enterprise);
            userProcessContainer.add("manageOrganizationJPanel", panel);
            ((CardLayout) userProcessContainer.getLayout()).next(userProcessContainer);
        });
        adminNavPanel.add(btnManageOrg);

        JButton btnManageEmp = new JButton("Manage Employee");
        IconUtil.setButtonIcon(btnManageEmp, "icon_admin.png", 18);
        btnManageEmp.addActionListener(e -> {
            ManageEmployeeJPanel panel = new ManageEmployeeJPanel(userProcessContainer, enterprise.getOrganizationDirectory());
            userProcessContainer.add("manageEmployeeJPanel", panel);
            ((CardLayout) userProcessContainer.getLayout()).next(userProcessContainer);
        });
        adminNavPanel.add(btnManageEmp);

        JButton btnManageUser = new JButton("Manage User");
        IconUtil.setButtonIcon(btnManageUser, "icon_admin.png", 18);
        btnManageUser.addActionListener(e -> {
            CarrierManageUserJPanel panel = new CarrierManageUserJPanel(userProcessContainer, enterprise, business);
            userProcessContainer.add("CarrierManageUserJPanel", panel);
            ((CardLayout) userProcessContainer.getLayout()).next(userProcessContainer);
        });
        adminNavPanel.add(btnManageUser);

        // 3. Reported Dispatch Issues Table
        JPanel issuesPanel = new JPanel(new BorderLayout(8, 8));
        issuesPanel.setBorder(BorderFactory.createTitledBorder("Dispatcher Escalated Issues"));

        tblIssues = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Issue ID", "Order ID", "Issue Type", "Reported By", "Status", "Details"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblIssues.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tblIssues);
        scrollPane.setPreferredSize(new Dimension(780, 240));
        issuesPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel issueActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnResolve = new JButton("Mark Issue Resolved");
        IconUtil.setButtonIcon(btnResolve, "icon_approve.png", 16);
        btnResolve.addActionListener(e -> resolveSelectedIssue());
        issueActions.add(btnResolve);
        issuesPanel.add(issueActions, BorderLayout.SOUTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(10, 12));
        centerWrapper.add(adminNavPanel, BorderLayout.NORTH);
        centerWrapper.add(issuesPanel, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.NORTH);
    }

    private void populateIssuesTable() {
        DefaultTableModel model = (DefaultTableModel) tblIssues.getModel();
        model.setRowCount(0);
        if (enterprise == null || enterprise.getWorkQueue() == null) {
            return;
        }
        for (WorkRequest wr : enterprise.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof DispatchIssueRequest) {
                DispatchIssueRequest issue = (DispatchIssueRequest) wr;
                model.addRow(new Object[]{
                    issue,
                    issue.getOrderId(),
                    issue.getIssueType(),
                    issue.getSender() != null ? issue.getSender().getUsername() : "Dispatcher",
                    issue.getStatus(),
                    issue.getMessage()
                });
            }
        }
    }

    private void resolveSelectedIssue() {
        int row = tblIssues.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an issue from the table.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DispatchIssueRequest issue = (DispatchIssueRequest) tblIssues.getValueAt(row, 0);
        if ("Resolved".equalsIgnoreCase(issue.getStatus())) {
            JOptionPane.showMessageDialog(this, "This issue is already resolved.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        issue.setStatus("Resolved");
        issue.setResolveDate(new Date());
        populateIssuesTable();
        JOptionPane.showMessageDialog(this, "Issue " + issue.getIssueId() + " marked as Resolved.");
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
