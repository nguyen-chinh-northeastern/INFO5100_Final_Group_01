package Business;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseDirectory;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationDirectory;
import Business.Role.AdminRole;
import Business.Role.CustomerSupportRole;
import Business.Role.CustomsOfficerRole;
import Business.Role.DeliveryRiderRole;
import Business.Role.DispatcherRole;
import Business.Role.OrderCoordinatorRole;
import Business.Role.RefundAuditorRole;
import Business.Role.Role;
import Business.Role.SystemAdminRole;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomerComplaintRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.LastMileDeliveryRequest;
import Business.WorkQueue.OrderModificationRequest;
import com.github.javafaker.Faker;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import Business.DeliveryCarrier.DeliveryRiderProfile;
import Business.Organization.LastMileDeliveryOrganization;
import Business.DeliveryCarrier.DestinationHubUtil;



/**
 *
 * @author rrheg
 * @author Chinh Nguyen (update)
 * @author Rachel Macaulay (update)
 */
public class ConfigureASystem {

    public static EcoSystem configure() {

        // Note: delete Databank.db4o each time we add more data
        EcoSystem system = EcoSystem.getInstance();
        // Fixed seed for reproducible demo data
        Faker faker = new Faker(new Random(42));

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

        // Enterprise 2 (Overseas Food Supplier) account
        UserAccount supplierAcc = createStaffAccount(packingOrg, "supplier", "pass123",
                faker.name().fullName(), new Business.Role.RestaurantManagerRole());

        
        // Enterprise 3 Accounts
        Employee customsEmp = customsOrg.getEmployeeDirectory().createEmployee("Ali Customs");
        UserAccount customsUa = customsOrg.getUserAccountDirectory().createUserAccount("customs", "customs", customsEmp, new CustomsOfficerRole());

        Employee dispatcherEmp = lastMileOrg.getEmployeeDirectory().createEmployee("Ben Dispatch");
        UserAccount dispatcherUa = lastMileOrg.getUserAccountDirectory().createUserAccount("dispatcher", "dispatcher", dispatcherEmp, new DispatcherRole());

        Employee riderEmp1 = lastMileOrg.getEmployeeDirectory().createEmployee("Charlie Deliver");
        UserAccount riderUa1 = lastMileOrg.getUserAccountDirectory().createUserAccount("rider1", "rider1", riderEmp1, new DeliveryRiderRole());

        Employee riderEmp2 = lastMileOrg.getEmployeeDirectory().createEmployee("Danny Rider");
        UserAccount riderUa2 = lastMileOrg.getUserAccountDirectory().createUserAccount("rider2", "rider2", riderEmp2, new DeliveryRiderRole());

        Employee riderEmp3 = lastMileOrg.getEmployeeDirectory().createEmployee("Elena Express");
        UserAccount riderUa3 = lastMileOrg.getUserAccountDirectory().createUserAccount("rider3", "rider3", riderEmp3, new DeliveryRiderRole());


        // Enterprise 3 admin 
        createEnterpriseAdmin(carrierEnt, "carrieradmin", "carrieradmin", faker.name().fullName());

        // Seed rider equipment capabilities via DeliveryRiderProfile
        LastMileDeliveryOrganization lmdOrg = (LastMileDeliveryOrganization) lastMileOrg;

        DeliveryRiderProfile profile1 = lmdOrg.getOrCreateRiderProfile(riderUa1);
        profile1.setServiceRegion("United States");
        profile1.addSupportedStorageType("Ambient (Dry)");
        profile1.addSupportedStorageType("Refrigerated (2-8°C)");

        DeliveryRiderProfile profile2 = lmdOrg.getOrCreateRiderProfile(riderUa2);
        profile2.setServiceRegion("Canada");
        profile2.addSupportedStorageType("Ambient (Dry)");
        profile2.addSupportedStorageType("Refrigerated (2-8°C)");
        profile2.addSupportedStorageType("Frozen (-18°C)");

        DeliveryRiderProfile profile3 = lmdOrg.getOrCreateRiderProfile(riderUa3);
        profile3.setServiceRegion("United Kingdom");
        profile3.addSupportedStorageType("Ambient (Dry)");
        profile3.addSupportedStorageType("Refrigerated (2-8°C)");
        profile3.addSupportedStorageType("Frozen (-18°C)");


        // Seed extra employees
        for (int i = 0; i < 4; i++) {
            platformOpsOrg.getEmployeeDirectory().createEmployee(faker.name().fullName());
            supportRefundOrg.getEmployeeDirectory().createEmployee(faker.name().fullName());
        }
        
        // Seed sample platform work requests
        seedPlatformRequests(coordinatorAcc, supportAcc, auditorAcc, platformOpsOrg, supportRefundOrg, packingOrg, faker);


        // --- Seed Faker Data for Enterprise 3 (Customs, Dispatch, and Riders) ---
        String[] origins = {"Japan", "South Korea", "Italy", "France", "Taiwan", "Germany"};
        String[] platformDestinations = PlatformConstants.DESTINATION_COUNTRIES;
        String[] foodBoxes = {
            "Artisanal Matcha & Mochi Box",
            "Seoul Street Snack Crate",
            "Tuscan Truffle & Pasta Kit",
            "Parisian Macaron Assortment",
            "Taipei Night Market Sampler",
            "Bavarian Pretzel & Chocolate Pack"
        };
        String[] storageTypes = {"Ambient (Dry)", "Refrigerated (2-8°C)", "Frozen (-18°C)"};
        int[] holdWindows = {72, 24, 12};

        // 1. Seed Pending Customs Clearance Requests reading directly from PlatformConstants.DESTINATION_COUNTRIES
        for (int i = 1; i <= platformDestinations.length; i++) {
            int storageIdx = i % storageTypes.length;
            String destCountry = platformDestinations[i - 1];
            String[] routeInfo = DestinationHubUtil.resolveRegionalRoute(destCountry, faker);

            CustomsClearanceRequest ccr = new CustomsClearanceRequest();
            ccr.setOrderId("WB-10" + (i < 10 ? "0" + i : i));
            ccr.setItemDescription(foodBoxes[i % foodBoxes.length]);
            ccr.setOriginCountry(origins[i % origins.length]);
            ccr.setDestinationCountry(destCountry);
            ccr.setPackageWeightKg(Math.round((1.5 + faker.random().nextDouble() * 6.0) * 10.0) / 10.0);
            ccr.setRecipientName(faker.name().fullName());
            ccr.setCustomsPort(routeInfo[0]);
            ccr.setDispatchHub(routeInfo[1]);
            ccr.setDeliveryAddress(routeInfo[2]);
            ccr.setStorageRequirement(storageTypes[storageIdx]);
            ccr.setMaxHoldHours(holdWindows[storageIdx]);
            ccr.setCustomsToHubHours(1.5);
            ccr.setHubToCustomerHours(Math.round((0.5 + faker.random().nextDouble() * 2.0) * 10.0) / 10.0);
            ccr.setStatus("Pending Review");
            ccr.setMessage("Awaiting border inspection at " + destCountry);
            customsOrg.getWorkQueue().getWorkRequestList().add(ccr);
        }

        // 2. Seed 10 Active Last-Mile Delivery Requests:
        //    - Unassigned orders pull from rider service regions + 1 out-of-region country from PlatformConstants
        String outOfRegionCountry = platformDestinations[platformDestinations.length - 1]; // e.g., "South Korea"
        String[] readyRegions = {
            profile1.getServiceRegion(),
            profile2.getServiceRegion(),
            profile3.getServiceRegion(),
            outOfRegionCountry
        };
        for (int i = 16; i <= 25; i++) {
            UserAccount assignedRider = null;
            String destCountry;
            int storageIdx;

            if (i <= 19) {
                destCountry = readyRegions[i - 16];
                storageIdx = (i == 18) ? 0 : (i % storageTypes.length); // Ambient UK order for rider3 self-assign
            } else if (i <= 21) {
                assignedRider = riderUa1;
                destCountry = profile1.getServiceRegion();
                storageIdx = i % 2;
            } else if (i <= 23) {
                assignedRider = riderUa2;
                destCountry = profile2.getServiceRegion();
                storageIdx = i % storageTypes.length;
            } else {
                assignedRider = riderUa3;
                destCountry = profile3.getServiceRegion();
                storageIdx = i % storageTypes.length;
            }

            String[] routeInfo = DestinationHubUtil.resolveRegionalRoute(destCountry, faker);
            LastMileDeliveryRequest lmdr = new LastMileDeliveryRequest();
            lmdr.setOrderId("WB-10" + i);
            lmdr.setRecipientName(faker.name().fullName());
            lmdr.setCustomsPort(routeInfo[0]);
            lmdr.setDispatchHub(routeInfo[1]);
            lmdr.setDeliveryAddress(routeInfo[2]);
            lmdr.setStorageRequirement(storageTypes[storageIdx]);
            lmdr.setMaxHoldHours(holdWindows[storageIdx]);
            lmdr.setCustomsToHubHours(1.5);
            lmdr.setHubToCustomerHours(Math.round((0.4 + faker.random().nextDouble() * 1.8) * 10.0) / 10.0);
            lmdr.setDispatchArrivalTime(new Date(System.currentTimeMillis() - ((i - 14) * 3600L * 1000L)));
            lmdr.setSender(customsUa);
            lmdr.setDestinationCountry(destCountry);

            if (assignedRider == null) {
                lmdr.setStatus("Ready for Dispatch");
                lmdr.setMessage("Cleared by Customs (" + customsUa.getUsername() + ")");
            } else {
                lmdr.setReceiver(assignedRider);
                lmdr.setStatus(i % 2 == 0 ? "Assigned" : "Out for Delivery");
                lmdr.setMessage("Assigned to " + assignedRider.getUsername());
                assignedRider.getWorkQueue().getWorkRequestList().add(lmdr);
            }
            lastMileOrg.getWorkQueue().getWorkRequestList().add(lmdr);
        }

        // 3. Seed 15 Historical Completed Deliveries strictly matched to each rider's serviceRegion
        UserAccount[] riders = {riderUa1, riderUa2, riderUa3};
        DeliveryRiderProfile[] profiles = {profile1, profile2, profile3};
        for (int i = 26; i <= 40; i++) {
            int riderIdx = i % riders.length;
            UserAccount assignedRider = riders[riderIdx];
            DeliveryRiderProfile riderProfile = profiles[riderIdx];

            int storageIdx = (assignedRider == riderUa1) ? (i % 2) : (i % storageTypes.length);
            String destCountry = riderProfile.getServiceRegion();
            String[] routeInfo = DestinationHubUtil.resolveRegionalRoute(destCountry, faker);
            double estHubToCust = Math.round((0.8 + faker.random().nextDouble() * 1.4) * 10.0) / 10.0;

            double speedFactor = (assignedRider == riderUa3)
                    ? (0.75 + faker.random().nextDouble() * 0.17)
                    : (0.85 + faker.random().nextDouble() * 0.30);

            long actualMillis = (long) (estHubToCust * speedFactor * 3600L * 1000L);
            long deliveredAt = System.currentTimeMillis() - ((i - 25) * 5400L * 1000L);
            long startedAt = deliveredAt - actualMillis;

            LastMileDeliveryRequest hist = new LastMileDeliveryRequest();
            hist.setOrderId("WB-10" + i);
            hist.setRecipientName(faker.name().fullName());
            hist.setCustomsPort(routeInfo[0]);
            hist.setDispatchHub(routeInfo[1]);
            hist.setDeliveryAddress(routeInfo[2]);
            hist.setStorageRequirement(storageTypes[storageIdx]);
            hist.setMaxHoldHours(holdWindows[storageIdx]);
            hist.setCustomsToHubHours(1.5);
            hist.setHubToCustomerHours(estHubToCust);
            hist.setDispatchArrivalTime(new Date(startedAt - 1800L * 1000L));
            hist.setOutForDeliveryTime(new Date(startedAt));
            hist.setResolveDate(new Date(deliveredAt));
            hist.setSender(customsUa);
            hist.setReceiver(assignedRider);
            hist.setStatus("Delivered");
            hist.setDeliveryNotes("Delivered to recipient in " + destCountry + " (Seeded history)");
            hist.setMessage("Delivered by " + assignedRider.getUsername());
            hist.setDestinationCountry(destCountry);

            assignedRider.getWorkQueue().getWorkRequestList().add(hist);
            lastMileOrg.getWorkQueue().getWorkRequestList().add(hist);
        }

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

    private static void seedPlatformRequests(UserAccount coordinatorAcc, UserAccount supportAcc, UserAccount auditorAcc, Organization platformOpsOrg, Organization supportRefundOrg, Organization packingOrg, Faker faker) {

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

        // 20 more generated Cross-Enterprise Orders
        String[] foodCatalog = PlatformConstants.FOOD_ITEMS;
        String[] orderStatuses = PlatformConstants.ORDER_STATUSES;
        List<CrossBorderOrderRequest> seededOrders = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String item = foodCatalog[faker.random().nextInt(foodCatalog.length)];
            int qty = faker.number().numberBetween(1, 100);
            String country = PlatformConstants.DESTINATION_COUNTRIES[
                    faker.random().nextInt(PlatformConstants.DESTINATION_COUNTRIES.length)
            ];
            String status = orderStatuses[i % orderStatuses.length];

            CrossBorderOrderRequest order = new CrossBorderOrderRequest(item, qty, country);
            order.setSender(coordinatorAcc);
            order.setStatus(status);
            if ("Delivered".equals(status)) {
                order.setResolveDate(new Date());
            }

            coordinatorAcc.getWorkQueue().getWorkRequestList().add(order);
            if (packingOrg != null) {
                packingOrg.getWorkQueue().getWorkRequestList().add(order);
            }
            seededOrders.add(order);
        }

        // Workflow 2: Cross-Org Order Modification (Support -> Platform Operations Coordinator)
        OrderModificationRequest mod1 = new OrderModificationRequest(order1.getOrderId(), "Update Delivery Address", "Change street to 360 Huntington Ave, Boston");
        mod1.setSender(supportAcc);
        supportAcc.getWorkQueue().getWorkRequestList().add(mod1);
        platformOpsOrg.getWorkQueue().getWorkRequestList().add(mod1);

        // 6 more order modification escalations across statuses
        String[] actionTypes = PlatformConstants.MODIFICATION_ACTIONS;
        String[] escStatuses = {
            PlatformConstants.ESC_REQUESTED,
            PlatformConstants.ESC_REQUESTED,
            PlatformConstants.ESC_IN_PROGRESS,
            PlatformConstants.ESC_APPLIED,
            PlatformConstants.ESC_APPLIED,
            PlatformConstants.ESC_DENIED
        };
        for (int i = 0; i < escStatuses.length; i++) {
            CrossBorderOrderRequest targetOrder = seededOrders.get(i + 8);
            String action = actionTypes[i % actionTypes.length];
            String instructions = "Update Delivery Address".equals(action)
                    ? "Reroute to " + faker.address().streetAddress() + ", " + faker.address().city()
                    : "Customer requested " + action.toLowerCase() + " (" + faker.company().name() + ")";
            String status = escStatuses[i];

            OrderModificationRequest mod = new OrderModificationRequest(
                    targetOrder.getOrderId(), action, instructions
            );
            mod.setSender(supportAcc);
            mod.setStatus(status);

            if (!"Requested".equals(status)) {
                mod.setReceiver(coordinatorAcc);
            }
            if (status.startsWith("Change ")) {
                mod.setMessage(mod.getMessage() + " | Ops: " + faker.lorem().sentence(5));
                mod.setResolveDate(new Date());
            }

            supportAcc.getWorkQueue().getWorkRequestList().add(mod);
            platformOpsOrg.getWorkQueue().getWorkRequestList().add(mod);
        }

        // Workflow 3: Intra-Org Customer Complaints (Support -> Refund Auditor)
        CustomerComplaintRequest comp1 = new CustomerComplaintRequest(order2.getOrderId(), 34.50, "Truffles damaged during delivery.");
        comp1.setSender(supportAcc);
        comp1.setStatus("Logged");
        supportAcc.getWorkQueue().getWorkRequestList().add(comp1);
        supportRefundOrg.getWorkQueue().getWorkRequestList().add(comp1);

        // 8 more customer refund claims across all audit statuses
        String[] claimStatuses = {
            PlatformConstants.CLAIM_LOGGED,
            PlatformConstants.CLAIM_LOGGED,
            PlatformConstants.CLAIM_UNDER_REVIEW,
            PlatformConstants.CLAIM_APPROVED,
            PlatformConstants.CLAIM_APPROVED,
            PlatformConstants.CLAIM_APPROVED,
            PlatformConstants.CLAIM_REJECTED,
            PlatformConstants.CLAIM_REJECTED
        };
        String[] complaintReasons = PlatformConstants.COMPLAINT_REASONS;
        for (int i = 0; i < claimStatuses.length; i++) {
            CrossBorderOrderRequest targetOrder = seededOrders.get(i);
            double refundAmt = Math.round(faker.number().randomDouble(2, 15, 145) * 100.0) / 100.0;
            String customerName = faker.name().fullName();
            String reason = complaintReasons[i % complaintReasons.length] + " (Customer: " + customerName + ")";
            String status = claimStatuses[i];

            CustomerComplaintRequest claim = new CustomerComplaintRequest(
                    targetOrder.getOrderId(), refundAmt, reason
            );
            claim.setSender(supportAcc);
            claim.setStatus(status);

            if (!"Logged".equals(status)) {
                claim.setReceiver(auditorAcc);
            }
            if (status.startsWith("Refund ")) {
                claim.setMessage(claim.getMessage() + " | Audit: " + faker.lorem().sentence(6));
                claim.setResolveDate(new Date());
            }

            supportAcc.getWorkQueue().getWorkRequestList().add(claim);
            supportRefundOrg.getWorkQueue().getWorkRequestList().add(claim);
        }

    }

}
