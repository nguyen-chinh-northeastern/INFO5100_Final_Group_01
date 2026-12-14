package Business;

import Business.Enterprise.Enterprise;
import Business.FoodSupplier.StockItem;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.PackingFulfillmentOrganization;
import Business.Organization.StockInventoryOrganization;
import Business.Role.AdminRole;
import Business.Role.HeadChefRole;
import Business.Role.KitchenInventoryClerkRole;
import Business.Role.RestaurantManagerRole;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkRequest;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the Enterprise 2 (Global Snack Kitchen) demo seed data.
 *
 * @author Lee Wang
 */
class SupplierSeedTest {

    private static Enterprise supplier;
    private static PackingFulfillmentOrganization packing;
    private static StockInventoryOrganization inventory;

    @BeforeAll
    static void findSupplier() {
        EcoSystem system = TestEcosystem.get();
        for (Network n : system.getNetworkList()) {
            for (Enterprise e : n.getEnterpriseDirectory().getEnterpriseList()) {
                if (e.getEnterpriseType() == Enterprise.EnterpriseType.OverseasFoodSupplier) {
                    supplier = e;
                    for (Organization o : e.getOrganizationDirectory().getOrganizationList()) {
                        if (o instanceof PackingFulfillmentOrganization p) {
                            packing = p;
                        } else if (o instanceof StockInventoryOrganization s) {
                            inventory = s;
                        }
                    }
                }
            }
        }
        assertNotNull(supplier, "supplier enterprise");
        assertNotNull(packing, "packing org");
        assertNotNull(inventory, "inventory org");
    }

    private static UserAccount find(Organization org, String username) {
        for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
            if (ua.getUsername().equals(username)) {
                return ua;
            }
        }
        return null;
    }

    @Test
    void seedHasSupplierAccounts() {
        assertInstanceOf(RestaurantManagerRole.class, find(packing, "supplier").getRole());
        assertInstanceOf(HeadChefRole.class, find(packing, "headchef").getRole());
        assertInstanceOf(KitchenInventoryClerkRole.class, find(inventory, "clerk").getRole());
        assertInstanceOf(AdminRole.class, find(supplier, "supplieradmin").getRole());
        assertNull(find(packing, "chef"), "'chef' was renamed to 'headchef'");
        assertNotNull(find(packing, "headchef").getUsername());
    }

    @Test
    void seedHasStockAndTicketsInEveryState() {
        Set<String> ticketStates = new HashSet<>();
        for (WorkRequest wr : packing.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof KitchenPrepTicketRequest t) {
                ticketStates.add(t.getStatus());
                assertNotNull(t.getSourceOrder(), t.getTicketId() + " has no source order");
            }
        }
        assertEquals(Set.of(PlatformConstants.TICKET_QUEUED, PlatformConstants.TICKET_IN_PREP,
                PlatformConstants.TICKET_PREPARED), ticketStates);

        Set<String> restockStates = new HashSet<>();
        for (WorkRequest wr : inventory.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof IngredientRestockRequest r) {
                restockStates.add(r.getStatus());
            }
        }
        assertEquals(Set.of(PlatformConstants.RESTOCK_REQUESTED, PlatformConstants.RESTOCK_FULFILLED,
                PlatformConstants.RESTOCK_DECLINED), restockStates);

        assertEquals(8, inventory.getStockItems().size());
        int atOrBelowReorder = 0;
        for (StockItem item : inventory.getStockItems()) {
            if (item.getQuantityOnHand() <= item.getReorderLevel()) {
                atOrBelowReorder++;
            }
        }
        assertEquals(3, atOrBelowReorder);
        assertNotNull(inventory.findStockItem("Uji Matcha Powder"), "restock sample must match the catalog");

        // The Restaurant Manager's first step needs a Submitted order without a ticket
        int freshOrders = 0;
        for (WorkRequest wr : packing.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof Business.WorkQueue.CrossBorderOrderRequest o
                    && PlatformConstants.ORDER_SUBMITTED.equals(o.getStatus())
                    && Business.FoodSupplier.SupplierWorkflow.findTicketForOrder(packing.getWorkQueue(), o.getOrderId()) == null) {
                freshOrders++;
            }
        }
        assertTrue(freshOrders >= 1, "expected a Submitted order with no prep ticket");
    }
}
