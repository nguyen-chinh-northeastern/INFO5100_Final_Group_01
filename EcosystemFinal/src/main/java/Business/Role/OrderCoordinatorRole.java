package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Organization.PlatformOperationsOrganization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.PlatformRole.OrderCoordinatorWorkAreaJPanel;

/**
 *
 * @author Chinh Nguyen
 */
public class OrderCoordinatorRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        if (organization instanceof PlatformOperationsOrganization platformOperationsOrganization) {
            return new OrderCoordinatorWorkAreaJPanel(userProcessContainer, account, platformOperationsOrganization, enterprise, business);
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "Order Coordinator";
    }
    
}
