package Business.FoodSupplier;

import Business.Organization.StockInventoryOrganization;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkQueue;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Always-on tests for the Enterprise 2 scaffolding (model + lookups).
 * The behavior contracts live in the *ContractTest classes.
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
}
