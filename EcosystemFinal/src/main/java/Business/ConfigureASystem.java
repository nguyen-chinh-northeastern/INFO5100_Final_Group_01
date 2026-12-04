package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseDirectory;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import Business.Role.AdminRole;
import Business.Role.CustomerSupportRole;
import Business.Role.OrderCoordinatorRole;
import Business.Role.RefundAuditorRole;
import Business.Role.Role;
import Business.Role.SystemAdminRole;
import Business.UserAccount.UserAccount;
import com.github.javafaker.Faker;

/**
 *
 * @author rrheg
 * @author Chinh Nguyen (update)
 */
public class ConfigureASystem {
    
    public static EcoSystem configure() {
        
        // Note: delete Databank.db4o each time we add more data
        EcoSystem system = EcoSystem.getInstance();
        Faker faker = new Faker();
        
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
        
        // Enterprise 1 admin
        createEnterpriseAdmin(platformEnt, "platformadmin", "pass123", faker.name().fullName());
        
        // Organization 1 account
        UserAccount coordinatorAcc = createStaffAccount(platformOpsOrg, "coordinator", "pass123",
                faker.name().fullName(), new OrderCoordinatorRole());
        
        // Organization 2 accounts
        UserAccount supportAcc = createStaffAccount(supportRefundOrg, "support", "pass123",
                faker.name().fullName(), new CustomerSupportRole());
        UserAccount auditorAcc = createStaffAccount(supportRefundOrg, "auditor", "pass123",
                faker.name().fullName(), new RefundAuditorRole());
        
        return system;
    }
    
    private static UserAccount createEnterpriseAdmin(Enterprise enterprise, String username, String password, String fullName) {
        Employee emp = enterprise.getEmployeeDirectory().createEmployee(fullName);
        return enterprise.getUserAccountDirectory().createUserAccount(username, password, emp, new AdminRole());
    }

    private static UserAccount createStaffAccount(Organization org, String username, String password, String fullName, Role role) {
        Employee emp = org.getEmployeeDirectory().createEmployee(fullName);
        return org.getUserAccountDirectory().createUserAccount(username, password, emp, role);
    }
    
}
