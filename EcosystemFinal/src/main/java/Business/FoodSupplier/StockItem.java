package Business.FoodSupplier;

import java.util.Date;
import java.util.UUID;

/**
 * One line of Global Snack Kitchen's stock: an ingredient (e.g. "Uji Matcha
 * Powder") or a packaging supply (e.g. "Insulated Cold-Pack Liners") held by
 * the Stock &amp; Inventory organization.
 *
 * <p>The Kitchen Inventory Clerk receives units from suppliers
 * ({@link #receive(int)}) and issues units to the kitchen when fulfilling an
 * IngredientRestockRequest ({@link #issue(int)}). An item whose on-hand
 * quantity has fallen to its reorder level is flagged LOW
 * ({@link #isLowStock()}).</p>
 *
 * <p>Stored inside {@code StockInventoryOrganization} and persisted by db4o
 * together with the rest of the EcoSystem.</p>
 *
 * @author Lee Wang
 */
public class StockItem {

    private final String itemId;
    private String name;
    private String category;       // one of PlatformConstants.STOCK_CATEGORIES
    private String unit;           // e.g. "kg", "tins", "boxes"
    private int quantityOnHand;
    private int reorderLevel;      // at or below this quantity the item is LOW
    private Date lastUpdated;

    /**
     * Creates a stock line. Input is validated beforehand by
     * {@link SupplierWorkflow#validateNewStockItem}; this constructor only stores it.
     *
     * @param name           item name shown to the clerk and matched by restock requests
     * @param category       "Ingredient" or "Packaging"
     * @param unit           unit of measure, e.g. "kg" or "boxes"
     * @param quantityOnHand starting quantity (0 or more)
     * @param reorderLevel   LOW threshold (0 or more)
     */
    public StockItem(String name, String category, String unit, int quantityOnHand, int reorderLevel) {
        this.itemId = "SKU-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.quantityOnHand = quantityOnHand;
        this.reorderLevel = reorderLevel;
        this.lastUpdated = new Date();
    }

    // =====================================================================
    // TODO(Lee): behavior stubs. Each Javadoc has TASK / CONTRACT / PLAN.
    // Contract tests: src/test/java/Business/FoodSupplier/StockItemContractTest.java
    // Run them with:  mvn -f EcosystemFinal/pom.xml test -Pe2-contracts
    // =====================================================================

    /**
     * Adds units delivered by an outside supplier to this stock line.
     *
     * <p><b>TASK (Lee):</b> Implement stock receiving for the Kitchen Inventory
     * Clerk's "Receive Units" button.</p>
     *
     * <p><b>CONTRACT:</b></p>
     * <ul>
     *   <li>{@code units <= 0} → return {@code "Units received must be a positive number."}
     *       and change nothing.</li>
     *   <li>Otherwise → {@code quantityOnHand += units}, set {@code lastUpdated = new Date()},
     *       return {@code null} (success).</li>
     * </ul>
     *
     * <p><b>IMPLEMENTATION PLAN:</b></p>
     * <ol>
     *   <li>Guard: if {@code units <= 0} return the message above.</li>
     *   <li>Increase {@code quantityOnHand} by {@code units}.</li>
     *   <li>Stamp {@code lastUpdated}.</li>
     *   <li>Return {@code null}.</li>
     * </ol>
     *
     * @param units number of units received
     * @return {@code null} on success, otherwise a message for a WARNING dialog
     */
    public String receive(int units) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return SupplierWorkflow.NOT_IMPLEMENTED;
    }

    /**
     * Removes units from this stock line because they were issued to the kitchen.
     *
     * <p><b>TASK (Lee):</b> Implement stock issuing, used when the clerk fulfils an
     * IngredientRestockRequest (see {@link SupplierWorkflow#issueStockForRestock}).</p>
     *
     * <p><b>CONTRACT:</b></p>
     * <ul>
     *   <li>{@code units <= 0} → return {@code "Units issued must be a positive number."},
     *       change nothing.</li>
     *   <li>{@code units > quantityOnHand} → return
     *       {@code "Insufficient stock: only <quantityOnHand> <unit> of <name> on hand."}
     *       (e.g. {@code "Insufficient stock: only 4 tins of Uji Matcha Powder on hand."}),
     *       change nothing.</li>
     *   <li>Otherwise → {@code quantityOnHand -= units}, stamp {@code lastUpdated},
     *       return {@code null}.</li>
     * </ul>
     *
     * <p><b>IMPLEMENTATION PLAN:</b></p>
     * <ol>
     *   <li>Guard non-positive units.</li>
     *   <li>Guard insufficient stock (build the message with the current quantity, unit, name).</li>
     *   <li>Subtract, stamp {@code lastUpdated}, return {@code null}.</li>
     * </ol>
     *
     * @param units number of units to issue
     * @return {@code null} on success, otherwise a message for an ERROR dialog
     */
    public String issue(int units) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return SupplierWorkflow.NOT_IMPLEMENTED;
    }

    /**
     * Tells the clerk whether this line needs reordering.
     *
     * <p><b>TASK (Lee):</b> Drive the "Stock Status" column (LOW / OK).</p>
     *
     * <p><b>CONTRACT:</b> return {@code true} when {@code quantityOnHand <= reorderLevel},
     * otherwise {@code false}. (4 on hand with reorder level 10 → LOW; 10/10 → LOW; 11/10 → OK.)</p>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> one comparison.</p>
     *
     * @return {@code true} if the item is at or below its reorder level
     */
    public boolean isLowStock() {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return false;
    }

    // =====================================================================
    // Getters / setters (scaffolding)
    // =====================================================================

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Date getLastUpdated() {
        return lastUpdated;
    }

    @Override
    public String toString() {
        return name;
    }
}
