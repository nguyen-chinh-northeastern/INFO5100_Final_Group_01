package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Organization.SupportRefundOrganization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.PlatformRole.CustomerSupportWorkAreaJPanel;

/**
 *
 * @author Chinh Nguyen
 */
public class CustomerSupportRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        if (organization instanceof SupportRefundOrganization supportRefundOrganization) {
            return new CustomerSupportWorkAreaJPanel(userProcessContainer, account, supportRefundOrganization, enterprise, business);
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "Customer Support Agent";
    }
    
}
