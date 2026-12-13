package Business.FoodSupplier;

import Business.Organization.StockInventoryOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CONTRACT tests for Lee's {@link SupplierWorkflow} rule stubs. Each test is one
 * CONTRACT bullet from the stub's Javadoc, with the exact message.
 * Skipped by default; run with: mvn -f EcosystemFinal/pom.xml test -Pe2-contracts
 *
 * @author Lee Wang
 */
@Tag("lee-todo")
class SupplierWorkflowContractTest {

    private CrossBorderOrderRequest order;
    private WorkQueue packing;
    private WorkQueue customs;
    private UserAccount chef;
    private UserAccount otherChef;

    @BeforeEach
    void setUp() {
        order = new CrossBorderOrderRequest("Tokyo Matcha Snack Box", 2, "Canada");
        order.setOrderId("ORD-AAAAA");
        packing = new WorkQueue();
        customs = new WorkQueue();
        packing.getWorkRequestList().add(order);
        chef = account("headchef");
        otherChef = account("souschef");
    }

    private static UserAccount account(String username) {
        UserAccount ua = new UserAccount();
        ua.setUsername(username);
        return ua;
    }

    private KitchenPrepTicketRequest ticket(String status, UserAccount receiver) {
        KitchenPrepTicketRequest t = new KitchenPrepTicketRequest(order, "seal");
        t.setStatus(status);
        t.setReceiver(receiver);
        packing.getWorkRequestList().add(t);
        return t;
    }

    // -----------------------------------------------------------------
    @Nested
    class ValidateNewPrepTicket {
        @Test
        void nullOrder() {
            assertEquals("Select an order first.", SupplierWorkflow.validateNewPrepTicket(null, packing));
        }

        @Test
        void onHoldOrder() {
            order.setStatus(PlatformConstants.ORDER_ON_HOLD);
            assertEquals("Order ORD-AAAAA is On Hold and cannot be prepped.",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void cancelledOrder() {
            order.setStatus(PlatformConstants.ORDER_CANCELLED);
            assertEquals("Order ORD-AAAAA is Cancelled and cannot be prepped.",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void alreadyPackedOrder() {
            order.setStatus(PlatformConstants.ORDER_PACKED);
            assertEquals("Order ORD-AAAAA is already 'Packed & Sealed'; only Submitted orders can get a prep ticket.",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void duplicateTicket() {
            KitchenPrepTicketRequest existing = ticket(PlatformConstants.TICKET_QUEUED, null);
            assertEquals("Order ORD-AAAAA already has prep ticket " + existing.getTicketId() + " (Queued).",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void submittedOrderWithoutTicketIsAllowed() {
            assertNull(SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void statusComparisonIgnoresCase() {
            order.setStatus("on hold");
            assertEquals("Order ORD-AAAAA is on hold and cannot be prepped.",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }

        @Test
        void packedOrderWithTicketReportsStatusFirst() {
            ticket(PlatformConstants.TICKET_PREPARED, chef);
            order.setStatus(PlatformConstants.ORDER_PACKED);
            assertEquals("Order ORD-AAAAA is already 'Packed & Sealed'; only Submitted orders can get a prep ticket.",
                    SupplierWorkflow.validateNewPrepTicket(order, packing));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class ValidatePrepTransition {
        @Test
        void nullTicket() {
            assertEquals("Select a prep ticket first.",
                    SupplierWorkflow.validatePrepTransition(null, PlatformConstants.TICKET_IN_PREP, chef));
        }

        @Test
        void unsupportedTarget() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_QUEUED, null);
            assertEquals("Unsupported ticket status: Shipped",
                    SupplierWorkflow.validatePrepTransition(t, "Shipped", chef));
        }

        @Test
        void pausedWhenOrderOnHold() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_QUEUED, null);
            order.setStatus(PlatformConstants.ORDER_ON_HOLD);
            assertEquals("Order ORD-AAAAA is On Hold; kitchen work is paused.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_IN_PREP, chef));
        }

        @Test
        void claimQueuedTicketIsAllowed() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_QUEUED, null);
            assertNull(SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_IN_PREP, chef));
        }

        @Test
        void claimTicketAlreadyInPrep() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_IN_PREP, chef);
            assertEquals("Ticket " + t.getTicketId() + " is already 'In Preparation'.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_IN_PREP, otherChef));
        }

        @Test
        void completeAlreadyPrepared() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_PREPARED, chef);
            assertEquals("Ticket " + t.getTicketId() + " is already 'Prepared'.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, chef));
        }

        @Test
        void completeWithoutClaim() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_QUEUED, null);
            assertEquals("Claim the ticket and start prep before marking it Prepared.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, chef));
        }

        @Test
        void completeByAnotherChef() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_IN_PREP, chef);
            assertEquals("Only headchef (who claimed this ticket) can complete it.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, otherChef));
        }

        @Test
        void completeByClaimingChefIsAllowed() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_IN_PREP, chef);
            assertNull(SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, chef));
        }

