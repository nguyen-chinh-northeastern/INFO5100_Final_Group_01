package Business.Organization;

import Business.Role.CustomerSupportRole;
import Business.Role.RefundAuditorRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class SupportRefundOrganization extends Organization {

    public SupportRefundOrganization() {
        super(Type.SupportRefund.getValue());
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList();
        roles.add(new CustomerSupportRole());
        roles.add(new RefundAuditorRole());
        return roles;
    }

}
