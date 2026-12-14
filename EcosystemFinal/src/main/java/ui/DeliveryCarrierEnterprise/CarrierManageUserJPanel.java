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
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 * @author Lee Wang (update)
 */
public class CarrierManageUserJPanel extends JPanel {

    private JPanel container;
    private Enterprise enterprise;
    private EcoSystem business;

    public CarrierManageUserJPanel(JPanel container, Enterprise enterprise, EcoSystem business) {
        this.container = container;
        this.enterprise = enterprise;
        this.business = business;

        initComponents();
        initCustomComponents();
        populateOrganizations();
        populateTable();
    }

    /**
     * Runtime-only setup the Form Editor can't express: the title shows the enterprise
     * name, the buttons get scaled icons, selecting a rider row loads its profile into
     * the form, and the organization/role combos refresh the dependent fields.
     */
    private void initCustomComponents() {
        lblTitle.setText("Manage Carrier Users & Rider Profiles - " + (enterprise != null ? enterprise.getName() : ""));
        tblUsers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRiderIntoForm();
            }
        });
        cmbOrganization.addActionListener(e -> {
            Organization org = (Organization) cmbOrganization.getSelectedItem();
            populateEmployees(org);
            populateRoles(org);
        });
        cmbRole.addActionListener(e -> toggleRiderFields());
        IconUtil.setButtonIcon(btnCreate, "icon_approve.png", 16);
        IconUtil.setButtonIcon(btnUpdateRider, "icon_order.png", 16);
        IconUtil.setButtonIcon(btnDelete, "icon_deny.png", 16);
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
        java.awt.GridBagConstraints gridBagConstraints;

        topPanel = new javax.swing.JPanel();
        btnBack = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        centerWrapper = new javax.swing.JPanel();
        scrUsers = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();
        formPanel = new javax.swing.JPanel();
        lblOrganization = new javax.swing.JLabel();
        cmbOrganization = new javax.swing.JComboBox<>();
        lblEmployee = new javax.swing.JLabel();
        cmbEmployee = new javax.swing.JComboBox<>();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        lblServiceRegion = new javax.swing.JLabel();
        cmbServiceRegion = new javax.swing.JComboBox<>();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtPassword = new javax.swing.JTextField();
        lblEquipment = new javax.swing.JLabel();
        equipPanel = new javax.swing.JPanel();
        chkAmbient = new javax.swing.JCheckBox();
        chkRefrigerated = new javax.swing.JCheckBox();
        chkFrozen = new javax.swing.JCheckBox();
        btnPanel = new javax.swing.JPanel();
        btnCreate = new javax.swing.JButton();
        btnUpdateRider = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 30, 15, 30));
        setLayout(new java.awt.BorderLayout(10, 10));

        topPanel.setLayout(new java.awt.BorderLayout());

        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        topPanel.add(btnBack, java.awt.BorderLayout.WEST);

        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(0, 51, 153));
        lblTitle.setText("Manage Carrier Users & Rider Profiles");
        topPanel.add(lblTitle, java.awt.BorderLayout.CENTER);

        add(topPanel, java.awt.BorderLayout.NORTH);

        centerWrapper.setLayout(new java.awt.BorderLayout(10, 10));

        scrUsers.setPreferredSize(new java.awt.Dimension(800, 180));

        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Username", "Employee", "Organization", "Role", "Service Region", "Equipped Storage"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblUsers.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrUsers.setViewportView(tblUsers);

        centerWrapper.add(scrUsers, java.awt.BorderLayout.CENTER);

        formPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Create Account or Update Selected Rider Region & Equipment"));
        formPanel.setLayout(new java.awt.GridBagLayout());

        lblOrganization.setText("Organization:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblOrganization, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(cmbOrganization, gridBagConstraints);

        lblEmployee.setText("Employee:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblEmployee, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(cmbEmployee, gridBagConstraints);

        lblRole.setText("Role:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblRole, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(cmbRole, gridBagConstraints);

        lblServiceRegion.setText("Rider Service Region:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblServiceRegion, gridBagConstraints);

        cmbServiceRegion.setModel(new javax.swing.DefaultComboBoxModel<>(PlatformConstants.DESTINATION_COUNTRIES));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(cmbServiceRegion, gridBagConstraints);

        lblUsername.setText("Username:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblUsername, gridBagConstraints);

        txtUsername.setColumns(14);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(txtUsername, gridBagConstraints);

        lblPassword.setText("Password:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblPassword, gridBagConstraints);

        txtPassword.setColumns(14);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(txtPassword, gridBagConstraints);

        lblEquipment.setText("Cold-Chain Equipment:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(lblEquipment, gridBagConstraints);

        equipPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        chkAmbient.setSelected(true);
        chkAmbient.setText("Ambient (Dry)");
        equipPanel.add(chkAmbient);

        chkRefrigerated.setText("Refrigerated (2-8°C)");
        equipPanel.add(chkRefrigerated);

        chkFrozen.setText("Frozen (-18°C)");
        equipPanel.add(chkFrozen);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(equipPanel, gridBagConstraints);

        btnPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 4));

        btnCreate.setText("Create User");
        btnCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateActionPerformed(evt);
            }
        });
        btnPanel.add(btnCreate);

        btnUpdateRider.setText("Update Selected Rider Profile");
        btnUpdateRider.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateRiderActionPerformed(evt);
            }
        });
        btnPanel.add(btnUpdateRider);

        btnDelete.setText("Delete Selected User");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        btnPanel.add(btnDelete);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 8, 5, 8);
        formPanel.add(btnPanel, gridBagConstraints);

        centerWrapper.add(formPanel, java.awt.BorderLayout.SOUTH);

        add(centerWrapper, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        container.remove(this);
        ((CardLayout) container.getLayout()).previous(container);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        createUserActionPerformed();
    }//GEN-LAST:event_btnCreateActionPerformed

    private void btnUpdateRiderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateRiderActionPerformed
        updateSelectedRiderActionPerformed();
    }//GEN-LAST:event_btnUpdateRiderActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        deleteUserActionPerformed();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private boolean hasSelectedEquipment() {
        return chkAmbient.isSelected() || chkRefrigerated.isSelected() || chkFrozen.isSelected();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JPanel btnPanel;
    private javax.swing.JButton btnUpdateRider;
    private javax.swing.JPanel centerWrapper;
    private javax.swing.JCheckBox chkAmbient;
    private javax.swing.JCheckBox chkFrozen;
    private javax.swing.JCheckBox chkRefrigerated;
    private javax.swing.JComboBox<Employee> cmbEmployee;
    private javax.swing.JComboBox<Organization> cmbOrganization;
    private javax.swing.JComboBox<Role> cmbRole;
    private javax.swing.JComboBox<String> cmbServiceRegion;
    private javax.swing.JPanel equipPanel;
    private javax.swing.JPanel formPanel;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblEquipment;
    private javax.swing.JLabel lblOrganization;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblServiceRegion;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JScrollPane scrUsers;
    private javax.swing.JTable tblUsers;
    private javax.swing.JPanel topPanel;
    private javax.swing.JTextField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
