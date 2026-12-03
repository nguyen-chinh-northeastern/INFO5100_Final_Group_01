package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;

/**
 *
 * @author Chinh Nguyen
 */
public class KitchenInventoryClerkRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        // TODO
        return null;
    }
    
    @Override
    public String toString() {
        return "Kitchen Inventory Clerk";
    }
    
}
