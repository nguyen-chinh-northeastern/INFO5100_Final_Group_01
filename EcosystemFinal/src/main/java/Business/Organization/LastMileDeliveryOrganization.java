package Business.Organization;

import Business.Role.DeliveryRiderRole;
import Business.Role.DispatcherRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 * @author Rachel Macaulay (Updated from stub)
 */
public class LastMileDeliveryOrganization extends Organization {

    public LastMileDeliveryOrganization() {
        super(Type.LastMileDelivery.getValue());
    }

    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new DispatcherRole());
        roles.add(new DeliveryRiderRole());
        return roles;
    }

}
