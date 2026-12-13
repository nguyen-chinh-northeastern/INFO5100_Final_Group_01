package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Organization.StockInventoryOrganization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.FoodSupplier.KitchenInventoryClerkWorkAreaJPanel;

/**
 *
 * @author Chinh Nguyen
 * @author Rachel Macaulay (update)
 */
public class KitchenInventoryClerkRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
    if (organization instanceof StockInventoryOrganization stockOrg) {
        return new KitchenInventoryClerkWorkAreaJPanel(userProcessContainer, account, stockOrg, enterprise, business);
    }
    return null;
}
    
    @Override
    public String toString() {
        return "Kitchen Inventory Clerk";
    }
    
}
