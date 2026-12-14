package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Organization.PackingFulfillmentOrganization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.FoodSupplier.RestaurantManagerWorkAreaJPanel;


/**
 *
 * @author Chinh Nguyen
 * @author Rachel Macaulay (update)
 */
public class RestaurantManagerRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
    if (organization instanceof PackingFulfillmentOrganization packingOrg) {
        return new RestaurantManagerWorkAreaJPanel(userProcessContainer, account, packingOrg, enterprise, business);
    }
    return null;
    }
    
    @Override
    public String toString() {
        return "Restaurant Manager";
    }
    
}
