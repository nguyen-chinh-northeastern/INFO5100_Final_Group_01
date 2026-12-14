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
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.LastMileDeliveryRequest;
import Business.FoodSupplier.StockItem;
import Business.Organization.StockInventoryOrganization;
import Business.WorkQueue.OrderModificationRequest;
import com.github.javafaker.Faker;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import Business.DeliveryCarrier.DeliveryRiderProfile;
import Business.Organization.LastMileDeliveryOrganization;
import Business.DeliveryCarrier.DestinationHubUtil;
import Business.WorkQueue.WorkRequest;

/**
 *
 * @author rrheg
 * @author Chinh Nguyen (update)
 * @author Rachel Macaulay (update)
 * @author Lee Wang (update)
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

        // Enterprise 2 (Overseas Food Supplier) accounts
        UserAccount supplierAcc = createStaffAccount(packingOrg, "supplier", "pass123",
                faker.name().fullName(), new Business.Role.RestaurantManagerRole());
        // Fixed names (like Enterprise 3's) so the shared Faker sequence, and every
        // name generated after this point, stays identical to the pre-E2 seed
        UserAccount chefAcc = createStaffAccount(packingOrg, "headchef", "pass123",
                "Hiro Tanaka", new Business.Role.HeadChefRole());
        UserAccount clerkAcc = createStaffAccount(inventoryOrg, "clerk", "pass123",
                "Sofia Rossi", new Business.Role.KitchenInventoryClerkRole());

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

        seedUnifiedEcosystemRequests(
                coordinatorAcc, supportAcc, auditorAcc, supplierAcc, chefAcc, clerkAcc,
                platformOpsOrg, supportRefundOrg, packingOrg, inventoryOrg,
                customsOrg, lastMileOrg, customsUa,
                riderUa1, riderUa2, riderUa3,
                profile1, profile2, profile3, faker
        );

        // Enterprise 2 admin (created last so earlier Faker names stay unchanged)
        createEnterpriseAdmin(supplierEnt, "supplieradmin", "pass123", faker.name().fullName());

        // Enterprise 2 stock & packaging catalog (Kitchen Inventory Clerk)
        seedSupplierStock((StockInventoryOrganization) inventoryOrg);

        return system;
    }

    /**
     * Seeds Global Snack Kitchen's stock catalog: 5 ingredients and 3 packaging
     * supplies, three of them at or below their reorder level (LOW) for the demo.
     */
    private static void seedSupplierStock(StockInventoryOrganization inventoryOrg) {
        List<StockItem> stock = inventoryOrg.getStockItems();
        stock.add(new StockItem("Uji Matcha Powder", "Ingredient", "tins", 4, 10));            // LOW
        stock.add(new StockItem("Belgian Dark Couverture", "Ingredient", "kg", 40, 15));
        stock.add(new StockItem("Korean Gochugaru Flakes", "Ingredient", "kg", 25, 10));
        stock.add(new StockItem("Sicilian Olive Oil", "Ingredient", "bottles", 60, 20));
        stock.add(new StockItem("Almond Flour", "Ingredient", "kg", 8, 12));                    // LOW
        stock.add(new StockItem("Vacuum Seal Pouches", "Packaging", "packs", 300, 100));
        stock.add(new StockItem("Insulated Cold-Pack Liners", "Packaging", "units", 35, 50));   // LOW
        stock.add(new StockItem("Export Cartons 40x30cm", "Packaging", "boxes", 120, 40));
    }

    private static UserAccount createEnterpriseAdmin(Enterprise enterprise, String username, String password, String fullName) {
        Employee emp = enterprise.getEmployeeDirectory().createEmployee(fullName);
        return enterprise.getUserAccountDirectory().createUserAccount(username, password, emp, new AdminRole());
    }

    private static UserAccount createStaffAccount(Organization org, String username, String password, String fullName, Role role) {
        Employee emp = org.getEmployeeDirectory().createEmployee(fullName);
        return org.getUserAccountDirectory().createUserAccount(username, password, emp, role);
    }

    private static void seedUnifiedEcosystemRequests(
            UserAccount coordinatorAcc, UserAccount supportAcc, UserAccount auditorAcc,
            UserAccount supplierAcc, UserAccount chefAcc, UserAccount clerkAcc,
            Organization platformOpsOrg, Organization supportRefundOrg,
            Organization packingOrg, Organization inventoryOrg,
            Organization customsOrg, Organization lastMileOrg, UserAccount customsUa,
            UserAccount riderUa1, UserAccount riderUa2, UserAccount riderUa3,
            DeliveryRiderProfile profile1, DeliveryRiderProfile profile2, DeliveryRiderProfile profile3,
            Faker faker) {

        String[] origins = {"Japan", "South Korea", "Italy", "France", "Taiwan", "Germany"};
        String[] storageTypes = {"Ambient (Dry)", "Refrigerated (2-8°C)", "Frozen (-18°C)"};
        int[] holdWindows = {72, 24, 12};

        // Workflow 1: Cross-Enterprise Orders (Platform -> Supplier -> Customs -> Last-Mile)
        CrossBorderOrderRequest order1 = new CrossBorderOrderRequest(
                "Tokyo Matcha Snack Box", 2, "United States",
                "Hannah Abbott", "742 Evergreen Terrace, Los Angeles, CA 90012"
        );
        order1.setSender(coordinatorAcc);
        coordinatorAcc.getWorkQueue().getWorkRequestList().add(order1);
        packingOrg.getWorkQueue().getWorkRequestList().add(order1);

        CrossBorderOrderRequest order2 = new CrossBorderOrderRequest(
                "Belgian Truffle Assortment", 1, "Canada",
                "Liam Vance", "210 King Street West, Toronto, ON M5H 1K4"
        );
        order2.setSender(coordinatorAcc);
        order2.setStatus("Packed & Sealed");
        coordinatorAcc.getWorkQueue().getWorkRequestList().add(order2);
        packingOrg.getWorkQueue().getWorkRequestList().add(order2);

        // Seed 25 unified orders spanning all lifecycle stages across all 3 enterprises
        String[] foodCatalog = PlatformConstants.FOOD_ITEMS;
        List<CrossBorderOrderRequest> seededOrders = new ArrayList<>();
        UserAccount[] riders = {riderUa1, riderUa2, riderUa3};
        DeliveryRiderProfile[] profiles = {profile1, profile2, profile3};

        for (int i = 0; i < 25; i++) {
            String item = foodCatalog[i % foodCatalog.length];
            int qty = faker.number().numberBetween(1, 50);
            String destCountry;

            // Ensure balanced regional coverage for riders + out-of-region test cases
            if (i < 15) {
                destCountry = PlatformConstants.DESTINATION_COUNTRIES[i % PlatformConstants.DESTINATION_COUNTRIES.length];
            } else {
                destCountry = profiles[i % profiles.length].getServiceRegion();
            }

            CrossBorderOrderRequest order = new CrossBorderOrderRequest(item, qty, destCountry);
            order.setSender(coordinatorAcc);
            coordinatorAcc.getWorkQueue().getWorkRequestList().add(order);
            if (packingOrg != null) {
                packingOrg.getWorkQueue().getWorkRequestList().add(order);
            }
            seededOrders.add(order);

            int storageIdx = i % storageTypes.length;
            String[] routeInfo = DestinationHubUtil.resolveRegionalRoute(destCountry, faker);
            double weightKg = Math.round((1.5 + faker.random().nextDouble() * 6.0) * 10.0) / 10.0;
            String recipient = faker.name().fullName();
            double hubToCustHours = Math.round((0.5 + faker.random().nextDouble() * 1.8) * 10.0) / 10.0;

            order.setRecipientName(recipient);
            order.setDeliveryAddress(routeInfo[2]);

            if (i < 3) {
                // Stage A: Still at Enterprise 1 & 2 ("Submitted" or "Packed & Sealed")
                order.setStatus(i == 0 ? PlatformConstants.ORDER_SUBMITTED : PlatformConstants.ORDER_PACKED);
            } else if (i < 10) {
                // Stage B: Packed by Supplier and waiting at Enterprise 3 Customs Clearance
                order.setStatus(PlatformConstants.ORDER_PACKED);
                CustomsClearanceRequest ccr = new CustomsClearanceRequest();
                ccr.setSourceOrder(order);
                ccr.setOrderId(order.getOrderId());
                ccr.setItemDescription(item + " (x" + qty + ")");
                ccr.setOriginCountry(origins[i % origins.length]);
                ccr.setDestinationCountry(destCountry);
                ccr.setPackageWeightKg(weightKg);
                ccr.setRecipientName(recipient);
                ccr.setCustomsPort(routeInfo[0]);
                ccr.setDispatchHub(routeInfo[1]);
                ccr.setDeliveryAddress(routeInfo[2]);
                ccr.setStorageRequirement(storageTypes[storageIdx]);
                ccr.setMaxHoldHours(holdWindows[storageIdx]);
                ccr.setCustomsToHubHours(1.5);
                ccr.setHubToCustomerHours(hubToCustHours);
                ccr.setStatus("Pending Review");
                ccr.setMessage("Awaiting border inspection at " + destCountry);
                customsOrg.getWorkQueue().getWorkRequestList().add(ccr);
            } else if (i < 16) {
                // Stage C: Cleared Customs ("In Transit") -> Active in Last-Mile Dispatch / Rider Queues
                order.setStatus(PlatformConstants.ORDER_IN_TRANSIT);

                CustomsClearanceRequest clearedCcr = new CustomsClearanceRequest();
                clearedCcr.setSourceOrder(order);
                clearedCcr.setOrderId(order.getOrderId());
                clearedCcr.setItemDescription(item + " (x" + qty + ")");
                clearedCcr.setOriginCountry(origins[i % origins.length]);
                clearedCcr.setDestinationCountry(destCountry);
                clearedCcr.setPackageWeightKg(weightKg);
                clearedCcr.setRecipientName(recipient);
                clearedCcr.setCustomsPort(routeInfo[0]);
                clearedCcr.setDispatchHub(routeInfo[1]);
                clearedCcr.setDeliveryAddress(routeInfo[2]);
                clearedCcr.setStorageRequirement(storageTypes[storageIdx]);
                clearedCcr.setMaxHoldHours(holdWindows[storageIdx]);
                clearedCcr.setCustomsToHubHours(1.5);
                clearedCcr.setHubToCustomerHours(hubToCustHours);
                clearedCcr.setStatus("Cleared");
                clearedCcr.setReceiver(customsUa);
                clearedCcr.setResolveDate(new Date());
                customsOrg.getWorkQueue().getWorkRequestList().add(clearedCcr);

                LastMileDeliveryRequest lmdr = new LastMileDeliveryRequest();
                lmdr.setSourceOrder(order);
                lmdr.setOrderId(order.getOrderId());
                lmdr.setRecipientName(recipient);
                lmdr.setCustomsPort(routeInfo[0]);
                lmdr.setDispatchHub(routeInfo[1]);
                lmdr.setDeliveryAddress(routeInfo[2]);
                lmdr.setStorageRequirement(storageTypes[storageIdx]);
                lmdr.setMaxHoldHours(holdWindows[storageIdx]);
                lmdr.setCustomsToHubHours(1.5);
                lmdr.setHubToCustomerHours(hubToCustHours);
                lmdr.setDispatchArrivalTime(new Date(System.currentTimeMillis() - ((i - 8) * 3600L * 1000L)));
                lmdr.setSender(customsUa);
                lmdr.setDestinationCountry(destCountry);

                if (i < 13) {
                    // Ready for Dispatch (unassigned)
                    lmdr.setStatus("Ready for Dispatch");
                    lmdr.setMessage("Cleared by Customs (" + customsUa.getUsername() + ")");
                } else {
                    // Assigned or Out for Delivery with matching regional rider
                    int rIdx = i % riders.length;
                    UserAccount assignedRider = riders[rIdx];
                    String region = profiles[rIdx].getServiceRegion();
                    String[] riderRoute = DestinationHubUtil.resolveRegionalRoute(region, faker);

                    order.setDestinationCountry(region);
                    order.setDeliveryAddress(riderRoute[2]);
                    order.setMessage(item + " -> " + region);

                    lmdr.setDestinationCountry(profiles[rIdx].getServiceRegion());
                    lmdr.setCustomsPort(riderRoute[0]);
                    lmdr.setDispatchHub(riderRoute[1]);
                    lmdr.setDeliveryAddress(riderRoute[2]);
                    lmdr.setStorageRequirement("Ambient (Dry)");
                    lmdr.setReceiver(assignedRider);
                    lmdr.setStatus(i % 2 == 0 ? "Assigned" : "Out for Delivery");
                    lmdr.setMessage("Assigned to " + assignedRider.getUsername());
                    assignedRider.getWorkQueue().getWorkRequestList().add(lmdr);
                }
                lastMileOrg.getWorkQueue().getWorkRequestList().add(lmdr);
            } else {
                // Stage D: Completed End-to-End ("Delivered") across all 3 enterprises
                order.setStatus(PlatformConstants.ORDER_DELIVERED);
                order.setResolveDate(new Date());

                int rIdx = i % riders.length;
                UserAccount assignedRider = riders[rIdx];
                DeliveryRiderProfile riderProfile = profiles[rIdx];
                int safeStorageIdx = (assignedRider == riderUa1) ? (i % 2) : (i % storageTypes.length);
                String region = riderProfile.getServiceRegion();
                String[] riderRoute = DestinationHubUtil.resolveRegionalRoute(region, faker);

                order.setDestinationCountry(region);
                order.setDeliveryAddress(riderRoute[2]);
                order.setMessage(item + " -> " + region);

                double speedFactor = (assignedRider == riderUa3)
                        ? (0.75 + faker.random().nextDouble() * 0.17)
                        : (0.85 + faker.random().nextDouble() * 0.30);
                long actualMillis = (long) (hubToCustHours * speedFactor * 3600L * 1000L);
                long deliveredAt = System.currentTimeMillis() - ((i - 15) * 5400L * 1000L);
                long startedAt = deliveredAt - actualMillis;

                LastMileDeliveryRequest hist = new LastMileDeliveryRequest();
                hist.setSourceOrder(order);
                hist.setOrderId(order.getOrderId());
                hist.setRecipientName(recipient);
                hist.setCustomsPort(riderRoute[0]);
                hist.setDispatchHub(riderRoute[1]);
                hist.setDeliveryAddress(riderRoute[2]);
                hist.setStorageRequirement(storageTypes[safeStorageIdx]);
                hist.setMaxHoldHours(holdWindows[safeStorageIdx]);
                hist.setCustomsToHubHours(1.5);
                hist.setHubToCustomerHours(hubToCustHours);
                hist.setDispatchArrivalTime(new Date(startedAt - 1800L * 1000L));
                hist.setOutForDeliveryTime(new Date(startedAt));
                hist.setResolveDate(new Date(deliveredAt));
                hist.setSender(customsUa);
                hist.setReceiver(assignedRider);
                hist.setStatus("Delivered");
                hist.setDeliveryNotes("Delivered to recipient in " + region);
                hist.setMessage("Delivered by " + assignedRider.getUsername());
                hist.setDestinationCountry(region);
                assignedRider.getWorkQueue().getWorkRequestList().add(hist);
                lastMileOrg.getWorkQueue().getWorkRequestList().add(hist);
            }
        }
        
        // Workflow 2: Cross-Org Order Modification (Support -> Platform Operations Coordinator)
        OrderModificationRequest mod1 = new OrderModificationRequest(
                order1.getOrderId(),
                "Update Delivery Address",
                "Change street to: 360 Huntington Ave, Boston"
        );
        mod1.setSender(supportAcc);
        supportAcc.getWorkQueue().getWorkRequestList().add(mod1);
        platformOpsOrg.getWorkQueue().getWorkRequestList().add(mod1);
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
            CrossBorderOrderRequest targetOrder = seededOrders.get(i + 4);
            String action = actionTypes[i % actionTypes.length];
            String newAddress = DestinationHubUtil.resolveRegionalRoute(
                    targetOrder.getDestinationCountry(), faker)[2];
            String instructions = "Update Delivery Address".equals(action)
                    ? "Reroute to: " + newAddress
                    : "Customer requested " + action.toLowerCase() + " (" + faker.company().name() + ")";
            String status = escStatuses[i];
            OrderModificationRequest mod = new OrderModificationRequest(targetOrder.getOrderId(), action, instructions);
            mod.setSender(supportAcc);
            mod.setStatus(status);
            if (!PlatformConstants.ESC_REQUESTED.equals(status)) {
                mod.setReceiver(coordinatorAcc);
            }
            if (status.startsWith("Change ")) {
                mod.setMessage(mod.getMessage() + " | Ops: " + faker.lorem().sentence(5));
                mod.setResolveDate(new Date());
            }
            // Keep target order & customs queue synchronized when seeded status is "Change Applied"
            if (PlatformConstants.ESC_APPLIED.equals(status)) {
                if ("Update Delivery Address".equals(action)) {
                    targetOrder.setDeliveryAddress(newAddress);
                    for (WorkRequest wr : customsOrg.getWorkQueue().getWorkRequestList()) {
                        if (wr instanceof CustomsClearanceRequest ccr
                                && targetOrder.getOrderId().equalsIgnoreCase(ccr.getOrderId())) {
                            ccr.setDeliveryAddress(newAddress);
                        }
                    }
                } else if ("Hold Shipment".equals(action)) {
                    targetOrder.setStatus(PlatformConstants.ORDER_ON_HOLD);
                } else if ("Cancel Order".equals(action)) {
                    targetOrder.setStatus(PlatformConstants.ORDER_CANCELLED);
                }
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
            CrossBorderOrderRequest targetOrder = seededOrders.get(i + 10);
            double refundAmt = Math.round(faker.number().randomDouble(2, 15, 145) * 100.0) / 100.0;
            String customerName = faker.name().fullName();
            String reason = complaintReasons[i % complaintReasons.length] + " (Customer: " + customerName + ")";
            String status = claimStatuses[i];
            CustomerComplaintRequest claim = new CustomerComplaintRequest(targetOrder.getOrderId(), refundAmt, reason);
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

        // Workflow 4: Enterprise 2 Kitchen Prep & Ingredient Restock
        // A fresh Submitted order with no ticket yet: the Restaurant Manager's first demo step
        CrossBorderOrderRequest freshOrder = new CrossBorderOrderRequest(
                "Korean Spicy Ramen Variety Pack", 6, "Canada",
                "Priya Natarajan", "55 Bloor Street West, Toronto, ON M4W 1A5");
        freshOrder.setSender(coordinatorAcc);
        coordinatorAcc.getWorkQueue().getWorkRequestList().add(freshOrder);
        packingOrg.getWorkQueue().getWorkRequestList().add(freshOrder);

        // Prep tickets cover every stage so each supplier screen has something to act on:
        //   order1 (Submitted)          -> Queued         (Head Chef can claim it)
        //   seeded order #0 (Submitted) -> In Preparation (claimed by headchef; can be completed)
        //   order2 + seeded #1, #2      -> Prepared       (Manager can Pack & Forward to Customs)
        KitchenPrepTicketRequest sampleTicket = new KitchenPrepTicketRequest(order1, "Verify allergen seal & cold-pack");
        sampleTicket.setSender(supplierAcc);
        order1.setReceiver(supplierAcc);
        packingOrg.getWorkQueue().getWorkRequestList().add(sampleTicket);

        seedPrepTicket(packingOrg, seededOrders.get(0), "Double-wrap ramen packs against humidity",
                PlatformConstants.TICKET_IN_PREP, supplierAcc, chefAcc);
        seedPrepTicket(packingOrg, order2, "Ice-pack truffles; fragile label on all sides",
                PlatformConstants.TICKET_PREPARED, supplierAcc, chefAcc);
        seedPrepTicket(packingOrg, seededOrders.get(1), "Standard export packaging & seal",
                PlatformConstants.TICKET_PREPARED, supplierAcc, chefAcc);
        seedPrepTicket(packingOrg, seededOrders.get(2), "Gift-wrap and add bilingual ingredient label",
                PlatformConstants.TICKET_PREPARED, supplierAcc, chefAcc);

        // Restock requests in every state (names match the stock catalog seeded in seedSupplierStock)
        IngredientRestockRequest sampleRestock = new IngredientRestockRequest(
                "Uji Matcha Powder", 15, "High", "Low stock for Tokyo Matcha Snack Box");
        sampleRestock.setSender(chefAcc);
        inventoryOrg.getWorkQueue().getWorkRequestList().add(sampleRestock);

        seedRestock(inventoryOrg, "Vacuum Seal Pouches", 50, "Standard",
                "Weekly packing-line top-up", PlatformConstants.RESTOCK_REQUESTED, chefAcc, null, null);
        seedRestock(inventoryOrg, "Insulated Cold-Pack Liners", 60, "Critical",
                "Frozen macaron orders this week", PlatformConstants.RESTOCK_REQUESTED, chefAcc, null, null);
        seedRestock(inventoryOrg, "Belgian Dark Couverture", 10, "High",
                "Truffle assortment batch", PlatformConstants.RESTOCK_FULFILLED, chefAcc, clerkAcc,
                "Issued from cold room B");
        seedRestock(inventoryOrg, "Sicilian Pistachio Paste", 5, "Standard",
                "Seasonal gift box trial", PlatformConstants.RESTOCK_DECLINED, chefAcc, clerkAcc,
                "Not stocked; supplier backorder until next month");
    }

    /** Adds a kitchen prep ticket for an order in the given status (Enterprise 2 seed helper). */
    private static void seedPrepTicket(Organization packingOrg, CrossBorderOrderRequest order, String notes,
            String status, UserAccount manager, UserAccount chef) {
        KitchenPrepTicketRequest ticket = new KitchenPrepTicketRequest(order, notes);
        ticket.setSender(manager);
        ticket.setStatus(status);
        ticket.setReceiver(chef);
        if (PlatformConstants.TICKET_PREPARED.equals(status)) {
            ticket.setResolveDate(new Date());
            order.setStatus(PlatformConstants.ORDER_PACKED);
        }
        order.setReceiver(manager);
        packingOrg.getWorkQueue().getWorkRequestList().add(ticket);
    }

    /** Adds an ingredient restock request in the given status (Enterprise 2 seed helper). */
    private static void seedRestock(Organization inventoryOrg, String item, int qty, String urgency, String notes,
            String status, UserAccount chef, UserAccount clerk, String clerkNote) {
        IngredientRestockRequest req = new IngredientRestockRequest(item, qty, urgency, notes);
        req.setSender(chef);
        req.setStatus(status);
        if (clerk != null) {
            req.setReceiver(clerk);
            req.setResolveDate(new Date());
            req.setMessage(notes + " | Clerk: " + clerkNote);
        }
        inventoryOrg.getWorkQueue().getWorkRequestList().add(req);
    }

}
