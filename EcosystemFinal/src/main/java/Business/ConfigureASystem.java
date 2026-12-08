package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseDirectory;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import Business.Role.AdminRole;
import Business.Role.CustomsOfficerRole;
import Business.Role.DeliveryRiderRole;
import Business.Role.DispatcherRole;
import Business.Role.SystemAdminRole;
import Business.UserAccount.UserAccount;

/**
 *
 * @author rrheg
 * @author Chinh Nguyen (update)
 */
public class ConfigureASystem {
    
    public static EcoSystem configure() {
        
        // Note: delete Databank.db4o each time we add more data
        EcoSystem system = EcoSystem.getInstance();
        
        // Create a network
        Network network = system.createAndAddNetwork();
        network.setName("Global Food Delivery Network");
        
        // Create enterprises
        EnterpriseDirectory ed = network.getEnterpriseDirectory();
        Enterprise platformEnt = ed.createAndAddEnterprise("WorldBite App - US", Enterprise.EnterpriseType.FoodOrderingPlatform);
        Enterprise supplierEnt = ed.createAndAddEnterprise("Global Snack Kitchen - Asia/EU", Enterprise.EnterpriseType.OverseasFoodSupplier);
        Enterprise carrierEnt = ed.createAndAddEnterprise("SwiftGlobal Logistics", Enterprise.EnterpriseType.CrossBorderDeliveryCarrier);
        
        // Initialize organizations
        OrganizationDirectory pod = platformEnt.getOrganizationDirectory();
        Organization platformOpsOrg = pod.createOrganization(Organization.Type.PlatformOperations);
        Organization supportRefundOrg = pod.createOrganization(Organization.Type.SupportRefund);
        
        OrganizationDirectory sod = supplierEnt.getOrganizationDirectory();
        Organization packingOrg = sod.createOrganization(Organization.Type.PackingFulfillment);
        Organization inventoryOrg = sod.createOrganization(Organization.Type.StockInventory);
        
        OrganizationDirectory cod = carrierEnt.getOrganizationDirectory();
        Organization customsOrg = cod.createOrganization(Organization.Type.CustomsClearance);
        Organization lastMileOrg = cod.createOrganization(Organization.Type.LastMileDelivery);
        
        // Have some employees 
        Employee employee = system.getEmployeeDirectory().createEmployee("sysadmin");
        
        // Create user account
        UserAccount ua = system.getUserAccountDirectory().createUserAccount("sysadmin", "sysadmin", employee, new SystemAdminRole());
        
        // Enterprise 3 Accounts
        Employee customsEmp = customsOrg.getEmployeeDirectory().createEmployee("Ali Customs");
        customsOrg.getUserAccountDirectory().createUserAccount("customs", "customs", customsEmp, new CustomsOfficerRole());

        Employee dispatcherEmp = lastMileOrg.getEmployeeDirectory().createEmployee("Ben Dispatch");
        lastMileOrg.getUserAccountDirectory().createUserAccount("dispatcher", "dispatcher", dispatcherEmp, new DispatcherRole());

        Employee riderEmp1 = lastMileOrg.getEmployeeDirectory().createEmployee("Charlie Deliver");
        lastMileOrg.getUserAccountDirectory().createUserAccount("rider1", "rider1", riderEmp1, new DeliveryRiderRole());

        Employee riderEmp2 = lastMileOrg.getEmployeeDirectory().createEmployee("Danny Rider");
        lastMileOrg.getUserAccountDirectory().createUserAccount("rider2", "rider2", riderEmp2, new DeliveryRiderRole());
        // End new Enterprise 3 employees
        
        
        
        return system;
    }
    
}
