package Business.FoodSupplier;

import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CONTRACT tests for {@link StockItem} (receive / issue / isLowStock): one test
 * per CONTRACT bullet in the method Javadoc. Runs with the default {@code mvn test}.
 *
 * @author Lee Wang
 */
class StockItemContractTest {

    private StockItem matcha() {
        return new StockItem("Uji Matcha Powder", "Ingredient", "tins", 4, 10);
    }

    @Test
    void receiveAddsUnitsAndStampsTime() throws InterruptedException {
        StockItem item = matcha();
        Date before = item.getLastUpdated();
        Thread.sleep(5);
        assertNull(item.receive(16));
        assertEquals(20, item.getQuantityOnHand());
        assertTrue(item.getLastUpdated().after(before));
    }

    @Test
    void receiveRejectsZeroAndNegative() {
        StockItem item = matcha();
        assertEquals("Units received must be a positive number.", item.receive(0));
        assertEquals("Units received must be a positive number.", item.receive(-3));
        assertEquals(4, item.getQuantityOnHand());
    }

    @Test
    void issueSubtractsUnits() {
        StockItem item = matcha();
        assertNull(item.issue(3));
        assertEquals(1, item.getQuantityOnHand());
    }

    @Test
    void issueStampsTime() throws InterruptedException {
        StockItem item = matcha();
        Date before = item.getLastUpdated();
        Thread.sleep(5);
        assertNull(item.issue(1));
        assertTrue(item.getLastUpdated().after(before));
    }

    @Test
    void issueAllowsExactlyAllUnits() {
        StockItem item = matcha();
        assertNull(item.issue(4));
        assertEquals(0, item.getQuantityOnHand());
    }

    @Test
    void issueRejectsZeroAndNegative() {
        StockItem item = matcha();
        assertEquals("Units issued must be a positive number.", item.issue(0));
        assertEquals("Units issued must be a positive number.", item.issue(-1));
        assertEquals(4, item.getQuantityOnHand());
    }

    @Test
    void issueRejectsMoreThanOnHand() {
        StockItem item = matcha();
        assertEquals("Insufficient stock: only 4 tins of Uji Matcha Powder on hand.", item.issue(15));
        assertEquals(4, item.getQuantityOnHand());
    }

    @Test
    void lowStockAtOrBelowReorderLevel() {
        assertTrue(new StockItem("A", "Ingredient", "kg", 4, 10).isLowStock());
        assertTrue(new StockItem("B", "Ingredient", "kg", 10, 10).isLowStock());
        assertFalse(new StockItem("C", "Ingredient", "kg", 11, 10).isLowStock());
    }
}
