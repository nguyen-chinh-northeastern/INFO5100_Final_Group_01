package Business.Enterprise;

import Business.Role.AdminRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 * @author Lee Wang (update)
 */
public class CrossBorderDeliveryCarrierEnterprise extends Enterprise {

    public CrossBorderDeliveryCarrierEnterprise(String name) {
        super(name,EnterpriseType.CrossBorderDeliveryCarrier);
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        // Accounts created directly on an enterprise are its Enterprise Admins
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new AdminRole());
        return roles;
    }

}
