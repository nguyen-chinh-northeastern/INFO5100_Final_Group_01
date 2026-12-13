/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui.DeliveryCarrierEnterprise;

import Business.DeliveryCarrier.DeliveryRiderProfile;
import Business.EcoSystem;
import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.IconUtil;
import Business.Organization.LastMileDeliveryOrganization;
import Business.Organization.Organization;
import Business.PlatformConstants;
import Business.Role.DeliveryRiderRole;
import Business.Role.Role;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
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
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 */
public class CarrierManageUserJPanel extends JPanel {

    private JPanel container;
    private Enterprise enterprise;
    private EcoSystem business;

    private JTable tblUsers;
    private JComboBox<Organization> cmbOrganization;
    private JComboBox<Employee> cmbEmployee;
    private JComboBox<Role> cmbRole;
    private JTextField txtUsername;
    private JTextField txtPassword;

    // Rider-Specific Profile Fields
    private JComboBox<String> cmbServiceRegion;
    private JCheckBox chkAmbient;
    private JCheckBox chkRefrigerated;
    private JCheckBox chkFrozen;

    public CarrierManageUserJPanel(JPanel container, Enterprise enterprise, EcoSystem business) {
        this.container = container;
        this.enterprise = enterprise;
        this.business = business;

        initCustomComponents();
        populateOrganizations();
        populateTable();
    }

