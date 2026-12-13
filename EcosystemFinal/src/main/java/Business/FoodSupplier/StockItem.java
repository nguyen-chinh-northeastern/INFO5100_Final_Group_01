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

    /**
     * Adds units delivered by an outside supplier to this stock line.
     *
     * @param units number of units received
     * @return {@code null} on success, otherwise a message for a WARNING dialog
     */
    public String receive(int units) {
        if (units <= 0) {
            return "Units received must be a positive number.";
        }
        quantityOnHand += units;
        lastUpdated = new Date();
        return null;
    }

    /**
     * Removes units from this stock line because they were issued to the kitchen.
     *
     * @param units number of units to issue
     * @return {@code null} on success, otherwise a message for an ERROR dialog
     */
    public String issue(int units) {
        if (units <= 0) {
            return "Units issued must be a positive number.";
        }
        if (units > quantityOnHand) {
            return "Insufficient stock: only " + quantityOnHand + " " + unit + " of " + name + " on hand.";
        }
        quantityOnHand -= units;
        lastUpdated = new Date();
        return null;
    }

    /**
     * Tells the clerk whether this line needs reordering.
     *
     * @return {@code true} if the item is at or below its reorder level
     */
    public boolean isLowStock() {
        return quantityOnHand <= reorderLevel;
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
