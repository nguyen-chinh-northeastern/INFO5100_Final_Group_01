package Business.Enterprise;

import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class CrossBorderDeliveryCarrierEnterprise extends Enterprise {

    public CrossBorderDeliveryCarrierEnterprise(String name) {
        super(name,EnterpriseType.CrossBorderDeliveryCarrier);
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        return null;
    }

}
