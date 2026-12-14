package Business.Organization;

import Business.FoodSupplier.StockItem;
import Business.Role.KitchenInventoryClerkRole;
import Business.Role.Role;
import java.util.ArrayList;
import java.util.List;

/**
 * Global Snack Kitchen's Stock &amp; Inventory organization. It receives
 * IngredientRestockRequests from the Head Chef and owns the stock and
 * packaging catalog ({@link StockItem}) that the Kitchen Inventory Clerk manages.
 *
 * @author Chinh Nguyen
 * @author Lee Wang (update)
 */
public class StockInventoryOrganization extends Organization {

    private List<StockItem> stockItems = new ArrayList<>();

    public StockInventoryOrganization() {
        super(Type.StockInventory.getValue());
    }

    /**
     * Returns the stock catalog. The list is created on first use because an
     * older Databank.db4o (saved before this field existed) loads it as {@code null}.
     *
     * @return the live, mutable list of stock lines (never {@code null})
     */
    public List<StockItem> getStockItems() {
        if (stockItems == null) {
            stockItems = new ArrayList<>();
        }
        return stockItems;
    }

    /**
     * Finds a stock line by name, ignoring case and surrounding spaces
     * (a restock for "uji matcha powder " matches "Uji Matcha Powder").
     *
     * @param name the item or ingredient name
     * @return the matching stock line, or {@code null} if none
     */
    public StockItem findStockItem(String name) {
        if (name == null) {
            return null;
        }
        String wanted = name.trim();
        for (StockItem item : getStockItems()) {
            if (item.getName() != null && item.getName().trim().equalsIgnoreCase(wanted)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new KitchenInventoryClerkRole());
        return roles;
    }

}
