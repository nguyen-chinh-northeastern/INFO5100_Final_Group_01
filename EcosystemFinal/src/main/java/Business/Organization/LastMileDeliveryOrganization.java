package Business.Organization;

import Business.DeliveryCarrier.DeliveryRiderProfile;
import Business.Role.DeliveryRiderRole;
import Business.Role.DispatcherRole;
import Business.Role.Role;
import Business.UserAccount.UserAccount;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Chinh Nguyen
 * @author Rachel Macaulay (Updated from stub)
 */
public class LastMileDeliveryOrganization extends Organization {

    
    private List<DeliveryRiderProfile> riderProfiles = new ArrayList<>();
    
    public LastMileDeliveryOrganization() {
        super(Type.LastMileDelivery.getValue());
    }
    
     public List<DeliveryRiderProfile> getRiderProfiles() {
        if (riderProfiles == null) {
            riderProfiles = new ArrayList<>();
        }
        return riderProfiles;
    }

    /**
     * Finds or creates a DeliveryRiderProfile for the given rider UserAccount.
     */
    public DeliveryRiderProfile getOrCreateRiderProfile(UserAccount riderAccount) {
        if (riderAccount == null) {
            return null;
        }
        for (DeliveryRiderProfile profile : getRiderProfiles()) {
            if (profile.getRiderAccount() == riderAccount) {
                return profile;
            }
        }
        DeliveryRiderProfile newProfile = new DeliveryRiderProfile(riderAccount);
        getRiderProfiles().add(newProfile);
        return newProfile;
    }
    

    public void removeRiderProfile(UserAccount riderAccount) {
        if (riderAccount == null || riderProfiles == null) {
            return;
        }
        riderProfiles.removeIf(profile -> profile.getRiderAccount() == riderAccount);
    }


    @Override
    public ArrayList<Role> getSupportedRole() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new DispatcherRole());
        roles.add(new DeliveryRiderRole());
        return roles;
    }

}
