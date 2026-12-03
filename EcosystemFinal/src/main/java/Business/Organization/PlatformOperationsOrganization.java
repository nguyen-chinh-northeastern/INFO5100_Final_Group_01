package Business.Organization;

import Business.Role.OrderCoordinatorRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class PlatformOperationsOrganization extends Organization {

    public PlatformOperationsOrganization() {
        super(Type.PlatformOperations.getValue());
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList();
        roles.add(new OrderCoordinatorRole());
        return roles;
    }

}
