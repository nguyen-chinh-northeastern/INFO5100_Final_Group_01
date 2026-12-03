package Business.Organization;

import Business.Role.CustomsOfficerRole;
import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class CustomsClearanceOrganization extends Organization {

    public CustomsClearanceOrganization() {
        super(Type.CustomsClearance.getValue());
    }

    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new CustomsOfficerRole());
        return roles;
    }

}