        @Test
        void pausedWhenOrderCancelled() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_QUEUED, null);
            order.setStatus(PlatformConstants.ORDER_CANCELLED);
            assertEquals("Order ORD-AAAAA is Cancelled; kitchen work is paused.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_IN_PREP, chef));
        }

        @Test
        void completeIsAlsoPausedWhenOrderOnHold() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_IN_PREP, chef);
            order.setStatus(PlatformConstants.ORDER_ON_HOLD);
            assertEquals("Order ORD-AAAAA is On Hold; kitchen work is paused.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, chef));
        }

        @Test
        void ticketWithoutSourceOrderCanBeClaimed() {
            KitchenPrepTicketRequest t = new KitchenPrepTicketRequest(null, "legacy ticket");
            assertNull(SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_IN_PREP, chef));
        }

        @Test
        void completeInPrepTicketWithNoReceiver() {
            KitchenPrepTicketRequest t = ticket(PlatformConstants.TICKET_IN_PREP, null);
            assertEquals("Only the chef (who claimed this ticket) can complete it.",
                    SupplierWorkflow.validatePrepTransition(t, PlatformConstants.TICKET_PREPARED, chef));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class ValidateCustomsDispatch {
        @Test
        void nullOrder() {
            assertEquals("Select an order to pack & ship.",
                    SupplierWorkflow.validateCustomsDispatch(null, packing, customs, 2.5));
        }

        @Test
        void cancelledOrder() {
            order.setStatus(PlatformConstants.ORDER_CANCELLED);
            assertEquals("Order ORD-AAAAA is Cancelled and cannot be shipped.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void onHoldOrder() {
            order.setStatus(PlatformConstants.ORDER_ON_HOLD);
            assertEquals("Order ORD-AAAAA is On Hold and cannot be shipped.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void alreadyForwardedIsReportedBeforeMissingTicket() {
            // e.g. seeded orders that reached Customs before kitchen tickets existed
            order.setStatus(PlatformConstants.ORDER_PACKED);
            CustomsClearanceRequest ccr = new CustomsClearanceRequest();
            ccr.setOrderId("ORD-AAAAA");
            customs.getWorkRequestList().add(ccr);
            assertEquals("Order ORD-AAAAA was already forwarded to Customs.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void weightIsCheckedAfterTicket() {
            assertEquals("Order ORD-AAAAA needs a Prepared kitchen ticket before customs dispatch.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 99.0));
        }

        @Test
        void inTransitOrder() {
            order.setStatus(PlatformConstants.ORDER_IN_TRANSIT);
            assertEquals("Order ORD-AAAAA is already 'In Transit'.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void noTicket() {
            assertEquals("Order ORD-AAAAA needs a Prepared kitchen ticket before customs dispatch.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void ticketNotPreparedYet() {
            ticket(PlatformConstants.TICKET_IN_PREP, chef);
            assertEquals("Order ORD-AAAAA needs a Prepared kitchen ticket before customs dispatch.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void alreadyForwarded() {
            ticket(PlatformConstants.TICKET_PREPARED, chef);
            order.setStatus(PlatformConstants.ORDER_PACKED);
            CustomsClearanceRequest ccr = new CustomsClearanceRequest();
            ccr.setOrderId("ORD-AAAAA");
            customs.getWorkRequestList().add(ccr);
            assertEquals("Order ORD-AAAAA was already forwarded to Customs.",
                    SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 2.5));
        }

        @Test
        void weightOutOfRange() {
            ticket(PlatformConstants.TICKET_PREPARED, chef);
            String msg = "Package weight must be between 0.1 and 30.0 kg.";
            assertEquals(msg, SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 0.0));
            assertEquals(msg, SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 30.5));
        }

        @Test
        void preparedTicketAndValidWeightIsAllowed() {
            ticket(PlatformConstants.TICKET_PREPARED, chef);
            order.setStatus(PlatformConstants.ORDER_PACKED);
            assertNull(SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 0.1));
            assertNull(SupplierWorkflow.validateCustomsDispatch(order, packing, customs, 30.0));
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class IssueStockForRestock {
        private StockInventoryOrganization inventory;

        @BeforeEach
        void stock() {
            inventory = new StockInventoryOrganization();
            inventory.getStockItems().add(new StockItem("Uji Matcha Powder", "Ingredient", "tins", 4, 10));
            inventory.getStockItems().add(new StockItem("Almond Flour", "Ingredient", "kg", 40, 12));
        }

        @Test
        void nullRequest() {
            assertEquals("Select a restock request first.", SupplierWorkflow.issueStockForRestock(null, inventory));
        }

        @Test
        void alreadyFinalized() {
            IngredientRestockRequest r = new IngredientRestockRequest("Almond Flour", 5, "High", "n");
            r.setStatus(PlatformConstants.RESTOCK_DECLINED);
            assertEquals("This request has already been finalized.", SupplierWorkflow.issueStockForRestock(r, inventory));
        }

        @Test
        void missingInventory() {
            IngredientRestockRequest r = new IngredientRestockRequest("Almond Flour", 5, "High", "n");
            assertEquals("Stock & Inventory organization not found.", SupplierWorkflow.issueStockForRestock(r, null));
        }

        @Test
        void unknownItem() {
            IngredientRestockRequest r = new IngredientRestockRequest("Saffron", 1, "High", "n");
            assertEquals("'Saffron' is not in the stock catalog. Add it on the Stock & Packaging Inventory tab or decline the request.",
                    SupplierWorkflow.issueStockForRestock(r, inventory));
        }

        @Test
        void insufficientStockLeavesQuantity() {
            IngredientRestockRequest r = new IngredientRestockRequest("Uji Matcha Powder", 15, "High", "n");
            assertEquals("Insufficient stock: only 4 tins of Uji Matcha Powder on hand.",
                    SupplierWorkflow.issueStockForRestock(r, inventory));
            assertEquals(4, inventory.findStockItem("Uji Matcha Powder").getQuantityOnHand());
        }

        @Test
        void issuesStockAndLeavesStatusToPanel() {
            IngredientRestockRequest r = new IngredientRestockRequest("almond flour", 15, "High", "n");
            assertNull(SupplierWorkflow.issueStockForRestock(r, inventory));
            assertEquals(25, inventory.findStockItem("Almond Flour").getQuantityOnHand());
            assertEquals(PlatformConstants.RESTOCK_REQUESTED, r.getStatus());
        }
    }

    // -----------------------------------------------------------------
    @Nested
    class ValidateNewStockItem {
        private StockInventoryOrganization inventory;

        @BeforeEach
        void stock() {
            inventory = new StockInventoryOrganization();
            inventory.getStockItems().add(new StockItem("Almond Flour", "Ingredient", "kg", 40, 12));
        }

        @Test
        void blankName() {
            assertEquals("Item name is required.",
                    SupplierWorkflow.validateNewStockItem(inventory, "   ", "Ingredient", "kg", 1, 1));
            assertEquals("Item name is required.",
                    SupplierWorkflow.validateNewStockItem(inventory, null, "Ingredient", "kg", 1, 1));
        }

        @Test
        void duplicateName() {
            assertEquals("'almond flour' already exists in inventory.",
                    SupplierWorkflow.validateNewStockItem(inventory, " almond flour ", "Ingredient", "kg", 1, 1));
        }

        @Test
        void badCategory() {
            assertEquals("Choose a category: Ingredient or Packaging.",
                    SupplierWorkflow.validateNewStockItem(inventory, "Sugar", "Spices", "kg", 1, 1));
        }

        @Test
        void blankUnit() {
            assertEquals("Unit is required (e.g., kg, tins, boxes).",
                    SupplierWorkflow.validateNewStockItem(inventory, "Sugar", "Ingredient", " ", 1, 1));
        }

        @Test
        void negativeNumbers() {
            String msg = "Quantity and reorder level cannot be negative.";
            assertEquals(msg, SupplierWorkflow.validateNewStockItem(inventory, "Sugar", "Ingredient", "kg", -1, 1));
            assertEquals(msg, SupplierWorkflow.validateNewStockItem(inventory, "Sugar", "Ingredient", "kg", 1, -1));
        }

        @Test
        void validItemIsAllowed() {
            assertNull(SupplierWorkflow.validateNewStockItem(inventory, "Vacuum Seal Pouches", "Packaging", "packs", 0, 0));
            assertNull(SupplierWorkflow.validateNewStockItem(null, "Sugar", "Ingredient", "kg", 5, 2));
        }
    }
}
