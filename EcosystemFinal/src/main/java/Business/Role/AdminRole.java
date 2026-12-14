/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.CrossBorderDeliveryCarrierEnterprise;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import ui.AdministrativeRole.AdminWorkAreaJPanel;
import javax.swing.JPanel;
import ui.DeliveryCarrierEnterprise.CarrierAdminWorkAreaJPanel;

/**
 *
 * @author raunak
 * @author Chinh Nguyen (update)
 * @author Rachel Macaulay (update)
 * @author Lee Wang (update)
 */
public class AdminRole extends Role {

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account, Organization organization, Enterprise enterprise, EcoSystem business) {
        if (enterprise instanceof CrossBorderDeliveryCarrierEnterprise) {
            return new CarrierAdminWorkAreaJPanel(userProcessContainer, enterprise, business);
        }
        return new AdminWorkAreaJPanel(userProcessContainer, enterprise, business);
    }

    @Override
    public String toString() {
        return "Enterprise Admin"; // shown in tables/combos instead of the class name
    }
}
