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
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomerComplaintRequest;
import Business.WorkQueue.OrderModificationRequest;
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
        
        // Seed sample platform work requests
        seedPlatformRequests(coordinatorAcc, supportAcc, auditorAcc, platformOpsOrg, supportRefundOrg, packingOrg);
        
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

    private static void seedPlatformRequests(UserAccount coordinatorAcc, UserAccount supportAcc, UserAccount auditorAcc, Organization platformOpsOrg, Organization supportRefundOrg, Organization packingOrg) {
        
        // Workflow 1: Cross-Enterprise Order Dispatch (Coordinator -> Supplier Packing Org)
        CrossBorderOrderRequest order1 = new CrossBorderOrderRequest("Tokyo Matcha Snack Box", 2, "United States");
        order1.setSender(coordinatorAcc);
        coordinatorAcc.getWorkQueue().getWorkRequestList().add(order1);
        packingOrg.getWorkQueue().getWorkRequestList().add(order1);

        CrossBorderOrderRequest order2 = new CrossBorderOrderRequest("Belgian Truffle Assortment", 1, "Canada");
        order2.setSender(coordinatorAcc);
        order2.setStatus("Packed & Sealed");
        coordinatorAcc.getWorkQueue().getWorkRequestList().add(order2);
        packingOrg.getWorkQueue().getWorkRequestList().add(order2);
        
        // Workflow 2: Cross-Org Order Modification (Support -> Platform Operations Coordinator)
        OrderModificationRequest mod1 = new OrderModificationRequest(order1.getOrderId(), "Update Delivery Address", "Change street to 360 Huntington Ave, Boston");
        mod1.setSender(supportAcc);
        supportAcc.getWorkQueue().getWorkRequestList().add(mod1);
        platformOpsOrg.getWorkQueue().getWorkRequestList().add(mod1);
        
        // Workflow 3: Intra-Org Customer Complaints (Support -> Refund Auditor)
        CustomerComplaintRequest comp1 = new CustomerComplaintRequest(order2.getOrderId(), 34.50, "Truffles damaged during delivery.");
        comp1.setSender(supportAcc);
        comp1.setStatus("Logged");
        supportAcc.getWorkQueue().getWorkRequestList().add(comp1);
        supportRefundOrg.getWorkQueue().getWorkRequestList().add(comp1);
        
    }
    
}
