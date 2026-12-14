/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business;

import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseDirectory;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import Business.Role.Role;
import Business.Role.SystemAdminRole;
import Business.Employee.Employee;
import Business.UserAccount.UserAccount;
import Business.UserAccount.UserAccountDirectory;
import java.util.ArrayList;

/**
 *
 * @author MyPC1
 * @author Chinh Nguyen (update)
 * @author Lee Wang (update)
 */
public class EcoSystem extends Organization {
    
    private static EcoSystem business;
    private ArrayList<Network> networkList;
    
    public static EcoSystem getInstance() {
        if (business == null) {
            business = new EcoSystem();
        }
        return business;
    }
    
    public Network createAndAddNetwork() {
        Network network = new Network();
        networkList.add(network);
        return network;
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roleList = new ArrayList<Role>();
        roleList.add(new SystemAdminRole());
        return roleList;
    }
    
    private EcoSystem() {
        super(null);
        networkList = new ArrayList<Network>();
    }

    public ArrayList<Network> getNetworkList() {
        return networkList;
    }

    public void setNetworkList(ArrayList<Network> networkList) {
        this.networkList = networkList;
    }
    
    public boolean checkIfUserIsUnique(String userName) {
        if (userName == null) return false;
        // Check EcoSystem level
        if (!this.getUserAccountDirectory().checkIfUsernameIsUnique(userName)) {
            return false;
        }
        // Check every Enterprise and Organization across all Networks
        if (networkList == null) return true;
        for (Network network : networkList) {
            EnterpriseDirectory ed = network.getEnterpriseDirectory();
            if (ed == null) continue;
            ArrayList<Enterprise> enterpriseList = ed.getEnterpriseList();
            for (Enterprise enterprise : enterpriseList) {
                UserAccountDirectory uad = enterprise.getUserAccountDirectory();
                if (!uad.checkIfUsernameIsUnique(userName)) return false;
                OrganizationDirectory od = enterprise.getOrganizationDirectory();
                if (od == null || od.getOrganizationList() == null) continue;
                for (Organization organization : od.getOrganizationList()) {
                    UserAccountDirectory ouad = organization.getUserAccountDirectory();
                    if (!ouad.checkIfUsernameIsUnique(userName)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * db4o does not store static fields, so after a restart the Employee and
     * Organization ID counters start over and new IDs could repeat stored ones.
     * Called by DB4OUtil.retrieveSystem(): pushes both counters past every stored ID.
     */
    public void syncIdCounters() {
        int maxEmployee = maxEmployeeId(this, 0);
        int maxOrganization = getOrganizationID();
        for (Network network : networkList) {
            for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
                maxOrganization = Math.max(maxOrganization, enterprise.getOrganizationID());
                maxEmployee = maxEmployeeId(enterprise, maxEmployee);
                for (Organization org : enterprise.getOrganizationDirectory().getOrganizationList()) {
                    maxOrganization = Math.max(maxOrganization, org.getOrganizationID());
                    maxEmployee = maxEmployeeId(org, maxEmployee);
                }
            }
        }
        Employee.syncCounterAbove(maxEmployee);
        Organization.syncCounterAbove(maxOrganization);
    }

    private static int maxEmployeeId(Organization org, int max) {
        for (Employee employee : org.getEmployeeDirectory().getEmployeeList()) {
            max = Math.max(max, employee.getId());
        }
        for (UserAccount account : org.getUserAccountDirectory().getUserAccountList()) {
            if (account.getEmployee() != null) {
                max = Math.max(max, account.getEmployee().getId());
            }
        }
        return max;
    }
}
