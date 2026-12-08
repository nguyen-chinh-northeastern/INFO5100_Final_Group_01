package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;
import ui.DeliveryCarrierEnterprise.CustomsOfficerRole.CustomsOfficerWorkAreaJPanel;

/**
 *
 * @author Chinh Nguyen
 * @author Rachel Macaulay (Updated from stub)
 */
public class CustomsOfficerRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        return new CustomsOfficerWorkAreaJPanel(userProcessContainer, account, organization, enterprise, business);
    }
    
    @Override
    public String toString() {
        return "Customs Officer";
    }
    
}