    private void initCustomComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 30, 15, 30));

        // Header
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton btnBack = new JButton("<< Back");
        btnBack.addActionListener(e -> {
            container.remove(this);
            ((CardLayout) container.getLayout()).previous(container);
        });
        topPanel.add(btnBack, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("Manage Carrier Users & Rider Profiles - " + (enterprise != null ? enterprise.getName() : ""));
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 51, 153));
        topPanel.add(lblTitle, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center: User & Rider Profile Table
        tblUsers = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Username", "Employee", "Organization", "Role", "Service Region", "Equipped Storage"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblUsers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRiderIntoForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblUsers);
        scrollPane.setPreferredSize(new Dimension(800, 180));

        // Form Panel: Account Credentials + Rider Region & Equipment
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Create Account or Update Selected Rider Region & Equipment"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Organization & Employee
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Organization:"), gbc);
        cmbOrganization = new JComboBox<>();
        cmbOrganization.addActionListener(e -> {
            Organization org = (Organization) cmbOrganization.getSelectedItem();
            populateEmployees(org);
            populateRoles(org);
        });
        gbc.gridx = 1;
        formPanel.add(cmbOrganization, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Employee:"), gbc);
        cmbEmployee = new JComboBox<>();
        gbc.gridx = 3;
        formPanel.add(cmbEmployee, gbc);

        // Row 1: Role & Service Region
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Role:"), gbc);
        cmbRole = new JComboBox<>();
        cmbRole.addActionListener(e -> toggleRiderFields());
        gbc.gridx = 1;
        formPanel.add(cmbRole, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Rider Service Region:"), gbc);
        cmbServiceRegion = new JComboBox<>(PlatformConstants.DESTINATION_COUNTRIES);
        gbc.gridx = 3;
        formPanel.add(cmbServiceRegion, gbc);

        // Row 2: Username & Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(14);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Password:"), gbc);
        txtPassword = new JTextField(14);
        gbc.gridx = 3;
        formPanel.add(txtPassword, gbc);

        // Row 3: Cold-Chain Equipment Checkboxes
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Cold-Chain Equipment:"), gbc);
        JPanel equipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        chkAmbient = new JCheckBox("Ambient (Dry)", true);
        chkRefrigerated = new JCheckBox("Refrigerated (2-8°C)");
        chkFrozen = new JCheckBox("Frozen (-18°C)");
        equipPanel.add(chkAmbient);
        equipPanel.add(chkRefrigerated);
        equipPanel.add(chkFrozen);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formPanel.add(equipPanel, gbc);
        gbc.gridwidth = 1;

        // Row 4: Action Buttons (Create, Update Selected Rider, Delete User)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JButton btnCreate = new JButton("Create User");
        IconUtil.setButtonIcon(btnCreate, "icon_approve.png", 16);
        btnCreate.addActionListener(e -> createUserActionPerformed());
        btnPanel.add(btnCreate);

        JButton btnUpdateRider = new JButton("Update Selected Rider Profile");
        IconUtil.setButtonIcon(btnUpdateRider, "icon_order.png", 16);
        btnUpdateRider.addActionListener(e -> updateSelectedRiderActionPerformed());
        btnPanel.add(btnUpdateRider);

        JButton btnDelete = new JButton("Delete Selected User");
        IconUtil.setButtonIcon(btnDelete, "icon_deny.png", 16);
        btnDelete.addActionListener(e -> deleteUserActionPerformed());
        btnPanel.add(btnDelete);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);

        JPanel centerWrapper = new JPanel(new BorderLayout(10, 10));
        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        centerWrapper.add(formPanel, BorderLayout.SOUTH);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private void populateOrganizations() {
        cmbOrganization.removeAllItems();
        if (enterprise == null || enterprise.getOrganizationDirectory() == null) {
            return;
        }
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            cmbOrganization.addItem(org);
        }
    }

    private void populateEmployees(Organization org) {
        cmbEmployee.removeAllItems();
        if (org == null) {
            return;
        }
        for (Employee emp : org.getEmployeeDirectory().getEmployeeList()) {
            cmbEmployee.addItem(emp);
        }
    }

    private void populateRoles(Organization org) {
        cmbRole.removeAllItems();
        if (org == null) {
            return;
        }
        for (Role role : org.getSupportedRole()) {
            cmbRole.addItem(role);
        }
        toggleRiderFields();
    }

    private void toggleRiderFields() {
        boolean isRider = cmbRole.getSelectedItem() instanceof DeliveryRiderRole;
        cmbServiceRegion.setEnabled(isRider);
        chkAmbient.setEnabled(isRider);
        chkRefrigerated.setEnabled(isRider);
        chkFrozen.setEnabled(isRider);
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
        model.setRowCount(0);
        if (enterprise == null || enterprise.getOrganizationDirectory() == null) {
            return;
        }
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
                String region = "N/A";
                String equipment = "N/A";
                if (ua.getRole() instanceof DeliveryRiderRole && org instanceof LastMileDeliveryOrganization) {
                    DeliveryRiderProfile profile = ((LastMileDeliveryOrganization) org).getOrCreateRiderProfile(ua);
                    region = profile.getServiceRegion();
                    equipment = profile.getEquipmentSummary();
                }
                model.addRow(new Object[]{
                    ua,
                    ua.getEmployee() != null ? ua.getEmployee().getName() : "",
                    org.getName(),
                    ua.getRole(),
                    region,
                    equipment
                });
            }
        }
    }

    private void loadSelectedRiderIntoForm() {
        int row = tblUsers.getSelectedRow();
        if (row < 0) {
            toggleRiderFields();
            return;
        }
        UserAccount ua = (UserAccount) tblUsers.getValueAt(row, 0);
        if (!(ua.getRole() instanceof DeliveryRiderRole)) {
            toggleRiderFields();
            return;
        }
        LastMileDeliveryOrganization lmdOrg = findLastMileOrg();
        if (lmdOrg == null) {
            return;
        }
        DeliveryRiderProfile profile = lmdOrg.getOrCreateRiderProfile(ua);
        cmbServiceRegion.setEnabled(true);
        chkAmbient.setEnabled(true);
        chkRefrigerated.setEnabled(true);
        chkFrozen.setEnabled(true);
        cmbServiceRegion.setSelectedItem(profile.getServiceRegion());
        chkAmbient.setSelected(profile.supportsStorage("Ambient (Dry)"));
        chkRefrigerated.setSelected(profile.supportsStorage("Refrigerated (2-8°C)"));
        chkFrozen.setSelected(profile.supportsStorage("Frozen (-18°C)"));
    }

    private void createUserActionPerformed() {
        Organization org = (Organization) cmbOrganization.getSelectedItem();
        Employee emp = (Employee) cmbEmployee.getSelectedItem();
        Role role = (Role) cmbRole.getSelectedItem();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        if (org == null || emp == null || role == null || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete Organization, Employee, Role, Username, and Password.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EcoSystem sys = (business != null) ? business : EcoSystem.getInstance();
        if (!sys.checkIfUserIsUnique(username)) {
            JOptionPane.showMessageDialog(this, "Username '" + username + "' is already taken.", "Duplicate Username", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (UserAccount existing : org.getUserAccountDirectory().getUserAccountList()) {
            if (existing.getEmployee() == emp) {
                JOptionPane.showMessageDialog(this, emp.getName() + " already has an account (" + existing.getUsername() + ").", "Duplicate Account", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        if (role instanceof DeliveryRiderRole && org instanceof LastMileDeliveryOrganization && !hasSelectedEquipment()) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one supported cold-chain storage type for a Delivery Rider.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        UserAccount newAccount = org.getUserAccountDirectory().createUserAccount(username, password, emp, role);
        // Configure DeliveryRiderProfile if role is DeliveryRiderRole
        if (role instanceof DeliveryRiderRole && org instanceof LastMileDeliveryOrganization) {
            DeliveryRiderProfile profile = ((LastMileDeliveryOrganization) org).getOrCreateRiderProfile(newAccount);
            applyFormToRiderProfile(profile);
        }
        txtUsername.setText("");
        txtPassword.setText("");
        populateTable();
        JOptionPane.showMessageDialog(this, "Account '" + username + "' created successfully.");
    }

    private void updateSelectedRiderActionPerformed() {
        int row = tblUsers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a Delivery Rider row in the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UserAccount selectedUser = (UserAccount) tblUsers.getValueAt(row, 0);
        if (!(selectedUser.getRole() instanceof DeliveryRiderRole)) {
            JOptionPane.showMessageDialog(this, "Only Delivery Rider accounts have Service Region and Cold-Chain Equipment profiles.", "Not a Rider", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LastMileDeliveryOrganization lmdOrg = findLastMileOrg();
        if (lmdOrg == null) {
            return;
        }
        
        if (!hasSelectedEquipment()) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one supported cold-chain storage type for a Delivery Rider.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DeliveryRiderProfile profile = lmdOrg.getOrCreateRiderProfile(selectedUser);
        applyFormToRiderProfile(profile);
        populateTable();
        JOptionPane.showMessageDialog(this, "Updated rider profile for '" + selectedUser.getUsername() + "' (" + profile.getServiceRegion() + ").");
    }

    private void applyFormToRiderProfile(DeliveryRiderProfile profile) {
        profile.setServiceRegion((String) cmbServiceRegion.getSelectedItem());
        profile.clearSupportedStorageTypes();
        if (chkAmbient.isSelected()) {
            profile.addSupportedStorageType("Ambient (Dry)");
        }
        if (chkRefrigerated.isSelected()) {
            profile.addSupportedStorageType("Refrigerated (2-8°C)");
        }
        if (chkFrozen.isSelected()) {
            profile.addSupportedStorageType("Frozen (-18°C)");
        }
    }

    private void deleteUserActionPerformed() {
        int row = tblUsers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user account from the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UserAccount selectedUser = (UserAccount) tblUsers.getValueAt(row, 0);
        for (WorkRequest wr : selectedUser.getWorkQueue().getWorkRequestList()) {
            String status = wr.getStatus() != null ? wr.getStatus() : "";
            if ("Assigned".equalsIgnoreCase(status) || "Out for Delivery".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(this, "Cannot delete '" + selectedUser.getUsername() + "' while they have active deliveries.", "Active Tasks Exist", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete user account '" + selectedUser.getUsername() + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (org.getUserAccountDirectory().getUserAccountList().remove(selectedUser)) {
                if (org instanceof LastMileDeliveryOrganization) {
                    ((LastMileDeliveryOrganization) org).removeRiderProfile(selectedUser);
                }
                break;
            }
        }
        populateTable();
        JOptionPane.showMessageDialog(this, "User '" + selectedUser.getUsername() + "' deleted.");
    }

    private LastMileDeliveryOrganization findLastMileOrg() {
        if (enterprise == null) {
            return null;
        }
        for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
            if (org instanceof LastMileDeliveryOrganization) {
                return (LastMileDeliveryOrganization) org;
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

    private boolean hasSelectedEquipment() {
        return chkAmbient.isSelected() || chkRefrigerated.isSelected() || chkFrozen.isSelected();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
