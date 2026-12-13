package Business.FoodSupplier;

import Business.Organization.StockInventoryOrganization;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkQueue;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Always-on tests for the Enterprise 2 scaffolding (model + lookups).
 * The behavior contracts Lee implements live in the *ContractTest classes.
 *
 * @author Lee Wang
 */
class SupplierScaffoldTest {

    @Test
    void stockItemsNullSafeAfterReload() throws Exception {
        StockInventoryOrganization org = new StockInventoryOrganization();
        // Simulate an object loaded from an old Databank.db4o that predates the field
        Field f = StockInventoryOrganization.class.getDeclaredField("stockItems");
        f.setAccessible(true);
        f.set(org, null);
        assertNotNull(org.getStockItems());
        assertTrue(org.getStockItems().isEmpty());
    }

    @Test
    void findStockItemIgnoresCaseAndSpaces() {
        StockInventoryOrganization org = new StockInventoryOrganization();
        StockItem matcha = new StockItem("Uji Matcha Powder", "Ingredient", "tins", 4, 10);
        org.getStockItems().add(matcha);
        assertSame(matcha, org.findStockItem("  uji matcha POWDER "));
        assertNull(org.findStockItem("Almond Flour"));
        assertNull(org.findStockItem(null));
    }

    @Test
    void stockItemIdFormat() {
        StockItem item = new StockItem("Export Cartons", "Packaging", "boxes", 120, 40);
        assertTrue(item.getItemId().matches("SKU-[0-9A-F]{5}"), item.getItemId());
        assertEquals("Export Cartons", item.toString());
        assertNotNull(item.getLastUpdated());
    }

    @Test
    void lookupsFindTicketAndCustomsRequestByOrderId() {
        CrossBorderOrderRequest order = new CrossBorderOrderRequest("Tokyo Matcha Snack Box", 2, "Canada");
        WorkQueue packing = new WorkQueue();
        WorkQueue customs = new WorkQueue();
        assertNull(SupplierWorkflow.findTicketForOrder(packing, order.getOrderId()));
        assertNull(SupplierWorkflow.findCustomsRequest(customs, order.getOrderId()));

        KitchenPrepTicketRequest ticket = new KitchenPrepTicketRequest(order, "seal");
        packing.getWorkRequestList().add(order);
        packing.getWorkRequestList().add(ticket);
        CustomsClearanceRequest ccr = new CustomsClearanceRequest();
        ccr.setOrderId(order.getOrderId());
        customs.getWorkRequestList().add(ccr);

        assertSame(ticket, SupplierWorkflow.findTicketForOrder(packing, order.getOrderId().toLowerCase()));
        assertSame(ccr, SupplierWorkflow.findCustomsRequest(customs, order.getOrderId()));
        assertNull(SupplierWorkflow.findTicketForOrder(null, order.getOrderId()));
        assertNull(SupplierWorkflow.findCustomsRequest(customs, null));
    }

    /**
     * Before Lee implements the rules, calling any stub must never throw (the
     * panels call them on every button click). Return values are pinned by the
     * contract tests, not here.
     * TODO(Lee): delete this test once every contract test passes.
     */
    @Test
    void stubsAreSafeBeforeImplementation() {
        CrossBorderOrderRequest order = new CrossBorderOrderRequest("Tokyo Matcha Snack Box", 2, "Canada");
        WorkQueue q = new WorkQueue();
        StockInventoryOrganization inv = new StockInventoryOrganization();
        StockItem item = new StockItem("Almond Flour", "Ingredient", "kg", 8, 12);
        IngredientRestockRequest req = new IngredientRestockRequest("Almond Flour", 5, "High", "note");

        assertDoesNotThrow(() -> SupplierWorkflow.validateNewPrepTicket(order, q));
        assertDoesNotThrow(() -> SupplierWorkflow.validatePrepTransition(
                new KitchenPrepTicketRequest(order, "n"), Business.PlatformConstants.TICKET_IN_PREP, null));
        assertDoesNotThrow(() -> SupplierWorkflow.validateCustomsDispatch(order, q, q, 2.5));
        assertDoesNotThrow(() -> SupplierWorkflow.issueStockForRestock(req, inv));
        assertDoesNotThrow(() -> SupplierWorkflow.validateNewStockItem(inv, "Sugar", "Ingredient", "kg", 1, 1));
        assertDoesNotThrow(() -> item.receive(5));
        assertDoesNotThrow(() -> item.issue(5));
        assertDoesNotThrow(item::isLowStock);
    }
}
