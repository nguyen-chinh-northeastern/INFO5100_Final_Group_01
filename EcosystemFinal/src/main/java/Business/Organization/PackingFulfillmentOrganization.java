package Business.Organization;

import Business.Role.HeadChefRole;
import Business.Role.RestaurantManagerRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class PackingFulfillmentOrganization extends Organization {

    public PackingFulfillmentOrganization() {
        super(Type.PackingFulfillment.getValue());
    }

    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new RestaurantManagerRole());
        roles.add(new HeadChefRole());
        return roles;
    }

}
